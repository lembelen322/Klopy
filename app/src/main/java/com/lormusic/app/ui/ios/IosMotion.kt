package com.lormusic.app.ui.ios

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay

/**
 * Tactile iOS-style bouncy scale feedback while pressing any card, button, or pill.
 * Does not consume click events so it composes cleanly with `Modifier.clickable`.
 */
fun Modifier.iosPressScale(pressedScale: Float = 0.96f): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = if (pressed) 0.65f else 0.52f,
            stiffness = if (pressed) 650f else 420f
        ),
        label = "iosPressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            while (true) {
                awaitPointerEventScope {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    waitForUpOrCancellation()
                    pressed = false
                }
            }
        }
}

/**
 * Smooth iOS spring entrance animation (fade + subtle slide-up + gentle scale pop).
 */
fun Modifier.iosAppear(delayMs: Int = 0, offsetY: Float = 26f): Modifier = composed {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (delayMs > 0) delay(delayMs.toLong())
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
        )
    }
    this.graphicsLayer {
        val p = progress.value
        alpha = p.coerceIn(0f, 1f)
        translationY = (1f - p) * offsetY
        val s = 0.965f + 0.035f * p
        scaleX = s
        scaleY = s
    }
}

/**
 * Gentle breathing scale animation (used for active badges or live indicators).
 */
@Composable
fun Modifier.iosPulseWhen(active: Boolean, minScale: Float = 0.96f, maxScale: Float = 1.04f): Modifier {
    if (!active) return this
    val transition = rememberInfiniteTransition(label = "iosPulse")
    val pulse by transition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "iosPulseVal"
    )
    return this.graphicsLayer {
        scaleX = pulse
        scaleY = pulse
    }
}

/** Human-friendly total duration string (e.g. "2 ч 14 мин" or "48 мин"). */
fun formatTotalDuration(totalMs: Long, isRuLike: Boolean = true): String {
    if (totalMs <= 0L) return ""
    val totalMin = (totalMs / 60_000L).coerceAtLeast(1L)
    val h = totalMin / 60L
    val m = totalMin % 60L
    return when {
        h > 0 && isRuLike -> if (m > 0) "$h ч $m мин" else "$h ч"
        h > 0 -> if (m > 0) "${h}h ${m}m" else "${h}h"
        isRuLike -> "$m мин"
        else -> "${m} min"
    }
}
