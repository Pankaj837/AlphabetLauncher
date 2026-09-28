package com.pankajgurjar.alphabetlauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads the list of launchable apps exactly once and caches it in memory.
 *
 * Requirement #10 ("Performance: load and cache the app list once; don't query
 * PackageManager on every touch event") is enforced structurally: [getLaunchableApps]
 * returns the cached list on every call after the first unless [forceReload] is set,
 * and the only caller is [com.pankajgurjar.alphabetlauncher.ui.LauncherViewModel]'s
 * init block -- nothing on the drag/touch path ever reaches this class.
 *
 * On Android 11+ (API 30) PackageManager hides other apps from a query like this
 * unless the manifest declares a matching <queries> entry (see AndroidManifest.xml).
 */
class InstalledAppsRepository(private val context: Context) {

    private var cache: List<AppInfo>? = null

    suspend fun getLaunchableApps(forceReload: Boolean = false): List<AppInfo> {
        cache?.let { if (!forceReload) return it }

        return withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val resolveInfos = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)

            val apps = resolveInfos
                .asSequence()
                .mapNotNull { resolveInfo ->
                    val label = resolveInfo.loadLabel(pm)?.toString()?.trim()
                    val packageName = resolveInfo.activityInfo?.packageName
                    if (label.isNullOrEmpty() || packageName.isNullOrEmpty()) return@mapNotNull null
                    AppInfo(
                        label = label,
                        packageName = packageName,
                        icon = runCatching { resolveInfo.loadIcon(pm) }.getOrNull(),
                    )
                }
                // A package can expose more than one launcher activity; keep one entry per app.
                .distinctBy { it.packageName }
                .sortedBy { it.label.lowercase() }
                .toList()

            cache = apps
            apps
        }
    }
}
