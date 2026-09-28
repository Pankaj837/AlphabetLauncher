package com.pankajgurjar.alphabetlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AlphabetLauncherTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LauncherScreen(viewModel = viewModel)
                }
            }
        }
    }
}
