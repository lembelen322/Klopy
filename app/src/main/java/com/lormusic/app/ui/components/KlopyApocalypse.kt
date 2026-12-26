package com.lormusic.app.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Process
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lormusic.app.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** The very bottom of Settings: a cat, a button you should not press, and a loaf of bread. */
@Composable
fun KlopyBottomRow() {
    val context = LocalContext.current
    var askDelete by remember { mutableStateOf(false) }
    var apocalypse by remember { mutableStateOf(false) }
    var bread by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        KlopyCheese(Modifier.size(82.dp))
        KlopyTree(Modifier.size(104.dp))
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Image(
            painterResource(R.drawable.ad_cat_grey),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(76.dp).clip(RoundedCornerShape(22.dp))
        )
        Button(
            onClick = { askDelete = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            )
        ) { Text("Удалить") }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier.size(68.dp).clip(RoundedCornerShape(20.dp)).clickable { bread = true },
            contentAlignment = Alignment.Center
        ) { BreadLoaf(Modifier.size(56.dp)) }
    }

    if (askDelete) {
        AlertDialog(
            onDismissRequest = { askDelete = false },
            title = { Text("Ты что сука") },
            dismissButton = {
                TextButton(onClick = {
                    askDelete = false
                    apocalypse = true
                }) { Text("Пошел нахуй") }
            },
            confirmButton = {
                TextButton(onClick = {
                    askDelete = false
                    Toast.makeText(context, "Кот вас простил \uD83D\uDC3E", Toast.LENGTH_SHORT).show()
                }) { Text("Извините пожалуйста") }
            }
        )
    }
    if (apocalypse) CatApocalypse()
    if (bread) NotebookDialog(lined = true) { bread = false }
}

/** A loaf of bread drawn in code. Tap it to open the lined notebook. */
@Composable
fun BreadLoaf(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        scale(size.width / 100f, size.height / 100f, pivot = Offset.Zero) {
            val crust = Color(0xFFD9923F)
            val shade = Color(0xFFB9742E)
            val body = Path().apply {
                moveTo(10f, 52f)
                cubicTo(2f, 20f, 30f, 8f, 50f, 8f)
                cubicTo(70f, 8f, 98f, 20f, 90f, 52f)
                lineTo(90f, 80f)
                quadraticTo(90f, 90f, 80f, 90f)
                lineTo(20f, 90f)
                quadraticTo(10f, 90f, 10f, 80f)
                close()
            }
            drawPath(body, crust)
            drawRect(shade, topLeft = Offset(10f, 74f), size = Size(80f, 8f))
            drawOval(Color(0x44FFFFFF), topLeft = Offset(20f, 13f), size = Size(40f, 14f))
            val score = Color(0xFFF6DDA8)
            for (x in listOf(34f, 50f, 66f)) {
                drawLine(score, Offset(x - 5f, 38f), Offset(x + 5f, 22f), strokeWidth = 3.4f, cap = StrokeCap.Round)
            }
        }
    }
}

private const val SWARM_END = 2.6f
private const val FIRE_START = 2.2f
private const val FIRE_END = 5.2f
private const val TOTAL = 5.8f

private fun rnd(i: Int, k: Int): Float {
    val x = sin(i * 12.9898f + k * 78.233f) * 43758.5453f
    return x - floor(x)
}

/** All the cats in the app swarm the screen, then fire, then the app is gone. */
@Composable
private fun CatApocalypse() {
    val context = LocalContext.current
    val sprites: List<ImageBitmap> = listOf(
        R.drawable.klopy_icon_1, R.drawable.klopy_icon_2, R.drawable.klopy_icon_3, R.drawable.klopy_icon_4,
        R.drawable.klopy_icon_6, R.drawable.klopy_icon_7, R.drawable.klopy_icon_8, R.drawable.klopy_icon_9,
        R.drawable.klopy_snow_1, R.drawable.klopy_snow_2, R.drawable.ad_cat_grey, R.drawable.ad_cat_shock
    ).map { ImageBitmap.imageResource(it) }
    var time by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        val start = withFrameNanosCompat()
        launch {
            repeat(3) {
                KlopyFun.meow(context)
                delay(700)
            }
        }
        while (time < TOTAL) {
            time = (withFrameNanosCompat() - start) / 1_000_000_000f
        }
        context.findActivity()?.finishAffinity()
        delay(150)
        Process.killProcess(Process.myPid())
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val swarm = (time / SWARM_END).coerceIn(0f, 1f)
                val cols = 5
                val tile = w / cols
                val rows = ceil(h / tile).toInt()
                var idx = 0
                for (row in 0 until rows) {
                    for (col in 0 until cols) {
                        val i = idx++
                        val p = ((swarm - rnd(i, 1) * 0.45f) / 0.55f).coerceIn(0f, 1f)
                        if (p <= 0f) continue
                        val e = 1f - (1f - p) * (1f - p) * (1f - p)
                        val angle = rnd(i, 2) * 6.2831855f
                        val sx = w / 2f + cos(angle) * w * 1.1f
                        val sy = h / 2f + sin(angle) * h * 0.8f
                        val tx = col * tile + tile / 2f
                        val ty = row * tile + tile / 2f
                        val x = sx + (tx - sx) * e
                        val y = sy + (ty - sy) * e
                        val s = tile * (0.25f + 0.8f * e)
                        val deg = (rnd(i, 3) * 2f - 1f) * 540f * (1f - e)
                        rotate(deg, Offset(x, y)) {
                            drawImage(
                                image = sprites[i % sprites.size],
                                dstOffset = IntOffset((x - s / 2f).toInt(), (y - s / 2f).toInt()),
                                dstSize = IntSize(s.toInt(), s.toInt())
                            )
                        }
                    }
                }

                val fire = ((time - FIRE_START) / (FIRE_END - FIRE_START)).coerceIn(0f, 1f)
                if (fire > 0f) {
                    drawRect(Color.Black.copy(alpha = 0.55f * fire))
                    val flames = 14
                    for (layer in 0 until 3) {
                        for (k in 0 until flames) {
                            val fx = (k + 0.5f + layer * 0.33f) * w / flames
                            val flicker = 0.85f + 0.15f * sin(time * (8f + layer * 3f) + k * 1.7f + layer)
                            val height = h * (0.15f + 1.15f * fire) * flicker * (1f - layer * 0.18f)
                            val halfW = w / flames * (0.75f - layer * 0.12f)
                            val sway = sin(time * 5f + k * 2.1f) * halfW * 0.5f
                            val path = Path().apply {
                                moveTo(fx - halfW, h)
                                quadraticTo(fx - halfW * 0.25f, h - height * 0.55f, fx + sway, h - height)
                                quadraticTo(fx + halfW * 0.25f, h - height * 0.55f, fx + halfW, h)
                                close()
                            }
                            val brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFF3B0), Color(0xFFFFB300), Color(0xFFFF5722), Color(0xFFB71C1C)),
                                startY = h - height,
                                endY = h
                            )
                            drawPath(path, brush, alpha = if (layer == 0) 0.6f else 0.85f)
                        }
                    }
                }
                val flash = ((time - (TOTAL - 0.35f)) / 0.35f).coerceIn(0f, 1f)
                if (flash > 0f) drawRect(Color.White.copy(alpha = flash))
            }
        }
    }
}

private suspend fun withFrameNanosCompat(): Long = androidx.compose.runtime.withFrameNanos { it }
