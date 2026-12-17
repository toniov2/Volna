package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlin.math.abs

@Serializable
data class LrclibEntry(
    val id: Long = 0L,
    val trackName: String? = null,
    val artistName: String? = null,
    val albumName: String? = null,
    val duration: Double? = null,
    val instrumental: Boolean = false,
    val plainLyrics: String? = null,
    val syncedLyrics: String? = null
)

object LrclibParser {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val placeholderArtists = setOf(
        "неизвестный",
        "неизвестный артист",
        "unknown",
        "unknown artist",
        "various artists",
        "va",
        "лазурный горизонт",
        "лесной струнный"
    )

    private val placeholderAlbums = setOf(
        "локальный альбом",
        "local album",
        "unknown album",
        "неизвестный альбом",
        "unknown"
    )

    fun cleanTrackTitle(rawTitle: String): String {
        return rawTitle
            .trim()
            .replace(Regex("""\.(mp3|flac|wav|ogg|opus|m4a|aac|alac)$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\[(official\s*(?:video|audio)|lyrics?|audio|hd|hq|\d+kbps)]""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\((official\s*(?:video|audio)|lyric\s*video|lyrics?|audio|hd|hq|\d+kbps)\)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()
    }

    fun isMeaningfulArtist(rawArtist: String?): Boolean {
        val norm = rawArtist?.trim()?.lowercase().orEmpty()
        return norm.isNotBlank() && norm !in placeholderArtists
    }

    fun isMeaningfulAlbum(rawAlbum: String?): Boolean {
        val norm = rawAlbum?.trim()?.lowercase().orEmpty()
        return norm.isNotBlank() && norm !in placeholderAlbums
    }

    fun parseSingle(jsonText: String): LrclibEntry? {
        if (jsonText.isBlank()) return null
        return runCatching {
            json.decodeFromString(LrclibEntry.serializer(), jsonText)
        }.getOrNull()
    }

    fun parseList(jsonText: String): List<LrclibEntry> {
        if (jsonText.isBlank()) return emptyList()
        return runCatching {
            json.decodeFromString(ListSerializer(LrclibEntry.serializer()), jsonText)
        }.getOrDefault(emptyList())
    }

    fun extractBestText(entry: LrclibEntry?): String? {
        if (entry == null || entry.instrumental) return null
        val synced = entry.syncedLyrics?.trim()?.takeIf { it.isNotBlank() }
        if (synced != null) return synced
        return entry.plainLyrics?.trim()?.takeIf { it.isNotBlank() }
    }

    fun pickBestCandidate(
        candidates: List<LrclibEntry>,
        expectedDurationSec: Int? = null
    ): String? {
        if (candidates.isEmpty()) return null
        val scored = candidates
            .asSequence()
            .filter { !it.instrumental }
            .mapNotNull { entry ->
                val text = extractBestText(entry) ?: return@mapNotNull null
                val hasSynced = !entry.syncedLyrics.isNullOrBlank()
                val durationPenalty = if (expectedDurationSec != null && expectedDurationSec > 0 && entry.duration != null) {
                    abs(entry.duration - expectedDurationSec)
                } else {
                    0.0
                }
                Triple(entry, text, (if (hasSynced) 0.0 else 1000.0) + durationPenalty)
            }
            .sortedBy { it.third }
            .firstOrNull()
        return scored?.second
    }
}

class LrclibLyricsFetcher(
    private val okHttpClient: OkHttpClient
) {
    suspend fun fetchLyrics(
        title: String,
        artist: String?,
        album: String?,
        durationMs: Long
    ): String? = withContext(Dispatchers.IO) {
        val cleanTitle = LrclibParser.cleanTrackTitle(title)
        if (cleanTitle.isBlank()) return@withContext null

        val cleanArtist = artist?.trim()?.takeIf { LrclibParser.isMeaningfulArtist(it) }
        val cleanAlbum = album?.trim()?.takeIf { LrclibParser.isMeaningfulAlbum(it) }
        val durationSec = (durationMs / 1000L).toInt().takeIf { it in 10..3600 }

        // 1. Exact lookup when artist is known
        if (cleanArtist != null) {
            val exactUrl = "https://lrclib.net/api/get".toHttpUrl().newBuilder()
                .addQueryParameter("track_name", cleanTitle)
                .addQueryParameter("artist_name", cleanArtist)
                .apply {
                    if (cleanAlbum != null) addQueryParameter("album_name", cleanAlbum)
                    if (durationSec != null) addQueryParameter("duration", durationSec.toString())
                }
                .build()
            executeGet(exactUrl.toString())?.let { body ->
                LrclibParser.extractBestText(LrclibParser.parseSingle(body))?.let { return@withContext it }
            }
        }

        // 2. Search fallback using structured track_name + optional artist_name
        val searchUrl = "https://lrclib.net/api/search".toHttpUrl().newBuilder()
            .addQueryParameter("track_name", cleanTitle)
            .apply {
                if (cleanArtist != null) addQueryParameter("artist_name", cleanArtist)
            }
            .build()
        executeGet(searchUrl.toString())?.let { body ->
            LrclibParser.pickBestCandidate(LrclibParser.parseList(body), durationSec)
                ?.let { return@withContext it }
        }

        // 3. Broad query fallback (combines artist + title if embedded in track filename)
        val combinedQuery = listOfNotNull(cleanArtist, cleanTitle).joinToString(" ").trim()
        val broadUrl = "https://lrclib.net/api/search".toHttpUrl().newBuilder()
            .addQueryParameter("q", combinedQuery)
            .build()
        executeGet(broadUrl.toString())?.let { body ->
            LrclibParser.pickBestCandidate(LrclibParser.parseList(body), durationSec)
                ?.let { return@withContext it }
        }

        null
    }

    private fun executeGet(url: String): String? {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "VolnaMusic/1.0 (https://github.com/volna-music)")
            .get()
            .build()
        return runCatching {
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.body?.string()
            }
        }.getOrNull()
    }
}
