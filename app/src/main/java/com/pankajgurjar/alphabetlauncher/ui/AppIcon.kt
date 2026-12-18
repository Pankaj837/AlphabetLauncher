package com.pankajgurjar.alphabetlauncher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.pankajgurjar.alphabetlauncher.data.AppInfo

/**
 * Renders an app's real launcher icon. There's no third-party image-loading
 * dependency here on purpose (see README "libraries used") -- icons are already
 * in-memory Drawables from PackageManager, so a one-line core-ktx conversion
 * (Drawable.toBitmap) is all that's needed.
 */
@Composable
fun AppIcon(app: AppInfo, sizeDp: Int, modifier: Modifier = Modifier) {
    val icon = app.icon
    if (icon == null) {
        Box(
            modifier = modifier
                .size(sizeDp.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) {
            Text(text = app.label.take(1).uppercase(), style = MaterialTheme.typography.labelSmall)
        }
        return
    }

    val density = LocalDensity.current
    val sizePx = with(density) { sizeDp.dp.roundToPx() }
    val bitmap = remember(icon, sizePx) {
        icon.toBitmap(width = sizePx, height = sizePx).asImageBitmap()
    }
    // Decorative: every icon sits next to the app's name, so a description would make TalkBack
    // read the name twice.
    Image(
        bitmap = bitmap,
        contentDescription = null,
        modifier = modifier.size(sizeDp.dp),
    )
}
