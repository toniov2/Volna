package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MusicRepository
import com.example.data.StorageBreakdown
import com.example.data.local.DeviceEqProfile
import com.example.data.local.VolnaSettingsState
import com.example.data.local.parseDeviceEqProfilesJson
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.data.model.FolderGroup
import com.example.data.model.GenreCategory
import com.example.data.model.LibraryFilter
import com.example.data.model.LibrarySortMode
import com.example.data.model.PlaybackProgress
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
import com.example.player.AudioCapabilitiesInspector
import com.example.player.AudioCapabilitiesReport
import com.example.player.AudioEffectsManager
import com.example.player.AudioEffectsState
import com.example.player.AudioMeterSnapshot
import com.example.player.BluetoothAudioDeviceInfo
import com.example.player.BluetoothAudioMonitor
import com.example.player.EqPreset
import com.example.player.PlaybackControllerManager
import com.example.player.VolnaStereoDspProcessor
import com.example.ui.components.VolnaToastEvent
import com.example.ui.components.VolnaToastKind
import com.example.ui.i18n.resolveAppStrings
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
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
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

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

    private val _isSearchingLyrics = MutableStateFlow(false)
    val isSearchingLyrics: StateFlow<Boolean> = _isSearchingLyrics.asStateFlow()
    private val autoLyricsAttemptedIds = java.util.Collections.synchronizedSet(HashSet<String>())

    private val _offlineStorageBytes = MutableStateFlow(0L)
    val offlineStorageBytes: StateFlow<Long> = _offlineStorageBytes.asStateFlow()

    private val _storageBreakdown = MutableStateFlow(StorageBreakdown())
    val storageBreakdown: StateFlow<StorageBreakdown> = _storageBreakdown.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private val _toastEvents = MutableSharedFlow<VolnaToastEvent>(extraBufferCapacity = 16)
    val toastEvents: SharedFlow<VolnaToastEvent> = _toastEvents.asSharedFlow()

    private fun emitToast(
        message: String,
        kind: VolnaToastKind = VolnaToastKind.INFO,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null
    ) {
        _snackbarMessages.tryEmit(message)
        _toastEvents.tryEmit(
            VolnaToastEvent(
                message = message,
                kind = kind,
                actionLabel = actionLabel,
                onAction = onAction
            )
        )
    }

    val playbackState: StateFlow<PlaybackUiState> = playerManager.uiState
    val playbackProgress: StateFlow<PlaybackProgress> = playerManager.progress
    val audioEffectsState: StateFlow<AudioEffectsState> = AudioEffectsManager.state
    val audioMeter: StateFlow<AudioMeterSnapshot> = VolnaStereoDspProcessor.meter

    private val bluetoothMonitor = BluetoothAudioMonitor(application) {
        val s = settingsState.value
        if (s.autoPlayOnBluetooth && s.resumeOnHeadphonesReconnect) {
            playerManager.resumeIfHasTrackOrStart(allTracks.value)
        }
    }
    val bluetoothDeviceInfo: StateFlow<BluetoothAudioDeviceInfo> = bluetoothMonitor.state

    private val _audioCapabilities = MutableStateFlow(AudioCapabilitiesReport())
    val audioCapabilities: StateFlow<AudioCapabilitiesReport> = _audioCapabilities.asStateFlow()

    private val _hasLoadedSettings = MutableStateFlow(false)
    val hasLoadedSettings: StateFlow<Boolean> = _hasLoadedSettings.asStateFlow()

    private val _onboardingJustCompleted = MutableStateFlow(false)
    val onboardingJustCompleted: StateFlow<Boolean> = _onboardingJustCompleted.asStateFlow()

    val loadedSettingsState: StateFlow<VolnaSettingsState?> = repository.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        null
    )

    val settingsState: StateFlow<VolnaSettingsState> = repository.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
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

    private data class VisibilityFilterConfig(
        val hideBundledDemoTracks: Boolean,
        val hideShortTracksEnabled: Boolean,
        val minTrackDurationSec: Int,
        val excludedFolderHints: Set<String>
    )

    private val visibilityConfigFlow: Flow<VisibilityFilterConfig> = settingsState
        .map {
            VisibilityFilterConfig(
                hideBundledDemoTracks = it.hideBundledDemoTracks,
                hideShortTracksEnabled = it.hideShortTracksEnabled,
                minTrackDurationSec = it.minTrackDurationSec,
                excludedFolderHints = it.excludedFolderHints
            )
        }
        .distinctUntilChanged()

    private val sortModeFlow: Flow<LibrarySortMode> = settingsState
        .map { it.librarySortMode }
        .distinctUntilChanged()

    private val hideDemoTracksFlow: Flow<Boolean> = settingsState
        .map { it.hideBundledDemoTracks }
        .distinctUntilChanged()

    private val minTracksPerAlbumFlow: Flow<Int> = settingsState
        .map { it.minTracksPerAlbum }
        .distinctUntilChanged()

    private val totalListeningMsFlow: Flow<Long> = settingsState
        .map { it.totalListeningMs }
        .distinctUntilChanged()

    val allTracks: StateFlow<List<Track>> = combine(
        repository.allTracksFlow,
        visibilityConfigFlow
    ) { tracks, config ->
        applyUserVisibilityFilters(tracks, config)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedTracks: StateFlow<List<Track>> = combine(
        repository.downloadedTracksFlow,
        visibilityConfigFlow
    ) { tracks, config ->
        applyUserVisibilityFilters(tracks, config)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val likedTracks: StateFlow<List<Track>> = combine(
        repository.likedTracksFlow,
        visibilityConfigFlow
    ) { tracks, config ->
        applyUserVisibilityFilters(tracks, config)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTracks: StateFlow<List<Track>> = combine(
        repository.recentTracksFlow,
        visibilityConfigFlow
    ) { tracks, config ->
        applyUserVisibilityFilters(tracks, config)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mostPlayedTracks: StateFlow<List<Track>> = combine(
        repository.mostPlayedTracksFlow,
        visibilityConfigFlow
    ) { tracks, config ->
        applyUserVisibilityFilters(tracks, config)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<Playlist>> = combine(
        repository.playlistsFlow,
        hideDemoTracksFlow
    ) { list, hideDemo ->
        if (hideDemo) {
            list.filter { it.isSpotifySynced || it.id.startsWith("pl_user_") }
        } else {
            list
        }
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredHomeTracks: StateFlow<List<Track>> = combine(allTracks, _homeFilter) { tracks, filter ->
        applyFilter(tracks, filter)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchResults: StateFlow<List<Track>> = combine(
        allTracks,
        _spotifySearchResults,
        _searchFilter,
        _searchQuery,
        visibilityConfigFlow
    ) { localTracks, spotifyMatches, filter, query, config ->
        val merged = if (query.isBlank()) {
            localTracks
        } else {
            val filteredLocal = localTracks.filter { matchesTrackQuery(it, query) }
            val filteredSpotify = spotifyMatches.filter { matchesTrackQuery(it, query) }
            (filteredLocal + filteredSpotify).distinctBy { it.id }
        }
        applyFilter(applyUserVisibilityFilters(merged, config), filter)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sortedAllTracks: StateFlow<List<Track>> = combine(allTracks, sortModeFlow) { list, mode ->
        applySortMode(list, mode)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sortedLikedTracks: StateFlow<List<Track>> = combine(likedTracks, sortModeFlow) { list, mode ->
        applySortMode(list, mode)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sortedDownloadedTracks: StateFlow<List<Track>> = combine(downloadedTracks, sortModeFlow) { list, mode ->
        applySortMode(list, mode)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val albumGroups: StateFlow<List<AlbumGroup>> = combine(sortedAllTracks, minTracksPerAlbumFlow) { list, minTracks ->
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
            .filter { it.tracks.size >= minTracks }
            .sortedBy { it.title.lowercase() }
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val folderGroups: StateFlow<List<FolderGroup>> = sortedAllTracks.map { list ->
        list.groupBy { track ->
            val raw = track.localCachePath ?: track.streamUri ?: ""
            val decoded = runCatching { Uri.decode(raw) }.getOrDefault(raw)
            when {
                track.sourceType == TrackSource.SPOTIFY -> "Spotify"
                track.sourceType == TrackSource.BUNDLED -> "Volna Collection"
                raw.startsWith("content://media/") -> "Память устройства"
                decoded.contains("/") -> decoded.substringBeforeLast('/').substringAfterLast('/').ifBlank { "Local" }
                else -> "Local Audio"
            }
        }.entries.map { (folderName, items) ->
            FolderGroup(
                name = folderName,
                pathHint = "${items.size}",
                tracks = items
            )
        }.sortedBy { it.name.lowercase() }
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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
        totalListeningMsFlow
    ) { logs, tracks, totalMs ->
        buildWrappedSummary(
            year = currentYear,
            currentMonthZeroBased = currentMonthZeroBased,
            logs = logs,
            tracks = tracks,
            fallbackTotalListeningMs = totalMs
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VolnaWrappedSummary())

    private val _isScanningFolders = MutableStateFlow(false)
    val isScanningFolders: StateFlow<Boolean> = _isScanningFolders.asStateFlow()

    val savedDeviceProfiles: StateFlow<Map<String, DeviceEqProfile>> = settingsState
        .map { it.deviceEqProfilesJson }
        .distinctUntilChanged()
        .map { parseDeviceEqProfilesJson(it) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private var lastAutoAppliedDeviceName: String? = null

    private fun strings() = resolveAppStrings(settingsState.value.languagePref)

    init {
        bluetoothMonitor.start()
        refreshAudioCapabilities()
        viewModelScope.launch(safeHandler) {
            val saved = repository.settingsFlow.first()
            _hasLoadedSettings.value = true
            repository.ensureSeeded()
            refreshOfflineStorageSize()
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
                audioPitch = saved.audioPitch,
                bassBoostEnabled = saved.bassBoostEnabled,
                bandLevelsMillibels = saved.eqBandLevelsMillibels
            )
            playerManager.setCrossfadeSeconds(saved.crossfadeSec)
            playerManager.setCrossfadeCurve(saved.crossfadeCurve)
            playerManager.setSleepTimerFadeOutEnabled(saved.sleepTimerFadeOut)
            playerManager.updateDrivingMode(saved.drivingModeEnabled)
            playerManager.updateSkipSilenceState(saved.skipSilenceEnabled)
            playerManager.updatePersistShuffleEnabled(saved.persistShuffleEnabled)
            playerManager.setPlaybackSpeed(saved.defaultPlaybackSpeed)
            withContext(Dispatchers.Default) {
                VolnaWidgetUpdater.updateAppearance(
                    context = getApplication(),
                    bgPreset = saved.widgetBgPreset,
                    opacity = saved.widgetOpacity,
                    accentPreset = saved.accentPalettePreset
                )
            }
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

        repository.settingsFlow
            .map { it.crossfadeCurve }
            .distinctUntilChanged()
            .onEach { curve -> playerManager.setCrossfadeCurve(curve) }
            .launchIn(viewModelScope)

        repository.settingsFlow
            .map { it.sleepTimerFadeOut }
            .distinctUntilChanged()
            .onEach { enabled -> playerManager.setSleepTimerFadeOutEnabled(enabled) }
            .launchIn(viewModelScope)

        repository.settingsFlow
            .map { it.persistShuffleEnabled }
            .distinctUntilChanged()
            .onEach { persist -> playerManager.updatePersistShuffleEnabled(persist) }
            .launchIn(viewModelScope)

        repository.settingsFlow
            .map { Triple(it.widgetBgPreset, it.widgetOpacity, it.accentPalettePreset) }
            .distinctUntilChanged()
            .onEach { (preset, opacity, accent) ->
                withContext(Dispatchers.Default) {
                    VolnaWidgetUpdater.updateAppearance(getApplication(), preset, opacity, accent)
                }
            }
            .launchIn(viewModelScope)

        bluetoothDeviceInfo
            .map { it.isConnected to it.deviceName.trim() }
            .distinctUntilChanged()
            .onEach { (connected, deviceName) ->
                if (!connected || deviceName.isBlank()) {
                    lastAutoAppliedDeviceName = null
                    return@onEach
                }
                if (lastAutoAppliedDeviceName == deviceName) return@onEach
                val profile = parseDeviceEqProfilesJson(settingsState.value.deviceEqProfilesJson)[deviceName]
                if (profile != null) {
                    lastAutoAppliedDeviceName = deviceName
                    AudioEffectsManager.applyDeviceProfile(profile)
                    persistEffects()
                    emitToast(
                        if (strings().isEnglish) "Applied EQ profile for $deviceName"
                        else "Применён профиль EQ для $deviceName",
                        kind = VolnaToastKind.SUCCESS
                    )
                }
            }
            .launchIn(viewModelScope)

        playerManager.playbackErrors
            .onEach { _ ->
                emitToast(
                    if (strings().isEnglish) "Skipped unavailable audio track"
                    else "Недоступный трек пропущен",
                    kind = VolnaToastKind.WARNING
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
        if (_audioCapabilities.value.outputDevices.isEmpty()) {
            refreshAudioCapabilities()
        }
    }

    fun disconnectMediaController() = playerManager.disconnect()
    fun refreshBluetoothState() = bluetoothMonitor.refreshDeviceState(triggerAutoPlay = false)
    fun refreshAudioCapabilities() {
        viewModelScope.launch(safeHandler) {
            val inspected = withContext(Dispatchers.Default) {
                AudioCapabilitiesInspector.inspect(getApplication())
            }
            _audioCapabilities.value = inspected
        }
    }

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

    fun submitSearchQuery(query: String) {
        _searchQuery.value = query
        val trimmed = query.trim()
        if (trimmed.length >= 2 && trimmed !in _recentSearches.value) {
            _recentSearches.value = (listOf(trimmed) + _recentSearches.value).take(6)
        }
    }

    fun setSearchFilter(filter: LibraryFilter) {
        _searchFilter.value = filter
    }

    fun playTrack(track: Track, contextList: List<Track>) {
        if (offlineOnlyMode.value && !track.isPlayableOffline) {
            emitToast(
                if (strings().isEnglish) "Offline-only mode is on. Download the track first."
                else "Включён режим «Только офлайн». Скачайте трек для воспроизведения.",
                kind = VolnaToastKind.WARNING
            )
            return
        }
        val playable = contextList.ifEmpty { listOf(track) }
        playerManager.playSingleTrack(track, playable)
    }

    fun playPlaylist(tracks: List<Track>, shuffled: Boolean = false) {
        if (tracks.isEmpty()) {
            emitToast(
                if (strings().isEnglish) "This playlist has no tracks yet"
                else "В этом плейлисте пока нет треков",
                kind = VolnaToastKind.WARNING
            )
            return
        }
        val list = if (shuffled) tracks.shuffled() else tracks
        playerManager.playTracks(list, 0)
    }

    fun addToQueue(track: Track, playNext: Boolean) {
        playerManager.addToQueue(track, playNext)
        val en = strings().isEnglish
        emitToast(
            if (playNext) {
                if (en) "Playing “${track.title}” next" else "«${track.title}» сыграет следующим"
            } else {
                if (en) "Added “${track.title}” to queue" else "«${track.title}» добавлен в очередь"
            },
            kind = VolnaToastKind.SUCCESS
        )
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) = playerManager.moveQueueItem(fromIndex, toIndex)
    fun clearQueueExceptCurrent() {
        playerManager.clearQueueExceptCurrent()
        emitToast(strings().toastQueueCleared, kind = VolnaToastKind.DELETE)
    }
    fun shuffleUpcomingQueue() {
        playerManager.shuffleUpcomingQueue()
        emitToast(
            if (strings().isEnglish) "Upcoming queue shuffled" else "Очередь перемешана",
            kind = VolnaToastKind.INFO
        )
    }

    fun saveQueueAsPlaylist(name: String) {
        val queueIds = playbackState.value.queue.map { it.id }
        if (queueIds.isEmpty() || name.isBlank()) return
        viewModelScope.launch(safeHandler) {
            repository.createPlaylist(
                name = name,
                description = if (strings().isEnglish) "Saved from play queue" else "Сохранено из очереди воспроизведения",
                initialTrackIds = queueIds
            )
            emitToast(strings().queueSavedSnackbar, kind = VolnaToastKind.SUCCESS)
        }
    }

    fun playOfflineCollection() {
        val offline = downloadedTracks.value
        if (offline.isEmpty()) {
            emitToast(
                if (strings().isEnglish) "No offline tracks yet — import files or a folder"
                else "Офлайн-треков пока нет — добавьте файлы или папку",
                kind = VolnaToastKind.WARNING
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
        emitToast(
            if (minutes == null) {
                if (en) "Sleep timer disabled" else "Таймер сна отключён"
            } else {
                if (en) "Sleep timer: $minutes min" else "Таймер сна: $minutes мин"
            },
            kind = if (minutes == null) VolnaToastKind.INFO else VolnaToastKind.SUCCESS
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
                virtualizerStrength = fx.virtualizerStrength,
                bassBoostEnabled = fx.bassBoostEnabled,
                bandLevelsMillibels = fx.bandLevelsMillibels
            )
        }
    }

    fun toggleEqEnabled(enabled: Boolean) {
        AudioEffectsManager.setEnabled(enabled)
        persistEffects()
        emitToast(strings().toastEqChanged, kind = VolnaToastKind.INFO)
    }

    fun selectEqPreset(preset: EqPreset) {
        AudioEffectsManager.selectPreset(preset)
        persistEffects()
        emitToast("${strings().toastEqChanged}: ${preset.name}", kind = VolnaToastKind.SUCCESS)
    }

    fun setEqBandLevel(bandIndex: Int, millibels: Int) {
        AudioEffectsManager.setBandLevel(bandIndex, millibels)
        persistEffects()
    }

    fun setBassBoostEnabled(enabled: Boolean) {
        AudioEffectsManager.setBassBoostEnabled(enabled)
        persistEffects()
        emitToast(strings().toastEqChanged, kind = VolnaToastKind.INFO)
    }

    fun setBassBoost(strength: Int) {
        AudioEffectsManager.setBassBoost(strength)
        persistEffects()
    }

    fun setLoudnessEnabled(enabled: Boolean) {
        AudioEffectsManager.setLoudnessEnabled(enabled)
        persistEffects()
        emitToast(strings().toastEqChanged, kind = VolnaToastKind.INFO)
    }

    fun setLoudnessGain(gainMb: Int) {
        AudioEffectsManager.setLoudnessGain(gainMb)
        persistEffects()
    }

    fun setVirtualizerEnabled(enabled: Boolean) {
        AudioEffectsManager.setVirtualizerEnabled(enabled)
        persistEffects()
        emitToast(strings().toastEqChanged, kind = VolnaToastKind.INFO)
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
        emitToast(strings().toastEqChanged, kind = VolnaToastKind.INFO)
    }

    fun setNormalizeVolumeEnabled(enabled: Boolean) {
        AudioEffectsManager.setNormalizeVolumeEnabled(enabled)
        viewModelScope.launch(safeHandler) { repository.prefs.setNormalizeVolumeEnabled(enabled) }
        emitToast(strings().toastSettingUpdated, kind = VolnaToastKind.INFO)
    }

    fun setSkipSilenceEnabled(enabled: Boolean) {
        AudioEffectsManager.setSkipSilenceEnabled(enabled)
        playerManager.updateSkipSilenceState(enabled)
        viewModelScope.launch(safeHandler) { repository.prefs.setSkipSilenceEnabled(enabled) }
        emitToast(strings().toastSettingUpdated, kind = VolnaToastKind.INFO)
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

    fun setFrostedPlayerBackdrop(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setFrostedPlayerBackdrop(enabled) }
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
        val posMs = playbackProgress.value.positionMs.coerceAtLeast(0L)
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
            emitToast(strings().bookmarkSavedMsg, kind = VolnaToastKind.SUCCESS)
        }
    }

    fun removeBookmark(bookmarkId: String) {
        viewModelScope.launch(safeHandler) {
            repository.prefs.removeBookmark(bookmarkId)
            emitToast(
                if (strings().isEnglish) "Bookmark removed" else "Закладка удалена",
                kind = VolnaToastKind.DELETE
            )
        }
    }

    fun toggleLike(track: Track) {
        val becomingLiked = !track.isLiked
        viewModelScope.launch(safeHandler) {
            repository.toggleLike(track.id, track.isLiked)
            withContext(Dispatchers.Default) {
                VolnaWidgetUpdater.updateLikeIfCurrent(getApplication(), track.id, becomingLiked)
            }
            emitToast(
                if (becomingLiked) {
                    if (strings().isEnglish) "Added “${track.title}” to Favorites" else "«${track.title}» в избранном"
                } else {
                    if (strings().isEnglish) "Removed “${track.title}” from Favorites" else "«${track.title}» убран из избранного"
                },
                kind = if (becomingLiked) VolnaToastKind.SUCCESS else VolnaToastKind.INFO,
                actionLabel = strings().undoBtn,
                onAction = {
                    viewModelScope.launch(safeHandler) {
                        repository.toggleLike(track.id, becomingLiked)
                        withContext(Dispatchers.Default) {
                            VolnaWidgetUpdater.updateLikeIfCurrent(getApplication(), track.id, !becomingLiked)
                        }
                    }
                }
            )
        }
    }

    fun updateTrackLyrics(trackId: String, lyrics: String?) {
        viewModelScope.launch(safeHandler) {
            repository.updateTrackLyrics(trackId, lyrics)
            emitToast(
                if (strings().isEnglish) "Lyrics saved" else "Текст песни сохранён",
                kind = VolnaToastKind.SUCCESS
            )
        }
    }

    fun fetchOnlineLyrics(track: Track, manual: Boolean) {
        if (!manual && (!track.lyrics.isNullOrBlank() || !autoLyricsAttemptedIds.add(track.id))) {
            return
        }
        if (manual) {
            autoLyricsAttemptedIds.add(track.id)
        }
        if (_isSearchingLyrics.value) return
        viewModelScope.launch(safeHandler) {
            _isSearchingLyrics.value = true
            val found = try {
                repository.fetchAndSaveOnlineLyrics(track)
            } finally {
                _isSearchingLyrics.value = false
            }
            if (found != null) {
                emitToast(strings().lyricsOnlineFound, kind = VolnaToastKind.SUCCESS)
            } else if (manual) {
                emitToast(strings().lyricsOnlineNotFound, kind = VolnaToastKind.WARNING)
            }
        }
    }

    fun toggleOfflineDownload(track: Track) {
        viewModelScope.launch(safeHandler) {
            val en = strings().isEnglish
            if (track.isPlayableOffline && track.sourceType == TrackSource.SPOTIFY) {
                repository.removeOfflineCopy(track.id)
                refreshOfflineStorageSize()
                emitToast(if (en) "Offline copy removed" else "Офлайн-копия удалена", kind = VolnaToastKind.DELETE)
            } else if (!track.isPlayableOffline) {
                val ok = repository.downloadTrackOffline(track.id)
                refreshOfflineStorageSize()
                emitToast(
                    if (ok) {
                        if (en) "Saved “${track.title}” offline" else "Трек «${track.title}» сохранён офлайн"
                    } else {
                        if (en) "Audio stream unavailable for offline download"
                        else "Для этого трека Spotify недоступен аудиопоток для скачивания"
                    },
                    kind = if (ok) VolnaToastKind.SUCCESS else VolnaToastKind.WARNING
                )
            }
        }
    }

    fun downloadPlaylistOffline(playlistId: String) {
        viewModelScope.launch(safeHandler) {
            val count = repository.downloadPlaylistOffline(playlistId)
            refreshOfflineStorageSize()
            emitToast(
                if (strings().isEnglish) "Saved $count tracks offline"
                else "Сохранено для офлайна треков: $count",
                kind = VolnaToastKind.SUCCESS
            )
        }
    }

    fun clearDownloadedCache() {
        viewModelScope.launch(safeHandler) {
            val removed = repository.clearDownloadedSpotifyCache()
            refreshOfflineStorageSize()
            emitToast(
                if (strings().isEnglish) "Cleared $removed cached files"
                else "Очищено файлов кэша: $removed",
                kind = VolnaToastKind.DELETE
            )
        }
    }

    fun clearCoverArtCache() {
        viewModelScope.launch(safeHandler) {
            val freed = repository.clearCoverArtCache()
            refreshOfflineStorageSize()
            val mb = String.format(Locale.US, "%.1f", freed / (1024.0 * 1024.0))
            emitToast(
                if (strings().isEnglish) "Cleared cover cache ($mb MB)"
                else "Кэш обложек очищен ($mb МБ)",
                kind = VolnaToastKind.DELETE
            )
        }
    }

    fun refreshOfflineStorageSize() {
        viewModelScope.launch(safeHandler) {
            val breakdown = repository.getStorageBreakdown()
            _storageBreakdown.value = breakdown
            _offlineStorageBytes.value = breakdown.offlineAudioBytes + breakdown.bundledAudioBytes
        }
    }

    fun importLocalAudio(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch(safeHandler) {
            val count = repository.importLocalAudioFiles(uris)
            val en = strings().isEnglish
            emitToast(
                if (count > 0) {
                    if (en) "Imported $count tracks" else "Импортировано треков: $count"
                } else {
                    if (en) "Could not read selected audio files" else "Не удалось прочитать выбранные аудиофайлы"
                },
                kind = if (count > 0) VolnaToastKind.SUCCESS else VolnaToastKind.WARNING
            )
        }
    }

    fun importAudioFolder(treeUri: Uri) {
        viewModelScope.launch(safeHandler) {
            _isScanningFolders.value = true
            val count = try {
                repository.importAudioFolder(treeUri)
            } finally {
                _isScanningFolders.value = false
            }
            val en = strings().isEnglish
            emitToast(
                if (count > 0) {
                    if (en) "Imported $count tracks from folder" else "Найдено и добавлено из папки: $count"
                } else {
                    if (en) "No supported audio files found in folder"
                    else "В выбранной папке не найдено аудиофайлов (FLAC, MP3, OGG, OPUS, WAV, M4A)"
                },
                kind = if (count > 0) VolnaToastKind.SUCCESS else VolnaToastKind.WARNING
            )
        }
    }

    fun createPlaylist(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch(safeHandler) {
            repository.createPlaylist(name, description)
            emitToast(
                if (strings().isEnglish) "Playlist “${name.trim()}” created"
                else "Плейлист «${name.trim()}» создан",
                kind = VolnaToastKind.SUCCESS
            )
        }
    }

    fun addTrackToPlaylist(playlistId: String, track: Track) {
        viewModelScope.launch(safeHandler) {
            repository.addTrackToPlaylist(playlistId, track.id)
            emitToast(if (strings().isEnglish) "Added to playlist" else "Добавлено в плейлист", kind = VolnaToastKind.SUCCESS)
        }
    }

    fun addTracksToPlaylist(playlistId: String, trackIds: List<String>) {
        if (trackIds.isEmpty()) return
        viewModelScope.launch(safeHandler) {
            repository.addTracksToPlaylist(playlistId, trackIds)
            emitToast(
                if (strings().isEnglish) "Added ${trackIds.size} tracks to playlist"
                else "Добавлено треков в плейлист: ${trackIds.size}",
                kind = VolnaToastKind.SUCCESS
            )
        }
    }

    fun updatePlaylistDetails(playlistId: String, name: String, description: String) {
        viewModelScope.launch(safeHandler) {
            repository.updatePlaylistDetails(playlistId, name, description)
            emitToast(if (strings().isEnglish) "Playlist updated" else "Плейлист обновлён", kind = VolnaToastKind.SUCCESS)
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
            emitToast(
                if (strings().isEnglish) "Track info updated" else "Теги трека обновлены",
                kind = VolnaToastKind.SUCCESS
            )
        }
    }

    fun updateTracksBatchMetadata(
        trackIds: List<String>,
        artist: String?,
        album: String?,
        genreTag: String?,
        artworkUrl: String?
    ) {
        if (trackIds.isEmpty()) return
        viewModelScope.launch(safeHandler) {
            repository.updateTracksBatchMetadata(trackIds, artist, album, genreTag, artworkUrl)
            emitToast(
                if (strings().isEnglish) "Updated tags for ${trackIds.size} tracks"
                else "Теги обновлены для треков: ${trackIds.size}",
                kind = VolnaToastKind.SUCCESS
            )
        }
    }

    suspend fun copyCoverArtFromUri(uri: Uri): String? = repository.copyCoverArtFromUri(uri)

    fun likeTracksBatch(trackIds: List<String>, liked: Boolean = true) {
        if (trackIds.isEmpty()) return
        viewModelScope.launch(safeHandler) {
            repository.setLikedBatch(trackIds, liked)
            emitToast(
                if (strings().isEnglish) "Updated ${trackIds.size} tracks" else "Обновлено треков: ${trackIds.size}",
                kind = VolnaToastKind.SUCCESS
            )
        }
    }

    fun addTracksToQueueBatch(tracks: List<Track>) {
        tracks.forEach { playerManager.addToQueue(it, playNext = false) }
        if (tracks.isNotEmpty()) {
            emitToast(
                if (strings().isEnglish) "Added ${tracks.size} tracks to queue" else "Добавлено в очередь: ${tracks.size}",
                kind = VolnaToastKind.SUCCESS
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
            emitToast(
                if (strings().isEnglish) "Deleted ${trackIds.size} tracks" else "Удалено треков: ${trackIds.size}",
                kind = VolnaToastKind.DELETE
            )
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch(safeHandler) {
            val ok = repository.exportBackupToUri(uri)
            emitToast(
                if (ok) {
                    if (strings().isEnglish) "Backup exported successfully" else "Резервная копия сохранена"
                } else {
                    if (strings().isEnglish) "Backup export failed" else "Ошибка сохранения резервной копии"
                },
                kind = if (ok) VolnaToastKind.SUCCESS else VolnaToastKind.WARNING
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
            emitToast(
                if (count > 0) {
                    if (strings().isEnglish) "Backup restored ($count items)" else "Восстановлено из копии: $count"
                } else {
                    if (strings().isEnglish) "Invalid backup file" else "Не удалось прочитать файл копии"
                },
                kind = if (count > 0) VolnaToastKind.SUCCESS else VolnaToastKind.WARNING
            )
        }
    }

    fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        viewModelScope.launch(safeHandler) {
            repository.removeTrackFromPlaylist(playlistId, trackId)
            emitToast(
                if (strings().isEnglish) "Removed from playlist" else "Удалено из плейлиста",
                kind = VolnaToastKind.DELETE
            )
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch(safeHandler) {
            repository.deletePlaylist(playlistId)
            emitToast(
                if (strings().isEnglish) "Playlist deleted" else "Плейлист удалён",
                kind = VolnaToastKind.DELETE
            )
        }
    }

    fun setOfflineOnlyMode(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setOfflineOnlyMode(enabled) }
        emitToast(strings().toastSettingUpdated, kind = VolnaToastKind.INFO)
    }

    fun setDarkThemePref(mode: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setDarkThemePref(mode) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.SUCCESS)
    }

    fun setDynamicColorPref(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setDynamicColorPref(enabled) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.SUCCESS)
    }

    fun setLanguagePref(lang: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setLanguagePref(lang) }
        emitToast(strings().toastSettingUpdated, kind = VolnaToastKind.SUCCESS)
    }

    fun setBlurEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setBlurEnabled(enabled) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.INFO)
    }

    fun setBlurRadiusDp(radiusDp: Float) {
        viewModelScope.launch(safeHandler) { repository.prefs.setBlurRadiusDp(radiusDp) }
    }

    fun setPlayerCoverSizeDp(sizeDp: Float) {
        viewModelScope.launch(safeHandler) { repository.prefs.setPlayerCoverSizeDp(sizeDp) }
    }

    fun setAnimationsLevel(level: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setAnimationsLevel(level) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.INFO)
    }

    fun setAudioQuality(quality: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setAudioQuality(quality) }
        emitToast(strings().toastSettingUpdated, kind = VolnaToastKind.SUCCESS)
    }

    fun setCrossfadeSec(seconds: Int) {
        viewModelScope.launch(safeHandler) { repository.prefs.setCrossfadeSec(seconds) }
    }

    fun setAccentPalettePreset(preset: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setAccentPalettePreset(preset) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.SUCCESS)
    }

    fun setGlassOpacity(opacity: Float) {
        viewModelScope.launch(safeHandler) { repository.prefs.setGlassOpacity(opacity) }
    }

    fun setWidgetBgPreset(preset: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setWidgetBgPreset(preset) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.INFO)
    }

    fun setWidgetOpacity(opacity: Float) {
        viewModelScope.launch(safeHandler) { repository.prefs.setWidgetOpacity(opacity) }
    }

    fun setCrossfadeCurve(curve: String) {
        playerManager.setCrossfadeCurve(curve)
        viewModelScope.launch(safeHandler) { repository.prefs.setCrossfadeCurve(curve) }
        emitToast(strings().toastSettingUpdated, kind = VolnaToastKind.INFO)
    }

    fun setSleepTimerFadeOut(enabled: Boolean) {
        playerManager.setSleepTimerFadeOutEnabled(enabled)
        viewModelScope.launch(safeHandler) { repository.prefs.setSleepTimerFadeOut(enabled) }
    }

    fun saveCurrentEqProfileForDevice(deviceName: String) {
        val clean = deviceName.trim()
        if (clean.isBlank()) return
        val profile = AudioEffectsManager.toDeviceProfile(clean)
        viewModelScope.launch(safeHandler) {
            repository.prefs.saveDeviceEqProfile(profile)
            emitToast(
                if (strings().isEnglish) "Saved EQ profile for $clean"
                else "Профиль EQ сохранён для $clean",
                kind = VolnaToastKind.SUCCESS
            )
        }
    }

    fun applyEqProfileForDevice(deviceName: String) {
        val profile = savedDeviceProfiles.value[deviceName] ?: return
        AudioEffectsManager.applyDeviceProfile(profile)
        persistEffects()
        emitToast(
            if (strings().isEnglish) "Applied EQ profile for $deviceName"
            else "Включён профиль EQ: $deviceName",
            kind = VolnaToastKind.SUCCESS
        )
    }

    fun deleteDeviceEqProfile(deviceName: String) {
        viewModelScope.launch(safeHandler) {
            repository.prefs.removeDeviceEqProfile(deviceName)
            emitToast("${strings().toastProfileRemoved}: $deviceName", kind = VolnaToastKind.DELETE)
        }
    }

    fun setAutoScanEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) {
            repository.prefs.setAutoScanEnabled(enabled)
            if (enabled && settingsState.value.watchedFolderUris.isNotEmpty()) {
                rescanWatchedFolders(showMessageIfZero = false)
            }
        }
        emitToast(strings().toastSettingUpdated, kind = VolnaToastKind.INFO)
    }

    fun rescanWatchedFolders(showMessageIfZero: Boolean = true) {
        if (_isScanningFolders.value) return
        viewModelScope.launch(safeHandler) {
            _isScanningFolders.value = true
            val added = repository.rescanWatchedFolders()
            _isScanningFolders.value = false
            val en = strings().isEnglish
            if (added > 0) {
                emitToast(
                    if (en) "Auto-scan found $added new tracks"
                    else "Автосканирование нашло новых треков: $added",
                    kind = VolnaToastKind.SUCCESS
                )
            } else if (showMessageIfZero) {
                emitToast(
                    if (en) "No new audio files found in watched folders"
                    else "Новых аудиофайлов в отслеживаемых папках не найдено",
                    kind = VolnaToastKind.INFO
                )
            }
        }
    }

    fun scanDeviceAudioLibrary(showMessageIfZero: Boolean = false) {
        if (_isScanningFolders.value) return
        viewModelScope.launch(safeHandler) {
            _isScanningFolders.value = true
            val added = try {
                repository.scanDeviceMediaStore()
            } finally {
                _isScanningFolders.value = false
            }
            val en = strings().isEnglish
            if (added > 0) {
                emitToast(
                    if (en) "Found $added audio tracks on device"
                    else "Найдено треков на устройстве: $added",
                    kind = VolnaToastKind.SUCCESS
                )
            } else if (showMessageIfZero) {
                emitToast(
                    if (en) "Device audio library is up to date"
                    else "Новых треков на устройстве не найдено",
                    kind = VolnaToastKind.INFO
                )
            }
        }
    }

    fun removeWatchedFolder(uriString: String) {
        viewModelScope.launch(safeHandler) {
            repository.prefs.removeWatchedFolderUri(uriString)
            emitToast(strings().toastFolderRemoved, kind = VolnaToastKind.DELETE)
        }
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
        emitToast(strings().toastSettingUpdated, kind = VolnaToastKind.INFO)
    }

    fun purgeBundledDemoTracks() {
        viewModelScope.launch(safeHandler) {
            repository.prefs.setHideBundledDemoTracks(true)
            repository.purgeBundledDemoTracks()
            refreshOfflineStorageSize()
            emitToast(
                if (strings().isEnglish) "Built-in demo tracks removed"
                else "Встроенные демо-треки удалены",
                kind = VolnaToastKind.DELETE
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
            emitToast(
                if (strings().isEnglish) "Removed “${track.title}”"
                else "Трек «${track.title}» удалён",
                kind = VolnaToastKind.DELETE
            )
        }
    }

    fun setMiniPlayerGesturesEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setMiniPlayerGesturesEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setHapticsEnabled(enabled) }
    }

    fun addExcludedFolderHint(hint: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.addExcludedFolderHint(hint) }
    }

    fun removeExcludedFolderHint(hint: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.removeExcludedFolderHint(hint) }
    }

    fun setMinTracksPerAlbum(count: Int) {
        viewModelScope.launch(safeHandler) { repository.prefs.setMinTracksPerAlbum(count) }
    }

    fun setCoverCacheLimitMb(mb: Int) {
        viewModelScope.launch(safeHandler) { repository.prefs.setCoverCacheLimitMb(mb) }
    }

    fun setAutoScanLrcEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setAutoScanLrcEnabled(enabled) }
    }

    fun rescanAllLrcAndMetadata() {
        if (_isScanningFolders.value) return
        viewModelScope.launch(safeHandler) {
            _isScanningFolders.value = true
            val (added, updatedLrc) = repository.rescanAllLrcAndMetadata()
            _isScanningFolders.value = false
            val en = strings().isEnglish
            emitToast(
                if (en) "Rescan done: +$added tracks, $updatedLrc LRC files"
                else "Сканирование завершено: +$added треков, LRC: $updatedLrc",
                kind = VolnaToastKind.SUCCESS
            )
        }
    }

    fun rebuildDatabaseIndex() {
        if (_isScanningFolders.value) return
        viewModelScope.launch(safeHandler) {
            _isScanningFolders.value = true
            val removed = repository.rebuildLocalDatabaseIndex()
            _isScanningFolders.value = false
            val en = strings().isEnglish
            emitToast(
                if (en) "Index rebuilt (cleaned $removed missing entries)"
                else "Индекс базы обновлён (удалено недоступных: $removed)",
                kind = VolnaToastKind.SUCCESS
            )
        }
    }

    fun setKeepPlayingOnTaskRemove(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setKeepPlayingOnTaskRemove(enabled) }
    }

    fun setPersistShuffleEnabled(enabled: Boolean) {
        playerManager.updatePersistShuffleEnabled(enabled)
        viewModelScope.launch(safeHandler) { repository.prefs.setPersistShuffleEnabled(enabled) }
    }

    fun setShowQueueHistory(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setShowQueueHistory(enabled) }
    }

    fun setResumeOnHeadphonesReconnect(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setResumeOnHeadphonesReconnect(enabled) }
    }

    fun setSmoothCornersEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setSmoothCornersEnabled(enabled) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.INFO)
    }

    fun setShowScrollbar(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setShowScrollbar(enabled) }
    }

    fun setShowPlayerFileInfo(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setShowPlayerFileInfo(enabled) }
    }

    fun setCollageTemplate(template: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setCollageTemplate(template) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.SUCCESS)
    }

    fun setAutoSwitchCollage(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setAutoSwitchCollage(enabled) }
    }

    fun setNavBarStyle(style: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setNavBarStyle(style) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.INFO)
    }

    fun setNavBarCompact(compact: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setNavBarCompact(compact) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.INFO)
    }

    fun setNavBarCornerRadiusDp(radiusDp: Float) {
        viewModelScope.launch(safeHandler) { repository.prefs.setNavBarCornerRadiusDp(radiusDp) }
    }

    fun setImmersiveLyricsMode(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setImmersiveLyricsMode(enabled) }
    }

    fun setDefaultStartTab(tab: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setDefaultStartTab(tab) }
        emitToast(strings().toastSettingUpdated, kind = VolnaToastKind.INFO)
    }

    fun setLibraryGridFolders(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setLibraryGridFolders(enabled) }
    }

    fun setBackGestureNavigatesFolders(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setBackGestureNavigatesFolders(enabled) }
    }

    fun setTapBackgroundDismissesPlayer(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setTapBackgroundDismissesPlayer(enabled) }
    }

    fun setNavTransitionStyle(style: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setNavTransitionStyle(style) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.INFO)
    }

    fun setPlayerArtworkStyle(style: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setPlayerArtworkStyle(style) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.SUCCESS)
    }

    fun setLyricsFontSizeScale(scale: Float) {
        viewModelScope.launch(safeHandler) { repository.prefs.setLyricsFontSizeScale(scale) }
    }

    fun setLyricsCentered(centered: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setLyricsCentered(centered) }
    }

    fun setKeepScreenOnInPlayer(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setKeepScreenOnInPlayer(enabled) }
    }

    fun setShakeToSkipEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setShakeToSkipEnabled(enabled) }
    }

    fun setSwipeCoverToSkipEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setSwipeCoverToSkipEnabled(enabled) }
    }

    fun setShowMiniPlayerProgress(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setShowMiniPlayerProgress(enabled) }
    }

    fun setDefaultPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        playerManager.setPlaybackSpeed(clamped)
        viewModelScope.launch(safeHandler) { repository.prefs.setDefaultPlaybackSpeed(clamped) }
    }

    fun clearSearchHistory() {
        _recentSearches.value = emptyList()
        emitToast(
            if (strings().isEnglish) "Recent searches cleared" else "История поиска очищена",
            kind = VolnaToastKind.DELETE
        )
    }

    fun resetDspToFlat() {
        AudioEffectsManager.setEnabled(false)
        AudioEffectsManager.selectPreset(EqPreset.NORMAL)
        AudioEffectsManager.setBassBoost(0)
        AudioEffectsManager.setLoudnessEnabled(false)
        AudioEffectsManager.setVirtualizerEnabled(false)
        AudioEffectsManager.setStereoBalance(0f)
        AudioEffectsManager.setMonoAudioEnabled(false)
        AudioEffectsManager.setNormalizeVolumeEnabled(false)
        AudioEffectsManager.setSkipSilenceEnabled(false)
        AudioEffectsManager.setAudioPitch(1.0f)
        playerManager.updateSkipSilenceState(false)
        playerManager.setAudioPitch(1.0f)
        playerManager.setPlaybackSpeed(1.0f)
        viewModelScope.launch(safeHandler) {
            repository.prefs.setStereoBalance(0f)
            repository.prefs.setMonoAudioEnabled(false)
            repository.prefs.setNormalizeVolumeEnabled(false)
            repository.prefs.setSkipSilenceEnabled(false)
            repository.prefs.setAudioPitch(1.0f)
            repository.prefs.setDefaultPlaybackSpeed(1.0f)
            persistEffects()
        }
        emitToast(
            if (strings().isEnglish) "EQ & DSP reset to neutral" else "Эквалайзер и DSP сброшены",
            kind = VolnaToastKind.WARNING
        )
    }

    fun startSpotifyLogin(forceDialog: Boolean = false) {
        viewModelScope.launch(safeHandler) {
            repository.startSpotifyLogin(forceDialog = forceDialog)
                .onSuccess { uri ->
                    SpotifyPkceHelper.launchAuthFlow(getApplication(), uri)
                }
                .onFailure { err ->
                    emitToast(
                        err.message ?: if (strings().isEnglish) "Could not open Spotify login" else "Не удалось открыть вход Spotify",
                        kind = VolnaToastKind.WARNING
                    )
                }
        }
    }

    fun handleSpotifyCallback(uri: Uri) {
        viewModelScope.launch(safeHandler) {
            _isSyncingSpotify.value = true
            repository.handleSpotifyCallback(uri)
                .onSuccess { msg -> emitToast(msg, kind = VolnaToastKind.SUCCESS) }
                .onFailure { err ->
                    emitToast(
                        err.message ?: if (strings().isEnglish) "Spotify login failed" else "Ошибка входа Spotify",
                        kind = VolnaToastKind.WARNING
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
                    emitToast(
                        if (strings().isEnglish) "Synced $count tracks" else "Синхронизировано треков: $count",
                        kind = VolnaToastKind.SUCCESS
                    )
                }
                .onFailure { err ->
                    emitToast(
                        err.message ?: if (strings().isEnglish) "Spotify sync failed" else "Ошибка синхронизации Spotify",
                        kind = VolnaToastKind.WARNING
                    )
                }
            _isSyncingSpotify.value = false
        }
    }

    fun disconnectSpotify() {
        viewModelScope.launch(safeHandler) {
            repository.disconnectSpotify()
            emitToast(
                if (strings().isEnglish) "Spotify disconnected" else "Аккаунт Spotify отключён",
                kind = VolnaToastKind.WARNING
            )
        }
    }

    fun setCustomProfileName(name: String) {
        viewModelScope.launch(safeHandler) {
            repository.prefs.setCustomProfileName(name)
            emitToast(strings().profileSavedToast, kind = VolnaToastKind.SUCCESS)
        }
    }

    fun updateCustomAvatarFromUri(uri: Uri) {
        viewModelScope.launch(safeHandler) {
            val savedUri = repository.copyProfileAvatarFromUri(uri)
            if (savedUri != null) {
                repository.prefs.setCustomProfileAvatarUri(savedUri)
                emitToast(strings().profileSavedToast, kind = VolnaToastKind.SUCCESS)
            }
        }
    }

    fun clearCustomAvatar() {
        viewModelScope.launch(safeHandler) {
            repository.deleteCustomAvatarFiles()
            repository.prefs.setCustomProfileAvatarUri(null)
            emitToast(strings().profileSavedToast, kind = VolnaToastKind.INFO)
        }
    }

    fun setHasCompletedOnboarding(completed: Boolean) {
        _onboardingJustCompleted.value = completed
        viewModelScope.launch(safeHandler) {
            repository.prefs.setHasCompletedOnboarding(completed)
        }
    }

    fun setPlaylistCoverZoomOnPause(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setPlaylistCoverZoomOnPause(enabled) }
    }

    fun setPlayerVisualizerEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setPlayerVisualizerEnabled(enabled) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.INFO)
    }

    fun setPlayerVisualizerStyle(style: String) {
        viewModelScope.launch(safeHandler) { repository.prefs.setPlayerVisualizerStyle(style) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.SUCCESS)
    }

    fun setMotionBlurEnabled(enabled: Boolean) {
        viewModelScope.launch(safeHandler) { repository.prefs.setMotionBlurEnabled(enabled) }
        emitToast(strings().toastThemeUpdated, kind = VolnaToastKind.INFO)
    }

    fun setCustomSpotifyClientId(clientId: String) {
        viewModelScope.launch(safeHandler) {
            repository.prefs.setCustomSpotifyClientId(clientId)
            val cleaned = clientId.trim()
            emitToast(
                when {
                    cleaned.isNotBlank() && strings().isEnglish -> "Spotify Client ID saved"
                    cleaned.isNotBlank() -> "Spotify Client ID сохранён"
                    strings().isEnglish -> "Custom Spotify Client ID cleared"
                    else -> "Пользовательский Client ID очищен"
                },
                kind = if (cleaned.isNotBlank()) VolnaToastKind.SUCCESS else VolnaToastKind.DELETE
            )
        }
    }

    fun saveClientIdAndConnectSpotify(clientId: String, forceDialog: Boolean = false) {
        viewModelScope.launch(safeHandler) {
            val cleaned = clientId.trim()
            if (cleaned.isNotBlank()) {
                repository.prefs.setCustomSpotifyClientId(cleaned)
            }
            repository.startSpotifyLogin(forceDialog = forceDialog)
                .onSuccess { uri ->
                    SpotifyPkceHelper.launchAuthFlow(getApplication(), uri)
                }
                .onFailure { err ->
                    emitToast(
                        err.message ?: if (strings().isEnglish) "Could not open Spotify login" else "Не удалось открыть вход Spotify",
                        kind = VolnaToastKind.WARNING
                    )
                }
        }
    }

    private fun applyUserVisibilityFilters(
        tracks: List<Track>,
        config: VisibilityFilterConfig
    ): List<Track> {
        val minDurationMs = config.minTrackDurationSec * 1000L
        val excluded = config.excludedFolderHints
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
        return tracks.filter { track ->
            val demoAllowed = !(config.hideBundledDemoTracks && track.sourceType == TrackSource.BUNDLED)
            val durationAllowed = !config.hideShortTracksEnabled ||
                track.durationMs <= 0L ||
                track.durationMs >= minDurationMs
            val pathStr = (track.localCachePath ?: track.streamUri ?: "").lowercase()
            val folderAllowed = excluded.isEmpty() || track.sourceType != TrackSource.LOCAL_FILE ||
                excluded.none { hint -> pathStr.contains(hint) }
            demoAllowed && durationAllowed && folderAllowed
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

internal fun matchesTrackQuery(track: Track, rawQuery: String): Boolean {
    val clean = normalizeSearchToken(rawQuery)
    if (clean.isBlank()) return true
    val tokens = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
    val haystack = buildString {
        append(normalizeSearchToken(track.title)).append(' ')
        append(normalizeSearchToken(track.artist)).append(' ')
        append(normalizeSearchToken(track.album)).append(' ')
        append(normalizeSearchToken(track.genreTag)).append(' ')
        append(normalizeSearchToken(track.audioFormat)).append(' ')
        if (!track.lyrics.isNullOrBlank()) {
            append(normalizeSearchToken(track.lyrics))
        }
    }
    return tokens.all { token ->
        expandSearchAliases(token).any { variant -> haystack.contains(variant) }
    }
}

private fun expandSearchAliases(token: String): List<String> = when (token) {
    "акустика", "акустический", "acoustic" -> listOf("акустик", "acoustic", "чиллаут")
    "чиллаут", "чилл", "chillout", "chill" -> listOf("чилл", "chill", "lo-fi")
    "лоу-фай", "лоуфай", "lofi", "lo-fi" -> listOf("lo-fi", "lofi", "лоу-фай", "чилл")
    "синт", "синтвейв", "ретровейв", "synth", "synthwave" -> listOf("синт", "synth", "ретровейв")
    "эмбиент", "ambient" -> listOf("эмби", "ambient")
    "электроника", "electronic", "electro" -> listOf("электр", "electronic", "синт")
    "lossless", "hi-res", "hires", "flac" -> listOf("flac", "wav", "alac", "opus", "352")
    else -> listOf(token)
}

private fun normalizeSearchToken(text: String): String =
    text.trim().lowercase(Locale.ROOT).replace('ё', 'е')
