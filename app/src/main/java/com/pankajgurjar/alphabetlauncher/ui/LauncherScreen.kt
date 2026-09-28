package com.pankajgurjar.alphabetlauncher.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import com.pankajgurjar.alphabetlauncher.data.AppInfo

@Composable
fun LauncherScreen(viewModel: LauncherViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val favourites by viewModel.favourites.collectAsState()
    val appsByLetter by viewModel.appsByLetter.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var isDragging by remember { mutableStateOf(false) }
    var selectedLetter by remember { mutableStateOf<Char?>(null) }

    fun launchApp(app: AppInfo) {
        context.packageManager.getLaunchIntentForPackage(app.packageName)?.let { intent ->
            context.startActivity(intent)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            val showFilteredList = isDragging && selectedLetter != null

            Crossfade(targetState = showFilteredList, label = "home_vs_filtered") { showFiltered ->
                val letter = selectedLetter
                if (showFiltered && letter != null) {
                    AppListScreen(
                        letter = letter,
                        apps = viewModel.appsFor(letter),
                        onAppClick = ::launchApp,
                    )
                } else {
                    HomeScreen(favourites = favourites, onAppClick = ::launchApp)
                }
            }

            AlphabetBar(
                onLetterChanged = { selectedLetter = it },
                onDragActive = { isDragging = it },
                lettersWithApps = appsByLetter.keys,
                modifier =  Modifier.align(Alignment.CenterEnd),
            )
        }
    }
}
