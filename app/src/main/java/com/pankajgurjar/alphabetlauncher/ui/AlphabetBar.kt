package com.pankajgurjar.alphabetlauncher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pankajgurjar.alphabetlauncher.util.LetterUtils
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

// Snappy but not instant when the finger lands...
private val ENGAGE_IN_SPEC = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium,
)

// ...and a bouncier spring on release, so the bar visibly overshoots straight
// before settling. This is the "spring physics" bonus item.
private val ENGAGE_OUT_SPEC = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow,
)

/**
 * The vertical A-Z bar pinned to the right edge.
 *
 * How the curve animation works (see README for the longer version): each
 * letter's horizontal shift is `maxShift * gaussianFalloff(distanceFromFinger) *
 * engage`, recomputed every frame straight from the finger's raw Y position --
 * there is no per-letter animation lag, which is what makes the curve visually
 * track the finger 1:1. The two-argument Modifier.offset { } lambda form (and
 * graphicsLayer { } for the bubble's fade) both read state during the layout/draw
 * phase instead of recomposition, so moving the finger never re-runs this
 * function's body -- that's what keeps requirement #4 ("steady 60fps, no
 * stutter") true even while every letter is moving every frame.
 */
@Composable
fun AlphabetBar(
    onLetterChanged: (Char?) -> Unit,
    onDragActive: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    letters: List<Char> = LetterUtils.BAR_LETTERS,
    lettersWithApps: Set<Char> = emptySet(),
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    // The gesture coroutine below is only restarted when `letters` changes, so it must read the
    // latest callbacks rather than the ones captured when it started.
    val currentOnLetterChanged by rememberUpdatedState(onLetterChanged)
    val currentOnDragActive by rememberUpdatedState(onDragActive)

    var barHeightPx by remember { mutableStateOf(0f) }
    // Driven directly (no animation) so the curve tracks the finger with zero lag.
    var focusY by remember { mutableStateOf(0f) }
    // 0f = resting straight line, 1f = fully engaged curve. This one IS animated.
    val engage = remember { Animatable(0f) }
    var currentLetter by remember { mutableStateOf<Char?>(null) }

    val maxShiftPx = with(density) { 52.dp.toPx() }
    val bubbleOffsetPx = with(density) { 64.dp.toPx() }
    val bubbleHalfSizePx = with(density) { 28.dp.roundToPx() }

    fun updateFocus(y: Float) {
        val clamped = y.coerceIn(0f, barHeightPx)
        focusY = clamped
        val letter = LetterUtils.letterForTouch(clamped, barHeightPx, letters)
        if (letter != currentLetter) {
            currentLetter = letter
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            currentOnLetterChanged(letter)
        }
    }

    fun release() {
        currentOnDragActive(false)
        currentLetter = null
        currentOnLetterChanged(null)
        scope.launch { engage.animateTo(0f, ENGAGE_OUT_SPEC) }
    }

    Box(modifier = modifier.fillMaxHeight().width(44.dp)) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.End) {
            // Star bookend at the top, as in the reference video/screenshot. Decorative, so hidden
            // from TalkBack (which would otherwise announce "black star").
            Text(
                text = "★",
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 2.dp).clearAndSetSemantics {},
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onSizeChanged { barHeightPx = it.height.toFloat() }
                    .pointerInput(letters) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentOnDragActive(true)
                                scope.launch { engage.animateTo(1f, ENGAGE_IN_SPEC) }
                                updateFocus(offset.y)
                            },
                            onDrag = { change, _ -> updateFocus(change.position.y) },
                            onDragEnd = { release() },
                            onDragCancel = { release() },
                        )
                    },
            ) {
                letters.forEachIndexed { index, letter ->
                    val hasApps = lettersWithApps.isEmpty() || letter in lettersWithApps
                    Text(
                        text = letter.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .graphicsLayer {
                                // BONUS: "Hide empty letters" -- dim rather than fully
                                // remove them, so the bar's shape/spacing never jumps.
                                alpha = if (hasApps) 1f else 0.35f
                            }
                            .offset {
                                val centerY = LetterUtils.centerForLetter(index, barHeightPx, letters.size)
                                val dist = abs(focusY - centerY)
                                val sigma = (barHeightPx / letters.size) * 2.4f
                                val falloff = if (sigma <= 0f) 0f else exp(-(dist * dist) / (2 * sigma * sigma))
                                val shiftX = -(maxShiftPx * falloff * engage.value)
                                val halfTextHeightPx = with(density) { 7.dp.toPx() }
                                IntOffset(
                                    shiftX.roundToInt(),
                                    (centerY - halfTextHeightPx).roundToInt(),
                                )
                            },
                    )
                }

                // Letter bubble: enlarged current letter, floating just left of the finger.
                // requiredSize, not size: the bar is only 44dp wide, and size() would be clamped to
                // that width, turning the circle into a 44x56dp pill.
                val bubbleLetter = currentLetter
                if (bubbleLetter != null) {
                    Box(
                        modifier = Modifier
                            .requiredSize(56.dp)
                            .graphicsLayer { alpha = engage.value }
                            .offset {
                                val shiftX = (maxShiftPx * engage.value + bubbleOffsetPx).roundToInt()
                                IntOffset(-shiftX, focusY.roundToInt() - bubbleHalfSizePx)
                            }
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = bubbleLetter.toString(),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Dot bookend at the bottom (decorative too).
            Text(
                text = "•",
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 2.dp).clearAndSetSemantics {},
            )
        }
    }
}
