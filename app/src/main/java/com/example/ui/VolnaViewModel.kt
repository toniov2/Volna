package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MusicRepository
import com.example.data.local.VolnaSettingsState
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.data.model.FolderGroup
import com.example.data.model.GenreCategory
import com.example.data.model.LibraryFilter
import com.example.data.model.LibrarySortMode
import com.example.data.model.PlaybackUiState
import com.example.data.model.Playlist
import com.example.data.model.SmartMixType
import com.example.data.model.SpotifyAuthState
import com.example.data.model.Track
import com.example.data.model.TrackBookmark
import com.example.data.model.TrackSource
import com.example.data.model.VolnaWrappedSummary
import com.example.data.model.buildWrappedSummary
import com.example.data.remote.SpotifyPkceHelper
import com.example.widget.VolnaWidgetUpdater
import com.example.player.AudioEffectsManager
import com.example.player.AudioEffectsState
import com.example.player.AudioMeterSnapshot
import com.example.player.BluetoothAudioDeviceInfo
import com.example.player.BluetoothAudioMonitor
import com.example.player.EqPreset
import com.example.player.PlaybackControllerManager
import com.example.player.VolnaStereoDspProcessor
import com.example.ui.i18n.resolveAppStrings
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Calendar

@OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class VolnaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MusicRepository.getInstance(application)
    private val playerManager = PlaybackControllerManager(application, repository)
    private val safeHandler = CoroutineExceptionHandler { _, _ -> }

    private val _homeFilter = MutableStateFlow(LibraryFilter.ALL)
    val homeFilter: StateFlow<LibraryFilter> = _homeFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchFilter = MutableStateFlow(LibraryFilter.ALL)
    val searchFilter: StateFlow<LibraryFilter> = _searchFilter.asStateFlow()

    private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val _spotifySearchResults = MutableStateFlow<List<Track>>(emptyList())
    private val _isSearchingSpotify = MutableStateFlow(false)
    val isSearchingSpotify: StateFlow<Boolean> = _isSearchingSpotify.asStateFlow()

    private val _isSyncingSpotify = MutableStateFlow(false)
    val isSyncingSpotify: StateFlow<Boolean> = _isSyncingSpotify.asStateFlow()

    private val _offlineStorageBytes = MutableStateFlow(0L)
    val offlineStorageBytes: StateFlow<Long> = _offlineStorageBytes.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    val playbackState: StateFlow<PlaybackUiState> = playerManager.uiState
    val audioEffectsState: StateFlow<AudioEffectsState> = AudioEffectsManager.state
    val audioMeter: StateFlow<AudioMeterSnapshot> = VolnaStereoDspProcessor.meter

    private val bluetoothMonitor = BluetoothAudioMonitor(application) {
        if (settingsState.value.autoPlayOnBluetooth) {
            playerManager.resumeIfHasTrackOrStart(allTracks.value)
        }
    }
    val bluetoothDeviceInfo: StateFlow<BluetoothAudioDeviceInfo> = bluetoothMonitor.state

    val settingsState: StateFlow<VolnaSettingsState> = repository.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        VolnaSettingsState()
    )

    val authState: StateFlow<SpotifyAuthState> = repository.authStateFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        SpotifyAuthState(isClientIdConfigured = repository.prefs.isClientIdConfigured)
    )
    val offlineOnlyMode: StateFlow<Boolean> = repository.offlineOnlyFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        false
    )

    val allTracks: StateFlow<List<Track>> = combine(
        repository.allTracksFlow,
        settingsState
    ) { tracks, settings ->
        applyUserVisibilityFilters(tracks, settings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedTracks: StateFlow<List<Track>> = combine(
        repository.downloadedTracksFlow,
        settingsState
    ) { tracks, settings ->
        applyUserVisibilityFilters(tracks, settings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val likedTracks: StateFlow<List<Track>> = combine(
        repository.likedTracksFlow,
        settingsState
    ) { tracks, settings ->
        applyUserVisibilityFilters(tracks, settings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTracks: StateFlow<List<Track>> = combine(
        repository.recentTracksFlow,
        settingsState
    ) { tracks, settings ->
        applyUserVisibilityFilters(tracks, settings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mostPlayedTracks: StateFlow<List<Track>> = combine(
        repository.mostPlayedTracksFlow,
        settingsState
    ) { tracks, settings ->
        applyUserVisibilityFilters(tracks, settings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<Playlist>> = combine(
        repository.playlistsFlow,
        settingsState
    ) { list, settings ->
        if (settings.hideBundledDemoTracks) {
            list.filter { it.isSpotifySynced || it.id.startsWith("pl_user_") }
        } else {
            list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredHomeTracks: StateFlow<List<Track>> = combine(allTracks, _homeFilter) { tracks, filter ->
        applyFilter(tracks, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchResults: StateFlow<List<Track>> = combine(
        _searchQuery.flatMapLatest { q ->
            if (q.isBlank()) repository.allTracksFlow else repository.searchLocalTracks(q)
        },
        _spotifySearchResults,
        _searchFilter,
        _searchQuery,
        settingsState
    ) { localMatches, spotifyMatches, filter, query, settings ->
        val merged = if (query.isBlank()) {
            localMatches
        } else {
            (localMatches + spotifyMatches).distinctBy { it.id }
        }
        applyFilter(applyUserVisibilityFilters(merged, settings), filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sortedAllTracks: StateFlow<List<Track>> = combine(allTracks, settingsState) { list, settings ->
        applySortMode(list, settings.librarySortMode)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sortedLikedTracks: StateFlow<List<Track>> = combine(likedTracks, settingsState) { list, settings ->
        applySortMode(list, settings.librarySortMode)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sortedDownloadedTracks: StateFlow<List<Track>> = combine(downloadedTracks, settingsState) { list, settings ->
        applySortMode(list, settings.librarySortMode)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val albumGroups: StateFlow<List<AlbumGroup>> = sortedAllTracks.map { list ->
        list.groupBy { it.album.ifBlank { "Singles" } }
            .entries
            .map { (albumTitle, items) ->
                val lead = items.first()
                AlbumGroup(
                    title = albumTitle,
                    artist = lead.artist,
                    artworkResName = lead.artworkResName,
                    artworkUrl = items.firstNotNullOfOrNull { it.artworkUrl },
                    tracks = items
                )
            }
            .sortedBy { it.title.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val artistGroups: StateFlow<List<ArtistGroup>> = sortedAllTracks.map { list ->
        list.groupBy { it.artist.ifBlank { "Unknown" } }
            .entries
            .map { (artistName, items) ->
                ArtistGroup(
                    name = artistName,
                    artworkResName = items.first().artworkResName,
                    artworkUrl = items.firstNotNullOfOrNull { it.artworkUrl },
                    tracks = items
                )
            }
            .sortedBy { it.name.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val folderGroups: StateFlow<List<FolderGroup>> = sortedAllTracks.map { list ->
        list.groupBy { track ->
            val raw = track.localCachePath ?: track.streamUri ?: ""
            when {
                track.sourceType == TrackSource.SPOTIFY -> "Spotify"
                track.sourceType == TrackSource.BUNDLED -> "Volna Collection"
                raw.contains("/") -> raw.substringBeforeLast('/').substringAfterLast('/').ifBlank { "Local" }
                else -> "Local Audio"
            }
        }.entries.map { (folderName, items) ->
            FolderGroup(
                name = folderName,
                pathHint = "${items.size}",
                tracks = items
            )
        }.sortedBy { it.name.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<TrackBookmark>> = repository.prefs.bookmarksFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val genres: List<GenreCategory> = repository.genreCategories

    private val currentYear: Int
        get() = Calendar.getInstance().get(Calendar.YEAR)

    private val currentMonthZeroBased: Int
        get() = Calendar.getInstance().get(Calendar.MONTH)

    val wrappedSummary: StateFlow<VolnaWrappedSummary> = combine(
        repository.observeListeningLogsForYear(currentYear),
        allTracks,
        settingsState
    ) { logs, tracks, settings ->
        buildWrappedSummary(
            year = currentYear,
            currentMonthZeroBased = currentMonthZeroBased,
            logs = logs,
            tracks = tracks,
            fallbackTotalListeningMs = settings.totalListeningMs
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VolnaWrappedSummary())

    private val _isScanningFolders = MutableStateFlow(false)
    val isScanningFolders: StateFlow<Boolean> = _isScanningFolders.asStateFlow()

    private fun strings() = resolveAppStrings(settingsState.value.languagePref)

    init {
        bluetoothMonitor.start()
        viewModelScope.launch(safeHandler) {
            repository.ensureSeeded()
            refreshOfflineStorageSize()
            val saved = repository.settingsFlow.first()
            val preset = runCatching { EqPreset.valueOf(saved.eqPresetName) }.getOrDefault(EqPreset.NORMAL)
            AudioEffectsManager.restorePersistedSettings(
                eqEnabled = saved.eqEnabled,
                preset = preset,
                bassStrength = saved.bassBoostStrength,
                loudnessEnabled = saved.loudnessEnabled,
                loudnessGainMb = saved.loudnessGainMb,
                virtualizerEnabled = saved.virtualizerEnabled,
                virtualizerStrength = saved.virtualizerStrength,
                stereoBalance = saved.stereoBalance,
                monoAudioEnabled = saved.monoAudioEnabled,
                normalizeVolumeEnabled = saved.normalizeVolumeEnabled,
                skipSilenceEnabled = saved.skipSilenceEnabled,
                audioPitch = saved.audioPitch
            )
            playerManager.setCrossfadeSeconds(saved.crossfadeSec)
            playerManager.updateDrivingMode(saved.drivingModeEnabled)
            playerManager.updateSkipSilenceState(saved.skipSilenceEnabled)
            if (saved.autoScanEnabled && saved.watchedFolderUris.isNotEmpty()) {
                rescanWatchedFolders(showMessageIfZero = false)
            }
        }
        repository.allTracksFlow
            .distinctUntilChanged()
            .onEach { tracks -> playerManager.updateTrackCatalogSnapshot(tracks) }
            .launchIn(viewModelScope)

        repository.offlineOnlyFlow
            .distinctUntilChanged()
            .onEach { enabled -> playerManager.updateOfflineOnlyState(enabled) }
            .launchIn(viewModelScope)

        repository.settingsFlow
            .map { it.crossfadeSec }
            .distinctUntilChanged()
            .onEach { sec -> playerManager.setCrossfadeSeconds(sec) }
            .launchIn(viewModelScope)

        playerManager.playbackErrors
            .onEach { _ ->
                _snackbarMessages.tryEmit(
                    if (strings().isEnglish) "Skipped unavailable audio track"
                    else "Недоступный трек пропущен"
                )
            }
            .launchIn(viewModelScope)

        _searchQuery
            .debounce(400L)
            .distinctUntilChanged()
            .onEach { query ->
                val trimmed = query.trim()
                if (trimmed.length >= 2) {
                    if (trimmed !in _recentSearches.value) {
                        _recentSearches.value = (listOf(trimmed) + _recentSearches.value).take(6)
                    }
                    if (authState.value.isConnected && !offlineOnlyMode.value) {
                        _isSearchingSpotify.value = true
                        repository.searchSpotifyTracks(trimmed)
                            .onSuccess { _spotifySearchResults.value = it }
                            .onFailure { _spotifySearchResults.value = emptyList() }
                        _isSearchingSpotify.value = false
                    }
                } else {
                    _spotifySearchResults.value = emptyList()
                }
            }
            .launchIn(viewModelScope)
    }

    fun connectMediaController() {
        playerManager.connect()
        bluetoothMonitor.refreshDeviceState(triggerAutoPlay = false)
    }

    fun disconnectMediaController() = playerManager.disconnect()
    fun refreshBluetoothState() = bluetoothMonitor.refreshDeviceState(triggerAutoPlay = false)

    fun observePlaylistTracks(playlistId: String): Flow<List<Track>> =
        repository.observeTracksForPlaylist(playlistId)

    fun observePlaylistById(playlistId: String): Flow<Playlist?> =
        playlists.map { list -> list.find { it.id == playlistId } }

    fun getSmartMixTracks(type: SmartMixType): List<Track> {
        val all = allTracks.value
        return when (type) {
            SmartMixType.RECENTLY_ADDED -> all.sortedByDescending { it.addedAt }.take(20)
            SmartMixType.FORGOTTEN_GEMS -> all.filter { it.playCount == 0 }.ifEmpty { all.sortedBy { it.playCount } }.take(20)
            SmartMixType.HIRES_LOSSLESS -> all.filter {
                it.audioFormat.uppercase() in setOf("FLAC", "WAV", "ALAC", "OPUS") || it.sampleRateHz >= 48000
            }
            SmartMixType.LIKED_FAVORITES -> all.filter { it.isLiked }
            SmartMixType.NIGHT_CHILL -> all.filter {
                val g = it.genreTag.lowercase()
                g.contains("чил") || g.contains("chill") || g.contains("lo-fi") || g.contains("эмби") || g.contains("ambient")
            }.ifEmpty { all.take(15) }
        }
    }

    fun setHomeFilter(filter: LibraryFilter) {
        _homeFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchFilter(filter: LibraryFilter) {
        _searchFilter.value = filter
    }

    fun playTrack(track: Track, contextList: List<Track>) {
        if (offlineOnlyMode.value && !track.isPlayableOffline) {
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Offline-only mode is on. Download the track first."
                else "Включён режим «Только офлайн». Скачайте трек для воспроизведения."
            )
            return
        }
        val playable = contextList.ifEmpty { listOf(track) }
        playerManager.playSingleTrack(track, playable)
    }

    fun playPlaylist(tracks: List<Track>, shuffled: Boolean = false) {
        if (tracks.isEmpty()) {
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "This playlist has no tracks yet"
                else "В этом плейлисте пока нет треков"
            )
            return
        }
        val list = if (shuffled) tracks.shuffled() else tracks
        playerManager.playTracks(list, 0)
    }

    fun addToQueue(track: Track, playNext: Boolean) {
        playerManager.addToQueue(track, playNext)
        val en = strings().isEnglish
        _snackbarMessages.tryEmit(
            if (playNext) {
                if (en) "Playing “${track.title}” next" else "«${track.title}» сыграет следующим"
            } else {
                if (en) "Added “${track.title}” to queue" else "«${track.title}» добавлен в очередь"
            }
        )
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) = playerManager.moveQueueItem(fromIndex, toIndex)
    fun clearQueueExceptCurrent() = playerManager.clearQueueExceptCurrent()
    fun shuffleUpcomingQueue() = playerManager.shuffleUpcomingQueue()

    fun saveQueueAsPlaylist(name: String) {
        val queueIds = playbackState.value.queue.map { it.id }
        if (queueIds.isEmpty() || name.isBlank()) return
        viewModelScope.launch(safeHandler) {
            repository.createPlaylist(
                name = name,
                description = if (strings().isEnglish) "Saved from play queue" else "Сохранено из очереди воспроизведения",
                initialTrackIds = queueIds
            )
            _snackbarMessages.tryEmit(strings().queueSavedSnackbar)
        }
    }

    fun playOfflineCollection() {
        val offline = downloadedTracks.value
        if (offline.isEmpty()) {
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "No offline tracks yet — import files or a folder"
                else "Офлайн-треков пока нет — добавьте файлы или папку"
            )
            return
        }
        playTrack(offline.first(), offline)
    }

    fun togglePlayPause() = playerManager.togglePlayPause()
    fun stopPlayback() = playerManager.stopPlayback()
    fun dismissMiniPlayer() = playerManager.dismissMiniPlayer()
    fun seekTo(positionMs: Long) = playerManager.seekTo(positionMs)
    fun seekBySeconds(deltaSec: Int) = playerManager.seekByDelta(deltaSec * 1000L)
    fun skipNext() = playerManager.skipNext()
    fun skipPrevious() = playerManager.skipPrevious()
    fun toggleShuffle() = playerManager.toggleShuffle()
    fun cycleRepeatMode() = playerManager.cycleRepeatMode()
    fun cyclePlaybackSpeed() = playerManager.cyclePlaybackSpeed()
    fun setPlaybackSpeed(speed: Float) = playerManager.setPlaybackSpeed(speed)
    fun jumpToQueueIndex(index: Int) = playerManager.jumpToQueueIndex(index)
    fun removeFromQueue(index: Int) = playerManager.removeFromQueue(index)
    fun toggleAbLoopPoint() = playerManager.toggleAbLoopPoint()
    fun clearAbLoop() = playerManager.clearAbLoop()

    fun setSleepTimer(minutes: Int?) {
        playerManager.setSleepTimerMinutes(minutes)
        val en = strings().isEnglish
        _snackbarMessages.tryEmit(
            if (minutes == null) {
                if (en) "Sleep timer disabled" else "Таймер сна отключён"
            } else {
                if (en) "Sleep timer: $minutes min" else "Таймер сна: $minutes мин"
            }
        )
    }

    private fun persistEffects() {
        val fx = AudioEffectsManager.state.value
        viewModelScope.launch(safeHandler) {
            repository.prefs.saveAudioEffectsPrefs(
                eqEnabled = fx.isEnabled,
                presetName = fx.selectedPreset.name,
                bassStrength = fx.bassBoostStrength,
                loudnessEnabled = fx.loudnessEnabled,
                loudnessGainMb = fx.loudnessGainMb,
                virtualizerEnabled = fx.virtualizerEnabled,
                virtualizerStrength = fx.virtualizerStrength
            )
        }
    }

    fun toggleEqEnabled(enabled: Boolean) {
        AudioEffectsManager.setEnabled(enabled)
        persistEffects()
    }

    fun selectEqPreset(preset: EqPreset) {
        AudioEffectsManager.selectPreset(preset)
        persistEffects()
    }

    fun setEqBandLevel(bandIndex: Int, millibels: Int) {
        AudioEffectsManager.setBandLevel(bandIndex, millibels)
        persistEffects()
    }

    fun setBassBoost(strength: Int) {
        AudioEffectsManager.setBassBoost(strength)
        persistEffects()
    }

    fun setLoudnessEnabled(enabled: Boolean) {
        AudioEffectsManager.setLoudnessEnabled(enabled)
        persistEffects()
    }

    fun setLoudnessGain(gainMb: Int) {
        AudioEffectsManager.setLoudnessGain(gainMb)
        persistEffects()
    }

    fun setVirtualizerEnabled(enabled: Boolean) {
        AudioEffectsManager.setVirtualizerEnabled(enabled)
        persistEffects()
    }

    fun setVirtualizerStrength(strength: Int) {
        AudioEffectsManager.setVirtualizerStrength(strength)
        persistEffects()
    }

    fun setStereoBalance(balance: Float) {
        val clamped = balance.coerceIn(-1f, 1f)
        AudioEffectsManager.setStereoBalance(clamped)
        viewModelScope.launch(safeHandler) { repository.prefs.setStereoBalance(clamped) }
    }

    fun setMonoAudioEnabled(enabled: Boolean) {
        AudioEffectsManager.setMonoAudioEnabled(enabled)
        viewModelScope.launch(safeHandler) { repository.prefs.setMonoAudioEnabled(enabled) }
    }

    fun setNormalizeVolumeEnabled(enabled: Boolean) {
        AudioEffectsManager.setNormalizeVolumeEnabled(enabled)
        viewModelScope.launch(safeHandler) { repository.prefs.setNormalizeVolumeEnabled(enabled) }
    }

    fun setSkipSilenceEnabled(enabled: Boolean) {
        AudioEffectsManager.setSkipSilenceEnabled(enabled)
        playerManager.updateSkipSilenceState(enabled)
        viewModelScope.launch(safeHandler) { repository.prefs.setSkipSilenceEnabled(enabled) }
    }

    fun setAudioPitch(pitch: Float) {
        val clamped = pitch.coerceIn(0.75f, 1.25f)
        AudioEffectsManager.setAudioPitch(clamped)
        playerManager.setAudioPitch(clamped)
        viewModelScope.launch(safeHandler) { repository.prefs.setAudioPitch(clamped) }
    }

    fun setSkipStepSec(seconds: Int) {
        viewModelScope.launch(safeHandler) { repository.prefs.setSkipStepSec(seconds) }
    }

    fun setMiniPlayerLuminousGlow(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setMiniPlayerLuminousGlow(enabled) }
    }

    fun setAdaptivePaletteEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setAdaptivePaletteEnabled(enabled) }
    }

    fun setLibrarySortMode(mode: LibrarySortMode) {
        viewModelScope.launch(safeHandler) { repository.prefs.setLibrarySortMode(mode) }
    }

    fun setAutoPlayOnBluetooth(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setAutoPlayOnBluetooth(enabled) }
    }

    fun setDrivingModeEnabled(enabled: Boolean) {
        playerManager.updateDrivingMode(enabled)
        viewModelScope.launch(safeHandler) { repository.prefs.setDrivingModeEnabled(enabled) }
    }

    fun addBookmarkForCurrentTrack(customLabel: String? = null) {
        val track = playbackState.value.currentTrack ?: return
        val posMs = playbackState.value.positionMs.coerceAtLeast(0L)
        val label = customLabel?.trim()?.takeIf { it.isNotBlank() }
            ?: "${strings().bookmarkLabelPrefix} ${com.example.ui.components.formatDuration(posMs)}"
        val bm = TrackBookmark(
            id = "bm_${java.util.UUID.randomUUID()}",
            trackId = track.id,
            positionMs = posMs,
            label = label
        )
        viewModelScope.launch(safeHandler) {
            repository.prefs.addBookmark(bm)
            _snackbarMessages.tryEmit(strings().bookmarkSavedMsg)
        }
    }

    fun removeBookmark(bookmarkId: String) {
        viewModelScope.launch(safeHandler) {
            repository.prefs.removeBookmark(bookmarkId)
        }
    }

    fun toggleLike(track: Track) {
        viewModelScope.launch(safeHandler) {
            repository.toggleLike(track.id, track.isLiked)
            VolnaWidgetUpdater.updateLikeIfCurrent(getApplication(), track.id, !track.isLiked)
        }
    }

    fun updateTrackLyrics(trackId: String, lyrics: String?) {
        viewModelScope.launch(safeHandler) {
            repository.updateTrackLyrics(trackId, lyrics)
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Lyrics saved" else "Текст песни сохранён"
            )
        }
    }

    fun toggleOfflineDownload(track: Track) {
        viewModelScope.launch(safeHandler) {
            val en = strings().isEnglish
            if (track.isPlayableOffline && track.sourceType == TrackSource.SPOTIFY) {
                repository.removeOfflineCopy(track.id)
                refreshOfflineStorageSize()
                _snackbarMessages.tryEmit(if (en) "Offline copy removed" else "Офлайн-копия удалена")
            } else if (!track.isPlayableOffline) {
                val ok = repository.downloadTrackOffline(track.id)
                refreshOfflineStorageSize()
                _snackbarMessages.tryEmit(
                    if (ok) {
                        if (en) "Saved “${track.title}” offline" else "Трек «${track.title}» сохранён офлайн"
                    } else {
                        if (en) "Audio stream unavailable for offline download"
                        else "Для этого трека Spotify недоступен аудиопоток для скачивания"
                    }
                )
            }
        }
    }

    fun downloadPlaylistOffline(playlistId: String) {
        viewModelScope.launch(safeHandler) {
            val count = repository.downloadPlaylistOffline(playlistId)
            refreshOfflineStorageSize()
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Saved $count tracks offline"
                else "Сохранено для офлайна треков: $count"
            )
        }
    }

    fun clearDownloadedCache() {
        viewModelScope.launch(safeHandler) {
            val removed = repository.clearDownloadedSpotifyCache()
            refreshOfflineStorageSize()
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Cleared $removed cached files"
                else "Очищено файлов кэша: $removed"
            )
        }
    }

    fun refreshOfflineStorageSize() {
        viewModelScope.launch(safeHandler) {
            _offlineStorageBytes.value = repository.getOfflineStorageBytes()
        }
    }

    fun importLocalAudio(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch(safeHandler) {
            val count = repository.importLocalAudioFiles(uris)
            val en = strings().isEnglish
            _snackbarMessages.tryEmit(
                if (count > 0) {
                    if (en) "Imported $count tracks" else "Импортировано треков: $count"
                } else {
                    if (en) "Could not read selected audio files" else "Не удалось прочитать выбранные аудиофайлы"
                }
            )
        }
    }

    fun importAudioFolder(treeUri: Uri) {
        viewModelScope.launch(safeHandler) {
            val count = repository.importAudioFolder(treeUri)
            val en = strings().isEnglish
            _snackbarMessages.tryEmit(
                if (count > 0) {
                    if (en) "Imported $count tracks from folder" else "Найдено и добавлено из папки: $count"
                } else {
                    if (en) "No supported audio files found in folder"
                    else "В выбранной папке не найдено аудиофайлов (FLAC, MP3, OGG, OPUS, WAV, M4A)"
                }
            )
        }
    }

    fun createPlaylist(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch(safeHandler) {
            repository.createPlaylist(name, description)
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Playlist “${name.trim()}” created"
                else "Плейлист «${name.trim()}» создан"
            )
        }
    }

    fun addTrackToPlaylist(playlistId: String, track: Track) {
        viewModelScope.launch(safeHandler) {
            repository.addTrackToPlaylist(playlistId, track.id)
            _snackbarMessages.tryEmit(if (strings().isEnglish) "Added to playlist" else "Добавлено в плейлист")
        }
    }

    fun addTracksToPlaylist(playlistId: String, trackIds: List<String>) {
        if (trackIds.isEmpty()) return
        viewModelScope.launch(safeHandler) {
            repository.addTracksToPlaylist(playlistId, trackIds)
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Added ${trackIds.size} tracks to playlist"
                else "Добавлено треков в плейлист: ${trackIds.size}"
            )
        }
    }

    fun updatePlaylistDetails(playlistId: String, name: String, description: String) {
        viewModelScope.launch(safeHandler) {
            repository.updatePlaylistDetails(playlistId, name, description)
            _snackbarMessages.tryEmit(if (strings().isEnglish) "Playlist updated" else "Плейлист обновлён")
        }
    }

    fun reorderPlaylistTracks(playlistId: String, orderedTrackIds: List<String>) {
        viewModelScope.launch(safeHandler) {
            repository.reorderPlaylistTracks(playlistId, orderedTrackIds)
        }
    }

    fun updateTrackMetadata(
        trackId: String,
        title: String,
        artist: String,
        album: String,
        genreTag: String,
        artworkUrl: String?
    ) {
        viewModelScope.launch(safeHandler) {
            repository.updateTrackMetadata(trackId, title, artist, album, genreTag, artworkUrl)
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Track info updated" else "Теги трека обновлены"
            )
        }
    }

    suspend fun copyCoverArtFromUri(uri: Uri): String? = repository.copyCoverArtFromUri(uri)

    fun likeTracksBatch(trackIds: List<String>, liked: Boolean = true) {
        if (trackIds.isEmpty()) return
        viewModelScope.launch(safeHandler) {
            repository.setLikedBatch(trackIds, liked)
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Updated ${trackIds.size} tracks" else "Обновлено треков: ${trackIds.size}"
            )
        }
    }

    fun addTracksToQueueBatch(tracks: List<Track>) {
        tracks.forEach { playerManager.addToQueue(it, playNext = false) }
        if (tracks.isNotEmpty()) {
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Added ${tracks.size} tracks to queue" else "Добавлено в очередь: ${tracks.size}"
            )
        }
    }

    fun deleteTracksBatch(trackIds: List<String>) {
        if (trackIds.isEmpty()) return
        viewModelScope.launch(safeHandler) {
            val currentId = playbackState.value.currentTrack?.id
            if (currentId != null && currentId in trackIds) {
                playerManager.dismissMiniPlayer()
            }
            repository.deleteTracksBatch(trackIds)
            refreshOfflineStorageSize()
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Deleted ${trackIds.size} tracks" else "Удалено треков: ${trackIds.size}"
            )
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch(safeHandler) {
            val ok = repository.exportBackupToUri(uri)
            _snackbarMessages.tryEmit(
                if (ok) {
                    if (strings().isEnglish) "Backup exported successfully" else "Резервная копия сохранена"
                } else {
                    if (strings().isEnglish) "Backup export failed" else "Ошибка сохранения резервной копии"
                }
            )
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch(safeHandler) {
            val count = repository.importBackupFromUri(uri)
            val saved = repository.settingsFlow.first()
            AudioEffectsManager.setStereoBalance(saved.stereoBalance)
            AudioEffectsManager.setMonoAudioEnabled(saved.monoAudioEnabled)
            AudioEffectsManager.setNormalizeVolumeEnabled(saved.normalizeVolumeEnabled)
            AudioEffectsManager.setSkipSilenceEnabled(saved.skipSilenceEnabled)
            playerManager.updateSkipSilenceState(saved.skipSilenceEnabled)
            _snackbarMessages.tryEmit(
                if (count > 0) {
                    if (strings().isEnglish) "Backup restored ($count items)" else "Восстановлено из копии: $count"
                } else {
                    if (strings().isEnglish) "Invalid backup file" else "Не удалось прочитать файл копии"
                }
            )
        }
    }

    fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        viewModelScope.launch(safeHandler) {
            repository.removeTrackFromPlaylist(playlistId, trackId)
            _snackbarMessages.tryEmit(if (strings().isEnglish) "Removed from playlist" else "Удалено из плейлиста")
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch(safeHandler) {
            repository.deletePlaylist(playlistId)
            _snackbarMessages.tryEmit(if (strings().isEnglish) "Playlist deleted" else "Плейлист удалён")
        }
    }

    fun setOfflineOnlyMode(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setOfflineOnlyMode(enabled) }
    }

    fun setDarkThemePref(mode: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setDarkThemePref(mode) }
    }

    fun setDynamicColorPref(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setDynamicColorPref(enabled) }
    }

    fun setLanguagePref(lang: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setLanguagePref(lang) }
    }

    fun setBlurEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setBlurEnabled(enabled) }
    }

    fun setBlurRadiusDp(radiusDp: Float) {
        viewModelScope.launch(safeHandler) { repository.prefs.setBlurRadiusDp(radiusDp) }
    }

    fun setPlayerCoverSizeDp(sizeDp: Float) {
        viewModelScope.launch(safeHandler) { repository.prefs.setPlayerCoverSizeDp(sizeDp) }
    }

    fun setAnimationsLevel(level: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setAnimationsLevel(level) }
    }

    fun setAudioQuality(quality: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setAudioQuality(quality) }
    }

    fun setCrossfadeSec(seconds: Int) {
        viewModelScope.launch(safeHandler) { repository.prefs.setCrossfadeSec(seconds) }
    }

    fun setAutoScanEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) {
            repository.prefs.setAutoScanEnabled(enabled)
            if (enabled && settingsState.value.watchedFolderUris.isNotEmpty()) {
                rescanWatchedFolders(showMessageIfZero = false)
            }
        }
    }

    fun rescanWatchedFolders(showMessageIfZero: Boolean = true) {
        if (_isScanningFolders.value) return
        viewModelScope.launch(safeHandler) {
            _isScanningFolders.value = true
            val added = repository.rescanWatchedFolders()
            _isScanningFolders.value = false
            val en = strings().isEnglish
            if (added > 0) {
                _snackbarMessages.tryEmit(
                    if (en) "Auto-scan found $added new tracks"
                    else "Автосканирование нашло новых треков: $added"
                )
            } else if (showMessageIfZero) {
                _snackbarMessages.tryEmit(
                    if (en) "No new audio files found in watched folders"
                    else "Новых аудиофайлов в отслеживаемых папках не найдено"
                )
            }
        }
    }

    fun removeWatchedFolder(uriString: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.removeWatchedFolderUri(uriString) }
    }

    fun setHideShortTracksEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setHideShortTracksEnabled(enabled) }
    }

    fun setMinTrackDurationSec(seconds: Int) {
        viewModelScope.launch(safeHandler) { repository.prefs.setMinTrackDurationSec(seconds) }
    }

    fun setHideBundledDemoTracks(enabled: Boolean) {
        viewModelScope.launch(safeHandler) {
            repository.prefs.setHideBundledDemoTracks(enabled)
            if (!enabled) {
                repository.ensureSeeded()
            }
        }
    }

    fun purgeBundledDemoTracks() {
        viewModelScope.launch(safeHandler) {
            repository.prefs.setHideBundledDemoTracks(true)
            repository.purgeBundledDemoTracks()
            refreshOfflineStorageSize()
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Built-in demo tracks removed"
                else "Встроенные демо-треки удалены"
            )
        }
    }

    fun deleteTrack(track: Track) {
        viewModelScope.launch(safeHandler) {
            if (playbackState.value.currentTrack?.id == track.id) {
                playerManager.dismissMiniPlayer()
            }
            repository.deleteTrack(track.id)
            refreshOfflineStorageSize()
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Removed “${track.title}”"
                else "Трек «${track.title}» удалён"
            )
        }
    }

    fun setMiniPlayerGesturesEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setMiniPlayerGesturesEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setHapticsEnabled(enabled) }
    }

    fun startSpotifyLogin() {
        viewModelScope.launch(safeHandler) {
            repository.startSpotifyLogin()
                .onSuccess { uri ->
                    SpotifyPkceHelper.launchAuthFlow(getApplication(), uri)
                }
                .onFailure { err ->
                    _snackbarMessages.tryEmit(
                        err.message ?: if (strings().isEnglish) "Could not open Spotify login" else "Не удалось открыть вход Spotify"
                    )
                }
        }
    }

    fun handleSpotifyCallback(uri: Uri) {
        viewModelScope.launch(safeHandler) {
            _isSyncingSpotify.value = true
            repository.handleSpotifyCallback(uri)
                .onSuccess { msg -> _snackbarMessages.tryEmit(msg) }
                .onFailure { err ->
                    _snackbarMessages.tryEmit(
                        err.message ?: if (strings().isEnglish) "Spotify login failed" else "Ошибка входа Spotify"
                    )
                }
            _isSyncingSpotify.value = false
        }
    }

    fun syncSpotifyLibrary() {
        viewModelScope.launch(safeHandler) {
            _isSyncingSpotify.value = true
            repository.syncSpotifyLibrary()
                .onSuccess { count ->
                    _snackbarMessages.tryEmit(
                        if (strings().isEnglish) "Synced $count tracks" else "Синхронизировано треков: $count"
                    )
                }
                .onFailure { err ->
                    _snackbarMessages.tryEmit(
                        err.message ?: if (strings().isEnglish) "Spotify sync failed" else "Ошибка синхронизации Spotify"
                    )
                }
            _isSyncingSpotify.value = false
        }
    }

    fun disconnectSpotify() {
        viewModelScope.launch(safeHandler) {
            repository.disconnectSpotify()
            _snackbarMessages.tryEmit(
                if (strings().isEnglish) "Spotify disconnected" else "Аккаунт Spotify отключён"
            )
        }
    }

    private fun applyUserVisibilityFilters(
        tracks: List<Track>,
        settings: VolnaSettingsState
    ): List<Track> {
        val minDurationMs = settings.minTrackDurationSec * 1000L
        return tracks.filter { track ->
            val demoAllowed = !(settings.hideBundledDemoTracks && track.sourceType == TrackSource.BUNDLED)
            val durationAllowed = !settings.hideShortTracksEnabled ||
                track.durationMs <= 0L ||
                track.durationMs >= minDurationMs
            demoAllowed && durationAllowed
        }
    }

    private fun applyFilter(tracks: List<Track>, filter: LibraryFilter): List<Track> = when (filter) {
        LibraryFilter.ALL -> tracks
        LibraryFilter.OFFLINE -> tracks.filter { it.isPlayableOffline }
        LibraryFilter.LOCAL -> tracks.filter { it.sourceType == TrackSource.LOCAL_FILE || it.sourceType == TrackSource.BUNDLED }
        LibraryFilter.SPOTIFY -> tracks.filter { it.sourceType == TrackSource.SPOTIFY }
    }

    private fun applySortMode(tracks: List<Track>, mode: LibrarySortMode): List<Track> = when (mode) {
        LibrarySortMode.DATE_ADDED -> tracks.sortedByDescending { it.addedAt }
        LibrarySortMode.TITLE -> tracks.sortedBy { it.title.lowercase() }
        LibrarySortMode.ARTIST -> tracks.sortedBy { it.artist.lowercase() }
        LibrarySortMode.DURATION -> tracks.sortedByDescending { it.durationMs }
        LibrarySortMode.MOST_PLAYED -> tracks.sortedByDescending { it.playCount }
        LibrarySortMode.FORMAT_HIRES -> tracks.sortedByDescending {
            val fmtScore = when (it.audioFormat.uppercase()) {
                "FLAC", "ALAC" -> 3
                "WAV" -> 2
                "OPUS" -> 1
                else -> 0
            }
            fmtScore * 1_000_000 + it.bitrateKbps
        }
    }

    override fun onCleared() {
        bluetoothMonitor.stop()
        playerManager.release()
        super.onCleared()
    }
}
