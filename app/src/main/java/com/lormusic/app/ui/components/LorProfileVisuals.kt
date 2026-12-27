package com.lormusic.app.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

private data class LorBadgeStyle(
    val label: String,
    val accent: Color,
    val fill: Color
)

private fun badgeStyleFor(id: String): LorBadgeStyle? = when (id.lowercase()) {
    "author" -> LorBadgeStyle("автор проекта", Color(0xFF7BB5F9), Color(0xFF13233A))
    "coauthor" -> LorBadgeStyle("соавтор проекта", Color(0xFFF5B731), Color(0xFF2A1D06))
    "supporter" -> LorBadgeStyle("поддерживший проект", Color(0xFFF26B8A), Color(0xFF2B121B))
    "beta" -> LorBadgeStyle("бета-тестер", Color(0xFF36D38A), Color(0xFF0B281B))
    else -> null
}

@Composable
fun LorBadgeEmblem(
    accent: Color,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.42f
        // Scalloped 8-lobe badge silhouette
        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            val lx = cx + (r * 0.42f * kotlin.math.cos(angle)).toFloat()
            val ly = cy + (r * 0.42f * kotlin.math.sin(angle)).toFloat()
            drawCircle(color = accent, radius = r * 0.62f, center = Offset(lx, ly))
        }
        drawCircle(color = accent, radius = r * 0.72f, center = Offset(cx, cy))
        // 3 dark audio waveform bars inside
        val barColor = Color(0xFF111318)
        val bw = w * 0.085f
        val cr = CornerRadius(bw / 2f, bw / 2f)
        drawRoundRect(barColor, Offset(cx - bw * 2.1f, cy - h * 0.12f), Size(bw, h * 0.24f), cr)
        drawRoundRect(barColor, Offset(cx - bw * 0.5f, cy - h * 0.21f), Size(bw, h * 0.42f), cr)
        drawRoundRect(barColor, Offset(cx + bw * 1.1f, cy - h * 0.14f), Size(bw, h * 0.28f), cr)
    }
}

@Composable
fun LorUserBadge(
    badgeId: String,
    compact: Boolean = false,
    emblemSize: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    val style = badgeStyleFor(badgeId) ?: return
    val context = androidx.compose.ui.platform.LocalContext.current
    if (compact) {
        LorBadgeEmblem(
            accent = style.accent,
            size = emblemSize,
            modifier = modifier
                .clip(CircleShape)
                .clickable {
                    android.widget.Toast.makeText(context, style.label, android.widget.Toast.LENGTH_SHORT).show()
                }
        )
        return
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(style.fill)
            .border(1.1.dp, style.accent.copy(alpha = 0.85f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LorBadgeEmblem(accent = style.accent, size = 18.dp)
        Text(
            text = style.label,
            color = style.accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LorUserBadgesRow(
    badges: List<String>,
    compact: Boolean = false,
    centered: Boolean = true,
    emblemSize: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    if (badges.isEmpty()) return
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp, if (centered) Alignment.CenterHorizontally else Alignment.Start),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        badges.forEach { badge ->
            LorUserBadge(badgeId = badge, compact = compact, emblemSize = emblemSize)
        }
    }
}

fun parseHexColorOrNull(hex: String?): Color? {
    val clean = hex?.trim()?.removePrefix("#") ?: return null
    if (clean.length != 6) return null
    val rgb = clean.toLongOrNull(16) ?: return null
    return Color((0xFF000000L or rgb).toInt())
}

@Composable
fun ColoredNicknameText(
    name: String,
    colorStart: String,
    colorEnd: String,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    fontWeight: FontWeight = FontWeight.SemiBold,
    defaultColor: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = 1,
    modifier: Modifier = Modifier
) {
    val c1 = parseHexColorOrNull(colorStart)
    val c2 = parseHexColorOrNull(colorEnd)
    val finalStyle = when {
        c1 != null && c2 != null -> style.copy(
            fontWeight = fontWeight,
            brush = Brush.horizontalGradient(listOf(c1, c2))
        )
        c1 != null -> style.copy(
            fontWeight = fontWeight,
            color = c1
        )
        else -> style.copy(
            fontWeight = fontWeight,
            color = defaultColor
        )
    }
    Text(
        text = name,
        style = finalStyle,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

val NICK_PALETTE_HEX = listOf(
    "#FFFFFF", "#7BB5F9", "#38BDF8", "#36D38A",
    "#A3E635", "#FACC15", "#F5B731", "#FB923C",
    "#F26B8A", "#F43F5E", "#E879F9", "#A78BFA"
)

@Composable
fun NicknameColorPickerDialog(
    displayName: String,
    initialStart: String,
    initialEnd: String,
    onApply: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val initialMode = when {
        initialStart.isNotBlank() && initialEnd.isNotBlank() -> 2
        initialStart.isNotBlank() -> 1
        else -> 0
    }
    var mode by remember { mutableIntStateOf(initialMode) }
    var color1 by remember { mutableStateOf(initialStart.ifBlank { "#7BB5F9" }) }
    var color2 by remember { mutableStateOf(initialEnd.ifBlank { "#F26B8A" }) }

    val previewStart = if (mode == 0) "" else color1
    val previewEnd = if (mode == 2) color2 else ""

    BlurredAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Цветной никнейм", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ColoredNicknameText(
                            name = displayName.ifBlank { "LorMusic" },
                            colorStart = previewStart,
                            colorEnd = previewEnd,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Обычный", "Цвет", "Градиент").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = mode == idx,
                            onClick = { mode = idx },
                            label = { Text(label, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (mode >= 1) {
                    Text(
                        text = if (mode == 2) "Первый цвет" else "Цвет никнейма",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PaletteRow(selectedHex = color1, onSelect = { color1 = it })
                }
                if (mode == 2) {
                    Text(
                        text = "Второй цвет",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PaletteRow(selectedHex = color2, onSelect = { color2 = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onApply(previewStart, previewEnd) }) {
                Text("Применить", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaletteRow(selectedHex: String, onSelect: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        NICK_PALETTE_HEX.forEach { hex ->
            val col = parseHexColorOrNull(hex) ?: Color.White
            val selected = selectedHex.equals(hex, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(col)
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.25f),
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) }
            )
        }
    }
}

@Composable
fun QrCodeImage(
    payload: String,
    size: Dp = 210.dp,
    modifier: Modifier = Modifier
) {
    val bmp = remember(payload) {
        runCatching {
            val px = 512
            val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, px, px)
            val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
            for (x in 0 until px) {
                for (y in 0 until px) {
                    bitmap.setPixel(x, y, if (matrix.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                }
            }
            bitmap
        }.getOrNull()
    }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        modifier = modifier.size(size)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(14.dp), contentAlignment = Alignment.Center) {
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "QR",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                CircularProgressIndicator(color = Color.Black)
            }
        }
    }
}
