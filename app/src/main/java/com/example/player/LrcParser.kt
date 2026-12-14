package com.example.player

import androidx.compose.runtime.Immutable

@Immutable
data class LrcLine(
    val timestampMs: Long,
    val text: String,
    val hasTimestamp: Boolean = true
)

@Immutable
data class ParsedLrc(
    val lines: List<LrcLine>,
    val title: String? = null,
    val artist: String? = null,
    val album: String? = null,
    val isSynced: Boolean
) {
    fun findActiveLineIndex(positionMs: Long): Int {
        if (!isSynced || lines.isEmpty()) return -1
        var active = -1
        for (i in lines.indices) {
            val line = lines[i]
            if (line.hasTimestamp && line.timestampMs <= positionMs) {
                active = i
            } else if (line.hasTimestamp && line.timestampMs > positionMs) {
                break
            }
        }
        return active
    }
}

object LrcParser {

    private val TIME_TAG_REGEX = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")
    private val META_TAG_REGEX = Regex("""^\[([a-zA-Z]+):(.*)]$""")

    fun parse(raw: String?): ParsedLrc {
        if (raw.isNullOrBlank()) {
            return ParsedLrc(lines = emptyList(), isSynced = false)
        }

        var title: String? = null
        var artist: String? = null
        var album: String? = null
        var offsetMs = 0L

        val timedLines = mutableListOf<LrcLine>()
        val plainLines = mutableListOf<LrcLine>()

        val rawLines = raw.replace("\r\n", "\n").replace('\r', '\n').split('\n')
        for (rawLine in rawLines) {
            val line = rawLine.trim()
            if (line.isBlank()) continue

            val timeMatches = TIME_TAG_REGEX.findAll(line).toList()
            if (timeMatches.isNotEmpty()) {
                val cleanText = TIME_TAG_REGEX.replace(line, "").trim()
                val textOut = if (cleanText.isBlank()) "♪" else cleanText
                for (m in timeMatches) {
                    val minutes = m.groupValues[1].toLongOrNull() ?: 0L
                    val seconds = m.groupValues[2].toLongOrNull() ?: 0L
                    val fracStr = m.groupValues[3]
                    val millis = when (fracStr.length) {
                        0 -> 0L
                        1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
                        2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
                        else -> (fracStr.take(3).toLongOrNull() ?: 0L)
                    }
                    val totalMs = (minutes * 60_000L + seconds * 1000L + millis + offsetMs).coerceAtLeast(0L)
                    timedLines.add(LrcLine(timestampMs = totalMs, text = textOut, hasTimestamp = true))
                }
            } else {
                val metaMatch = META_TAG_REGEX.matchEntire(line)
                if (metaMatch != null) {
                    val tag = metaMatch.groupValues[1].lowercase()
                    val value = metaMatch.groupValues[2].trim()
                    when (tag) {
                        "ti" -> if (value.isNotBlank()) title = value
                        "ar" -> if (value.isNotBlank()) artist = value
                        "al" -> if (value.isNotBlank()) album = value
                        "offset" -> offsetMs = value.toLongOrNull() ?: 0L
                        else -> Unit
                    }
                } else {
                    plainLines.add(LrcLine(timestampMs = 0L, text = line, hasTimestamp = false))
                }
            }
        }

        return if (timedLines.isNotEmpty()) {
            val sorted = timedLines.sortedBy { it.timestampMs }
            ParsedLrc(
                lines = sorted,
                title = title,
                artist = artist,
                album = album,
                isSynced = true
            )
        } else {
            ParsedLrc(
                lines = plainLines,
                title = title,
                artist = artist,
                album = album,
                isSynced = false
            )
        }
    }

    fun formatTimestamp(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        val cs = ((ms % 1000L) / 10L).coerceIn(0L, 99L)
        return "%02d:%02d.%02d".format(mins, secs, cs)
    }
}
