package com.lormusic.app.ui.icons

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import java.util.Collections
import java.util.IdentityHashMap

/**
 * Klopy icon layer. Every `Icon(...)` in the app goes through these wrappers, so all Material
 * glyphs are redrawn in one place: softer rounded corners and a slightly heavier line.
 * The heart of "favorite" is replaced by a paw.
 */
@Composable
fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    val styled = remember(imageVector) { KlopyIcons.restyle(imageVector) }
    androidx.compose.material3.Icon(
        imageVector = styled,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun Icon(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    androidx.compose.material3.Icon(
        bitmap = bitmap,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun Icon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    androidx.compose.material3.Icon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}

object KlopyIcons {
    private const val SCALE = 0.94f
    private const val EXTRA_LINE = 1.0f

    private val cache: MutableMap<ImageVector, ImageVector> =
        Collections.synchronizedMap(IdentityHashMap())

    private val filledHeart = setOf("Filled.Favorite", "Rounded.Favorite", "Sharp.Favorite", "TwoTone.Favorite")
    private val outlinedHeart = setOf(
        "Filled.FavoriteBorder", "Outlined.FavoriteBorder", "Outlined.Favorite",
        "Rounded.FavoriteBorder", "Sharp.FavoriteBorder"
    )

    fun restyle(source: ImageVector): ImageVector {
        cache[source]?.let { return it }
        val result = when {
            source.name.startsWith("Klopy.") -> source
            source.name in filledHeart -> PawFilled
            source.name in outlinedHeart -> PawOutline
            else -> IosSymbols.match(source.name) ?: rebuild(source)
        }
        cache[source] = result
        return result
    }

    private fun rebuild(src: ImageVector): ImageVector {
        val builder = ImageVector.Builder(
            name = src.name,
            defaultWidth = src.defaultWidth,
            defaultHeight = src.defaultHeight,
            viewportWidth = src.viewportWidth,
            viewportHeight = src.viewportHeight,
            tintColor = src.tintColor,
            tintBlendMode = src.tintBlendMode,
            autoMirror = src.autoMirror
        )
        builder.addGroup(
            name = "klopy",
            pivotX = src.viewportWidth / 2f,
            pivotY = src.viewportHeight / 2f,
            scaleX = SCALE,
            scaleY = SCALE
        )
        copyChildren(builder, src.root)
        builder.clearGroup()
        return builder.build()
    }

    private fun copyChildren(builder: ImageVector.Builder, group: VectorGroup) {
        for (node in group) {
            when (node) {
                is VectorGroup -> {
                    builder.addGroup(
                        node.name,
                        node.rotation,
                        node.pivotX,
                        node.pivotY,
                        node.scaleX,
                        node.scaleY,
                        node.translationX,
                        node.translationY,
                        node.clipPathData
                    )
                    copyChildren(builder, node)
                    builder.clearGroup()
                }
                is VectorPath -> {
                    val ownStroke = node.stroke
                    builder.addPath(
                        pathData = node.pathData,
                        pathFillType = node.pathFillType,
                        name = node.name,
                        fill = node.fill,
                        fillAlpha = node.fillAlpha,
                        stroke = ownStroke ?: if (node.fill != null) SolidColor(Color.Black) else null,
                        strokeAlpha = if (ownStroke != null) node.strokeAlpha else node.fillAlpha,
                        strokeLineWidth = if (ownStroke != null) node.strokeLineWidth else EXTRA_LINE,
                        strokeLineCap = StrokeCap.Round,
                        strokeLineJoin = StrokeJoin.Round,
                        strokeLineMiter = node.strokeLineMiter,
                        trimPathStart = node.trimPathStart,
                        trimPathEnd = node.trimPathEnd,
                        trimPathOffset = node.trimPathOffset
                    )
                }
            }
        }
    }

    private fun PathBuilder.ellipse(cx: Float, cy: Float, rx: Float, ry: Float) {
        moveTo(cx - rx, cy)
        arcTo(rx, ry, 0f, true, false, cx + rx, cy)
        arcTo(rx, ry, 0f, true, false, cx - rx, cy)
        close()
    }

    private fun PathBuilder.pawShape() {
        ellipse(5.2f, 11.3f, 2.0f, 2.6f)
        ellipse(9.3f, 6.6f, 2.1f, 2.8f)
        ellipse(14.7f, 6.6f, 2.1f, 2.8f)
        ellipse(18.8f, 11.3f, 2.0f, 2.6f)
        moveTo(12f, 12.4f)
        curveTo(9.6f, 12.4f, 7.2f, 14.6f, 7.2f, 17.0f)
        curveTo(7.2f, 18.8f, 8.5f, 19.8f, 10.0f, 19.8f)
        curveTo(10.9f, 19.8f, 11.4f, 19.4f, 12f, 19.4f)
        curveTo(12.6f, 19.4f, 13.1f, 19.8f, 14.0f, 19.8f)
        curveTo(15.5f, 19.8f, 16.8f, 18.8f, 16.8f, 17.0f)
        curveTo(16.8f, 14.6f, 14.4f, 12.4f, 12f, 12.4f)
        close()
    }

    /** Filled paw: "favorite". */
    val PawFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "Klopy.PawFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(fill = SolidColor(Color.Black)) { pawShape() }.build()
    }

    /** Outlined paw: "not favorite yet". */
    val PawOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "Klopy.PawOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) { pawShape() }.build()
    }
}
