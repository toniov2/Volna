package com.example.data.model

import androidx.compose.runtime.Immutable
import com.example.data.local.ListeningLogEntity
import java.util.Calendar
import kotlin.math.roundToInt

@Immutable
data class WrappedTrackStat(
    val trackId: String,
    val title: String,
    val artist: String,
    val audioFormat: String,
    val artworkResName: String?,
    val artworkUrl: String?,
    val totalMs: Long,
    val playCount: Int
)

@Immutable
data class WrappedArtistStat(
    val artist: String,
    val totalMs: Long,
    val playCount: Int,
    val artworkResName: String?,
    val artworkUrl: String?
)

@Immutable
data class WrappedGenreStat(
    val genre: String,
    val totalMs: Long,
    val sharePercent: Int
)

@Immutable
data class VolnaWrappedSummary(
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val isDecemberSeason: Boolean = Calendar.getInstance().get(Calendar.MONTH) == Calendar.DECEMBER,
    val totalListeningMs: Long = 0L,
    val totalMinutes: Int = 0,
    val totalPlays: Int = 0,
    val uniqueTracksCount: Int = 0,
    val uniqueArtistsCount: Int = 0,
    val topArtist: WrappedArtistStat? = null,
    val topTracks: List<WrappedTrackStat> = emptyList(),
    val topGenres: List<WrappedGenreStat> = emptyList(),
    val topFormat: String = "FLAC",
    val losslessPercent: Int = 0,
    val peakMonth: Int = 12,
    val peakHour: Int = 21,
    val listeningPersonaKey: String = "meloman",
    val hasActivity: Boolean = false
)

fun buildWrappedSummary(
    year: Int,
    currentMonthZeroBased: Int,
    logs: List<ListeningLogEntity>,
    tracks: List<Track>,
    fallbackTotalListeningMs: Long
): VolnaWrappedSummary {
    val isDecember = currentMonthZeroBased == Calendar.DECEMBER
    val catalogById = tracks.associateBy { it.id }

    // Aggregate from granular session logs first; enrich / backfill with track playCounts so users
    // who listened prior to v4 migration still see an accurate Wrapped story.
    val logTotalMs = logs.sumOf { it.listenedMs.coerceAtLeast(0L) }
    val effectiveTotalMs = maxOf(logTotalMs, fallbackTotalListeningMs)

    val playedTracksFallback = tracks.filter { it.playCount > 0 }
    val trackPlayCountsFromLogs = logs
        .groupBy { it.trackId }
        .mapValues { (_, entries) ->
            val approxFromMs = entries.sumOf { it.listenedMs } / 60_000L
            maxOf(entries.size, approxFromMs.toInt())
        }

    val mergedTrackStats = mutableMapOf<String, WrappedTrackStat>()
    logs.groupBy { it.trackId }.forEach { (trackId, entries) ->
        val latest = entries.first()
        val catalog = catalogById[trackId]
        val totalMs = entries.sumOf { it.listenedMs.coerceAtLeast(0L) }
        val plays = maxOf(catalog?.playCount ?: 0, trackPlayCountsFromLogs[trackId] ?: 1)
        mergedTrackStats[trackId] = WrappedTrackStat(
            trackId = trackId,
            title = catalog?.title ?: latest.trackTitle,
            artist = catalog?.artist ?: latest.artist,
            audioFormat = catalog?.audioFormat ?: latest.audioFormat,
            artworkResName = catalog?.artworkResName ?: latest.artworkResName,
            artworkUrl = catalog?.artworkUrl ?: latest.artworkUrl,
            totalMs = totalMs,
            playCount = plays
        )
    }

    playedTracksFallback.forEach { t ->
        val existing = mergedTrackStats[t.id]
        val estMs = if (t.durationMs > 0L) t.durationMs * t.playCount else t.playCount * 180_000L
        if (existing == null) {
            mergedTrackStats[t.id] = WrappedTrackStat(
                trackId = t.id,
                title = t.title,
                artist = t.artist,
                audioFormat = t.audioFormat,
                artworkResName = t.artworkResName,
                artworkUrl = t.artworkUrl,
                totalMs = estMs,
                playCount = t.playCount
            )
        } else if (existing.totalMs < estMs / 2L) {
            mergedTrackStats[t.id] = existing.copy(
                totalMs = maxOf(existing.totalMs, estMs),
                playCount = maxOf(existing.playCount, t.playCount)
            )
        }
    }

    val sortedTopTracks = mergedTrackStats.values
        .sortedWith(compareByDescending<WrappedTrackStat> { it.totalMs }.thenByDescending { it.playCount })
        .take(5)

    // Artists
    val artistStats = mergedTrackStats.values
        .groupBy { it.artist.ifBlank { "Unknown" } }
        .map { (artist, list) ->
            val lead = list.maxByOrNull { it.totalMs } ?: list.first()
            WrappedArtistStat(
                artist = artist,
                totalMs = list.sumOf { it.totalMs },
                playCount = list.sumOf { it.playCount },
                artworkResName = lead.artworkResName,
                artworkUrl = lead.artworkUrl
            )
        }
        .sortedWith(compareByDescending<WrappedArtistStat> { it.totalMs }.thenByDescending { it.playCount })

    // Genres
    val genreTotals = mutableMapOf<String, Long>()
    if (logs.isNotEmpty()) {
        logs.forEach { log ->
            val g = log.genreTag.ifBlank { "Музыка" }
            genreTotals[g] = (genreTotals[g] ?: 0L) + log.listenedMs.coerceAtLeast(1_000L)
        }
    } else {
        playedTracksFallback.forEach { t ->
            val g = t.genreTag.ifBlank { "Музыка" }
            val weight = (t.durationMs.takeIf { it > 0L } ?: 180_000L) * t.playCount
            genreTotals[g] = (genreTotals[g] ?: 0L) + weight
        }
    }
    val genreSum = genreTotals.values.sum().coerceAtLeast(1L)
    val topGenres = genreTotals.entries
        .sortedByDescending { it.value }
        .take(4)
        .map { (genre, ms) ->
            WrappedGenreStat(
                genre = genre,
                totalMs = ms,
                sharePercent = ((ms * 100f) / genreSum).roundToInt().coerceIn(1, 100)
            )
        }

    // Formats & Lossless share
    val losslessSet = setOf("FLAC", "WAV", "ALAC", "OPUS")
    val formatMs = mutableMapOf<String, Long>()
    if (logs.isNotEmpty()) {
        logs.forEach { log ->
            val fmt = log.audioFormat.uppercase().ifBlank { "AUDIO" }
            formatMs[fmt] = (formatMs[fmt] ?: 0L) + log.listenedMs.coerceAtLeast(1_000L)
        }
    } else {
        val pool = playedTracksFallback.ifEmpty { tracks }
        pool.forEach { t ->
            val fmt = t.audioFormat.uppercase().ifBlank { "AUDIO" }
            val weight = maxOf(1, t.playCount) * 60_000L
            formatMs[fmt] = (formatMs[fmt] ?: 0L) + weight
        }
    }
    val totalFmtWeight = formatMs.values.sum().coerceAtLeast(1L)
    val losslessWeight = formatMs.filterKeys { it in losslessSet }.values.sum()
    val losslessPct = ((losslessWeight * 100f) / totalFmtWeight).roundToInt().coerceIn(0, 100)
    val topFormat = formatMs.maxByOrNull { it.value }?.key ?: "FLAC"

    // Peak month & hour
    val peakMonth = logs.groupingBy { it.month.coerceIn(1, 12) }
        .fold(0L) { acc, log -> acc + log.listenedMs }
        .maxByOrNull { it.value }?.key
        ?: (currentMonthZeroBased + 1)

    val peakHour = logs.groupingBy { it.hourOfDay.coerceIn(0, 23) }
        .fold(0L) { acc, log -> acc + log.listenedMs }
        .maxByOrNull { it.value }?.key
        ?: 21

    val totalPlays = maxOf(
        tracks.sumOf { it.playCount },
        mergedTrackStats.values.sumOf { it.playCount }
    )
    val computedTotalMs = maxOf(effectiveTotalMs, mergedTrackStats.values.sumOf { it.totalMs })
    val totalMinutes = (computedTotalMs / 60_000L).toInt()

    val personaKey = when {
        peakHour in 22..23 || peakHour in 0..4 -> "night_owl"
        losslessPct >= 65 -> "audiophile"
        peakHour in 5..11 -> "morning_wave"
        else -> "meloman"
    }

    val hasActivity = computedTotalMs > 0L || totalPlays > 0 || sortedTopTracks.isNotEmpty()

    return VolnaWrappedSummary(
        year = year,
        isDecemberSeason = isDecember,
        totalListeningMs = computedTotalMs,
        totalMinutes = totalMinutes,
        totalPlays = totalPlays,
        uniqueTracksCount = mergedTrackStats.size,
        uniqueArtistsCount = artistStats.size,
        topArtist = artistStats.firstOrNull(),
        topTracks = sortedTopTracks,
        topGenres = topGenres,
        topFormat = topFormat,
        losslessPercent = losslessPct,
        peakMonth = peakMonth,
        peakHour = peakHour,
        listeningPersonaKey = personaKey,
        hasActivity = hasActivity
    )
}
