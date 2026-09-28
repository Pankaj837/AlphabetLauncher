package com.pankajgurjar.alphabetlauncher.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pankajgurjar.alphabetlauncher.data.AppInfo

/**
 * Shown while a finger is on the A-Z bar: a big header for the selected letter
 * and every app that starts with it, or a clear empty state (requirement #7)
 * when there are none.
 */
@Composable
fun AppListScreen(
    letter: Char,
    apps: List<AppInfo>,
    onAppClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 56.dp, top = 64.dp, bottom = 24.dp),
    ) {
        Text(text = letter.toString(), style = MaterialTheme.typography.displayLarge)
        Spacer(modifier = Modifier.height(16.dp))

        if (apps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "No apps", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(apps, key = { it.packageName }) { app ->
                    AppRow(app = app, onClick = { onAppClick(app) })
                }
            }
        }
    }
}
