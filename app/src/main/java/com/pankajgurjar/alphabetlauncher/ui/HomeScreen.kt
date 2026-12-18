package com.pankajgurjar.alphabetlauncher.ui

import android.text.format.DateFormat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pankajgurjar.alphabetlauncher.data.AppInfo
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Resting-state screen: live clock + date, then a handful of favourite apps. */
@Composable
fun HomeScreen(
    favourites: List<AppInfo>,
    onAppClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1_000L)
        }
    }
    // Read on every tick, so a change to any of them shows up within a second. A SimpleDateFormat
    // captures the default time zone when it is created, so it must be rebuilt when the zone
    // changes (Android resets the process default zone when the user's zone changes).
    val locale = Locale.getDefault()
    val timeZoneId = TimeZone.getDefault().id
    val is24Hour = DateFormat.is24HourFormat(context)
    val timeFormat = remember(locale, timeZoneId, is24Hour) {
        SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm", locale)
    }
    val dateFormat = remember(locale, timeZoneId) {
        // Locale-appropriate order, e.g. "Monday, 7 September" or "Monday, September 7".
        SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM"), locale)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 56.dp, top = 32.dp, bottom = 24.dp),
    ) {
        Text(text = timeFormat.format(now), style = MaterialTheme.typography.displayLarge)
        Text(
            text = dateFormat.format(now),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 4.dp, bottom = 32.dp),
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(favourites, key = { it.key }) { app ->
                AppRow(app = app, onClick = { onAppClick(app) })
            }
        }
    }
}

@Composable
fun AppRow(app: AppInfo, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
    ) {
        AppIcon(app = app, sizeDp = 36)
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = app.label, style = MaterialTheme.typography.bodyLarge)
    }
}
