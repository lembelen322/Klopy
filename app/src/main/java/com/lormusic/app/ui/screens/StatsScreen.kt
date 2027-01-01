package com.lormusic.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lormusic.app.data.KlopyStats
import com.lormusic.app.data.KlopyStatsSummary
import com.lormusic.app.data.StatsPeriod
import com.lormusic.app.model.Song
import com.lormusic.app.ui.components.IosBackChevron
import com.lormusic.app.ui.components.SongArtwork
import com.lormusic.app.ui.icons.Icon
import com.lormusic.app.ui.ios.CircularProgressIndicator
import com.lormusic.app.ui.ios.iosAppear
import com.lormusic.app.ui.ios.iosPressScale
import kotlinx.coroutines.launch

/**
 * Apple Replay / iOS inset-grouped Listening Statistics screen.
 * Powered by on-device monthly buckets in [KlopyStats].
 */
@Composable
fun StatsScreen(
    onPlaySongs: (List<Song>, Int) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme
    val version by KlopyStats.version.collectAsState()

    var period by remember { mutableStateOf(StatsPeriod.MONTH) }
    var summary by remember { mutableStateOf<KlopyStatsSummary?>(null) }
    var loading by remember { mutableStateOf(true) }
    var showClearConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(period, version) {
        loading = true
        summary = KlopyStats.loadSummary(period)
        loading = false
    }

    if (showClearConfirm) {
        com.lormusic.app.ui.ios.IosAlert(
            title = "Сбросить статистику?",
            message = "Все локальные счётчики прослушиваний на этом устройстве будут удалены.",
            actions = listOf(
                com.lormusic.app.ui.ios.IosAction("Отмена") { showClearConfirm = false },
                com.lormusic.app.ui.ios.IosAction("Сбросить", destructive = true) {
                    showClearConfirm = false
                    scope.launch {
                        KlopyStats.clearAll()
                        Toast.makeText(context, "Статистика очищена", Toast.LENGTH_SHORT).show()
                    }
                }
            ),
            onDismiss = { showClearConfirm = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .iosPressScale(0.94f)
                            .clickable(onClick = onClose)
                            .padding(end = 8.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IosBackChevron(color = scheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Назад", color = scheme.primary, fontSize = 16.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(
                        onClick = {
                            scope.launch {
                                val text = KlopyStats.exportSummaryText(period)
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("Klopy Replay", text))
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(sendIntent, "Поделиться статистикой"))
                                }
                            }
                        },
                        modifier = Modifier.iosPressScale(0.9f)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Поделиться", tint = scheme.primary)
                    }
                    IconButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.iosPressScale(0.9f)
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Сбросить", tint = scheme.error)
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        text = "Replay",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onBackground
                    )
                    Text(
                        text = "Локальная статистика прослушиваний",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            // iOS Segmented Control
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(scheme.surfaceContainerHigh)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val items = listOf(
                        StatsPeriod.MONTH to "Месяц",
                        StatsPeriod.YEAR to "Год",
                        StatsPeriod.ALL_TIME to "Всё время"
                    )
                    items.forEach { (p, label) ->
                        val selected = period == p
                        val bg by animateColorAsState(
                            if (selected) scheme.surface else Color.Transparent,
                            label = "statsSegBg"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(bg)
                                .iosPressScale(0.96f)
                                .clickable { period = p }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) scheme.onSurface else scheme.onSurface.copy(alpha = 0.65f)
                            )
                        }
                    }
                }
            }

            val s = summary
            if (loading && s == null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (s == null || s.totalMs <= 0L) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(scheme.surfaceContainerLow)
                            .border(0.5.dp, scheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Пока тихо",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Послушай несколько треков — здесь появятся твоё время, серия дней, любимые артисты и топ треков.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurface.copy(alpha = 0.65f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                // Hero KPI Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .iosAppear(0)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        scheme.primary.copy(alpha = 0.88f),
                                        scheme.tertiary.copy(alpha = 0.72f)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Всего прослушано",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White.copy(alpha = 0.82f)
                                    )
                                    Text(
                                        text = KlopyStats.formatStatsDuration(s.totalMs),
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                if (s.peakHour != null) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.18f))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "Пик ${"%02d:00".format(s.peakHour)}",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                KpiChip(Modifier.weight(1f), "${s.totalPlays}", "треков")
                                KpiChip(Modifier.weight(1f), "${s.uniqueArtists}", "артистов")
                                KpiChip(Modifier.weight(1f), "${s.currentStreakDays} дн.", "серия")
                            }
                        }
                    }
                }

                // 7-day activity chart
                item {
                    val maxDayMs = (s.last7Days.maxOfOrNull { it.listenedMs } ?: 0L).coerceAtLeast(1L)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .iosAppear(40)
                            .clip(RoundedCornerShape(16.dp))
                            .background(scheme.surfaceContainerLow)
                            .border(0.5.dp, scheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Последние 7 дней",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface.copy(alpha = 0.72f)
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            s.last7Days.forEach { day ->
                                val rawRatio = (day.listenedMs.toFloat() / maxDayMs.toFloat()).coerceIn(0f, 1f)
                                val barRatio by animateFloatAsState(
                                    targetValue = if (day.listenedMs > 0L) rawRatio.coerceAtLeast(0.08f) else 0.03f,
                                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                                    label = "barRatio"
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.68f)
                                            .height((74f * barRatio).dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (day.listenedMs > 0L) scheme.primary
                                                else scheme.onSurface.copy(alpha = 0.12f)
                                            )
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = day.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = scheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Top Artists
                if (s.topArtists.isNotEmpty()) {
                    item {
                        Text(
                            text = "ТОП АРТИСТОВ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface.copy(alpha = 0.55f),
                            modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                        )
                    }
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .iosAppear(80)
                                .clip(RoundedCornerShape(16.dp))
                                .background(scheme.surfaceContainerLow)
                                .border(0.5.dp, scheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        ) {
                            s.topArtists.take(5).forEachIndexed { idx, artist ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (idx == 0) scheme.primary else scheme.onSurface.copy(alpha = 0.45f),
                                        modifier = Modifier.width(24.dp),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    SongArtwork(
                                        seed = artist.name.hashCode(),
                                        albumArtUri = artist.sampleArtUri,
                                        cornerRadius = 20.dp,
                                        modifier = Modifier.size(40.dp).clip(CircleShape)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = artist.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = scheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${artist.plays} прослушиваний",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurface.copy(alpha = 0.58f)
                                        )
                                    }
                                    Text(
                                        text = KlopyStats.formatStatsDuration(artist.listenedMs),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = scheme.onSurface.copy(alpha = 0.7f),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                if (idx < minOf(s.topArtists.size, 5) - 1) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 66.dp),
                                        thickness = 0.5.dp,
                                        color = scheme.onSurface.copy(alpha = 0.10f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Top Tracks
                if (s.topTracks.isNotEmpty()) {
                    item {
                        Text(
                            text = "ТОП ТРЕКОВ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface.copy(alpha = 0.55f),
                            modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                        )
                    }
                    val songsList = s.topTracks.map { it.toSong() }
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .iosAppear(110)
                                .clip(RoundedCornerShape(16.dp))
                                .background(scheme.surfaceContainerLow)
                                .border(0.5.dp, scheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        ) {
                            val visibleTracks = s.topTracks.take(15)
                            visibleTracks.forEachIndexed { idx, track ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .iosPressScale(0.985f)
                                        .clickable { onPlaySongs(songsList, idx) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (idx == 0) scheme.primary else scheme.onSurface.copy(alpha = 0.42f),
                                        modifier = Modifier.width(24.dp),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    SongArtwork(
                                        seed = track.id.hashCode(),
                                        albumArtUri = track.albumArtUri,
                                        songUri = track.uri,
                                        cornerRadius = 8.dp,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium,
                                            color = scheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${track.artist} • ${KlopyStats.formatStatsDuration(track.listenedMs)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurface.copy(alpha = 0.58f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Воспроизвести",
                                        tint = scheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                if (idx < visibleTracks.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 78.dp),
                                        thickness = 0.5.dp,
                                        color = scheme.onSurface.copy(alpha = 0.10f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiChip(modifier: Modifier, value: String, label: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f),
            maxLines = 1
        )
    }
}
