package com.lormusic.app.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.lormusic.app.data.KlopySearchHistory
import com.lormusic.app.model.LocalStrings
import com.lormusic.app.model.Song
import com.lormusic.app.model.betaText
import com.lormusic.app.ui.components.LocalBottomControlsHeight
import com.lormusic.app.ui.components.SongActionAnchor
import com.lormusic.app.ui.components.SongArtwork
import com.lormusic.app.ui.components.appBackdropSource
import com.lormusic.app.ui.components.formatDurationShort
import com.lormusic.app.ui.components.rememberSmoothFlingBehavior
import com.lormusic.app.ui.icons.Icon
import com.lormusic.app.ui.ios.iosPressScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlin.math.roundToInt

@Composable
fun LocalSearchScreen(
    songs: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    favoriteIds: Set<String>,
    hazeState: HazeState,
    enableBlur: Boolean,
    useLiquidGlass: Boolean,
    onPlaySong: (List<Song>, Int) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    onClose: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val view = LocalView.current
    val recentQueries by KlopySearchHistory.localQueries.collectAsState()
    LaunchedEffect(Unit) { KlopySearchHistory.init(context) }
    var query by remember { mutableStateOf("") }

    val filtered = remember(songs, query) {
        val q = query.trim()
        if (q.isEmpty()) songs
        else songs.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.artist.contains(q, ignoreCase = true) ||
                it.album.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .hazeSource(state = hazeState)
            .appBackdropSource()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = betaText(
                "Поиск локальных треков",
                "Search local tracks",
                "Пошук локальних треків",
                "Lokale Titel suchen",
                "Szukaj lokalnych utworów"
            ),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onBackground
        )
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceContainerHigh)
                .border(0.5.dp, colors.outlineVariant.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Search,
                contentDescription = null,
                tint = colors.onSurface.copy(alpha = 0.55f),
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    KlopySearchHistory.recordLocal(context, query)
                    focusManager.clearFocus()
                }),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = strings.ytSearchPlaceholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurfaceVariant.copy(alpha = 0.65f)
                            )
                        }
                        inner()
                    }
                }
            )
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Filled.Clear,
                    contentDescription = strings.clear,
                    tint = colors.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier
                        .size(20.dp)
                        .iosPressScale(0.85f)
                        .clickable { query = "" }
                )
            }
        }

        if (query.isBlank() && recentQueries.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "НЕДАВНИЙ ПОИСК",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Очистить",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary,
                    modifier = Modifier.iosPressScale(0.92f).clickable { KlopySearchHistory.clearLocal(context) }
                )
            }
            Spacer(Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceContainerLow)
                    .border(0.5.dp, colors.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            ) {
                val visibleRecent = recentQueries.take(4)
                visibleRecent.forEachIndexed { idx, recent ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .iosPressScale(0.985f)
                            .clickable { query = recent }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.History, null, tint = colors.onSurface.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = recent,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Удалить",
                            tint = colors.onSurface.copy(alpha = 0.4f),
                            modifier = Modifier
                                .size(18.dp)
                                .iosPressScale(0.85f)
                                .clickable { KlopySearchHistory.removeLocal(context, recent) }
                        )
                    }
                    if (idx < visibleRecent.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 40.dp),
                            thickness = 0.5.dp,
                            color = colors.onSurface.copy(alpha = 0.1f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            flingBehavior = rememberSmoothFlingBehavior(),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = LocalBottomControlsHeight.current + 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = betaText(
                                "Локальные треки не найдены",
                                "No local tracks found",
                                "Локальні треки не знайдено",
                                "Keine lokalen Titel gefunden",
                                "Nie znaleziono lokalnych utworów"
                            ),
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                itemsIndexed(filtered, key = { idx, s -> "loc_s_${s.id}_$idx" }) { idx, song ->
                    val isCurrent = currentSong?.id == song.id
                    val sepColor = colors.onSurface.copy(alpha = 0.12f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .iosPressScale(0.985f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isCurrent) colors.primary.copy(alpha = 0.11f) else Color.Transparent)
                            .clickable {
                                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                if (query.isNotBlank()) KlopySearchHistory.recordLocal(context, query)
                                onPlaySong(filtered, idx)
                            }
                            .drawBehind {
                                if (!isCurrent) {
                                    val stroke = 0.5.dp.toPx()
                                    drawLine(
                                        color = sepColor,
                                        start = androidx.compose.ui.geometry.Offset(72.dp.toPx(), size.height - stroke / 2f),
                                        end = androidx.compose.ui.geometry.Offset(size.width - 12.dp.toPx(), size.height - stroke / 2f),
                                        strokeWidth = stroke
                                    )
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SongArtwork(
                                seed = song.coverColorSeed,
                                albumArtUri = song.albumArtUri,
                                songUri = song.uri,
                                cornerRadius = 8.dp,
                                showEqualizerOverlay = isCurrent,
                                isPlaying = isCurrent && isPlaying,
                                modifier = Modifier
                                    .size(48.dp)
                                    .border(0.5.dp, colors.onSurface.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isCurrent) colors.primary else colors.onSurface,
                                    maxLines = 1,
                                    modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${song.artist} • ${formatDurationShort(song.durationMs)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurface.copy(alpha = 0.62f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            var moreBounds by remember { mutableStateOf<IntRect?>(null) }
                            IconButton(
                                onClick = {
                                    SongActionAnchor.bounds = moreBounds
                                    onSongMoreClick(song)
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .onGloballyPositioned {
                                        val r = it.boundsInRoot()
                                        moreBounds = IntRect(r.left.roundToInt(), r.top.roundToInt(), r.right.roundToInt(), r.bottom.roundToInt())
                                    }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MoreHoriz,
                                    contentDescription = strings.more,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
