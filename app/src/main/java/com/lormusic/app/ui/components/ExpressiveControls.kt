package com.lormusic.app.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lormusic.app.R
import com.lormusic.app.model.AppIconOption
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

@Composable
fun WavyPlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    styleOverride: PlayPauseStyle? = null
) {
    val activeStyle = styleOverride ?: PlayerButtonStyleStore.playPauseStyle
    val view = LocalView.current
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    val waveMorphState = animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "waveMorph"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "wavyButtonRotation")
    val continuousAngleState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shapeAngle"
    )

    val iconMorphState = animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "iconMorph"
    )

    val pressScaleState = animateFloatAsState(
        targetValue = if (isPlaying) 1.02f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pressScale"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val s = pressScaleState.value
                scaleX = s
                scaleY = s
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        val playPath = remember { Path() }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val waveMorph = waveMorphState.value
            val iconMorph = iconMorphState.value
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val minDim = this.size.minDimension

            when (activeStyle) {
                PlayPauseStyle.WAVY -> {
                    val baseRadius = minDim * 0.445f
                    val gentleWaveAmp = minDim * 0.0195f * waveMorph
                    val degrees = if (waveMorph > 0.001f) continuousAngleState.value * waveMorph else 0f
                    rotate(degrees = degrees, pivot = Offset(cx, cy)) {
                        val wavyPath = buildSmoothCookiePath(
                            cx = cx,
                            cy = cy,
                            baseRadius = baseRadius,
                            amplitude = gentleWaveAmp,
                            lobes = 12
                        )
                        drawPath(path = wavyPath, color = containerColor)
                    }
                }
                PlayPauseStyle.CLASSIC -> {
                    drawCircle(color = containerColor, radius = minDim * 0.45f, center = Offset(cx, cy))
                }
                PlayPauseStyle.IOS -> {
                    // Borderless rounded iOS Play/Pause icon
                }
            }

            val glyphColor = if (activeStyle == PlayPauseStyle.IOS) onSurfaceColor else contentColor
            val glyphScale = if (activeStyle == PlayPauseStyle.IOS) 1.48f else 1.0f

            if (iconMorph < 0.5f) {
                val alpha = 1f - (iconMorph * 2f)
                val triSize = minDim * 0.27f * glyphScale
                playPath.reset()
                playPath.apply {
                    moveTo(cx - triSize * 0.35f, cy - triSize * 0.52f)
                    lineTo(cx + triSize * 0.62f, cy)
                    lineTo(cx - triSize * 0.35f, cy + triSize * 0.52f)
                    close()
                }
                drawPath(path = playPath, color = glyphColor.copy(alpha = alpha))
                if (activeStyle == PlayPauseStyle.IOS) {
                    drawPath(
                        path = playPath,
                        color = glyphColor.copy(alpha = alpha),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = minDim * 0.07f,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                            join = androidx.compose.ui.graphics.StrokeJoin.Round
                        )
                    )
                }
            } else {
                val alpha = (iconMorph - 0.5f) * 2f
                val barWidth = minDim * (if (activeStyle == PlayPauseStyle.IOS) 0.14f else 0.082f)
                val barHeight = minDim * (if (activeStyle == PlayPauseStyle.IOS) 0.44f else 0.28f)
                val gap = minDim * (if (activeStyle == PlayPauseStyle.IOS) 0.095f else 0.062f)
                val corner = CornerRadius(
                    if (activeStyle == PlayPauseStyle.IOS) barWidth * 0.34f else minDim * 0.014f,
                    if (activeStyle == PlayPauseStyle.IOS) barWidth * 0.34f else minDim * 0.014f
                )

                drawRoundRect(
                    color = glyphColor.copy(alpha = alpha),
                    topLeft = Offset(cx - gap / 2f - barWidth, cy - barHeight / 2f),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner
                )

                drawRoundRect(
                    color = glyphColor.copy(alpha = alpha),
                    topLeft = Offset(cx + gap / 2f, cy - barHeight / 2f),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner
                )
            }
        }
    }
}

@Composable
fun ExpressiveLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color? = null
) {
    val shapeCount = 7
    val infiniteTransition = rememberInfiniteTransition(label = "expressiveLoader")

    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = shapeCount.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = shapeCount * 680, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "morphPhase"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val minDim = this.size.minDimension

            if (containerColor != null) {
                drawCircle(
                    color = containerColor,
                    radius = minDim * 0.48f,
                    center = Offset(cx, cy)
                )
            }

            val stepIndex = floor(phase).toInt()
            val rawFraction = (phase - stepIndex).coerceIn(0f, 1f)

            val morphFraction = FastOutSlowInEasing.transform(rawFraction)

            val currentShapeIdx = stepIndex % shapeCount
            val nextShapeIdx = (stepIndex + 1) % shapeCount

            val rotationDegrees = (stepIndex * 135f) + (morphFraction * 135f)
            val pulseScale = 1f + 0.06f * sin(rawFraction * PI.toFloat())
            val baseR = minDim * (if (containerColor != null) 0.30f else 0.38f) * pulseScale

            rotate(degrees = rotationDegrees, pivot = Offset(cx, cy)) {
                val path = Path()
                val steps = 160
                for (i in 0..steps) {
                    val theta = (i.toFloat() / steps.toFloat()) * (2f * PI.toFloat())
                    val r1 = evalExpressiveShapeRadius(currentShapeIdx, theta)
                    val r2 = evalExpressiveShapeRadius(nextShapeIdx, theta)
                    val r = baseR * (r1 + (r2 - r1) * morphFraction)
                    val x = cx + r * cos(theta)
                    val y = cy + r * sin(theta)
                    if (i == 0) {
                        path.moveTo(x, y)
                    } else {
                        path.lineTo(x, y)
                    }
                }
                path.close()
                drawPath(path = path, color = color)
            }
        }
    }
}

private fun evalExpressiveShapeRadius(shapeIndex: Int, theta: Float): Float {
    return when (shapeIndex % 7) {
        0 -> 1.0f + 0.14f * cos(8f * theta) - 0.02f * cos(16f * theta)
        1 -> 1.0f + 0.18f * cos(4f * theta) - 0.03f * cos(8f * theta)
        2 -> 1.0f + 0.11f * cos(5f * theta) - 0.02f * cos(10f * theta)
        3 -> 1.0f + 0.10f * cos(7f * theta) - 0.015f * cos(14f * theta)
        4 -> 1.0f + 0.22f * cos(2f * (theta - 0.6f))
        5 -> 1.0f + 0.085f * cos(9f * theta) - 0.012f * cos(18f * theta)
        else -> 1.0f + 0.22f * cos(4f * (theta + 0.785f)) - 0.04f * cos(8f * (theta + 0.785f))
    }
}

@Composable
fun AppIconVectorPreview(
    option: AppIconOption,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    cornerRadius: Dp = 18.dp
) {
    val photo = when (option) {
        AppIconOption.APPLE_RUBY -> R.drawable.klopy_icon_12
        AppIconOption.MIDNIGHT_AURA -> R.drawable.klopy_icon_13
        AppIconOption.AURORA_GLASS -> R.drawable.klopy_icon_14
        AppIconOption.STUDIO_AMBER -> R.drawable.klopy_icon_15
        AppIconOption.REGULAR -> R.drawable.klopy_icon_1
        AppIconOption.PULSE -> R.drawable.klopy_icon_2
        AppIconOption.MINIMAL -> R.drawable.klopy_icon_3
        AppIconOption.SURPRISED -> R.drawable.klopy_icon_4
        AppIconOption.CLAWD -> R.drawable.klopy_icon_5
        AppIconOption.CALICO -> R.drawable.klopy_icon_6
        AppIconOption.SHOCKED -> R.drawable.klopy_icon_7
        AppIconOption.SERNOST -> R.drawable.klopy_icon_8
        AppIconOption.COMMON -> R.drawable.klopy_icon_9
        AppIconOption.IOS_TEST -> R.drawable.klopy_icon_10
        AppIconOption.IOS_GLASS -> R.drawable.klopy_icon_11
    }
    Image(
        painter = painterResource(photo),
        contentDescription = option.label,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
    )
}

private fun DrawScope.buildSmoothCookiePath(
    cx: Float,
    cy: Float,
    baseRadius: Float,
    amplitude: Float,
    lobes: Int,
    steps: Int = 240
): Path {
    val path = Path()
    for (i in 0..steps) {
        val theta = (i.toFloat() / steps.toFloat()) * (2f * PI.toFloat())
        val wave = 0.88f * cos(lobes * theta) - 0.12f * cos(2f * lobes * theta)
        val r = baseRadius + amplitude * wave
        val x = cx + r * cos(theta)
        val y = cy + r * sin(theta)
        if (i == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
    }
    path.close()
    return path
}

class ExpressiveScallopShape(
    val lobes: Int = 12,
    val depth: Float = 0.12f
) : androidx.compose.ui.graphics.Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): androidx.compose.ui.graphics.Outline {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rBase = minOf(cx, cy) * 0.96f
        val path = Path()
        val steps = lobes * 16
        for (i in 0..steps) {
            val theta = (i.toFloat() / steps.toFloat()) * (2f * PI.toFloat())
            val wave = 0.88f * cos(lobes * theta) - 0.12f * cos(2f * lobes * theta)
            val r = rBase * (1.0f - depth + depth * wave)
            val x = cx + r * cos(theta)
            val y = cy + r * sin(theta)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return androidx.compose.ui.graphics.Outline.Generic(path)
    }
}
