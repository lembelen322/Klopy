package com.lormusic.app.ui.screens

import com.lormusic.app.ui.icons.Icon
import com.lormusic.app.ui.ios.iosAppear
import com.lormusic.app.ui.ios.iosPressScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lormusic.app.data.KlopySearchHistory
import com.lormusic.app.model.LocalStrings
import com.lormusic.app.model.Song
import com.lormusic.app.ui.components.SongRow
import com.lormusic.app.ui.ios.formatTotalDuration

@Composable
fun SearchScreen(
    songs: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    favoriteIds: Set<String>,
    onPlayQueue: (List<Song>, Int, Boolean) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onSongMoreClick: (Song) -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scheme = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    val recentQueries by KlopySearchHistory.localQueries.collectAsState()
    val awards = com.lormusic.app.Achievements.of(context)
    LaunchedEffect(Unit) { KlopySearchHistory.init(context) }
    LaunchedEffect(query) { if (query.trim().equals("кириешки", true)) awards.award(31) }
    val strings = LocalStrings.current

    val artists = remember(songs) {
        songs.map { it.artist }.filter { it.isNotBlank() }.distinct().take(10)
    }

    val results = remember(query, songs) {
        if (query.isBlank()) {
            songs
        } else {
            val q = query.trim()
            songs.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.artist.contains(q, ignoreCase = true) ||
                    it.album.contains(q, ignoreCase = true) ||
                    it.folderName.contains(q, ignoreCase = true)
            }
        }
    }

    val totalDurationMs = remember(results) { results.sumOf { it.durationMs.coerceAtLeast(0L) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Text(
            text = strings.searchTitle,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = scheme.onBackground,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Spacer(Modifier.height(12.dp))

        // Authentic iOS search bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(scheme.surfaceContainerHigh)
                .border(0.5.dp, scheme.outlineVariant.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Search,
                contentDescription = null,
                tint = scheme.onSurface.copy(alpha = 0.52f),
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
                cursorBrush = SolidColor(scheme.primary),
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
                                text = strings.searchPlaceholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = scheme.onSurface.copy(alpha = 0.45f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                    tint = scheme.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier
                        .size(20.dp)
                        .iosPressScale(0.85f)
                        .clickable { query = "" }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Artist quick filter pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            artists.forEach { artist ->
                val isSelected = query.equals(artist, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) scheme.primary
                            else scheme.surfaceContainerHigh
                        )
                        .iosPressScale(0.95f)
                        .clickable {
                            val next = if (isSelected) "" else artist
                            query = next
                            if (next.isNotBlank()) KlopySearchHistory.recordLocal(context, next)
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = artist,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = if (isSelected) scheme.onPrimary else scheme.onSurface
                    )
                }
            }
        }

        // BitChord-style persistent recent searches (iOS inset-grouped card)
        if (query.isBlank() && recentQueries.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "НЕДАВНИЙ ПОИСК",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Очистить",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary,
                    modifier = Modifier
                        .iosPressScale(0.92f)
                        .clickable { KlopySearchHistory.clearLocal(context) }
                )
            }
            Spacer(Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .iosAppear(0)
                    .clip(RoundedCornerShape(14.dp))
                    .background(scheme.surfaceContainerLow)
                    .border(0.5.dp, scheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            ) {
                val visibleRecent = recentQueries.take(5)
                visibleRecent.forEachIndexed { idx, recent ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .iosPressScale(0.985f)
                            .clickable { query = recent }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.History,
                            contentDescription = null,
                            tint = scheme.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = recent,
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Удалить",
                            tint = scheme.onSurface.copy(alpha = 0.38f),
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
                            color = scheme.onSurface.copy(alpha = 0.1f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (query.isBlank()) strings.allTracksCount.format(results.size) else strings.foundCount.format(results.size),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.weight(1f)
            )
            if (totalDurationMs > 0L) {
                Text(
                    text = formatTotalDuration(totalDurationMs, true),
                    fontSize = 12.sp,
                    color = scheme.onSurface.copy(alpha = 0.48f)
                )
            }
        }

        if (results.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.nothingFoundQuery.format(query),
                    style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 180.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(results, key = { _, s -> s.id }) { index, song ->
                    Box(modifier = Modifier.animateItem()) {
                        SongRow(
                            song = song,
                            isCurrentSong = currentSong?.id == song.id,
                            isPlaying = isPlaying,
                            isFavorite = favoriteIds.contains(song.id),
                            onClick = {
                                if (query.isNotBlank()) {
                                    KlopySearchHistory.recordLocal(context, query)
                                    awards.selectSearchResult(results[index])
                                }
                                onPlayQueue(results, index, false)
                            },
                            onToggleFavorite = { onToggleFavorite(song) },
                            onMoreClick = { onSongMoreClick(song) }
                        )
                    }
                }
            }
        }
    }
}
