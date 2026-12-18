package com.pankajgurjar.alphabetlauncher.util

import com.pankajgurjar.alphabetlauncher.data.AppInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LetterUtilsTest {

    @Test
    fun touchAtTopMapsToA() {
        assertEquals('A', LetterUtils.letterForTouch(touchY = 0f, barHeightPx = 2600f))
    }

    @Test
    fun touchAtBottomMapsToZ() {
        assertEquals('Z', LetterUtils.letterForTouch(touchY = 2599f, barHeightPx = 2600f))
    }

    @Test
    fun touchAtMiddleMapsNearMiddleOfAlphabet() {
        val letter = LetterUtils.letterForTouch(touchY = 1300f, barHeightPx = 2600f)
        assertTrue(letter in 'L'..'O')
    }

    @Test
    fun touchingTheCentreOfEveryLetterSelectsThatLetter() {
        val height = 2600f
        LetterUtils.ALPHABET.forEachIndexed { i, expected ->
            val centre = LetterUtils.centerForLetter(i, height, LetterUtils.ALPHABET.size)
            assertEquals(expected, LetterUtils.letterForTouch(touchY = centre, barHeightPx = height))
        }
    }

    @Test
    fun slotBoundariesBelongToTheLetterBelow() {
        // 26 letters over 2600 px: slot height 100 px, so "B" spans [100, 200).
        assertEquals('A', LetterUtils.letterForTouch(touchY = 99.9f, barHeightPx = 2600f))
        assertEquals('B', LetterUtils.letterForTouch(touchY = 100f, barHeightPx = 2600f))
        assertEquals('B', LetterUtils.letterForTouch(touchY = 199.9f, barHeightPx = 2600f))
    }

    @Test
    fun outOfRangeTouchIsClampedNotCrashed() {
        assertEquals('A', LetterUtils.letterForTouch(touchY = -500f, barHeightPx = 2600f))
        assertEquals('Z', LetterUtils.letterForTouch(touchY = 9000f, barHeightPx = 2600f))
    }

    @Test
    fun zeroHeightBarDoesNotCrash() {
        assertEquals('A', LetterUtils.letterForTouch(touchY = 100f, barHeightPx = 0f))
    }

    @Test
    fun groupingIsCaseInsensitiveAndSortedWithinAGroup() {
        val apps = listOf(
            fakeApp("gmail"),
            fakeApp("Google"),
            fakeApp("Gemini"),
            fakeApp("apple store"),
            fakeApp("Amazon"),
        )
        val grouped = LetterUtils.groupAppsByLetter(apps)
        assertEquals(listOf("Amazon", "apple store"), grouped.getValue('A').map { it.label })
        assertEquals(listOf("Gemini", "gmail", "Google"), grouped.getValue('G').map { it.label })
    }

    @Test
    fun letterWithNoAppsIsAbsentFromTheMap() {
        val grouped = LetterUtils.groupAppsByLetter(listOf(fakeApp("Zoom")))
        assertTrue('B' !in grouped)
        assertEquals(listOf("Zoom"), grouped.getValue('Z').map { it.label })
    }

    private fun fakeApp(label: String) = AppInfo(label = label, packageName = "pkg.$label", activityName = "pkg.$label.Main", icon = null)
}
