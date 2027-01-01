package com.lormusic.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale

/**
 * Klopy 1.3.0 iOS / Apple Music-style default cover:
 * rich multi-stop gradient with a soft frosted glass sheen and a crisp white double music note.
 */
@Composable
fun DefaultSongCover(seed: Int, modifier: Modifier = Modifier, showNote: Boolean = true) {
    val palettes = listOf(
        Triple(0xFFFF6A5BL, 0xFFFA2D55L, 0xFF7B2FF7L), // Apple Music coral -> rose -> violet
        Triple(0xFF0A84FFL, 0xFF5E5CE6L, 0xFF281B68L), // Ocean blue -> indigo
        Triple(0xFF34C759L, 0xFF00B8A9L, 0xFF0D4D5EL), // Mint emerald -> teal
        Triple(0xFFFF9F0AL, 0xFFFF5E3AL, 0xFF8C1F42L), // Sunset amber -> flame
        Triple(0xFFBF5AF2L, 0xFF7B4DFFL, 0xFF291D5CL), // Violet dusk
        Triple(0xFFFF375FL, 0xFFD92672L, 0xFF4A1038L), // Berry plum
        Triple(0xFF64D2FFL, 0xFF0A84FFL, 0xFF1A3A7AL), // Sky glass
        Triple(0xFF636366L, 0xFF3A3A3CL, 0xFF1C1C1EL)  // Space gray
    )
    val (c1Hex, c2Hex, c3Hex) = palettes[Math.floorMod(seed, palettes.size)]
    val c1 = Color(c1Hex)
    val c2 = Color(c2Hex)
    val c3 = Color(c3Hex)

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        // Diagonal Apple Music-style gradient
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(c1, c2, c3),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            size = size
        )
        // Soft radial top-left liquid-glass glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.24f, h * 0.20f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.24f, h * 0.20f)
        )
        // Subtle lower depth shadow glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(w * 0.80f, h * 0.85f),
                radius = w * 0.60f
            ),
            radius = w * 0.60f,
            center = Offset(w * 0.80f, h * 0.85f)
        )

        if (showNote) {
            scale(w / 100f, h / 100f, pivot = Offset.Zero) {
                val ink = Color.White.copy(alpha = 0.94f)
                val shadow = Color.Black.copy(alpha = 0.16f)

                fun drawDoubleNote(color: Color, dy: Float = 0f) {
                    // Left & right stems
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(36f, 30f + dy),
                        size = Size(5.6f, 39f),
                        cornerRadius = CornerRadius(2.8f, 2.8f)
                    )
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(61f, 25f + dy),
                        size = Size(5.6f, 39f),
                        cornerRadius = CornerRadius(2.8f, 2.8f)
                    )
                    // Slanted beam connecting stems
                    val beam = Path().apply {
                        moveTo(36f, 30f + dy)
                        lineTo(66.6f, 25f + dy)
                        lineTo(66.6f, 33.5f + dy)
                        lineTo(36f, 38.5f + dy)
                        close()
                    }
                    drawPath(beam, color)
                    // Tilted oval note heads
                    rotate(-18f, pivot = Offset(32.5f, 68f + dy)) {
                        drawOval(color, topLeft = Offset(23.5f, 61.5f + dy), size = Size(18f, 13f))
                    }
                    rotate(-18f, pivot = Offset(57.5f, 63f + dy)) {
                        drawOval(color, topLeft = Offset(48.5f, 56.5f + dy), size = Size(18f, 13f))
                    }
                }

                drawDoubleNote(shadow, dy = 2.2f)
                drawDoubleNote(ink, dy = 0f)
            }
        }
    }
}
