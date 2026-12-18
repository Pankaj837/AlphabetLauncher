package com.pankajgurjar.alphabetlauncher.ui

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.pankajgurjar.alphabetlauncher.R
import com.pankajgurjar.alphabetlauncher.data.AppInfo

@Composable
fun LauncherScreen(viewModel: LauncherViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val favourites by viewModel.favourites.collectAsState()
    val appsByLetter by viewModel.appsByLetter.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var isDragging by remember { mutableStateOf(false) }
    var selectedLetter by remember { mutableStateOf<Char?>(null) }
    // Kept after release so the list can fade out showing its letter. Reading selectedLetter
    // inside the Crossfade would give null for the outgoing list, which then rendered as a second
    // home screen and the list vanished instead of fading.
    var lastLetter by remember { mutableStateOf<Char?>(null) }

    fun launchApp(app: AppInfo) = startApp(context, app)

    // The window is edge-to-edge (see MainActivity): keep the clock, the lists and especially the
    // A-Z bar out from under the status bar, navigation bar and display cutout.
    Box(modifier = modifier.fillMaxSize().safeDrawingPadding()) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            val showFilteredList = isDragging && selectedLetter != null

            Crossfade(targetState = showFilteredList, label = "home_vs_filtered") { showFiltered ->
                val letter = lastLetter
                if (showFiltered && letter != null) {
                    AppListScreen(
                        letter = letter,
                        apps = appsByLetter[letter].orEmpty(),
                        onAppClick = ::launchApp,
                    )
                } else {
                    HomeScreen(favourites = favourites, onAppClick = ::launchApp)
                }
            }

            AlphabetBar(
                onLetterChanged = { letter ->
                    selectedLetter = letter
                    if (letter != null) lastLetter = letter
                },
                onDragActive = { isDragging = it },
                lettersWithApps = appsByLetter.keys,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
    }
}

/**
 * Starts the exact launcher activity the row represents (not `getLaunchIntentForPackage`, which
 * only knows a package's first launcher activity), the same way a system launcher does.
 * The list is a cached snapshot, so the app may have been uninstalled or disabled since:
 * show a message instead of crashing.
 */
private fun startApp(context: Context, app: AppInfo) {
    val intent = Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_LAUNCHER)
        .setComponent(ComponentName(app.packageName, app.activityName))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.app_not_available, Toast.LENGTH_SHORT).show()
    } catch (e: SecurityException) {
        Toast.makeText(context, R.string.app_not_available, Toast.LENGTH_SHORT).show()
    }
}
