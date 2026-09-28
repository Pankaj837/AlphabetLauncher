package com.pankajgurjar.alphabetlauncher.data

import android.graphics.drawable.Drawable

/**
 * Immutable snapshot of one launchable app, resolved once from PackageManager
 * and cached (see [InstalledAppsRepository]).
 *
 * [icon] is nullable rather than forcing a fallback drawable here: it keeps this
 * class a plain, side-effect-free data holder, and it means a JVM unit test can
 * build an [AppInfo] with no Android runtime present at all (see LetterUtilsTest).
 */
data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: Drawable?,
) {
    val firstLetter: Char
        get() = label.trim().firstOrNull()?.uppercaseChar() ?: '#'
}
