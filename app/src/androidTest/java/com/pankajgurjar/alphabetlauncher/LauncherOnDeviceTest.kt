package com.pankajgurjar.alphabetlauncher

import android.content.Intent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pankajgurjar.alphabetlauncher.util.LetterUtils
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Runs the real app on a phone or emulator, with the apps that are really installed there. */
@RunWith(AndroidJUnit4::class)
class LauncherOnDeviceTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private lateinit var labels: List<String>

    @Before
    fun waitForTheAppList() {
        val pm = rule.activity.packageManager
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        labels = pm.queryIntentActivities(query, 0)
            .filter { it.activityInfo.packageName != rule.activity.packageName }
            .map { it.loadLabel(pm).toString() }
        rule.waitUntil(10_000) { count("M") > 0 }
    }

    private fun count(text: String) = rule.onAllNodesWithText(text).fetchSemanticsNodes().size

    /** Puts a finger on the bar and drags it to the middle of [letter], without lifting it. */
    private fun dragTo(letter: Char) {
        val from = centreOnBar(if (letter == 'M') 'C' else 'M')
        val to = centreOnBar(letter)
        rule.onRoot().performTouchInput {
            down(from)
            for (step in 1..10) moveTo(from + (to - from) * (step / 10f))
        }
        rule.waitForIdle()
    }

    private fun centreOnBar(letter: Char): Offset {
        val bounds = rule.onNodeWithText(letter.toString()).getBoundsInRoot()
        return with(rule.density) {
            Offset((bounds.left + bounds.width / 2).toPx(), (bounds.top + bounds.height / 2).toPx())
        }
    }

    private fun lift() {
        rule.onRoot().performTouchInput { up() }
        rule.waitForIdle()
    }

    @Test
    fun draggingToALetterListsItsAppsAndLiftingGoesBackHome() {
        val label = labels.first { it == "Settings" }
        dragTo('S')
        assertEquals("S on the bar, in the bubble and as the header", 3, count("S"))
        rule.onNodeWithText(label).assertIsDisplayed()
        labels.filter { LetterUtils.indexLetterFor(it) != 'S' }.forEach {
            assertEquals("$it does not start with S", 0, count(it))
        }
        lift()
        assertEquals("only the bar shows S again", 1, count("S"))
    }

    @Test
    fun aLetterWithoutAppsSaysSo() {
        val used = labels.map { LetterUtils.indexLetterFor(it) }.toSet()
        dragTo(('A'..'Z').first { it !in used && it != 'M' })
        rule.onNodeWithText("No apps").assertIsDisplayed()
        lift()
        assertEquals(0, count("No apps"))
    }

    @Test
    fun tappingAFavouriteOpensThatApp() {
        rule.onNodeWithText("Settings").performClick()
        rule.waitUntil(10_000) { !rule.activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) }
    }
}
