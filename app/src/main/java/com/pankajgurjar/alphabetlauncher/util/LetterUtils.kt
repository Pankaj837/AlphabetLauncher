package com.pankajgurjar.alphabetlauncher.util

import com.pankajgurjar.alphabetlauncher.data.AppInfo
import java.text.Normalizer
import kotlin.math.floor

/**
 * All the touch-position <-> letter and grouping math lives here, deliberately
 * kept free of any Android/Compose type. That's what makes [LetterUtilsTest]
 * runnable as a fast JVM unit test (the bonus "unit tests" item) instead of a
 * slow instrumented/emulator test.
 */
object LetterUtils {

    val ALPHABET: List<Char> = ('A'..'Z').toList()

    /** Bucket for apps whose name does not start with a Latin letter (digits, symbols, other scripts). */
    const val OTHER: Char = '#'

    /** The slots shown on the bar: A-Z, then [OTHER] so every installed app is reachable. */
    val BAR_LETTERS: List<Char> = ALPHABET + OTHER

    private val COMBINING_MARKS = Regex("\\p{Mn}+")

    /**
     * The bar slot an app label belongs to. Accents and other compatibility forms are folded first,
     * so "Évernote" goes under E and a full-width "Ａ" under A; anything that still isn't A-Z
     * (digits, emoji, CJK, Cyrillic...) goes under [OTHER] instead of disappearing from the bar.
     */
    fun indexLetterFor(label: String): Char {
        val first = label.trim().firstOrNull() ?: return OTHER
        val folded = Normalizer.normalize(first.toString(), Normalizer.Form.NFKD)
            .firstOrNull()
            ?.uppercaseChar()
            ?: return OTHER
        return if (folded in 'A'..'Z') folded else OTHER
    }

    /** Case- and accent-insensitive sort key, so "Évernote" sorts next to "Evernote", not after "Zoom". */
    fun sortKey(label: String): String =
        Normalizer.normalize(label.trim(), Normalizer.Form.NFKD)
            .replace(COMBINING_MARKS, "")
            .lowercase()

    /** Alphabetical order used everywhere apps are listed; ties broken by the raw label, then the component. */
    val APP_ORDER: Comparator<AppInfo> =
        compareBy<AppInfo>({ sortKey(it.label) }, { it.label }, { it.key })

    /**
     * Maps a touch position (px, relative to the top of the bar) to the letter
     * whose slot contains it, given the bar's total height in px. Out-of-range input is clamped
     * rather than crashing, since a fast drag can easily overshoot the bar.
     */
    fun letterForTouch(touchY: Float, barHeightPx: Float, letters: List<Char> = ALPHABET): Char {
        if (letters.isEmpty()) return 'A'
        if (barHeightPx <= 0f) return letters.first()
        val slot = barHeightPx / letters.size
        // Letter i occupies [i * slot, (i + 1) * slot) and is drawn at its centre, so the slot index is
        // floor(touchY / slot). Rounding instead would shift every letter by half a slot (touching the
        // centre of "A" would select "B").
        val index = floor(touchY / slot).toInt().coerceIn(0, letters.size - 1)
        return letters[index]
    }

    /** Vertical centre (px) of one letter's slot; used to drive the curve falloff. */
    fun centerForLetter(index: Int, barHeightPx: Float, letterCount: Int): Float {
        if (letterCount <= 0) return 0f
        val slot = barHeightPx / letterCount
        return slot * (index + 0.5f)
    }

    /**
     * Groups apps by their bar slot ([AppInfo.firstLetter]: A-Z or [OTHER]), each group sorted
     * alphabetically, ignoring case and accents. A letter with no apps is simply absent
     * from the map -- callers should read it with `map[letter].orEmpty()`.
     */
    fun groupAppsByLetter(apps: List<AppInfo>): Map<Char, List<AppInfo>> =
        apps
            .groupBy { it.firstLetter }
            .mapValues { (_, group) -> group.sortedWith(APP_ORDER) }
}
