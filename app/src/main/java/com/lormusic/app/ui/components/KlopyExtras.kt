package com.lormusic.app.ui.components

import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lormusic.app.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** "Режим эпилепсии". Deliberately not saved: it is always off after a restart. */
object KlopyEpilepsy {
    val enabled = mutableStateOf(false)
}

/**
 * Bright shimmering over covers. Kept at 2 pulses per second with soft edges and no red,
 * below the 3-per-second limit for photosensitive seizures.
 */
@Composable
fun Modifier.klopyFlicker(seed: Int): Modifier {
    if (!KlopyEpilepsy.enabled.value) return this
    val transition = rememberInfiniteTransition(label = "flicker")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart),
        label = "flickerPulse"
    )
    val hue by transition.animateFloat(
        initialValue = 70f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Reverse),
        label = "flickerHue"
    )
    return this.drawWithContent {
        drawContent()
        val pulse = (1f - cos(phase * 4f * PI.toFloat())) / 2f
        val shifted = 70f + (hue - 70f + Math.floorMod(seed, 7) * 30f) % 230f
        drawRect(Color.hsv(shifted, 0.75f, 1f), alpha = 0.1f + 0.45f * pulse, blendMode = BlendMode.Screen)
    }
}

/** Content softly rises and fades in every time [key] changes. */
@Composable
fun SmoothRise(key: Any?, delayMillis: Int = 0, content: @Composable () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(key) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 700, delayMillis = delayMillis, easing = FastOutSlowInEasing))
    }
    Box(
        Modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * 16.dp.toPx()
        }
    ) { content() }
}

/** A wedge of cheese. Every tap takes a bite, after five a mouse gets the rest. */
@Composable
fun KlopyCheese(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var bites by remember { mutableStateOf(0) }
    Canvas(
        modifier.clickable {
            bites = (bites + 1) % 6
            val message = when (bites) {
                5 -> "\uD83D\uDC2D Мышь доела сыр. Кот всё видел"
                0 -> "Привезли новый сыр"
                else -> "Ням"
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    ) {
        scale(size.width / 100f, size.height / 100f, pivot = Offset.Zero) {
            if (bites < 5) {
                val right = 92f - bites * 13f
                val top = Path().apply {
                    moveTo(8f, 50f)
                    lineTo(right, 22f)
                    lineTo(right, 50f)
                    close()
                }
                drawPath(top, Color(0xFFFFE27A))
                drawRect(Color(0xFFF7BE2C), topLeft = Offset(8f, 50f), size = Size(right - 8f, 32f))
                listOf(Offset(22f, 66f), Offset(44f, 58f), Offset(62f, 70f), Offset(78f, 60f)).forEach {
                    if (it.x < right - 6f) drawCircle(Color(0xFFD99A12), radius = 6f, center = it)
                }
            } else {
                listOf(Offset(30f, 78f), Offset(48f, 82f), Offset(66f, 76f)).forEach {
                    drawCircle(Color(0xFFF7BE2C), radius = 3.5f, center = it)
                }
            }
        }
    }
}

/** A New Year tree. Tap it and it explodes, three seconds later a new one grows. */
@Composable
fun KlopyTree(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var exploded by remember { mutableStateOf(false) }
    val grow = remember { Animatable(1f) }
    LaunchedEffect(exploded) {
        if (exploded) {
            grow.snapTo(0f)
            delay(3000)
            grow.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 200f))
            exploded = false
        }
    }
    Canvas(
        modifier.clickable(enabled = !exploded) {
            exploded = true
            runCatching {
                MediaPlayer.create(context, R.raw.klopy_boom)?.apply {
                    setOnCompletionListener { it.release() }
                    start()
                }
            }
        }
    ) {
        val s = grow.value
        scale(size.width / 100f * s, size.height / 100f * s, pivot = Offset.Zero) {
            drawRect(Color(0xFF7A4A25), topLeft = Offset(43f, 80f), size = Size(14f, 16f))
            listOf(Triple(10f, 40f, 24f), Triple(28f, 60f, 32f), Triple(46f, 82f, 40f)).forEach { (top, bottom, half) ->
                val branch = Path().apply {
                    moveTo(50f, top)
                    lineTo(50f + half, bottom)
                    lineTo(50f - half, bottom)
                    close()
                }
                drawPath(branch, Color(0xFF2E8B45))
            }
            listOf(
                Offset(42f, 34f) to Color(0xFFE53935), Offset(58f, 52f) to Color(0xFF42A5F5),
                Offset(36f, 56f) to Color(0xFFFFCA28), Offset(64f, 74f) to Color(0xFFE53935),
                Offset(40f, 76f) to Color(0xFFAB47BC)
            ).forEach { (at, color) -> drawCircle(color, radius = 4.5f, center = at) }
            drawCircle(Color(0xFFFFEB3B), radius = 7f, center = Offset(50f, 9f))
        }
    }
    if (exploded) TreeExplosion()
}

@Composable
private fun TreeExplosion() {
    val progress = remember { Animatable(0f) }
    var finished by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(1700, easing = LinearEasing))
        finished = true
    }
    if (finished) return
    Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Canvas(Modifier.fillMaxSize()) {
            val p = progress.value
            val center = Offset(size.width / 2f, size.height / 2f)
            val colors = listOf(Color(0xFF2E8B45), Color(0xFF43A047), Color(0xFFE53935), Color(0xFFFFCA28), Color(0xFF42A5F5), Color(0xFF7A4A25))
            if (p < 0.2f) drawCircle(Color(0xFFFFF3B0), radius = size.width * p * 5f, center = center, alpha = 1f - p * 5f)
            for (i in 0 until 130) {
                val angle = i * 2.399963f
                val speed = 0.35f + (i * 37 % 100) / 100f
                val distance = size.height * 0.6f * speed * p
                val at = Offset(
                    center.x + cos(angle) * distance,
                    center.y + sin(angle) * distance + size.height * 0.45f * p * p
                )
                drawCircle(colors[i % colors.size], radius = (5 + i % 7).dp.toPx(), center = at, alpha = 1f - p)
            }
        }
    }
}
