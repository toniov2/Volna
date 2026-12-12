package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.DownloadStatus
import com.example.data.model.Playlist
import com.example.data.model.Track
import com.example.data.model.TrackSource

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val artworkResName: String? = null,
    val artworkUrl: String? = null,
    val sourceType: String,
    val streamUri: String? = null,
    val localCachePath: String? = null,
    val downloadStatus: String = DownloadStatus.NOT_DOWNLOADED.name,
    val downloadProgress: Float = 0f,
    val isLiked: Boolean = false,
    val addedAt: Long = System.currentTimeMillis(),
    val lastPlayedAt: Long? = null,
    val playCount: Int = 0,
    val spotifyUri: String? = null,
    val genreTag: String = "Атмосфера",
    val audioFormat: String = "WAV",
    val bitrateKbps: Int = 352,
    val sampleRateHz: Int = 22050,
    val lyrics: String? = null
) {
    fun toDomain(): Track = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        durationMs = durationMs,
        artworkResName = artworkResName,
        artworkUrl = artworkUrl,
        sourceType = runCatching { TrackSource.valueOf(sourceType) }.getOrDefault(TrackSource.BUNDLED),
        streamUri = streamUri,
        localCachePath = localCachePath,
        downloadStatus = runCatching { DownloadStatus.valueOf(downloadStatus) }.getOrDefault(DownloadStatus.NOT_DOWNLOADED),
        downloadProgress = downloadProgress,
        isLiked = isLiked,
        addedAt = addedAt,
        lastPlayedAt = lastPlayedAt,
        playCount = playCount,
        spotifyUri = spotifyUri,
        genreTag = genreTag,
        audioFormat = audioFormat,
        bitrateKbps = bitrateKbps,
        sampleRateHz = sampleRateHz,
        lyrics = lyrics
    )

    companion object {
        fun fromDomain(track: Track): TrackEntity = TrackEntity(
            id = track.id,
            title = track.title,
            artist = track.artist,
            album = track.album,
            durationMs = track.durationMs,
            artworkResName = track.artworkResName,
            artworkUrl = track.artworkUrl,
            sourceType = track.sourceType.name,
            streamUri = track.streamUri,
            localCachePath = track.localCachePath,
            downloadStatus = track.downloadStatus.name,
            downloadProgress = track.downloadProgress,
            isLiked = track.isLiked,
            addedAt = track.addedAt,
            lastPlayedAt = track.lastPlayedAt,
            playCount = track.playCount,
            spotifyUri = track.spotifyUri,
            genreTag = track.genreTag,
            audioFormat = track.audioFormat,
            bitrateKbps = track.bitrateKbps,
            sampleRateHz = track.sampleRateHz,
            lyrics = track.lyrics
        )
    }
}

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val artworkResName: String? = null,
    val artworkUrl: String? = null,
    val isSpotifySynced: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain(trackCount: Int = 0): Playlist = Playlist(
        id = id,
        name = name,
        description = description,
        artworkResName = artworkResName,
        artworkUrl = artworkUrl,
        isSpotifySynced = isSpotifySynced,
        trackCount = trackCount,
        createdAt = createdAt
    )
}

@Entity(
    tableName = "playlist_track_cross_ref",
    primaryKeys = ["playlistId", "trackId"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TrackEntity::class,
            parentColumns = ["id"],
            childColumns = ["trackId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("trackId")]
)
data class PlaylistTrackCrossRef(
    val playlistId: String,
    val trackId: String,
    val position: Int = 0
)

@Entity(
    tableName = "listening_logs",
    indices = [Index("year"), Index("trackId")]
)
data class ListeningLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackId: String,
    val trackTitle: String,
    val artist: String,
    val genreTag: String,
    val audioFormat: String,
    val artworkResName: String? = null,
    val artworkUrl: String? = null,
    val listenedMs: Long,
    val timestampMs: Long,
    val year: Int,
    val month: Int,
    val hourOfDay: Int
)


@Entity(
    tableName = "listening_logs",
    indices = [Index("year"), Index("trackId")]
)
data class ListeningLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackId: String,
    val trackTitle: String,
    val artist: String,
    val genreTag: String,
    val audioFormat: String,
    val artworkResName: String? = null,
    val artworkUrl: String? = null,
    val listenedMs: Long,
    val timestampMs: Long,
    val year: Int,
    val month: Int,
    val hourOfDay: Int
)

