package com.pankajgurjar.alphabetlauncher.util

import com.pankajgurjar.alphabetlauncher.data.AppInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class FavouritesTest {

    private val hints = listOf("h.phone", "h.messages", "h.camera", "h.browser", "h.mail", "h.settings", "h.store", "h.extra")

    @Test
    fun installedHintedAppsAreUsedInHintOrderAndCappedAtSeven() {
        val apps = hints.reversed().map { app(it) } + app("other.app")
        val picked = Favourites.pick(apps, hints)
        assertEquals(hints.take(7), picked.map { it.packageName })
    }

    @Test
    fun fewerThanFiveHintedAppsArePaddedWithOtherAppsToSix() {
        val apps = listOf(app("a.one"), app("h.camera"), app("b.two"), app("h.phone"), app("c.three"), app("d.four"), app("e.five"))
        val picked = Favourites.pick(apps, hints)
        assertEquals(listOf("h.phone", "h.camera", "a.one", "b.two", "c.three", "d.four"), picked.map { it.packageName })
    }

    @Test
    fun aPackageWithSeveralLauncherActivitiesIsOnlyPickedOnceAsAHint() {
        val apps = listOf(app("h.phone", "Phone"), app("h.phone", "Contacts"), app("z.other"))
        val picked = Favourites.pick(apps, hints)
        // Both h.phone entries are present (one as the hint, the other as padding), never the same entry twice.
        assertEquals(picked.distinct(), picked)
        assertEquals("Phone", picked.first().activityName)
    }

    @Test
    fun noAppsGivesNoFavourites() {
        assertEquals(emptyList<AppInfo>(), Favourites.pick(emptyList(), hints))
    }

    private fun app(packageName: String, activityName: String = "Main") =
        AppInfo(label = packageName, packageName = packageName, activityName = activityName, icon = null)
}
