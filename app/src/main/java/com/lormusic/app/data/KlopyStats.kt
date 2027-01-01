/*
 * Inspired by BitChord 1.12 ListeningStats.kt & ListeningRecorder.kt (GPL-3.0).
 */
package com.lormusic.app.data

import android.content.Context
import android.os.SystemClock
import com.lormusic.app.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.min

enum class StatsPeriod {
    MONTH, YEAR, ALL_TIME
}

data class StatsTrackRow(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumArtUri: String?,
    val uri: String,
    val durationMs: Long,
    val listenedMs: Long,
    val plays: Int,
    val isRemoteYt: Boolean,
    val isRemoteSc: Boolean,
) {
    fun toSong(): Song = Song(
        id = id,
        title = title,
        artist = artist,
        album = album,
        durationMs = durationMs,
        uri = uri,
        coverColorSeed = id.hashCode(),
        albumArtUri = albumArtUri,
        isLocal = !isRemoteYt && !isRemoteSc,
        isRemoteYt = isRemoteYt,
        isRemoteSc = isRemoteSc,
    )
}

data class StatsArtistRow(
    val name: String,
    val listenedMs: Long,
    val plays: Int,
    val sampleArtUri: String?,
)

data class StatsDayPoint(
    val dayKey: String,
    val label: String,
    val listenedMs: Long,
)

data class KlopyStatsSummary(
    val totalMs: Long = 0L,
    val totalPlays: Int = 0,
    val uniqueTracks: Int = 0,
    val uniqueArtists: Int = 0,
    val activeDays: Int = 0,
    val currentStreakDays: Int = 0,
    val peakHour: Int? = null,
    val topTracks: List<StatsTrackRow> = emptyList(),
    val topArtists: List<StatsArtistRow> = emptyList(),
    val last7Days: List<StatsDayPoint> = emptyList(),
    val hourlyMs: LongArray = LongArray(24),
)

/**
 * On-device listening statistics stored as one compact JSON bucket per month.
 * Uses wall-clock `elapsedRealtime()` deltas while playing so pausing or seeking never inflates counts.
 */
object KlopyStats {
    private const val DIR_NAME = "klopy_stats"
    private const val MAX_STEP_MS = 3_000L
    private const val PLAY_FLOOR_MS = 30_000L
    private const val PLAY_CEILING_MS = 4 * 60_000L
    private const val FLUSH_EVERY_SAMPLES = 15

    private class TrackAgg(
        val id: String,
        var title: String,
        var artist: String,
        var album: String,
        var albumArtUri: String?,
        var uri: String,
        var durationMs: Long,
        var isRemoteYt: Boolean,
        var isRemoteSc: Boolean,
        var ms: Long = 0L,
        var plays: Int = 0,
        var lastAt: Long = 0L,
    )

    private class MonthBucket(
        val monthKey: String,
        val tracks: MutableMap<String, TrackAgg> = mutableMapOf(),
        val days: MutableMap<String, Long> = mutableMapOf(),
        val hours: LongArray = LongArray(24),
    )

    private val lock = Any()
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writeLock = Mutex()

    @Volatile
    private var dir: File? = null
    private var openBucket: MonthBucket? = null
    private var dirty = false

    private var currentTrackId: String? = null
    private var lastSampleElapsed: Long = 0L
    private var playedThisTrackMs: Long = 0L
    private var playCountedForTrack = false
    private var samplesSinceFlush = 0

    private val _version = MutableStateFlow(0L)
    val version: StateFlow<Long> = _version.asStateFlow()

    fun init(context: Context) {
        if (dir != null) return
        val f = File(context.applicationContext.filesDir, DIR_NAME)
        dir = f
        ioScope.launch {
            synchronized(lock) {
                f.mkdirs()
                bucketFor(currentMonthKey())
            }
        }
    }

    @Synchronized
    fun onSample(song: Song, durationMs: Long) {
        if (dir == null || song.id.isBlank()) return
        val nowElapsed = SystemClock.elapsedRealtime()
        if (song.id != currentTrackId) {
            currentTrackId = song.id
            lastSampleElapsed = nowElapsed
            playedThisTrackMs = 0L
            playCountedForTrack = false
            return
        }
        val step = (nowElapsed - lastSampleElapsed).coerceIn(0L, MAX_STEP_MS)
        lastSampleElapsed = nowElapsed
        if (step <= 0L) return
        playedThisTrackMs += step

        val length = durationMs.takeIf { it > 0L } ?: song.durationMs
        val threshold = if (length > 0L) {
            min(length / 2L, PLAY_CEILING_MS).coerceAtLeast(PLAY_FLOOR_MS)
        } else {
            PLAY_FLOOR_MS
        }
        val countsAsPlay = !playCountedForTrack && playedThisTrackMs >= threshold
        if (countsAsPlay) playCountedForTrack = true

        record(song, durationMs, step, countsAsPlay)
        samplesSinceFlush++
        if (samplesSinceFlush >= FLUSH_EVERY_SAMPLES || countsAsPlay) {
            samplesSinceFlush = 0
            flush()
        }
    }

    @Synchronized
    fun onStopped() {
        currentTrackId = null
        lastSampleElapsed = 0L
        playedThisTrackMs = 0L
        playCountedForTrack = false
        samplesSinceFlush = 0
        flush()
    }

    private fun record(song: Song, realDurationMs: Long, playedMs: Long, countsAsPlay: Boolean) {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val monthKey = monthKeyOf(cal)
        val dayKey = dayKeyOf(cal)
        val hour = cal.get(Calendar.HOUR_OF_DAY).coerceIn(0, 23)

        synchronized(lock) {
            val bucket = bucketFor(monthKey)
            val agg = bucket.tracks.getOrPut(song.id) {
                TrackAgg(
                    id = song.id,
                    title = song.title,
                    artist = song.artist,
                    album = song.album,
                    albumArtUri = song.albumArtUri,
                    uri = song.uri,
                    durationMs = realDurationMs.takeIf { it > 0L } ?: song.durationMs,
                    isRemoteYt = song.isRemoteYt || song.id.startsWith("yt_"),
                    isRemoteSc = song.isRemoteSc || song.id.startsWith("sc_"),
                )
            }
            if (agg.albumArtUri.isNullOrBlank() && !song.albumArtUri.isNullOrBlank()) {
                agg.albumArtUri = song.albumArtUri
            }
            if (agg.durationMs <= 0L && realDurationMs > 0L) {
                agg.durationMs = realDurationMs
            }
            agg.title = song.title.ifBlank { agg.title }
            agg.artist = song.artist.ifBlank { agg.artist }
            agg.ms += playedMs
            agg.lastAt = now
            if (countsAsPlay) agg.plays++

            bucket.days[dayKey] = (bucket.days[dayKey] ?: 0L) + playedMs
            bucket.hours[hour] += playedMs
            dirty = true
        }
    }

    fun flush() {
        val snapshot: Pair<String, String>? = synchronized(lock) {
            val b = openBucket ?: return
            if (!dirty) return
            dirty = false
            b.monthKey to serialize(b)
        }
        if (snapshot == null) return
        val folder = dir ?: return
        ioScope.launch {
            writeLock.withLock {
                runCatching {
                    folder.mkdirs()
                    val tmp = File(folder, "${snapshot.first}.json.tmp")
                    val target = File(folder, "${snapshot.first}.json")
                    tmp.writeText(snapshot.second)
                    if (!tmp.renameTo(target)) {
                        target.writeText(snapshot.second)
                        tmp.delete()
                    }
                    _version.value = _version.value + 1L
                }
            }
        }
    }

    suspend fun loadSummary(period: StatsPeriod): KlopyStatsSummary = withContext(Dispatchers.IO) {
        flushNow()
        val folder = dir ?: return@withContext KlopyStatsSummary()
        if (!folder.exists()) return@withContext KlopyStatsSummary()

        val cal = Calendar.getInstance()
        val curMonth = monthKeyOf(cal)
        val curYear = curMonth.substring(0, 4)

        val buckets = synchronized(lock) {
            val files = folder.listFiles { f -> f.isFile && f.name.endsWith(".json") }.orEmpty()
            files.mapNotNull { file ->
                val mKey = file.nameWithoutExtension
                val keep = when (period) {
                    StatsPeriod.MONTH -> mKey == curMonth
                    StatsPeriod.YEAR -> mKey.startsWith(curYear)
                    StatsPeriod.ALL_TIME -> true
                }
                if (!keep) null
                else if (openBucket?.monthKey == mKey) cloneBucket(openBucket!!)
                else readBucket(mKey, file)
            }.let { list ->
                val open = openBucket
                if (open != null && list.none { it.monthKey == open.monthKey }) {
                    val keepOpen = when (period) {
                        StatsPeriod.MONTH -> open.monthKey == curMonth
                        StatsPeriod.YEAR -> open.monthKey.startsWith(curYear)
                        StatsPeriod.ALL_TIME -> true
                    }
                    if (keepOpen) list + cloneBucket(open) else list
                } else list
            }
        }

        val mergedTracks = mutableMapOf<String, TrackAgg>()
        val mergedDays = mutableMapOf<String, Long>()
        val mergedHours = LongArray(24)

        for (b in buckets) {
            for ((id, t) in b.tracks) {
                val existing = mergedTracks[id]
                if (existing == null) {
                    mergedTracks[id] = TrackAgg(
                        id = t.id, title = t.title, artist = t.artist, album = t.album,
                        albumArtUri = t.albumArtUri, uri = t.uri, durationMs = t.durationMs,
                        isRemoteYt = t.isRemoteYt, isRemoteSc = t.isRemoteSc,
                        ms = t.ms, plays = t.plays, lastAt = t.lastAt
                    )
                } else {
                    existing.ms += t.ms
                    existing.plays += t.plays
                    if (t.lastAt > existing.lastAt) {
                        existing.title = t.title
                        existing.artist = t.artist
                        existing.album = t.album
                        existing.lastAt = t.lastAt
                    }
                    if (existing.albumArtUri.isNullOrBlank()) existing.albumArtUri = t.albumArtUri
                }
            }
            for ((day, ms) in b.days) {
                mergedDays[day] = (mergedDays[day] ?: 0L) + ms
            }
            for (h in 0..23) mergedHours[h] += b.hours[h]
        }

        val totalMs = mergedTracks.values.sumOf { it.ms }
        val totalPlays = mergedTracks.values.sumOf { it.plays }

        val artistsMap = mutableMapOf<String, Triple<Long, Int, String?>>()
        mergedTracks.values.forEach { t ->
            val key = t.artist.split(",", "&", "feat.", "Feat.", "×")
                .firstOrNull()?.trim().orEmpty().ifBlank { t.artist.ifBlank { "Неизвестный" } }
            val cur = artistsMap[key]
            artistsMap[key] = if (cur == null) {
                Triple(t.ms, t.plays, t.albumArtUri)
            } else {
                Triple(cur.first + t.ms, cur.second + t.plays, cur.third ?: t.albumArtUri)
            }
        }

        val topTracks = mergedTracks.values
            .sortedWith(compareByDescending<TrackAgg> { it.ms }.thenByDescending { it.plays })
            .take(25)
            .map {
                StatsTrackRow(
                    id = it.id, title = it.title, artist = it.artist, album = it.album,
                    albumArtUri = it.albumArtUri, uri = it.uri, durationMs = it.durationMs,
                    listenedMs = it.ms, plays = it.plays,
                    isRemoteYt = it.isRemoteYt, isRemoteSc = it.isRemoteSc
                )
            }

        val topArtists = artistsMap.entries
            .sortedWith(compareByDescending<Map.Entry<String, Triple<Long, Int, String?>>> { it.value.first })
            .take(15)
            .map { (name, triple) ->
                StatsArtistRow(name = name, listenedMs = triple.first, plays = triple.second, sampleArtUri = triple.third)
            }

        val dayLabelFmt = SimpleDateFormat("EE", Locale("ru"))
        val last7 = buildList {
            for (offset in 6 downTo 0) {
                val c = Calendar.getInstance()
                c.add(Calendar.DAY_OF_YEAR, -offset)
                val key = dayKeyOf(c)
                val lbl = dayLabelFmt.format(c.time).replaceFirstChar { it.uppercase() }.take(2)
                add(StatsDayPoint(key, lbl, mergedDays[key] ?: 0L))
            }
        }

        // Current streak (consecutive days up to today or yesterday with > 0ms listened)
        var streak = 0
        val sc = Calendar.getInstance()
        val todayKey = dayKeyOf(sc)
        if ((mergedDays[todayKey] ?: 0L) <= 0L) {
            sc.add(Calendar.DAY_OF_YEAR, -1)
        }
        while ((mergedDays[dayKeyOf(sc)] ?: 0L) > 0L && streak < 3660) {
            streak++
            sc.add(Calendar.DAY_OF_YEAR, -1)
        }

        val peakHour = mergedHours.indices.maxByOrNull { mergedHours[it] }?.takeIf { mergedHours[it] > 0L }

        KlopyStatsSummary(
            totalMs = totalMs,
            totalPlays = totalPlays,
            uniqueTracks = mergedTracks.size,
            uniqueArtists = artistsMap.size,
            activeDays = mergedDays.count { it.value > 0L },
            currentStreakDays = streak,
            peakHour = peakHour,
            topTracks = topTracks,
            topArtists = topArtists,
            last7Days = last7,
            hourlyMs = mergedHours,
        )
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        val folder = dir ?: return@withContext
        synchronized(lock) {
            openBucket = null
            dirty = false
        }
        writeLock.withLock {
            folder.listFiles()?.forEach { runCatching { it.delete() } }
            _version.value = _version.value + 1L
        }
    }

    suspend fun exportSummaryText(period: StatsPeriod): String {
        val s = loadSummary(period)
        val periodName = when (period) {
            StatsPeriod.MONTH -> "за этот месяц"
            StatsPeriod.YEAR -> "за этот год"
            StatsPeriod.ALL_TIME -> "за всё время"
        }
        val sb = StringBuilder()
        sb.appendLine("Klopy Replay ($periodName)")
        sb.appendLine("Время: ${formatStatsDuration(s.totalMs)}")
        sb.appendLine("Прослушиваний: ${s.totalPlays} • Треков: ${s.uniqueTracks} • Артистов: ${s.uniqueArtists}")
        if (s.currentStreakDays > 0) sb.appendLine("Серия: ${s.currentStreakDays} дн. подряд")
        s.peakHour?.let { sb.appendLine("Пиковый час: ${"%02d:00".format(it)}") }
        if (s.topArtists.isNotEmpty()) {
            sb.appendLine("\nТоп артистов:")
            s.topArtists.take(5).forEachIndexed { idx, a ->
                sb.appendLine("${idx + 1}. ${a.name} — ${formatStatsDuration(a.listenedMs)}")
            }
        }
        if (s.topTracks.isNotEmpty()) {
            sb.appendLine("\nТоп треков:")
            s.topTracks.take(5).forEachIndexed { idx, t ->
                sb.appendLine("${idx + 1}. ${t.artist} — ${t.title} (${formatStatsDuration(t.listenedMs)})")
            }
        }
        return sb.toString().trim()
    }

    fun formatStatsDuration(ms: Long): String {
        val totalMin = (ms / 60_000L).coerceAtLeast(0L)
        val h = totalMin / 60L
        val m = totalMin % 60L
        return when {
            h > 0L -> "$h ч $m мин"
            m > 0L -> "$m мин"
            else -> "${(ms / 1000L).coerceAtLeast(0L)} сек"
        }
    }

    private suspend fun flushNow() {
        val snapshot: Pair<String, String>? = synchronized(lock) {
            val b = openBucket ?: return@synchronized null
            if (!dirty) return@synchronized null
            dirty = false
            b.monthKey to serialize(b)
        }
        val folder = dir ?: return
        if (snapshot == null) return
        writeLock.withLock {
            runCatching {
                folder.mkdirs()
                File(folder, "${snapshot.first}.json").writeText(snapshot.second)
            }
        }
    }

    private fun bucketFor(monthKey: String): MonthBucket {
        val cur = openBucket
        if (cur != null && cur.monthKey == monthKey) return cur
        if (cur != null && dirty) flush()
        val folder = dir
        val loaded = if (folder != null) {
            val f = File(folder, "$monthKey.json")
            if (f.exists()) readBucket(monthKey, f) else null
        } else null
        return (loaded ?: MonthBucket(monthKey)).also { openBucket = it }
    }

    private fun cloneBucket(b: MonthBucket): MonthBucket = MonthBucket(
        monthKey = b.monthKey,
        tracks = b.tracks.mapValuesTo(mutableMapOf()) { (_, t) ->
            TrackAgg(
                id = t.id, title = t.title, artist = t.artist, album = t.album,
                albumArtUri = t.albumArtUri, uri = t.uri, durationMs = t.durationMs,
                isRemoteYt = t.isRemoteYt, isRemoteSc = t.isRemoteSc,
                ms = t.ms, plays = t.plays, lastAt = t.lastAt
            )
        },
        days = HashMap(b.days),
        hours = b.hours.copyOf()
    )

    private fun serialize(b: MonthBucket): String {
        val root = JSONObject()
        val tracksArr = JSONArray()
        b.tracks.values.forEach { t ->
            tracksArr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("title", t.title)
                    .put("artist", t.artist)
                    .put("album", t.album)
                    .put("art", t.albumArtUri ?: "")
                    .put("uri", t.uri)
                    .put("dur", t.durationMs)
                    .put("yt", t.isRemoteYt)
                    .put("sc", t.isRemoteSc)
                    .put("ms", t.ms)
                    .put("plays", t.plays)
                    .put("last", t.lastAt)
            )
        }
        root.put("tracks", tracksArr)
        val daysObj = JSONObject()
        b.days.forEach { (k, v) -> daysObj.put(k, v) }
        root.put("days", daysObj)
        val hoursArr = JSONArray()
        b.hours.forEach { hoursArr.put(it) }
        root.put("hours", hoursArr)
        return root.toString()
    }

    private fun readBucket(monthKey: String, file: File): MonthBucket? = runCatching {
        val root = JSONObject(file.readText())
        val b = MonthBucket(monthKey)
        val tracksArr = root.optJSONArray("tracks") ?: JSONArray()
        for (i in 0 until tracksArr.length()) {
            val o = tracksArr.optJSONObject(i) ?: continue
            val id = o.optString("id")
            if (id.isBlank()) continue
            b.tracks[id] = TrackAgg(
                id = id,
                title = o.optString("title"),
                artist = o.optString("artist"),
                album = o.optString("album"),
                albumArtUri = o.optString("art").takeIf { it.isNotBlank() },
                uri = o.optString("uri"),
                durationMs = o.optLong("dur", 0L),
                isRemoteYt = o.optBoolean("yt", false),
                isRemoteSc = o.optBoolean("sc", false),
                ms = o.optLong("ms", 0L),
                plays = o.optInt("plays", 0),
                lastAt = o.optLong("last", 0L),
            )
        }
        val daysObj = root.optJSONObject("days")
        if (daysObj != null) {
            val keys = daysObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                b.days[k] = daysObj.optLong(k, 0L)
            }
        }
        val hoursArr = root.optJSONArray("hours")
        if (hoursArr != null) {
            for (h in 0 until min(24, hoursArr.length())) {
                b.hours[h] = hoursArr.optLong(h, 0L)
            }
        }
        b
    }.getOrNull()

    private fun currentMonthKey(): String = monthKeyOf(Calendar.getInstance())
    private fun monthKeyOf(c: Calendar): String =
        "${c.get(Calendar.YEAR)}-${"%02d".format(c.get(Calendar.MONTH) + 1)}"
    private fun dayKeyOf(c: Calendar): String =
        "${c.get(Calendar.YEAR)}-${"%02d".format(c.get(Calendar.MONTH) + 1)}-${"%02d".format(c.get(Calendar.DAY_OF_MONTH))}"
}
