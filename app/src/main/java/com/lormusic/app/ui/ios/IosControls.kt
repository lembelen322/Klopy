package com.lormusic.app.ui.ios

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlin.math.cos
import kotlin.math.sin

/** iOS switch with the same parameters as the Material one, so it can replace it app-wide. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    thumbContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource? = null
) {
    val track by animateColorAsState(
        if (checked) Color(0xFF34C759) else Color(0x52787880), tween(220), label = "iosTrack"
    )
    val thumbX by animateDpAsState(
        if (checked) 22.dp else 2.dp, spring(dampingRatio = 0.72f, stiffness = 500f), label = "iosThumb"
    )
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
    } else {
        Modifier
    }
    Box(modifier.then(toggle).size(width = 51.dp, height = 48.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(width = 51.dp, height = 31.dp)
                .alpha(if (enabled) 1f else 0.4f)
                .background(track, CircleShape),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(Modifier.offset(x = thumbX).size(27.dp).shadow(3.dp, CircleShape).background(Color.White, CircleShape))
        }
    }
}

/** iOS activity indicator: eight fading spokes that step around. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    strokeWidth: Dp = 4.dp
) {
    val transition = rememberInfiniteTransition(label = "iosSpinner")
    val turn by transition.animateFloat(
        initialValue = 0f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Restart),
        label = "iosSpinnerTurn"
    )
    Canvas(modifier.size(36.dp)) {
        val radius = size.minDimension / 2f
        val head = turn.toInt() % 8
        for (i in 0 until 8) {
            val angle = i * 0.7853982f
            val age = (head - i + 8) % 8
            drawLine(
                color = color.copy(alpha = 1f - age * 0.11f),
                start = Offset(center.x + cos(angle) * radius * 0.45f, center.y + sin(angle) * radius * 0.45f),
                end = Offset(center.x + cos(angle) * radius * 0.92f, center.y + sin(angle) * radius * 0.92f),
                strokeWidth = radius * 0.2f,
                cap = StrokeCap.Round
            )
        }
    }
}

/** Determinate progress keeps the Material ring. */
@Composable
fun CircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    strokeWidth: Dp = 4.dp
) {
    androidx.compose.material3.CircularProgressIndicator(
        progress = progress,
        modifier = modifier,
        color = color,
        strokeWidth = strokeWidth
    )
}

data class IosAction(val title: String, val destructive: Boolean = false, val bold: Boolean = false, val onClick: () -> Unit)

/** The centred iOS alert with full-width actions separated by hairlines. */
@Composable
fun IosAlert(title: String, message: String? = null, actions: List<IosAction>, onDismiss: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val surface = if (dark) Color(0xF22C2C2E) else Color(0xF7F2F2F7)
    val text = if (dark) Color.White else Color.Black
    val line = if (dark) Color(0x33FFFFFF) else Color(0x33000000)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.width(280.dp).background(surface, RoundedCornerShape(14.dp)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                title, color = text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = if (message == null) 20.dp else 4.dp)
            )
            if (message != null) {
                Text(
                    message, color = text, fontSize = 13.sp, lineHeight = 17.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 18.dp)
                )
            }
            actions.forEach { action ->
                Box(Modifier.fillMaxWidth().height(0.6.dp).background(line))
                Box(Modifier.fillMaxWidth().clickable(onClick = action.onClick).height(46.dp), contentAlignment = Alignment.Center) {
                    Text(
                        action.title,
                        color = if (action.destructive) Color(0xFFFF453A) else Color(0xFF0A84FF),
                        fontSize = 17.sp,
                        fontWeight = if (action.bold) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
