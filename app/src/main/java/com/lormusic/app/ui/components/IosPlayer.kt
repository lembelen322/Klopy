package com.lormusic.app.ui.components

import android.content.Context
import android.media.AudioManager
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lormusic.app.ui.icons.Icon
import kotlinx.coroutines.delay

/**
 * The Apple Music kind of bar: no thumb, grows while it is held, and follows the finger
 * relatively, so touching it does not jump anywhere.
 */
@Composable
private fun IosBar(
    fraction: Float,
    color: Color,
    onDrag: (Float) -> Unit,
    onDragFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableStateOf(0f) }
    val current by rememberUpdatedState(fraction)
    val drag by rememberUpdatedState(onDrag)
    val finish by rememberUpdatedState(onDragFinished)
    val thickness by animateDpAsState(
        targetValue = if (dragging) 14.dp else 7.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "iosBarThickness"
    )
    val inset by animateDpAsState(
        targetValue = if (dragging) 0.dp else 6.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "iosBarInset"
    )
    Box(
        modifier = modifier
            .height(28.dp)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        dragFraction = current
                        dragging = true
                    },
                    onDragEnd = {
                        dragging = false
                        finish()
                    },
                    onDragCancel = {
                        dragging = false
                        finish()
                    },
                    onHorizontalDrag = { change, amount ->
                        change.consume()
                        dragFraction = (dragFraction + amount / size.width).coerceIn(0f, 1f)
                        drag(dragFraction)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxWidth().padding(horizontal = inset).height(thickness)) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(color.copy(alpha = 0.22f), cornerRadius = radius)
            val track = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(0f, 0f, size.width, size.height, radius)
                )
            }
            clipPath(track) {
                drawRect(
                    color.copy(alpha = if (dragging) 1f else 0.78f),
                    topLeft = Offset.Zero,
                    size = Size(size.width * fraction.coerceIn(0f, 1f), size.height)
                )
            }
        }
    }
}

@Composable
fun IosProgressSlider(
    value: Float,
    max: Float,
    color: Color,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit
) {
    val safeMax = if (max > 0f) max else 1f
    IosBar(
        fraction = value / safeMax,
        color = color,
        onDrag = { onValueChange(it * safeMax) },
        onDragFinished = onValueChangeFinished,
        modifier = Modifier.fillMaxWidth()
    )
}

/** Media volume, like under the controls on iOS. */
@Composable
fun IosVolumeSlider(color: Color) {
    val context = LocalContext.current
    val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val max = remember { audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var fraction by remember { mutableStateOf(audio.getStreamVolume(AudioManager.STREAM_MUSIC) / max.toFloat()) }
    var held by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            if (!held) fraction = audio.getStreamVolume(AudioManager.STREAM_MUSIC) / max.toFloat()
        }
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.AutoMirrored.Filled.VolumeDown, contentDescription = null, tint = color.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
        IosBar(
            fraction = fraction,
            color = color,
            onDrag = {
                held = true
                fraction = it
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, (it * max + 0.5f).toInt(), 0)
            },
            onDragFinished = { held = false },
            modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
        )
        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = color.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
    }
}
