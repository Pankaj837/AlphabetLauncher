package com.pankajgurjar.alphabetlauncher.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pankajgurjar.alphabetlauncher.data.AppInfo
import com.pankajgurjar.alphabetlauncher.data.InstalledAppsRepository
import com.pankajgurjar.alphabetlauncher.util.Favourites
import com.pankajgurjar.alphabetlauncher.util.LetterUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// An install or update sends several broadcasts in a row (removed, added, replaced, changed);
// wait for the burst to end and reload once.
private const val PACKAGE_CHANGE_DEBOUNCE_MS = 500L

class LauncherViewModel(private val app: Application) : AndroidViewModel(app) {

    private val repository = InstalledAppsRepository(app)

    private val _appsByLetter = MutableStateFlow<Map<Char, List<AppInfo>>>(emptyMap())
    val appsByLetter: StateFlow<Map<Char, List<AppInfo>>> = _appsByLetter.asStateFlow()

    private val _favourites = MutableStateFlow<List<AppInfo>>(emptyList())
    val favourites: StateFlow<List<AppInfo>> = _favourites.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var loadJob: Job? = null

    // A launcher's ViewModel lives as long as the home screen does (often the whole process),
    // so a list loaded once would never show newly installed apps and would keep uninstalled
    // ones. Reload when packages change; nothing on the touch path ever triggers a load.
    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            load(forceReload = true, delayMs = PACKAGE_CHANGE_DEBOUNCE_MS)
        }
    }

    init {
        // Requirement #10: loaded once here and cached; reloaded only when packages change.
        load(forceReload = false, delayMs = 0L)
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        // These are all protected system broadcasts, so no RECEIVER_EXPORTED/NOT_EXPORTED flag
        // is needed (or checked) on Android 14+.
        app.registerReceiver(packageChangeReceiver, filter)
    }

    private fun load(forceReload: Boolean, delayMs: Long) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(delayMs)
            val apps = repository.getLaunchableApps(forceReload = forceReload)
            _appsByLetter.value = LetterUtils.groupAppsByLetter(apps)
            _favourites.value = Favourites.pick(apps)
            _isLoading.value = false
        }
    }

    override fun onCleared() {
        app.unregisterReceiver(packageChangeReceiver)
        super.onCleared()
    }
}
