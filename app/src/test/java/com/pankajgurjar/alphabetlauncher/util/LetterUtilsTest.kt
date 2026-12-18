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

    @Test
    fun accentedAndFullWidthLettersAreFoldedToTheirBaseLetter() {
        assertEquals('E', LetterUtils.indexLetterFor("\u00C9vernote")) // "Évernote"
        assertEquals('E', LetterUtils.indexLetterFor("\u00E9clair")) // "éclair"
        assertEquals('O', LetterUtils.indexLetterFor("\u00D6l")) // "Öl"
        assertEquals('A', LetterUtils.indexLetterFor("\uFF21pp")) // full-width "Ａpp"
        assertEquals('Z', LetterUtils.indexLetterFor("  zoom"))
    }

    @Test
    fun namesThatDoNotStartWithALatinLetterGoToTheOtherSlot() {
        assertEquals('#', LetterUtils.indexLetterFor("2048"))
        assertEquals('#', LetterUtils.indexLetterFor("\u5FAE\u4FE1")) // Chinese
        assertEquals('#', LetterUtils.indexLetterFor("\u041F\u043E\u0447\u0442\u0430")) // Cyrillic
        assertEquals('#', LetterUtils.indexLetterFor("\uD83D\uDE00 Smile")) // emoji (surrogate pair)
        assertEquals('#', LetterUtils.indexLetterFor("   "))
    }

    @Test
    fun everyAppLandsInASlotThatIsOnTheBar() {
        val labels = listOf("Maps", "\u00C9vernote", "2048", "\u5FAE\u4FE1", "\uD83D\uDE00 Smile", "zoom")
        val grouped = LetterUtils.groupAppsByLetter(labels.map { fakeApp(it) })
        assertTrue(grouped.keys.all { it in LetterUtils.BAR_LETTERS })
        assertEquals(labels.size, grouped.values.sumOf { it.size })
        assertEquals(3, grouped.getValue('#').size)
    }

    @Test
    fun accentedNamesSortNextToTheirUnaccentedSpelling() {
        val grouped = LetterUtils.groupAppsByLetter(
            listOf(fakeApp("Excel"), fakeApp("\u00C9vernote"), fakeApp("Evernote"), fakeApp("eBay")),
        )
        assertEquals(
            listOf("eBay", "Evernote", "\u00C9vernote", "Excel"),
            grouped.getValue('E').map { it.label },
        )
    }

    @Test
    fun bottomOfTheBarSelectsTheOtherSlot() {
        // 27 slots (A-Z then #) over 2700 px: 100 px each.
        assertEquals(27, LetterUtils.BAR_LETTERS.size)
        assertEquals('Z', LetterUtils.letterForTouch(2599f, 2700f, LetterUtils.BAR_LETTERS))
        assertEquals('#', LetterUtils.letterForTouch(2600f, 2700f, LetterUtils.BAR_LETTERS))
        assertEquals('#', LetterUtils.letterForTouch(9000f, 2700f, LetterUtils.BAR_LETTERS))
    }

    private fun fakeApp(label: String) = AppInfo(label = label, packageName = "pkg.$label", activityName = "pkg.$label.Main", icon = null)
}
