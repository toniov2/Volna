package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import com.example.BuildConfig
import com.example.data.local.BundledAudioSeeder
import com.example.data.local.ListeningLogEntity
import com.example.data.local.LocalAudioImporter
import com.example.data.local.MusicDao
import com.example.data.local.OfflineAudioDownloader
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistTrackCrossRef
import com.example.data.local.PrefsDataStore
import com.example.data.local.TrackEntity
import com.example.data.local.VolnaDatabase
import com.example.data.model.DownloadStatus
import com.example.data.model.GenreCategory
import com.example.data.model.Playlist
import com.example.data.model.SpotifyAuthState
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.data.remote.LrclibLyricsFetcher
import com.example.data.remote.SpotifyAuthApi
import com.example.data.remote.SpotifyPkceHelper
import com.example.data.remote.SpotifyTrackDto
import com.example.data.remote.SpotifyWebApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

class MusicRepository private constructor(appContext: Context) {

    private val context: Context = appContext.applicationContext
    private val backupJson by lazy {
        kotlinx.serialization.json.Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }
    }
    private val database by lazy { VolnaDatabase.getInstance(context) }
    private val dao: MusicDao by lazy { database.musicDao() }
    val prefs by lazy { PrefsDataStore(context) }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            })
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val spotifyAuthApi: SpotifyAuthApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://accounts.spotify.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SpotifyAuthApi::class.java)
    }

    private val spotifyWebApi: SpotifyWebApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.spotify.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SpotifyWebApi::class.java)
    }

    private val seeder by lazy { BundledAudioSeeder(context, dao) }
    private val localImporter by lazy { LocalAudioImporter(context) }
    private val downloader by lazy { OfflineAudioDownloader(context, okHttpClient, dao) }
    private val lrclibFetcher by lazy { LrclibLyricsFetcher(okHttpClient) }

    val allTracksFlow: Flow<List<Track>> by lazy {
        dao.observeAllTracks().map { list -> list.map { it.toDomain() } }
    }
    val downloadedTracksFlow: Flow<List<Track>> by lazy {
        dao.observeDownloadedTracks().map { list -> list.map { it.toDomain() } }
    }
    val likedTracksFlow: Flow<List<Track>> by lazy {
        dao.observeLikedTracks().map { list -> list.map { it.toDomain() } }
    }
    val recentTracksFlow: Flow<List<Track>> by lazy {
        dao.observeRecentTracks().map { list -> list.map { it.toDomain() } }
    }
    val mostPlayedTracksFlow: Flow<List<Track>> by lazy {
        dao.observeMostPlayedTracks().map { list -> list.map { it.toDomain() } }
    }
    val authStateFlow: Flow<SpotifyAuthState> by lazy { prefs.authStateFlow }
    val settingsFlow: Flow<com.example.data.local.VolnaSettingsState> by lazy { prefs.settingsFlow }
    val offlineOnlyFlow: Flow<Boolean> by lazy { prefs.offlineOnlyFlow }
    val darkThemePrefFlow: Flow<String> by lazy { prefs.darkThemePrefFlow }
    val dynamicColorPrefFlow: Flow<Boolean> by lazy { prefs.dynamicColorPrefFlow }

    val playlistsFlow: Flow<List<Playlist>> by lazy {
        combine(
            dao.observePlaylists(),
            dao.observeAllPlaylistCounts()
        ) { playlists, counts ->
            val countMap = counts.associate { it.playlistId to it.count }
            playlists.map { it.toDomain(trackCount = countMap[it.id] ?: 0) }
        }
    }

    val genreCategories: List<GenreCategory> = listOf(
        GenreCategory("g_ambient", "Эмбиент", "Эмбиент", 0),
        GenreCategory("g_lofi", "Lo-Fi и Чилл", "Lo-Fi", 1),
        GenreCategory("g_synth", "Синтвейв", "Синтвейв", 2),
        GenreCategory("g_acoustic", "Акустика", "Акустика", 3),
        GenreCategory("g_electro", "Электроника", "Электроника", 0),
        GenreCategory("g_flac", "FLAC и Lossless", "FLAC", 1)
    )

    suspend fun ensureSeeded() {
        val settings = prefs.settingsFlow.first()
        if (!settings.hideBundledDemoTracks) {
            seeder.seedIfEmpty()
        }
    }

    suspend fun purgeBundledDemoTracks(): Int = withContext(Dispatchers.IO) {
        val bundledDir = File(context.filesDir, "bundled_audio")
        val count = bundledDir.listFiles()?.size ?: 0
        bundledDir.deleteRecursively()
        dao.deleteBundledTracks()
        dao.deleteBundledPlaylists()
        count
    }

    suspend fun deleteTrack(trackId: String) = withContext(Dispatchers.IO) {
        val track = dao.getTrackById(trackId)
        if (track != null && track.sourceType == TrackSource.SPOTIFY.name && !track.localCachePath.isNullOrBlank()) {
            runCatching { File(track.localCachePath).delete() }
        }
        dao.deleteTrackCompletely(trackId)
    }

    fun observeTracksForPlaylist(playlistId: String): Flow<List<Track>> =
        dao.observeTracksForPlaylist(playlistId).map { list -> list.map { it.toDomain() } }

    fun searchLocalTracks(query: String): Flow<List<Track>> =
        dao.searchTracks(query).map { list -> list.map { it.toDomain() } }

    suspend fun toggleLike(trackId: String, currentlyLiked: Boolean) {
        dao.setLiked(trackId, !currentlyLiked)
    }

    suspend fun markTrackPlayed(trackId: String) {
        dao.markPlayed(trackId, System.currentTimeMillis())
    }

    suspend fun recordListeningSegment(track: Track, listenedMs: Long) {
        if (listenedMs <= 0L) return
        prefs.addListeningTimeMs(listenedMs)
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        dao.insertListeningLog(
            ListeningLogEntity(
                trackId = track.id,
                trackTitle = track.title,
                artist = track.artist,
                genreTag = track.genreTag,
                audioFormat = track.audioFormat,
                artworkResName = track.artworkResName,
                artworkUrl = track.artworkUrl,
                listenedMs = listenedMs,
                timestampMs = now,
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                hourOfDay = cal.get(Calendar.HOUR_OF_DAY)
            )
        )
    }

    fun observeListeningLogsForYear(year: Int): Flow<List<ListeningLogEntity>> =
        dao.observeListeningLogsForYear(year)

    suspend fun updateTrackLyrics(trackId: String, lyrics: String?) {
        dao.updateLyrics(trackId, lyrics?.trim()?.takeIf { it.isNotBlank() })
    }

    suspend fun fetchAndSaveOnlineLyrics(track: Track): String? = withContext(Dispatchers.IO) {
        val found = lrclibFetcher.fetchLyrics(
            title = track.title,
            artist = track.artist,
            album = track.album,
            durationMs = track.durationMs
        )
        if (!found.isNullOrBlank()) {
            dao.updateLyrics(track.id, found)
            found
        } else {
            null
        }
    }

    suspend fun updateTrackMetadata(
        trackId: String,
        title: String,
        artist: String,
        album: String,
        genreTag: String,
        artworkUrl: String?
    ) = withContext(Dispatchers.IO) {
        dao.updateTrackMetadata(
            trackId = trackId,
            title = title.trim().ifBlank { "Без названия" },
            artist = artist.trim().ifBlank { "Неизвестный" },
            album = album.trim().ifBlank { "Локальный альбом" },
            genreTag = genreTag.trim().ifBlank { "Музыка" },
            artworkUrl = artworkUrl
        )
    }

    suspend fun updateTracksBatchMetadata(
        trackIds: List<String>,
        artist: String?,
        album: String?,
        genreTag: String?,
        artworkUrl: String?
    ) = withContext(Dispatchers.IO) {
        if (trackIds.isEmpty()) return@withContext
        dao.updateTracksBatchMetadata(
            trackIds = trackIds,
            artist = artist,
            album = album,
            genreTag = genreTag,
            artworkUrl = artworkUrl
        )
    }

    suspend fun copyCoverArtFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val coversDir = File(context.filesDir, "custom_covers").apply { mkdirs() }
            val dest = File(coversDir, "cover_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            if (dest.exists() && dest.length() > 0L) Uri.fromFile(dest).toString() else null
        }.getOrNull()
    }

    suspend fun copyProfileAvatarFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val avatarDir = File(context.filesDir, "profile_avatar").apply { mkdirs() }
            avatarDir.listFiles()?.forEach { runCatching { it.delete() } }
            val dest = File(avatarDir, "avatar_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            if (dest.exists() && dest.length() > 0L) Uri.fromFile(dest).toString() else null
        }.getOrNull()
    }

    suspend fun deleteCustomAvatarFiles() = withContext(Dispatchers.IO) {
        runCatching {
            File(context.filesDir, "profile_avatar").deleteRecursively()
        }
    }

    suspend fun setLikedBatch(trackIds: List<String>, liked: Boolean) {
        if (trackIds.isEmpty()) return
        dao.setLikedBatch(trackIds, liked)
    }

    suspend fun deleteTracksBatch(trackIds: List<String>) = withContext(Dispatchers.IO) {
        if (trackIds.isEmpty()) return@withContext
        dao.deleteTracksBatch(trackIds)
    }

    suspend fun importLocalAudioFiles(uris: List<Uri>): Int {
        if (uris.isEmpty()) return 0
        val entities = localImporter.importAudioUris(uris)
        if (entities.isNotEmpty()) {
            entities.chunked(150).forEach { batch -> dao.upsertTracks(batch) }
        }
        return entities.size
    }

    suspend fun importAudioFolder(treeUri: Uri): Int {
        prefs.addWatchedFolderUri(treeUri.toString())
        val settings = prefs.settingsFlow.first()
        val existing = dao.getExistingLocalStreamUris().toHashSet()
        val entities = localImporter.importAudioFolder(
            treeUri = treeUri,
            existingUris = existing,
            excludedFolderHints = settings.excludedFolderHints,
            scanLrcSidecars = settings.autoScanLrcEnabled
        )
        if (entities.isNotEmpty()) {
            entities.chunked(150).forEach { batch -> dao.upsertTracks(batch) }
        }
        return entities.size
    }

    suspend fun scanDeviceMediaStore(): Int = withContext(Dispatchers.IO) {
        val settings = prefs.settingsFlow.first()
        val existing = dao.getExistingLocalStreamUris().toHashSet()
        val minDurationMs = if (settings.hideShortTracksEnabled) {
            settings.minTrackDurationSec.coerceAtLeast(1) * 1000L
        } else {
            5_000L
        }
        val entities = localImporter.scanDeviceMediaStore(
            existingUris = existing,
            excludedFolderHints = settings.excludedFolderHints,
            minDurationMs = minDurationMs
        )
        if (entities.isNotEmpty()) {
            entities.chunked(150).forEach { batch -> dao.upsertTracks(batch) }
        }
        entities.size
    }

    suspend fun rescanWatchedFolders(): Int = withContext(Dispatchers.IO) {
        val settings = prefs.settingsFlow.first()
        if (settings.watchedFolderUris.isEmpty()) return@withContext 0
        val existing = dao.getExistingLocalStreamUris().toHashSet()
        var totalAdded = 0
        for (uriStr in settings.watchedFolderUris) {
            val treeUri = runCatching { uriStr.toUri() }.getOrNull() ?: continue
            val added = runCatching {
                localImporter.importAudioFolder(
                    treeUri = treeUri,
                    existingUris = existing,
                    excludedFolderHints = settings.excludedFolderHints,
                    scanLrcSidecars = settings.autoScanLrcEnabled
                )
            }.getOrDefault(emptyList())
            if (added.isNotEmpty()) {
                added.chunked(150).forEach { batch -> dao.upsertTracks(batch) }
                added.forEach { it.streamUri?.let(existing::add) }
                totalAdded += added.size
            }
        }
        totalAdded
    }

    suspend fun rescanAllLrcAndMetadata(): Pair<Int, Int> = withContext(Dispatchers.IO) {
        val settings = prefs.settingsFlow.first()
        val addedTracks = rescanWatchedFolders()
        var updatedLyrics = 0
        if (settings.autoScanLrcEnabled && settings.watchedFolderUris.isNotEmpty()) {
            val localTracks = dao.observeAllTracks().first()
                .filter { it.sourceType == TrackSource.LOCAL_FILE.name && it.lyrics.isNullOrBlank() }
            for (track in localTracks) {
                val foundLrc = localImporter.findSidecarLrcForTrack(settings.watchedFolderUris, track)
                if (!foundLrc.isNullOrBlank()) {
                    dao.updateLyrics(track.id, foundLrc)
                    updatedLyrics++
                }
            }
        }
        addedTracks to updatedLyrics
    }

    suspend fun rebuildLocalDatabaseIndex(): Int = withContext(Dispatchers.IO) {
        val existingLocal = dao.observeAllTracks().first()
            .filter { it.sourceType == TrackSource.LOCAL_FILE.name }
        val staleIds = existingLocal.filter { track ->
            val raw = track.streamUri ?: return@filter false
            if (!raw.startsWith("content://")) return@filter false
            runCatching {
                context.contentResolver.openFileDescriptor(raw.toUri(), "r")?.close()
                false
            }.getOrDefault(true)
        }.map { it.id }
        if (staleIds.isNotEmpty()) {
            dao.deleteTracksBatch(staleIds)
        }
        rescanWatchedFolders()
        staleIds.size
    }

    suspend fun createPlaylist(name: String, description: String, initialTrackIds: List<String> = emptyList()): String {
        val id = "pl_user_${UUID.randomUUID()}"
        val entity = PlaylistEntity(
            id = id,
            name = name.trim(),
            description = description.trim().ifBlank { "Пользовательский плейлист" },
            artworkResName = "img_cover_midnight_1796959185385",
            isSpotifySynced = false
        )
        dao.insertPlaylistWithTracks(entity, initialTrackIds)
        return id
    }

    suspend fun updatePlaylistDetails(playlistId: String, name: String, description: String) {
        dao.updatePlaylistDetails(
            playlistId = playlistId,
            name = name.trim().ifBlank { "Плейлист" },
            description = description.trim()
        )
    }

    suspend fun addTrackToPlaylist(playlistId: String, trackId: String) {
        dao.insertPlaylistTrackCrossRef(
            PlaylistTrackCrossRef(playlistId = playlistId, trackId = trackId, position = (System.currentTimeMillis() % 100000).toInt())
        )
    }

    suspend fun addTracksToPlaylist(playlistId: String, trackIds: List<String>) {
        if (trackIds.isEmpty()) return
        val base = (System.currentTimeMillis() % 100000).toInt()
        val refs = trackIds.mapIndexed { idx, id ->
            PlaylistTrackCrossRef(playlistId = playlistId, trackId = id, position = base + idx)
        }
        dao.insertPlaylistTrackCrossRefs(refs)
    }

    suspend fun reorderPlaylistTracks(playlistId: String, orderedTrackIds: List<String>) {
        dao.replacePlaylistTrackOrder(playlistId, orderedTrackIds)
    }

    suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        dao.removeTrackFromPlaylist(playlistId, trackId)
    }

    suspend fun deletePlaylist(playlistId: String) {
        dao.deletePlaylist(playlistId)
    }

    suspend fun exportBackupToUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val tracks = dao.observeAllTracks().first()
            val playlists = dao.observePlaylists().first()
            val settings = prefs.settingsFlow.first()
            val plRecords = playlists.map { pl ->
                val plTracks = dao.observeTracksForPlaylist(pl.id).first()
                BackupPlaylistRecord(
                    id = pl.id,
                    name = pl.name,
                    description = pl.description,
                    trackIds = plTracks.map { it.id }
                )
            }
            val payload = VolnaBackupPayload(
                likedTrackIds = tracks.filter { it.isLiked }.map { it.id },
                lyricsByTrackId = tracks.mapNotNull { t -> t.lyrics?.let { t.id to it } }.toMap(),
                playlists = plRecords,
                stereoBalance = settings.stereoBalance,
                monoAudio = settings.monoAudioEnabled,
                normalizeAudio = settings.normalizeVolumeEnabled,
                skipSilence = settings.skipSilenceEnabled,
                language = settings.languagePref
            )
            val json = backupJson.encodeToString(
                VolnaBackupPayload.serializer(),
                payload
            )
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            }
            true
        }.getOrDefault(false)
    }

    suspend fun importBackupFromUri(uri: Uri): Int = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use {
                it.readBytes().toString(Charsets.UTF_8)
            } ?: return@runCatching 0
            val payload = backupJson.decodeFromString(
                VolnaBackupPayload.serializer(),
                raw
            )
            val existingIds = dao.getAllTrackIds().toHashSet()
            var restoredCount = 0
            val validLiked = payload.likedTrackIds.filter { it in existingIds }
            if (validLiked.isNotEmpty()) {
                dao.setLikedBatch(validLiked, true)
                restoredCount += validLiked.size
            }
            payload.lyricsByTrackId.forEach { (id, lyr) ->
                if (id in existingIds) {
                    dao.updateLyrics(id, lyr)
                }
            }
            payload.playlists.forEach { pl ->
                val validTrackIds = pl.trackIds.filter { it in existingIds }
                val entity = PlaylistEntity(
                    id = if (pl.id.startsWith("pl_user_")) pl.id else "pl_user_${UUID.randomUUID()}",
                    name = pl.name,
                    description = pl.description,
                    artworkResName = "img_cover_midnight_1796959185385",
                    isSpotifySynced = false
                )
                dao.insertPlaylistWithTracks(entity, validTrackIds)
                restoredCount++
            }
            prefs.setStereoBalance(payload.stereoBalance)
            prefs.setMonoAudioEnabled(payload.monoAudio)
            prefs.setNormalizeVolumeEnabled(payload.normalizeAudio)
            prefs.setSkipSilenceEnabled(payload.skipSilence)
            prefs.setLanguagePref(payload.language)
            restoredCount
        }.getOrDefault(0)
    }

    suspend fun downloadTrackOffline(trackId: String): Boolean = downloader.downloadTrack(trackId)

    suspend fun downloadPlaylistOffline(playlistId: String): Int {
        val tracks = dao.observeTracksForPlaylist(playlistId).first()
        var downloaded = 0
        for (t in tracks) {
            if (downloader.downloadTrack(t.id)) downloaded++
        }
        return downloaded
    }

    suspend fun removeOfflineCopy(trackId: String) = downloader.removeOfflineCopy(trackId)

    private fun directoryBytes(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    suspend fun getOfflineStorageBytes(): Long = withContext(Dispatchers.IO) {
        directoryBytes(File(context.filesDir, "bundled_audio")) +
            directoryBytes(File(context.filesDir, "offline_audio"))
    }

    suspend fun getStorageBreakdown(): StorageBreakdown = withContext(Dispatchers.IO) {
        val bundled = directoryBytes(File(context.filesDir, "bundled_audio"))
        val offlineDir = File(context.filesDir, "offline_audio")
        val offline = directoryBytes(offlineDir)
        val offlineCount = offlineDir.listFiles()?.count { it.isFile } ?: 0
        val coilCache = directoryBytes(File(context.cacheDir, "coil_cache")) +
            directoryBytes(File(context.filesDir, "custom_covers"))
        val dbFile = context.getDatabasePath("volna_music.db")
        val dbWal = File(dbFile.path + "-wal")
        val dbShm = File(dbFile.path + "-shm")
        val dbBytes = (if (dbFile.exists()) dbFile.length() else 0L) +
            (if (dbWal.exists()) dbWal.length() else 0L) +
            (if (dbShm.exists()) dbShm.length() else 0L)
        StorageBreakdown(
            offlineAudioBytes = offline,
            bundledAudioBytes = bundled,
            coverCacheBytes = coilCache,
            databaseBytes = dbBytes,
            offlineFileCount = offlineCount
        )
    }

    suspend fun clearCoverArtCache(): Long = withContext(Dispatchers.IO) {
        val coilDir = File(context.cacheDir, "coil_cache")
        val freed = directoryBytes(coilDir)
        coilDir.deleteRecursively()
        freed
    }

    suspend fun clearDownloadedSpotifyCache(): Int = withContext(Dispatchers.IO) {
        val offlineDir = File(context.filesDir, "offline_audio")
        val count = offlineDir.listFiles()?.size ?: 0
        offlineDir.deleteRecursively()
        val all = dao.observeAllTracks().first()
        all.filter { it.sourceType == TrackSource.SPOTIFY.name && it.downloadStatus == DownloadStatus.DOWNLOADED.name }
            .forEach { dao.updateDownloadState(it.id, DownloadStatus.NOT_DOWNLOADED.name, 0f, null) }
        count
    }

    suspend fun startSpotifyLogin(forceDialog: Boolean = false): Result<Uri> {
        val verifier = SpotifyPkceHelper.generateCodeVerifier()
        val state = SpotifyPkceHelper.generateState()
        val clientId = prefs.getEffectiveSpotifyClientId()
        val uri = SpotifyPkceHelper.buildAuthorizeUri(
            verifier = verifier,
            state = state,
            clientIdOverride = clientId,
            showDialog = forceDialog
        ) ?: return Result.failure(IllegalStateException("Укажите SPOTIFY_CLIENT_ID"))
        prefs.savePkcePending(verifier, state)
        return Result.success(uri)
    }

    suspend fun handleSpotifyCallback(callbackUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        val error = callbackUri.getQueryParameter("error")
        if (!error.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("Ошибка авторизации Spotify: $error"))
        }
        val code = callbackUri.getQueryParameter("code")
            ?: return@withContext Result.failure(IllegalStateException("Код авторизации не получен"))
        val returnedState = callbackUri.getQueryParameter("state")
        val (verifier, expectedState) = prefs.getPkcePending()
        if (verifier.isNullOrBlank() || expectedState.isNullOrBlank() || returnedState != expectedState) {
            return@withContext Result.failure(IllegalStateException("Некорректный state OAuth-сессии"))
        }
        return@withContext try {
            val clientId = prefs.getEffectiveSpotifyClientId()
            val tokenRes = spotifyAuthApi.exchangeCode(
                clientId = clientId,
                code = code,
                redirectUri = SpotifyPkceHelper.REDIRECT_URI,
                codeVerifier = verifier
            )
            prefs.saveTokens(tokenRes.accessToken, tokenRes.refreshToken, tokenRes.expiresIn)
            val syncResult = syncSpotifyLibrary()
            if (syncResult.isSuccess) {
                Result.success("Spotify подключён (треков: ${syncResult.getOrDefault(0)})")
            } else {
                Result.failure(
                    IllegalStateException(
                        syncResult.exceptionOrNull()?.message
                            ?: "Spotify подключён, но синхронизация завершилась с ошибкой",
                        syncResult.exceptionOrNull()
                    )
                )
            }
        } catch (e: HttpException) {
            val lang = prefs.settingsFlow.first().languagePref
            val isEn = lang == "en" || (lang != "ru" && Locale.getDefault().language == "en")
            val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
            Result.failure(IllegalStateException(classifySpotifyHttpError(e.code(), body, isEn), e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun getValidBearerToken(): String? {
        val token = prefs.getAccessToken() ?: return null
        val expiresAt = prefs.getExpiresAtMs()
        if (System.currentTimeMillis() < expiresAt - 60_000L) {
            return "Bearer $token"
        }
        val refresh = prefs.getRefreshToken() ?: return "Bearer $token"
        return try {
            val clientId = prefs.getEffectiveSpotifyClientId()
            val refreshed = spotifyAuthApi.refreshToken(
                clientId = clientId,
                refreshToken = refresh
            )
            prefs.saveTokens(refreshed.accessToken, refreshed.refreshToken ?: refresh, refreshed.expiresIn)
            "Bearer ${refreshed.accessToken}"
        } catch (_: Exception) {
            "Bearer $token"
        }
    }

    suspend fun syncSpotifyLibrary(): Result<Int> = withContext(Dispatchers.IO) {
        val bearer = getValidBearerToken()
            ?: return@withContext Result.failure(IllegalStateException("Нет активного токена Spotify"))
        return@withContext try {
            val langPref = prefs.settingsFlow.first().languagePref
            val isEn = langPref == "en" || (langPref != "ru" && Locale.getDefault().language == "en")
            var firstHttpError: HttpException? = null
            var firstHttpBody: String? = null

            fun recordHttpFailure(err: Throwable) {
                if (err is HttpException && firstHttpError == null) {
                    firstHttpError = err
                    firstHttpBody = runCatching { err.response()?.errorBody()?.string() }.getOrNull()
                }
            }

            val profileRes = runCatching { spotifyWebApi.getCurrentUser(bearer) }
            profileRes.onSuccess { user ->
                prefs.saveUserProfile(
                    name = user.displayName ?: user.id,
                    email = user.email,
                    avatarUrl = user.images.firstOrNull()?.url
                )
            }.onFailure { recordHttpFailure(it) }

            var syncedTracksCount = 0
            val savedRes = runCatching { spotifyWebApi.getSavedTracks(bearer) }
            savedRes.onSuccess { saved ->
                val savedEntities = saved.items.mapNotNull {
                    it.resolvedTrack()?.toTrackEntity(isLiked = true)
                }
                if (savedEntities.isNotEmpty()) {
                    savedEntities.chunked(150).forEach { batch -> dao.upsertTracks(batch) }
                    syncedTracksCount += savedEntities.size
                }
            }.onFailure { recordHttpFailure(it) }

            val playlistsRes = runCatching { spotifyWebApi.getUserPlaylists(bearer) }
            playlistsRes.onFailure { recordHttpFailure(it) }

            val playlistItems = playlistsRes.getOrNull()?.items.orEmpty()
            for (pl in playlistItems) {
                val itemsRes = runCatching { spotifyWebApi.getPlaylistItems(bearer, pl.id) }
                    .recoverCatching { err ->
                        if (err is HttpException && err.code() in setOf(400, 404, 405)) {
                            spotifyWebApi.getPlaylistTracks(bearer, pl.id)
                        } else {
                            throw err
                        }
                    }
                itemsRes.onFailure { recordHttpFailure(it) }

                val trackEntities = itemsRes.getOrNull()?.items.orEmpty()
                    .mapNotNull { it.resolvedTrack()?.toTrackEntity(isLiked = false) }
                if (trackEntities.isNotEmpty()) {
                    trackEntities.chunked(150).forEach { batch -> dao.upsertTracks(batch) }
                    syncedTracksCount += trackEntities.size
                }
                val plEntity = PlaylistEntity(
                    id = "sp_pl_${pl.id}",
                    name = pl.name.ifBlank { "Spotify Playlist" },
                    description = pl.description?.takeIf { it.isNotBlank() } ?: "Плейлист из Spotify",
                    artworkUrl = pl.images.firstOrNull()?.url,
                    isSpotifySynced = true
                )
                dao.insertPlaylistWithTracks(plEntity, trackEntities.map { it.id })
            }

            val err = firstHttpError
            val allCoreFailed = profileRes.isFailure && savedRes.isFailure && playlistsRes.isFailure
            if (err != null && (allCoreFailed || (syncedTracksCount == 0 && playlistItems.isEmpty() && (err.code() == 401 || err.code() == 403)))) {
                return@withContext Result.failure(
                    IllegalStateException(classifySpotifyHttpError(err.code(), firstHttpBody, isEn), err)
                )
            }
            Result.success(syncedTracksCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchSpotifyTracks(query: String): Result<List<Track>> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext Result.success(emptyList())
        val bearer = getValidBearerToken()
            ?: return@withContext Result.success(emptyList())
        return@withContext try {
            val response = spotifyWebApi.searchTracks(bearer, query)
            val entities = response.tracks?.items.orEmpty().map { it.toTrackEntity(isLiked = false) }
            if (entities.isNotEmpty()) {
                dao.upsertTracks(entities)
            }
            Result.success(entities.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun disconnectSpotify() {
        prefs.clearAuth()
    }

    private fun SpotifyTrackDto.toTrackEntity(isLiked: Boolean): TrackEntity {
        val artistNames = artists.joinToString(", ") { it.name }.ifBlank { "Неизвестный артист" }
        return TrackEntity(
            id = "sp_$id",
            title = name,
            artist = artistNames,
            album = album?.name ?: "Spotify",
            durationMs = durationMs,
            artworkResName = "img_cover_midnight_1796959185385",
            artworkUrl = album?.images?.firstOrNull()?.url,
            sourceType = TrackSource.SPOTIFY.name,
            streamUri = previewUrl,
            localCachePath = null,
            downloadStatus = DownloadStatus.NOT_DOWNLOADED.name,
            downloadProgress = 0f,
            isLiked = isLiked,
            addedAt = System.currentTimeMillis(),
            spotifyUri = uri,
            genreTag = "Spotify",
            audioFormat = "MP3",
            bitrateKbps = 128,
            sampleRateHz = 44100,
            lyrics = null
        )
    }

    companion object {
        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var INSTANCE: MusicRepository? = null

        fun getInstance(context: Context): MusicRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: MusicRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}

@Serializable
data class BackupPlaylistRecord(
    val id: String,
    val name: String,
    val description: String,
    val trackIds: List<String>
)

@Serializable
data class VolnaBackupPayload(
    val version: Int = 1,
    val likedTrackIds: List<String> = emptyList(),
    val lyricsByTrackId: Map<String, String> = emptyMap(),
    val playlists: List<BackupPlaylistRecord> = emptyList(),
    val stereoBalance: Float = 0f,
    val monoAudio: Boolean = false,
    val normalizeAudio: Boolean = false,
    val skipSilence: Boolean = false,
    val language: String = "ru"
)

data class StorageBreakdown(
    val offlineAudioBytes: Long = 0L,
    val bundledAudioBytes: Long = 0L,
    val coverCacheBytes: Long = 0L,
    val databaseBytes: Long = 0L,
    val offlineFileCount: Int = 0
) {
    val totalBytes: Long
        get() = offlineAudioBytes + bundledAudioBytes + coverCacheBytes + databaseBytes
}

internal fun classifySpotifyHttpError(code: Int, errorBody: String?, isEnglish: Boolean): String {
    val bodyLower = errorBody.orEmpty().lowercase(Locale.ROOT)
    val isDevModeAllowlist = code == 403 && (
        bodyLower.contains("not registered") ||
            bodyLower.contains("developer") ||
            bodyLower.contains("allowlist") ||
            bodyLower.contains("whitelist") ||
            bodyLower.contains("dashboard") ||
            bodyLower.contains("quota") ||
            bodyLower.isBlank()
        )
    val isScopeIssue = bodyLower.contains("insufficient client scope") || bodyLower.contains("scope")
    return when {
        isDevModeAllowlist -> if (isEnglish) {
            "Spotify HTTP 403: Add your Spotify account email under Developer Dashboard → Settings → User Management, then reconnect."
        } else {
            "Spotify 403: добавьте ваш email Spotify в Developer Dashboard → Settings → User Management (режим разработки) и войдите заново."
        }
        code == 403 && isScopeIssue -> if (isEnglish) {
            "Spotify HTTP 403: Missing library permissions. Please disconnect and sign in again to approve scopes."
        } else {
            "Spotify 403: не хватает прав доступа к медиатеке. Отключите аккаунт и войдите заново."
        }
        code == 403 -> if (isEnglish) {
            "Spotify HTTP 403 Forbidden. Check your app mode & User Management allowlist in Spotify Dashboard."
        } else {
            "Spotify 403: доступ отклонён. Проверьте настройки приложения и User Management в Spotify Dashboard."
        }
        code == 401 -> if (isEnglish) {
            "Spotify session expired (401). Please sign in again."
        } else {
            "Сессия Spotify истекла (401). Пожалуйста, войдите заново."
        }
        else -> if (isEnglish) {
            "Spotify sync error (HTTP $code)"
        } else {
            "Ошибка синхронизации Spotify (HTTP $code)"
        }
    }
}

