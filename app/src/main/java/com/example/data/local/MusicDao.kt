package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MusicDao {
    @Query("SELECT * FROM tracks ORDER BY addedAt DESC")
    fun observeAllTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE downloadStatus = 'DOWNLOADED' ORDER BY addedAt DESC")
    fun observeDownloadedTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE isLiked = 1 ORDER BY addedAt DESC")
    fun observeLikedTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE lastPlayedAt IS NOT NULL ORDER BY lastPlayedAt DESC LIMIT 12")
    fun observeRecentTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE playCount > 0 ORDER BY playCount DESC, lastPlayedAt DESC LIMIT 10")
    fun observeMostPlayedTracks(): Flow<List<TrackEntity>>

    @Query(
        "SELECT * FROM tracks WHERE title LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%' OR album LIKE '%' || :query || '%' OR genreTag LIKE '%' || :query || '%' OR audioFormat LIKE '%' || :query || '%' ORDER BY addedAt DESC"
    )
    fun searchTracks(query: String): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE id = :id LIMIT 1")
    suspend fun getTrackById(id: String): TrackEntity?

    @Query("SELECT COUNT(*) FROM tracks")
    suspend fun getTrackCount(): Int

    @Query("SELECT id FROM tracks")
    suspend fun getAllTrackIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrack(track: TrackEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTracks(tracks: List<TrackEntity>)

    @Query("UPDATE tracks SET isLiked = :liked WHERE id = :trackId")
    suspend fun setLiked(trackId: String, liked: Boolean)

    @Query("UPDATE tracks SET lastPlayedAt = :timestamp, playCount = playCount + 1 WHERE id = :trackId")
    suspend fun markPlayed(trackId: String, timestamp: Long)

    @Query("UPDATE tracks SET lyrics = :lyrics WHERE id = :trackId")
    suspend fun updateLyrics(trackId: String, lyrics: String?)

    @Query(
        "UPDATE tracks SET title = :title, artist = :artist, album = :album, genreTag = :genreTag, artworkUrl = :artworkUrl WHERE id = :trackId"
    )
    suspend fun updateTrackMetadata(
        trackId: String,
        title: String,
        artist: String,
        album: String,
        genreTag: String,
        artworkUrl: String?
    )

    @Query("UPDATE tracks SET isLiked = :liked WHERE id IN (:trackIds)")
    suspend fun setLikedBatch(trackIds: List<String>, liked: Boolean)

    @Transaction
    suspend fun updateTracksBatchMetadata(
        trackIds: List<String>,
        artist: String?,
        album: String?,
        genreTag: String?,
        artworkUrl: String?
    ) {
        val cleanArtist = artist?.trim()?.takeIf { it.isNotBlank() }
        val cleanAlbum = album?.trim()?.takeIf { it.isNotBlank() }
        val cleanGenre = genreTag?.trim()?.takeIf { it.isNotBlank() }
        val cleanArt = artworkUrl?.trim()?.takeIf { it.isNotBlank() }
        trackIds.forEach { id ->
            val existing = getTrackById(id) ?: return@forEach
            updateTrackMetadata(
                trackId = id,
                title = existing.title,
                artist = cleanArtist ?: existing.artist,
                album = cleanAlbum ?: existing.album,
                genreTag = cleanGenre ?: existing.genreTag,
                artworkUrl = cleanArt ?: existing.artworkUrl
            )
        }
    }

    @Query("UPDATE tracks SET downloadStatus = :status, downloadProgress = :progress, localCachePath = :cachePath WHERE id = :trackId")
    suspend fun updateDownloadState(
        trackId: String,
        status: String,
        progress: Float,
        cachePath: String?
    )

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("UPDATE playlists SET name = :name, description = :description WHERE id = :playlistId")
    suspend fun updatePlaylistDetails(playlistId: String, name: String, description: String)

    @Query("SELECT COUNT(*) FROM playlist_track_cross_ref WHERE playlistId = :playlistId")
    fun observePlaylistTrackCount(playlistId: String): Flow<Int>

    @Query(
        """
        SELECT t.* FROM tracks t
        INNER JOIN playlist_track_cross_ref ref ON t.id = ref.trackId
        WHERE ref.playlistId = :playlistId
        ORDER BY ref.position ASC
        """
    )
    fun observeTracksForPlaylist(playlistId: String): Flow<List<TrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylist(playlist: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylists(playlists: List<PlaylistEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlaylistTrackCrossRef(crossRef: PlaylistTrackCrossRef)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlaylistTrackCrossRefs(crossRefs: List<PlaylistTrackCrossRef>)

    @Query("DELETE FROM playlist_track_cross_ref WHERE playlistId = :playlistId")
    suspend fun clearPlaylistTracks(playlistId: String)

    @Query("DELETE FROM playlist_track_cross_ref WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String)

    @Query("DELETE FROM playlist_track_cross_ref WHERE trackId = :trackId")
    suspend fun deleteTrackRefs(trackId: String)

    @Query("DELETE FROM tracks WHERE id = :trackId")
    suspend fun deleteTrackById(trackId: String)

    @Query("DELETE FROM tracks WHERE sourceType = 'BUNDLED'")
    suspend fun deleteBundledTracks()

    @Query("DELETE FROM playlists WHERE isSpotifySynced = 0 AND id NOT LIKE 'pl_user_%'")
    suspend fun deleteBundledPlaylists()

    @Query("SELECT streamUri FROM tracks WHERE sourceType = 'LOCAL_FILE' AND streamUri IS NOT NULL")
    suspend fun getExistingLocalStreamUris(): List<String>

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: String)

    @Query("SELECT playlistId, COUNT(*) as count FROM playlist_track_cross_ref GROUP BY playlistId")
    fun observeAllPlaylistCounts(): Flow<List<PlaylistCountRow>>

    @Transaction
    suspend fun insertPlaylistWithTracks(playlist: PlaylistEntity, trackIds: List<String>) {
        upsertPlaylist(playlist)
        val refs = trackIds.mapIndexed { index, trackId ->
            PlaylistTrackCrossRef(playlistId = playlist.id, trackId = trackId, position = index)
        }
        insertPlaylistTrackCrossRefs(refs)
    }

    @Transaction
    suspend fun replacePlaylistTrackOrder(playlistId: String, orderedTrackIds: List<String>) {
        clearPlaylistTracks(playlistId)
        val refs = orderedTrackIds.distinct().mapIndexed { index, trackId ->
            PlaylistTrackCrossRef(playlistId = playlistId, trackId = trackId, position = index)
        }
        insertPlaylistTrackCrossRefs(refs)
    }

    @Transaction
    suspend fun deleteTrackCompletely(trackId: String) {
        deleteTrackRefs(trackId)
        deleteTrackById(trackId)
    }

    @Transaction
    suspend fun deleteTracksBatch(trackIds: List<String>) {
        trackIds.forEach { id ->
            deleteTrackRefs(id)
            deleteTrackById(id)
        }
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListeningLog(log: ListeningLogEntity)

    @Query("SELECT * FROM listening_logs WHERE year = :year ORDER BY timestampMs DESC")
    fun observeListeningLogsForYear(year: Int): Flow<List<ListeningLogEntity>>

    @Query("SELECT * FROM listening_logs ORDER BY timestampMs DESC")
    fun observeAllListeningLogs(): Flow<List<ListeningLogEntity>>
}

data class PlaylistCountRow(
    val playlistId: String,
    val count: Int
)
