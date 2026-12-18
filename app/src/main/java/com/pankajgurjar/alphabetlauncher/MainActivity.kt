package com.pankajgurjar.alphabetlauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.pankajgurjar.alphabetlauncher.ui.LauncherScreen
import com.pankajgurjar.alphabetlauncher.ui.LauncherViewModel
import com.pankajgurjar.alphabetlauncher.ui.theme.AlphabetLauncherTheme

class MainActivity : ComponentActivity() {

    // AndroidViewModel's Application constructor is satisfied automatically by
    // the default factory `by viewModels()` uses -- no custom factory needed.
    private val viewModel: LauncherViewModel by viewModels()

    // As the home screen there is nothing to go back to, so Back must not finish the activity
    // (before Android 12 that destroyed the launcher and reloaded every app). When opened as an
    // ordinary app from another launcher's drawer, Back still exits as usual.
    private val ignoreBackOnHome = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = Unit
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15+ draws targetSdk 35+ apps edge-to-edge regardless; opting in on every version
        // gives one consistent layout (insets are handled in LauncherScreen) and status/navigation
        // bar icons that follow the system light/dark setting, like the Compose theme does.
        enableEdgeToEdge()
        onBackPressedDispatcher.addCallback(this, ignoreBackOnHome)
        ignoreBackOnHome.isEnabled = intent.isHomeIntent()
        setContent {
            AlphabetLauncherTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LauncherScreen(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        ignoreBackOnHome.isEnabled = intent.isHomeIntent()
    }
}

private fun Intent?.isHomeIntent(): Boolean = this?.hasCategory(Intent.CATEGORY_HOME) == true
