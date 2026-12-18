package com.pankajgurjar.alphabetlauncher.data

import android.graphics.drawable.Drawable
import com.pankajgurjar.alphabetlauncher.util.LetterUtils

/**
 * Immutable snapshot of one launchable activity, resolved once from PackageManager
 * and cached (see [InstalledAppsRepository]).
 *
 * An entry is one launcher *activity*, not one package: a package may expose several
 * (for example a "Phone" and a "Contacts" entry), and each must be launchable on its own,
 * so the app is started by its exact component ([packageName] + [activityName]).
 *
 * [icon] is nullable rather than forcing a fallback drawable here: it keeps this
 * class a plain, side-effect-free data holder, and it means a JVM unit test can
 * build an [AppInfo] with no Android runtime present at all (see LetterUtilsTest).
 */
data class AppInfo(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: Drawable?,
) {
    /** Unique per launcher entry (flattened component name); used as the list item key. */
    val key: String get() = "$packageName/$activityName"

    /** The A-Z bar slot this app is listed under (A-Z, or '#'); see [LetterUtils.indexLetterFor]. */
    val firstLetter: Char = LetterUtils.indexLetterFor(label)
}
