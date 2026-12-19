package com.lormusic.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp

/**
 * Klopy default cover: a cat face drawn in code. The coat colour is picked from the seed,
 * so tracks without artwork get a stable, different cat each.
 */
@Composable
fun DefaultSongCover(seed: Int, modifier: Modifier = Modifier, showNote: Boolean = true) {
    // background, coat, eyes
    val coats =
        listOf(
            Triple(0xFF2B1A12L, 0xFFE8883AL, 0xFFFFD25AL), // ginger
            Triple(0xFF141A28L, 0xFF8A97ADL, 0xFFFF9F1CL), // grey
            Triple(0xFF211A12L, 0xFFA8845AL, 0xFF9BCB5EL), // brown tabby
            Triple(0xFF35255AL, 0xFF2D2A33L, 0xFFFFE066L), // black
            Triple(0xFF0F2F2CL, 0xFFF1DDBEL, 0xFF5AA7E8L), // cream
            Triple(0xFF4A1230L, 0xFFF4EEF0L, 0xFF6CC3A8L), // white
        )
    val (bgHex, coatHex, eyeHex) = coats[Math.floorMod(seed, coats.size)]
    Canvas(modifier) {
        scale(size.width / 100f, size.height / 100f, pivot = Offset.Zero) {
            val bg = Color(bgHex)
            val coat = Color(coatHex)
            val eye = Color(eyeHex)
            val light = lerp(coat, Color.White, 0.55f)
            val stripe = lerp(coat, Color.Black, 0.4f).copy(alpha = 0.6f)
            val pink = Color(0xFFE98A93)
            val ink = Color(0xFF14110F)
            val whisker = light.copy(alpha = 0.8f)

            drawRect(bg, size = Size(100f, 100f))
            drawCircle(lerp(bg, coat, 0.2f), radius = 47f, center = Offset(50f, 58f))

            // ears
            fun triangle(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) =
                Path().apply {
                    moveTo(x1, y1)
                    lineTo(x2, y2)
                    lineTo(x3, y3)
                    close()
                }
            drawPath(triangle(21f, 50f, 23f, 15f, 47f, 31f), coat)
            drawPath(triangle(79f, 50f, 77f, 15f, 53f, 31f), coat)
            drawPath(triangle(27f, 43f, 28f, 24f, 41f, 33f), pink)
            drawPath(triangle(73f, 43f, 72f, 24f, 59f, 33f), pink)

            // head, forehead stripes, muzzle
            drawOval(coat, topLeft = Offset(18f, 28f), size = Size(64f, 56f))
            drawLine(stripe, Offset(50f, 31f), Offset(50f, 40f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            drawLine(stripe, Offset(43f, 32f), Offset(44.5f, 39f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            drawLine(stripe, Offset(57f, 32f), Offset(55.5f, 39f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            drawOval(light, topLeft = Offset(35f, 63f), size = Size(30f, 19f))

            // eyes with slit pupils and a highlight
            drawOval(eye, topLeft = Offset(30f, 46f), size = Size(15f, 16f))
            drawOval(eye, topLeft = Offset(55f, 46f), size = Size(15f, 16f))
            drawOval(ink, topLeft = Offset(35.8f, 47f), size = Size(3.4f, 14f))
            drawOval(ink, topLeft = Offset(60.8f, 47f), size = Size(3.4f, 14f))
            drawCircle(Color.White, radius = 1.4f, center = Offset(34f, 50f))
            drawCircle(Color.White, radius = 1.4f, center = Offset(59f, 50f))

            // nose, mouth
            drawPath(triangle(46.5f, 65f, 53.5f, 65f, 50f, 69.5f), pink)
            val mouth = ink.copy(alpha = 0.8f)
            drawLine(mouth, Offset(50f, 69.5f), Offset(50f, 72f), strokeWidth = 1.2f, cap = StrokeCap.Round)
            drawLine(mouth, Offset(50f, 72f), Offset(45.5f, 74.5f), strokeWidth = 1.2f, cap = StrokeCap.Round)
            drawLine(mouth, Offset(50f, 72f), Offset(54.5f, 74.5f), strokeWidth = 1.2f, cap = StrokeCap.Round)

            // whiskers
            val rows = listOf(Triple(68f, 63f, 12f), Triple(71f, 71f, 10f), Triple(74f, 80f, 13f))
            for ((y, endY, endX) in rows) {
                drawLine(whisker, Offset(34f, y), Offset(endX, endY), strokeWidth = 0.9f, cap = StrokeCap.Round)
                drawLine(whisker, Offset(66f, y), Offset(100f - endX, endY), strokeWidth = 0.9f, cap = StrokeCap.Round)
            }

            if (showNote) {
                val cream = Color(0xFFFFFAF3)
                drawCircle(cream, radius = 3.2f, center = Offset(78f, 90f))
                drawLine(cream, Offset(80.6f, 90f), Offset(80.6f, 77f), strokeWidth = 1.7f, cap = StrokeCap.Round)
                drawLine(cream, Offset(80.6f, 77f), Offset(86.5f, 80.5f), strokeWidth = 1.7f, cap = StrokeCap.Round)
            }
        }
    }
}
