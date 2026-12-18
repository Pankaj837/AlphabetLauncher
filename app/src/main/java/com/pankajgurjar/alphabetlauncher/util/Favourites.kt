package com.pankajgurjar.alphabetlauncher.util

import com.pankajgurjar.alphabetlauncher.data.AppInfo

/**
 * Picks the home-screen favourites. Requirement #1 only asks for "5-7 apps (hard-coded or the
 * first few installed apps is fine)" -- this covers both: known favourites when present, padded
 * out with whatever else is installed so the list is never empty or short. Plain Kotlin, so it
 * is unit-tested on the JVM (FavouritesTest).
 */
object Favourites {

    // Common package names, in display order (phone, messages, camera, browser, mail, settings,
    // store). AOSP/Google and Samsung variants are both listed; only installed ones are used.
    val PACKAGE_HINTS: List<String> = listOf(
        "com.android.dialer",
        "com.google.android.dialer",
        "com.samsung.android.dialer",
        "com.android.mms",
        "com.google.android.apps.messaging",
        "com.samsung.android.messaging",
        "com.android.camera",
        "com.google.android.GoogleCamera",
        "com.sec.android.app.camera",
        "com.android.chrome",
        "com.google.android.gm",
        "com.android.settings",
        "com.android.vending",
    )

    fun pick(apps: List<AppInfo>, hints: List<String> = PACKAGE_HINTS): List<AppInfo> {
        // First launcher entry of each hinted package, in hint order.
        val hinted = hints.mapNotNull { hint -> apps.firstOrNull { it.packageName == hint } }.distinct()
        return if (hinted.size >= 5) {
            hinted.take(7)
        } else {
            (hinted + apps.filterNot { it in hinted }).take(6)
        }
    }
}
