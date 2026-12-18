package com.pankajgurjar.alphabetlauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.pankajgurjar.alphabetlauncher.util.LetterUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads the list of launchable apps and caches it in memory.
 *
 * Requirement #10 ("Performance: load and cache the app list once; don't query
 * PackageManager on every touch event") is enforced structurally: [getLaunchableApps]
 * returns the cached list on every call after the first unless [forceReload] is set,
 * and the only caller is [com.pankajgurjar.alphabetlauncher.ui.LauncherViewModel] --
 * nothing on the drag/touch path ever reaches this class.
 *
 * On Android 11+ (API 30) PackageManager hides other apps from a query like this
 * unless the manifest declares a matching <queries> entry (see AndroidManifest.xml).
 */
class InstalledAppsRepository(private val context: Context) {

    // Only read and written on the caller's thread (the main thread, from viewModelScope);
    // the PackageManager work itself runs on Dispatchers.IO.
    private var cache: List<AppInfo>? = null

    suspend fun getLaunchableApps(forceReload: Boolean = false): List<AppInfo> {
        if (!forceReload) cache?.let { return it }
        val apps = withContext(Dispatchers.IO) { queryLaunchableApps() }
        cache = apps
        return apps
    }

    private fun queryLaunchableApps(): List<AppInfo> {
        val pm = context.packageManager
        val ownPackage = context.packageName
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
            .asSequence()
            .mapNotNull { resolveInfo ->
                val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
                val packageName = activityInfo.packageName
                val activityName = activityInfo.name
                // The launcher's own drawer entry would only reopen the screen you are on.
                if (packageName.isNullOrEmpty() || activityName.isNullOrEmpty() || packageName == ownPackage) {
                    return@mapNotNull null
                }
                val label = resolveInfo.loadLabel(pm).toString().trim()
                if (label.isEmpty()) return@mapNotNull null
                AppInfo(
                    label = label,
                    packageName = packageName,
                    activityName = activityName,
                    icon = runCatching { resolveInfo.loadIcon(pm) }.getOrNull(),
                )
            }
            // One entry per launcher activity: a package with two launcher activities shows both.
            .distinctBy { it.key }
            .sortedWith(LetterUtils.APP_ORDER)
            .toList()
    }
}
