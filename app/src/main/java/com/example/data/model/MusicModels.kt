package com.example.data.model

import androidx.compose.runtime.Immutable

enum class TrackSource {
    BUNDLED,
    LOCAL_FILE,
    SPOTIFY
}

enum class DownloadStatus {
    NOT_DOWNLOADED,
    DOWNLOADING,
    DOWNLOADED,
    FAILED
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class LibraryFilter {
    ALL,
    OFFLINE,
    LOCAL,
    SPOTIFY
}

enum class LibrarySortMode {
    DATE_ADDED,
    TITLE,
    ARTIST,
    DURATION,
    MOST_PLAYED,
    FORMAT_HIRES
}

enum class SmartMixType {
    RECENTLY_ADDED,
    FORGOTTEN_GEMS,
    HIRES_LOSSLESS,
    LIKED_FAVORITES,
    NIGHT_CHILL
}

@Immutable
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val artworkResName: String? = null,
    val artworkUrl: String? = null,
    val sourceType: TrackSource,
    val streamUri: String? = null,
    val localCachePath: String? = null,
    val downloadStatus: DownloadStatus = DownloadStatus.NOT_DOWNLOADED,
    val downloadProgress: Float = 0f,
    val isLiked: Boolean = false,
    val addedAt: Long = 0L,
    val lastPlayedAt: Long? = null,
    val playCount: Int = 0,
    val spotifyUri: String? = null,
    val genreTag: String = "Атмосфера",
    val audioFormat: String = "WAV",
    val bitrateKbps: Int = 352,
    val sampleRateHz: Int = 22050,
    val lyrics: String? = null
) {
    val isPlayableOffline: Boolean
        get() = downloadStatus == DownloadStatus.DOWNLOADED && !localCachePath.isNullOrBlank()

    val formatLabel: String
        get() = if (bitrateKbps > 0) "$audioFormat • $bitrateKbps kbps" else audioFormat
}

@Immutable
data class Playlist(
    val id: String,
    val name: String,
    val description: String,
    val artworkResName: String? = null,
    val artworkUrl: String? = null,
    val isSpotifySynced: Boolean = false,
    val trackCount: Int = 0,
    val createdAt: Long = 0L
)

@Immutable
data class TrackBookmark(
    val id: String,
    val trackId: String,
    val positionMs: Long,
    val label: String
)

@Immutable
data class AlbumGroup(
    val title: String,
    val artist: String,
    val artworkResName: String?,
    val artworkUrl: String?,
    val tracks: List<Track>
)

@Immutable
data class ArtistGroup(
    val name: String,
    val artworkResName: String?,
    val artworkUrl: String?,
    val tracks: List<Track>
)

@Immutable
data class FolderGroup(
    val name: String,
    val pathHint: String,
    val tracks: List<Track>
)

@Immutable
data class SpotifyAuthState(
    val isConnected: Boolean = false,
    val userDisplayName: String? = null,
    val userEmail: String? = null,
    val userAvatarUrl: String? = null,
    val expiresAtEpochMs: Long = 0L,
    val isClientIdConfigured: Boolean = false
)

@Immutable
data class GenreCategory(
    val id: String,
    val title: String,
    val query: String,
    val accentIndex: Int
)

@Immutable
data class PlaybackProgress(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

@Immutable
data class PlaybackUiState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val currentQueueIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val playbackSpeed: Float = 1.0f,
    val audioPitch: Float = 1.0f,
    val skipSilenceEnabled: Boolean = false,
    val isOfflineOnlyMode: Boolean = false,
    val sleepTimerRemainingSec: Int? = null,
    val abLoopStartMs: Long? = null,
    val abLoopEndMs: Long? = null,
    val crossfadeSec: Int = 0,
    val drivingModeEnabled: Boolean = false
)
