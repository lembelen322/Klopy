package com.lormusic.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Clean SF-Symbols-inspired vector glyphs (24x24, rounded strokes, balanced weight).
 * Mapped automatically inside [KlopyIcons.restyle] so the app picks them up globally.
 */
internal object IosSymbols {
    private val black = SolidColor(Color.Black)

    private fun sf(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = "Klopy.SF.$name",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    private fun ImageVector.Builder.stroke(width: Float = 1.9f, block: PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = black,
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }

    private fun ImageVector.Builder.fill(block: PathBuilder.() -> Unit) {
        path(fill = black, pathBuilder = block)
    }

    private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
        moveTo(cx - r, cy)
        arcTo(r, r, 0f, true, false, cx + r, cy)
        arcTo(r, r, 0f, true, false, cx - r, cy)
        close()
    }

    // xmark
    val Close: ImageVector by lazy {
        sf("Close") {
            stroke(2.0f) {
                moveTo(6.5f, 6.5f); lineTo(17.5f, 17.5f)
                moveTo(17.5f, 6.5f); lineTo(6.5f, 17.5f)
            }
        }
    }

    // play.fill (soft rounded triangle)
    val Play: ImageVector by lazy {
        sf("Play") {
            path(
                fill = black,
                stroke = black,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 6f); lineTo(18f, 12f); lineTo(8f, 18f); close()
            }
        }
    }

    // pause.fill (two rounded pills)
    val Pause: ImageVector by lazy {
        sf("Pause") {
            fill {
                moveTo(6.5f, 5.5f); horizontalLineTo(9.5f)
                arcTo(1.2f, 1.2f, 0f, false, true, 10.7f, 6.7f)
                verticalLineTo(17.3f)
                arcTo(1.2f, 1.2f, 0f, false, true, 9.5f, 18.5f)
                horizontalLineTo(6.5f)
                arcTo(1.2f, 1.2f, 0f, false, true, 5.3f, 17.3f)
                verticalLineTo(6.7f)
                arcTo(1.2f, 1.2f, 0f, false, true, 6.5f, 5.5f); close()

                moveTo(14.5f, 5.5f); horizontalLineTo(17.5f)
                arcTo(1.2f, 1.2f, 0f, false, true, 18.7f, 6.7f)
                verticalLineTo(17.3f)
                arcTo(1.2f, 1.2f, 0f, false, true, 17.5f, 18.5f)
                horizontalLineTo(14.5f)
                arcTo(1.2f, 1.2f, 0f, false, true, 13.3f, 17.3f)
                verticalLineTo(6.7f)
                arcTo(1.2f, 1.2f, 0f, false, true, 14.5f, 5.5f); close()
            }
        }
    }

    // checkmark
    val Check: ImageVector by lazy {
        sf("Check") {
            stroke(2.1f) {
                moveTo(5f, 12.5f); lineTo(9.5f, 17f); lineTo(19f, 7f)
            }
        }
    }

    // checkmark.circle.fill
    val CheckCircle: ImageVector by lazy {
        sf("CheckCircle") {
            stroke(1.8f) { circle(12f, 12f, 8.8f) }
            stroke(1.9f) { moveTo(8.2f, 12.2f); lineTo(10.8f, 14.8f); lineTo(16f, 9.4f) }
        }
    }

    // magnifyingglass
    val Search: ImageVector by lazy {
        sf("Search") {
            stroke(1.9f) {
                circle(10.5f, 10.5f, 6.2f)
                moveTo(15.2f, 15.2f); lineTo(19.5f, 19.5f)
            }
        }
    }

    // plus
    val Add: ImageVector by lazy {
        sf("Add") {
            stroke(2.0f) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    // chevron.right
    val ChevronRight: ImageVector by lazy {
        sf("ChevronRight") {
            stroke(2.1f) { moveTo(9.2f, 5.5f); lineTo(15.5f, 12f); lineTo(9.2f, 18.5f) }
        }
    }

    // chevron.left
    val ChevronLeft: ImageVector by lazy {
        sf("ChevronLeft") {
            stroke(2.1f) { moveTo(14.8f, 5.5f); lineTo(8.5f, 12f); lineTo(14.8f, 18.5f) }
        }
    }

    // chevron.down
    val ChevronDown: ImageVector by lazy {
        sf("ChevronDown") {
            stroke(2.1f) { moveTo(5.5f, 9.2f); lineTo(12f, 15.5f); lineTo(18.5f, 9.2f) }
        }
    }

    // chevron.up
    val ChevronUp: ImageVector by lazy {
        sf("ChevronUp") {
            stroke(2.1f) { moveTo(5.5f, 14.8f); lineTo(12f, 8.5f); lineTo(18.5f, 14.8f) }
        }
    }

    // arrow.clockwise
    val Refresh: ImageVector by lazy {
        sf("Refresh") {
            stroke(1.9f) {
                moveTo(19.2f, 12f)
                arcTo(7.2f, 7.2f, 0f, true, true, 17f, 6.8f)
                moveTo(17.5f, 3.8f); lineTo(17.5f, 7.4f); lineTo(13.9f, 7.4f)
            }
        }
    }

    // music.note
    val MusicNote: ImageVector by lazy {
        sf("MusicNote") {
            fill {
                circle(9.2f, 17.5f, 2.8f)
                moveTo(11.3f, 17.5f); lineTo(11.3f, 5.2f)
                lineTo(18.5f, 3.4f); lineTo(18.5f, 6.4f)
                lineTo(13.1f, 7.8f); lineTo(13.1f, 17.5f); close()
            }
        }
    }

    // arrow.down.circle
    val Download: ImageVector by lazy {
        sf("Download") {
            stroke(1.9f) {
                circle(12f, 12f, 8.8f)
                moveTo(12f, 7.8f); lineTo(12f, 15.5f)
                moveTo(8.8f, 12.6f); lineTo(12f, 15.8f); lineTo(15.2f, 12.6f)
            }
        }
    }

    // shuffle
    val Shuffle: ImageVector by lazy {
        sf("Shuffle") {
            stroke(1.85f) {
                moveTo(4f, 7.5f); curveTo(8.5f, 7.5f, 10.5f, 16.5f, 15.5f, 16.5f); lineTo(19.5f, 16.5f)
                moveTo(17.2f, 14.1f); lineTo(19.7f, 16.5f); lineTo(17.2f, 18.9f)
                moveTo(4f, 16.5f); curveTo(8.5f, 16.5f, 10.5f, 7.5f, 15.5f, 7.5f); lineTo(19.5f, 7.5f)
                moveTo(17.2f, 5.1f); lineTo(19.7f, 7.5f); lineTo(17.2f, 9.9f)
            }
        }
    }

    // ellipsis
    val Ellipsis: ImageVector by lazy {
        sf("Ellipsis") {
            fill {
                circle(5.5f, 12f, 1.85f)
                circle(12f, 12f, 1.85f)
                circle(18.5f, 12f, 1.85f)
            }
        }
    }

    // lock
    val Lock: ImageVector by lazy {
        sf("Lock") {
            stroke(1.85f) {
                moveTo(8.2f, 10.5f); lineTo(8.2f, 7.8f)
                arcTo(3.8f, 3.8f, 0f, false, true, 15.8f, 7.8f)
                lineTo(15.8f, 10.5f)
                moveTo(6.5f, 10.5f); horizontalLineTo(17.5f)
                arcTo(1.8f, 1.8f, 0f, false, true, 19.3f, 12.3f)
                verticalLineTo(17.8f)
                arcTo(1.8f, 1.8f, 0f, false, true, 17.5f, 19.6f)
                horizontalLineTo(6.5f)
                arcTo(1.8f, 1.8f, 0f, false, true, 4.7f, 17.8f)
                verticalLineTo(12.3f)
                arcTo(1.8f, 1.8f, 0f, false, true, 6.5f, 10.5f); close()
            }
        }
    }

    // house
    val Home: ImageVector by lazy {
        sf("Home") {
            stroke(1.85f) {
                moveTo(4f, 11.2f); lineTo(12f, 4.4f); lineTo(20f, 11.2f)
                moveTo(6.2f, 10.2f); lineTo(6.2f, 18.8f)
                arcTo(1.2f, 1.2f, 0f, false, false, 7.4f, 20f)
                horizontalLineTo(16.6f)
                arcTo(1.2f, 1.2f, 0f, false, false, 17.8f, 18.8f)
                lineTo(17.8f, 10.2f)
                moveTo(10.1f, 20f); lineTo(10.1f, 14.5f)
                arcTo(1f, 1f, 0f, false, true, 11.1f, 13.5f)
                horizontalLineTo(12.9f)
                arcTo(1f, 1f, 0f, false, true, 13.9f, 14.5f)
                lineTo(13.9f, 20f)
            }
        }
    }

    // trash
    val Trash: ImageVector by lazy {
        sf("Trash") {
            stroke(1.85f) {
                moveTo(4.5f, 7f); lineTo(19.5f, 7f)
                moveTo(9f, 7f); lineTo(9.4f, 4.8f); lineTo(14.6f, 4.8f); lineTo(15f, 7f)
                moveTo(6.8f, 7f); lineTo(7.6f, 18.5f)
                arcTo(1.5f, 1.5f, 0f, false, false, 9.1f, 19.9f)
                horizontalLineTo(14.9f)
                arcTo(1.5f, 1.5f, 0f, false, false, 16.4f, 18.5f)
                lineTo(17.2f, 7f)
                moveTo(10.2f, 10.6f); lineTo(10.4f, 16.4f)
                moveTo(13.8f, 10.6f); lineTo(13.6f, 16.4f)
            }
        }
    }

    // pencil
    val Edit: ImageVector by lazy {
        sf("Edit") {
            stroke(1.85f) {
                moveTo(15.2f, 4.8f); lineTo(19.2f, 8.8f)
                lineTo(8.8f, 19.2f); lineTo(4.5f, 19.8f); lineTo(5.1f, 15.5f); close()
                moveTo(13.4f, 6.6f); lineTo(17.4f, 10.6f)
            }
        }
    }

    // eye
    val Eye: ImageVector by lazy {
        sf("Eye") {
            stroke(1.85f) {
                moveTo(3f, 12f); curveTo(6f, 7.2f, 9f, 5.8f, 12f, 5.8f); curveTo(15f, 5.8f, 18f, 7.2f, 21f, 12f)
                curveTo(18f, 16.8f, 15f, 18.2f, 12f, 18.2f); curveTo(9f, 18.2f, 6f, 16.8f, 3f, 12f); close()
                circle(12f, 12f, 2.7f)
            }
        }
    }

    // eye.slash
    val EyeOff: ImageVector by lazy {
        sf("EyeOff") {
            stroke(1.85f) {
                moveTo(3f, 12f); curveTo(6f, 7.2f, 9f, 5.8f, 12f, 5.8f); curveTo(15f, 5.8f, 18f, 7.2f, 21f, 12f)
                curveTo(18f, 16.8f, 15f, 18.2f, 12f, 18.2f); curveTo(9f, 18.2f, 6f, 16.8f, 3f, 12f); close()
                moveTo(4.5f, 4.5f); lineTo(19.5f, 19.5f)
            }
        }
    }

    // person.circle
    val PersonCircle: ImageVector by lazy {
        sf("PersonCircle") {
            stroke(1.8f) {
                circle(12f, 12f, 8.8f)
                circle(12f, 9.6f, 2.8f)
                moveTo(6.6f, 18.3f); curveTo(8.1f, 15.6f, 10f, 14.8f, 12f, 14.8f)
                curveTo(14f, 14.8f, 15.9f, 15.6f, 17.4f, 18.3f)
            }
        }
    }

    // list.bullet
    val Queue: ImageVector by lazy {
        sf("Queue") {
            stroke(1.9f) {
                moveTo(8.5f, 7f); lineTo(19.5f, 7f)
                moveTo(8.5f, 12f); lineTo(19.5f, 12f)
                moveTo(8.5f, 17f); lineTo(19.5f, 17f)
            }
            fill {
                circle(5f, 7f, 1.25f)
                circle(5f, 12f, 1.25f)
                circle(5f, 17f, 1.25f)
            }
        }
    }

    // music.note.list
    val Library: ImageVector by lazy {
        sf("Library") {
            stroke(1.85f) {
                moveTo(4.5f, 7f); lineTo(13.5f, 7f)
                moveTo(4.5f, 11.5f); lineTo(12f, 11.5f)
                moveTo(4.5f, 16f); lineTo(9.5f, 16f)
            }
            fill {
                circle(14.5f, 17.5f, 2.2f)
                moveTo(16.2f, 17.5f); lineTo(16.2f, 8.2f); lineTo(20f, 7f); lineTo(20f, 9.5f)
                lineTo(17.7f, 10.2f); lineTo(17.7f, 17.5f); close()
            }
        }
    }

    // waveform
    val Waveform: ImageVector by lazy {
        sf("Waveform") {
            stroke(2.0f) {
                moveTo(4.5f, 10f); lineTo(4.5f, 14f)
                moveTo(8.2f, 6.8f); lineTo(8.2f, 17.2f)
                moveTo(12f, 4.5f); lineTo(12f, 19.5f)
                moveTo(15.8f, 7.6f); lineTo(15.8f, 16.4f)
                moveTo(19.5f, 10.2f); lineTo(19.5f, 13.8f)
            }
        }
    }

    // bell
    val Bell: ImageVector by lazy {
        sf("Bell") {
            stroke(1.85f) {
                moveTo(6.2f, 16.2f); lineTo(17.8f, 16.2f)
                moveTo(7.4f, 16.2f); lineTo(7.4f, 11f)
                arcTo(4.6f, 4.6f, 0f, false, true, 16.6f, 11f)
                lineTo(16.6f, 16.2f)
                moveTo(10.2f, 18.6f); curveTo(10.6f, 19.6f, 13.4f, 19.6f, 13.8f, 18.6f)
            }
        }
    }

    // info.circle
    val Info: ImageVector by lazy {
        sf("Info") {
            stroke(1.85f) {
                circle(12f, 12f, 8.8f)
                moveTo(12f, 11.2f); lineTo(12f, 16.2f)
            }
            fill { circle(12f, 8.2f, 1.1f) }
        }
    }

    // doc.on.doc (copy)
    val Copy: ImageVector by lazy {
        sf("Copy") {
            stroke(1.8f) {
                moveTo(9f, 7.8f); horizontalLineTo(17.2f)
                arcTo(1.5f, 1.5f, 0f, false, true, 18.7f, 9.3f)
                verticalLineTo(18.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 17.2f, 20f)
                horizontalLineTo(9f)
                arcTo(1.5f, 1.5f, 0f, false, true, 7.5f, 18.5f)
                verticalLineTo(9.3f)
                arcTo(1.5f, 1.5f, 0f, false, true, 9f, 7.8f); close()
                moveTo(5.3f, 15.2f); verticalLineTo(5.8f)
                arcTo(1.5f, 1.5f, 0f, false, true, 6.8f, 4.3f)
                horizontalLineTo(14.8f)
            }
        }
    }

    // headphones
    val Headphones: ImageVector by lazy {
        sf("Headphones") {
            stroke(1.85f) {
                moveTo(5f, 13.5f); lineTo(5f, 11.5f)
                arcTo(7f, 7f, 0f, false, true, 19f, 11.5f)
                lineTo(19f, 13.5f)
                moveTo(5f, 13.2f); lineTo(5f, 17.5f)
                arcTo(1.5f, 1.5f, 0f, false, false, 6.5f, 19f); lineTo(7.8f, 19f); lineTo(7.8f, 13.2f); close()
                moveTo(19f, 13.2f); lineTo(19f, 17.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 17.5f, 19f); lineTo(16.2f, 19f); lineTo(16.2f, 13.2f); close()
            }
        }
    }

    // arrow.right
    val ArrowForward: ImageVector by lazy {
        sf("ArrowForward") {
            stroke(2.0f) {
                moveTo(5f, 12f); lineTo(19f, 12f)
                moveTo(13.2f, 6.2f); lineTo(19f, 12f); lineTo(13.2f, 17.8f)
            }
        }
    }

    // arrow.left
    val ArrowBack: ImageVector by lazy {
        sf("ArrowBack") {
            stroke(2.0f) {
                moveTo(19f, 12f); lineTo(5f, 12f)
                moveTo(10.8f, 6.2f); lineTo(5f, 12f); lineTo(10.8f, 17.8f)
            }
        }
    }

    // quote.bubble (lyrics)
    val Lyrics: ImageVector by lazy {
        sf("Lyrics") {
            stroke(1.85f) {
                moveTo(5.8f, 5.2f); horizontalLineTo(18.2f)
                arcTo(2.2f, 2.2f, 0f, false, true, 20.4f, 7.4f)
                verticalLineTo(14.6f)
                arcTo(2.2f, 2.2f, 0f, false, true, 18.2f, 16.8f)
                horizontalLineTo(11f); lineTo(6.6f, 19.8f); lineTo(6.6f, 16.8f)
                horizontalLineTo(5.8f)
                arcTo(2.2f, 2.2f, 0f, false, true, 3.6f, 14.6f)
                verticalLineTo(7.4f)
                arcTo(2.2f, 2.2f, 0f, false, true, 5.8f, 5.2f); close()
                moveTo(8f, 9.6f); lineTo(16f, 9.6f)
                moveTo(8f, 12.8f); lineTo(13.2f, 12.8f)
            }
        }
    }

    // square.stack (layers)
    val Layers: ImageVector by lazy {
        sf("Layers") {
            stroke(1.85f) {
                moveTo(12f, 4.5f); lineTo(20f, 8.8f); lineTo(12f, 13.1f); lineTo(4f, 8.8f); close()
                moveTo(4.5f, 13f); lineTo(12f, 17f); lineTo(19.5f, 13f)
                moveTo(4.5f, 16.8f); lineTo(12f, 20.4f); lineTo(19.5f, 16.8f)
            }
        }
    }

    // speaker.wave.2
    val VolumeUp: ImageVector by lazy {
        sf("VolumeUp") {
            stroke(1.85f) {
                moveTo(4.5f, 9.6f); lineTo(8.2f, 9.6f); lineTo(12.8f, 5.8f)
                lineTo(12.8f, 18.2f); lineTo(8.2f, 14.4f); lineTo(4.5f, 14.4f); close()
                moveTo(16.2f, 9.2f); curveTo(17.5f, 10.6f, 17.5f, 13.4f, 16.2f, 14.8f)
                moveTo(18.8f, 6.8f); curveTo(21.2f, 9.6f, 21.2f, 14.4f, 18.8f, 17.2f)
            }
        }
    }

    // speaker.slash
    val VolumeOff: ImageVector by lazy {
        sf("VolumeOff") {
            stroke(1.85f) {
                moveTo(4.5f, 9.6f); lineTo(8.2f, 9.6f); lineTo(12.8f, 5.8f)
                lineTo(12.8f, 18.2f); lineTo(8.2f, 14.4f); lineTo(4.5f, 14.4f); close()
                moveTo(16.2f, 9.5f); lineTo(20.2f, 14.5f)
                moveTo(20.2f, 9.5f); lineTo(16.2f, 14.5f)
            }
        }
    }

    // globe
    val Globe: ImageVector by lazy {
        sf("Globe") {
            stroke(1.8f) {
                circle(12f, 12f, 8.8f)
                moveTo(3.4f, 12f); lineTo(20.6f, 12f)
                moveTo(12f, 3.2f); curveTo(14.8f, 6.4f, 14.8f, 17.6f, 12f, 20.8f)
                moveTo(12f, 3.2f); curveTo(9.2f, 6.4f, 9.2f, 17.6f, 12f, 20.8f)
            }
        }
    }

    // sparkles
    val Sparkles: ImageVector by lazy {
        sf("Sparkles") {
            fill {
                moveTo(11f, 3.5f)
                curveTo(11.4f, 7.8f, 13.2f, 9.6f, 17.5f, 10f)
                curveTo(13.2f, 10.4f, 11.4f, 12.2f, 11f, 16.5f)
                curveTo(10.6f, 12.2f, 8.8f, 10.4f, 4.5f, 10f)
                curveTo(8.8f, 9.6f, 10.6f, 7.8f, 11f, 3.5f); close()
                moveTo(17.5f, 13.8f)
                curveTo(17.7f, 15.8f, 18.6f, 16.7f, 20.6f, 16.9f)
                curveTo(18.6f, 17.1f, 17.7f, 18f, 17.5f, 20f)
                curveTo(17.3f, 18f, 16.4f, 17.1f, 14.4f, 16.9f)
                curveTo(16.4f, 16.7f, 17.3f, 15.8f, 17.5f, 13.8f); close()
            }
        }
    }

    // newspaper
    val Newspaper: ImageVector by lazy {
        sf("Newspaper") {
            stroke(1.8f) {
                moveTo(5.2f, 5.2f); horizontalLineTo(18.8f)
                arcTo(1.6f, 1.6f, 0f, false, true, 20.4f, 6.8f)
                verticalLineTo(17.2f)
                arcTo(2f, 2f, 0f, false, true, 18.4f, 19.2f)
                horizontalLineTo(5.6f)
                arcTo(2f, 2f, 0f, false, true, 3.6f, 17.2f)
                verticalLineTo(6.8f)
                arcTo(1.6f, 1.6f, 0f, false, true, 5.2f, 5.2f); close()
                moveTo(7.2f, 9.2f); lineTo(12.2f, 9.2f)
                moveTo(7.2f, 12.6f); lineTo(16.8f, 12.6f)
                moveTo(7.2f, 15.8f); lineTo(14.5f, 15.8f)
            }
        }
    }

    // star
    val Star: ImageVector by lazy {
        sf("Star") {
            fill {
                moveTo(12f, 3.8f)
                lineTo(14.4f, 8.9f); lineTo(20f, 9.6f)
                lineTo(15.9f, 13.5f); lineTo(16.9f, 19.1f)
                lineTo(12f, 16.4f); lineTo(7.1f, 19.1f)
                lineTo(8.1f, 13.5f); lineTo(4f, 9.6f)
                lineTo(9.6f, 8.9f); close()
            }
        }
    }

    // paintpalette
    val Palette: ImageVector by lazy {
        sf("Palette") {
            stroke(1.8f) {
                circle(12f, 12f, 8.8f)
            }
            fill {
                circle(8.5f, 10f, 1.4f)
                circle(12f, 7.6f, 1.4f)
                circle(15.6f, 10f, 1.4f)
                circle(15.2f, 14.4f, 1.8f)
            }
        }
    }

    // repeat
    val Repeat: ImageVector by lazy {
        sf("Repeat") {
            stroke(1.85f) {
                moveTo(4.5f, 11.2f); verticalLineTo(9.5f)
                arcTo(3f, 3f, 0f, false, true, 7.5f, 6.5f)
                horizontalLineTo(18.5f)
                moveTo(16.2f, 4.2f); lineTo(18.8f, 6.5f); lineTo(16.2f, 8.8f)
                moveTo(19.5f, 12.8f); verticalLineTo(14.5f)
                arcTo(3f, 3f, 0f, false, true, 16.5f, 17.5f)
                horizontalLineTo(5.5f)
                moveTo(7.8f, 15.2f); lineTo(5.2f, 17.5f); lineTo(7.8f, 19.8f)
            }
        }
    }

    // gearshape
    val Settings: ImageVector by lazy {
        sf("Settings") {
            stroke(1.85f) {
                circle(12f, 12f, 3.1f)
                circle(12f, 12f, 7.0f)
                moveTo(12f, 2.8f); lineTo(12f, 4.8f)
                moveTo(12f, 19.2f); lineTo(12f, 21.2f)
                moveTo(2.8f, 12f); lineTo(4.8f, 12f)
                moveTo(19.2f, 12f); lineTo(21.2f, 12f)
                moveTo(5.5f, 5.5f); lineTo(6.9f, 6.9f)
                moveTo(17.1f, 17.1f); lineTo(18.5f, 18.5f)
                moveTo(18.5f, 5.5f); lineTo(17.1f, 6.9f)
                moveTo(6.9f, 17.1f); lineTo(5.5f, 18.5f)
            }
        }
    }

    // paperclip
    val Attach: ImageVector by lazy {
        sf("Attach") {
            stroke(1.85f) {
                moveTo(15.6f, 8.2f); lineTo(9.2f, 14.6f)
                arcTo(1.8f, 1.8f, 0f, false, false, 11.7f, 17.1f)
                lineTo(18.4f, 10.4f)
                arcTo(3.4f, 3.4f, 0f, false, false, 13.6f, 5.6f)
                lineTo(6.8f, 12.4f)
                arcTo(5f, 5f, 0f, false, false, 13.9f, 19.5f)
                lineTo(18.8f, 14.6f)
            }
        }
    }

    // arrow.up.circle.fill (send)
    val Send: ImageVector by lazy {
        sf("Send") {
            stroke(1.9f) {
                circle(12f, 12f, 8.8f)
                moveTo(12f, 16.2f); lineTo(12f, 8.2f)
                moveTo(8.6f, 11.4f); lineTo(12f, 8f); lineTo(15.4f, 11.4f)
            }
        }
    }

    // rectangle.portrait.and.arrow.right (logout)
    val Logout: ImageVector by lazy {
        sf("Logout") {
            stroke(1.85f) {
                moveTo(13.5f, 5.2f); horizontalLineTo(7.2f)
                arcTo(1.8f, 1.8f, 0f, false, false, 5.4f, 7f)
                verticalLineTo(17f)
                arcTo(1.8f, 1.8f, 0f, false, false, 7.2f, 18.8f)
                horizontalLineTo(13.5f)
                moveTo(10.5f, 12f); lineTo(19.5f, 12f)
                moveTo(16.6f, 8.9f); lineTo(19.7f, 12f); lineTo(16.6f, 15.1f)
            }
        }
    }

    // folder
    val Folder: ImageVector by lazy {
        sf("Folder") {
            stroke(1.85f) {
                moveTo(4f, 7.2f)
                arcTo(1.8f, 1.8f, 0f, false, true, 5.8f, 5.4f)
                lineTo(9.4f, 5.4f); lineTo(11.4f, 7.8f); lineTo(18.2f, 7.8f)
                arcTo(1.8f, 1.8f, 0f, false, true, 20f, 9.6f)
                verticalLineTo(17f)
                arcTo(1.8f, 1.8f, 0f, false, true, 18.2f, 18.8f)
                horizontalLineTo(5.8f)
                arcTo(1.8f, 1.8f, 0f, false, true, 4f, 17f)
                close()
            }
        }
    }

    // trophy (achievements)
    val Trophy: ImageVector by lazy {
        sf("Trophy") {
            stroke(1.85f) {
                moveTo(7.5f, 4.8f); horizontalLineTo(16.5f)
                verticalLineTo(10f)
                arcTo(4.5f, 4.5f, 0f, false, true, 7.5f, 10f); close()
                moveTo(7.5f, 6.8f); horizontalLineTo(5f)
                arcTo(2.4f, 2.4f, 0f, false, false, 7.5f, 10.6f)
                moveTo(16.5f, 6.8f); horizontalLineTo(19f)
                arcTo(2.4f, 2.4f, 0f, false, true, 16.5f, 10.6f)
                moveTo(12f, 14.5f); lineTo(12f, 19f)
                moveTo(8.5f, 19f); lineTo(15.5f, 19f)
            }
        }
    }

    // square.and.arrow.up (share)
    val Share: ImageVector by lazy {
        sf("Share") {
            stroke(1.85f) {
                moveTo(12f, 14.2f); lineTo(12f, 4.5f)
                moveTo(8.8f, 7.6f); lineTo(12f, 4.4f); lineTo(15.2f, 7.6f)
                moveTo(8.4f, 10f); horizontalLineTo(6.6f)
                arcTo(1.8f, 1.8f, 0f, false, false, 4.8f, 11.8f)
                verticalLineTo(18f)
                arcTo(1.8f, 1.8f, 0f, false, false, 6.6f, 19.8f)
                horizontalLineTo(17.4f)
                arcTo(1.8f, 1.8f, 0f, false, false, 19.2f, 18f)
                verticalLineTo(11.8f)
                arcTo(1.8f, 1.8f, 0f, false, false, 17.4f, 10f)
                horizontalLineTo(15.6f)
            }
        }
    }

    private fun shortName(raw: String): String = raw.substringAfterLast('.')

    fun match(fullName: String): ImageVector? = when (shortName(fullName)) {
        "Close", "Clear" -> Close
        "PlayArrow" -> Play
        "Pause" -> Pause
        "Check" -> Check
        "CheckCircle" -> CheckCircle
        "Search" -> Search
        "Add" -> Add
        "ChevronRight", "KeyboardArrowRight" -> ChevronRight
        "ChevronLeft", "KeyboardArrowLeft" -> ChevronLeft
        "ExpandMore", "KeyboardArrowDown" -> ChevronDown
        "ExpandLess", "KeyboardArrowUp" -> ChevronUp
        "Refresh", "Sync" -> Refresh
        "MusicNote" -> MusicNote
        "Download", "FileDownload" -> Download
        "Shuffle" -> Shuffle
        "MoreHoriz", "MoreVert" -> Ellipsis
        "Lock" -> Lock
        "Home" -> Home
        "Delete", "DeleteOutline" -> Trash
        "Edit" -> Edit
        "Visibility" -> Eye
        "VisibilityOff" -> EyeOff
        "AccountCircle", "Person" -> PersonCircle
        "QueueMusic" -> Queue
        "LibraryMusic" -> Library
        "GraphicEq" -> Waveform
        "Notifications" -> Bell
        "Info" -> Info
        "ContentCopy" -> Copy
        "Headphones" -> Headphones
        "ArrowForward" -> ArrowForward
        "ArrowBack" -> ArrowBack
        "Lyrics" -> Lyrics
        "Layers" -> Layers
        "VolumeUp" -> VolumeUp
        "VolumeOff" -> VolumeOff
        "Public" -> Globe
        "AutoAwesome", "AutoFixHigh" -> Sparkles
        "Newspaper" -> Newspaper
        "Star", "StarBorder", "StarOutline" -> Star
        "Palette", "ColorLens" -> Palette
        "Repeat" -> Repeat
        "Settings" -> Settings
        "AttachFile" -> Attach
        "Send" -> Send
        "Logout", "ExitToApp" -> Logout
        "Folder", "FolderOpen" -> Folder
        "EmojiEvents" -> Trophy
        "Share" -> Share
        else -> null
    }
}
