package com.lormusic.app.ui.components

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private const val NOTEBOOK_PREFS = "klopy_notebook"
private const val NOTEBOOK_KEY = "strokes_v1"
private const val NOTEBOOK_KEY_LINED = "strokes_lined_v1"
private const val MAX_SAVED_CHARS = 700_000

/** Strokes are saved as tenths of dp so a drawing survives rotation and density changes. */
private fun encodeStrokes(strokes: List<List<Offset>>, density: Float): String =
    strokes.joinToString(";") { stroke ->
        stroke.joinToString(" ") { p -> "${(p.x / density * 10f).toInt()},${(p.y / density * 10f).toInt()}" }
    }

private fun decodeStrokes(raw: String, density: Float): List<List<Offset>> {
    if (raw.isBlank()) return emptyList()
    return raw.split(";").mapNotNull { strokeRaw ->
        val points = strokeRaw.split(" ").mapNotNull { pair ->
            val xy = pair.split(",")
            val x = xy.getOrNull(0)?.toIntOrNull()
            val y = xy.getOrNull(1)?.toIntOrNull()
            if (x == null || y == null) null else Offset(x / 10f * density, y / 10f * density)
        }
        if (points.isEmpty()) null else points
    }
}

/** A school notebook page (squared or lined) you can draw on with a blue ballpoint pen. */
@Composable
fun NotebookDialog(lined: Boolean = false, onDismiss: () -> Unit) {
    val key = if (lined) NOTEBOOK_KEY_LINED else NOTEBOOK_KEY
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val prefs = remember { context.getSharedPreferences(NOTEBOOK_PREFS, Context.MODE_PRIVATE) }
    val strokes = remember {
        mutableStateListOf<List<Offset>>().apply {
            addAll(decodeStrokes(prefs.getString(key, "").orEmpty(), density))
        }
    }
    val current = remember { mutableStateListOf<Offset>() }
    var confirmClear by remember { mutableStateOf(false) }
    val ink = Color(0xFF1D3FCB)

    fun save() {
        val encoded = encodeStrokes(strokes, density)
        if (encoded.length <= MAX_SAVED_CHARS) prefs.edit().putString(key, encoded).apply()
    }

    fun finishStroke() {
        if (current.isNotEmpty()) {
            strokes.add(current.toList())
            current.clear()
            save()
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFFDFDF8)) {
            Box(Modifier.fillMaxSize()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { p ->
                                confirmClear = false
                                strokes.add(listOf(p))
                                save()
                            })
                        }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { p ->
                                    confirmClear = false
                                    current.clear()
                                    current.add(p)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val p = change.position
                                    if (current.isEmpty() || (p - current.last()).getDistance() > 2f) current.add(p)
                                },
                                onDragEnd = { finishStroke() },
                                onDragCancel = { finishStroke() }
                            )
                        }
                ) {
                    val cell = if (lined) 28.dp.toPx() else 20.dp.toPx()
                    val grid = Color(0xFFBBD0F0)
                    if (!lined) {
                        var x = 0f
                        while (x <= size.width) {
                            drawLine(grid, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                            x += cell
                        }
                    }
                    // a lined notebook starts a little lower than a squared one
                    var y = if (lined) cell * 2f else 0f
                    while (y <= size.height) {
                        drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += cell
                    }
                    // red margin of a school notebook
                    val marginX = if (lined) 44.dp.toPx() else cell * 2f
                    drawLine(Color(0xFFE06666), Offset(marginX, 0f), Offset(marginX, size.height), strokeWidth = 2f)

                    val penWidth = 2.4.dp.toPx()
                    fun render(points: List<Offset>) {
                        if (points.isEmpty()) return
                        if (points.size < 2) {
                            drawCircle(ink, radius = penWidth / 2f, center = points[0])
                            return
                        }
                        val path = Path().apply {
                            moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
                        }
                        drawPath(path, ink, style = Stroke(width = penWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    strokes.forEach { render(it) }
                    render(current.toList())
                }

                Text(
                    if (lined) "Тетрадь по литературе" else "Тетрадь по музыке",
                    color = ink,
                    fontFamily = FontFamily.Cursive,
                    fontSize = 26.sp,
                    modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 48.dp, top = 24.dp)
                )
                Text(
                    "Ученик: Claude (ИИ), 1 «Б»",
                    color = ink,
                    fontFamily = FontFamily.Cursive,
                    fontSize = 18.sp,
                    modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 48.dp, top = 64.dp)
                )

                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TextButton(onClick = {
                            confirmClear = false
                            if (strokes.isNotEmpty()) {
                                strokes.removeAt(strokes.lastIndex)
                                save()
                            }
                        }) { Text("Отменить") }
                        TextButton(onClick = {
                            if (confirmClear) {
                                strokes.clear()
                                current.clear()
                                save()
                                confirmClear = false
                            } else {
                                confirmClear = true
                            }
                        }) { Text(if (confirmClear) "Точно?" else "Очистить") }
                        TextButton(onClick = onDismiss) { Text("Готово") }
                    }
                }
            }
        }
    }
}
