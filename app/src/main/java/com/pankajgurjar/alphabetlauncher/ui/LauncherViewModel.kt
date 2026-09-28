package com.pankajgurjar.alphabetlauncher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pankajgurjar.alphabetlauncher.data.AppInfo
import com.pankajgurjar.alphabetlauncher.data.InstalledAppsRepository
import com.pankajgurjar.alphabetlauncher.util.LetterUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Common package names used as a best-effort seed for the home-screen favourites
// row. Requirement #1 only asks for "5-7 apps (hard-coded or the first few
// installed apps is fine)" -- this covers both: known favourites when present,
// padded out with whatever else is installed so the row is never empty/short.
private val FAVOURITE_PACKAGE_HINTS = listOf(
    "com.android.dialer",
    "com.google.android.dialer",
    "com.android.mms",
    "com.google.android.apps.messaging",
    "com.android.camera",
    "com.google.android.GoogleCamera",
    "com.android.chrome",
    "com.google.android.gm",
    "com.android.settings",
    "com.android.vending",
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = InstalledAppsRepository(application)

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val allApps: StateFlow<List<AppInfo>> = _allApps.asStateFlow()

    private val _appsByLetter = MutableStateFlow<Map<Char, List<AppInfo>>>(emptyMap())
    val appsByLetter: StateFlow<Map<Char, List<AppInfo>>> = _appsByLetter.asStateFlow()

    private val _favourites = MutableStateFlow<List<AppInfo>>(emptyList())
    val favourites: StateFlow<List<AppInfo>> = _favourites.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        // Requirement #10: loaded exactly once, here, and never again on the touch path.
        viewModelScope.launch {
            val apps = repository.getLaunchableApps()
            _allApps.value = apps
            _appsByLetter.value = LetterUtils.groupAppsByLetter(apps)
            _favourites.value = pickFavourites(apps)
            _isLoading.value = false
        }
    }

    fun appsFor(letter: Char): List<AppInfo> = _appsByLetter.value[letter].orEmpty()

    private fun pickFavourites(apps: List<AppInfo>): List<AppInfo> {
        val byPackage = apps.associateBy { it.packageName }
        val hinted = FAVOURITE_PACKAGE_HINTS.mapNotNull { byPackage[it] }
        return if (hinted.size >= 5) {
            hinted.take(7)
        } else {
            (hinted + apps.filterNot { it in hinted }).distinct().take(6)
        }
    }
}
