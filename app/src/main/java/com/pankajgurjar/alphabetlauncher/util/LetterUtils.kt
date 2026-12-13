package com.pankajgurjar.alphabetlauncher.util

import com.pankajgurjar.alphabetlauncher.data.AppInfo
import kotlin.math.floor

/**
 * All the touch-position <-> letter and grouping math lives here, deliberately
 * kept free of any Android/Compose type. That's what makes [LetterUtilsTest]
 * runnable as a fast JVM unit test (the bonus "unit tests" item) instead of a
 * slow instrumented/emulator test.
 */
object LetterUtils {

    val ALPHABET: List<Char> = ('A'..'Z').toList()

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
     * Groups apps by the upper-cased first letter of their label, each group
     * sorted A-Z (case-insensitive). A letter with no apps is simply absent
     * from the map -- callers should read it with `map[letter].orEmpty()`.
     */
    fun groupAppsByLetter(apps: List<AppInfo>): Map<Char, List<AppInfo>> =
        apps
            .filter { it.firstLetter in 'A'..'Z' }
            .groupBy { it.firstLetter }
            .mapValues { (_, group) -> group.sortedBy { it.label.lowercase() } }
}
