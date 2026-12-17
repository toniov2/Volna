package com.example.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.MusicRepository
import com.example.data.local.PersistedPlaybackSession
import com.example.data.model.PlaybackProgress
import com.example.data.model.PlaybackUiState
import com.example.data.model.RepeatMode
import com.example.data.model.Track
import com.example.widget.VolnaWidgetUpdater
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class PlaybackControllerManager(
    private val context: Context,
    private val repository: MusicRepository
) {
    private val safeHandler = CoroutineExceptionHandler { _, _ -> }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate + safeHandler)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null

    private val _uiState = MutableStateFlow(PlaybackUiState())
    val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

    private val _progress = MutableStateFlow(PlaybackProgress())
    val progress: StateFlow<PlaybackProgress> = _progress.asStateFlow()

    private val _playbackErrors = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val playbackErrors: SharedFlow<String> = _playbackErrors.asSharedFlow()

    private val trackLookup = mutableMapOf<String, Track>()
    private var accumulatedListenMs = 0L
    private var currentListeningTrack: Track? = null
    private var sessionSaveTick = 0
    private var pendingPlayRequest: Triple<List<Track>, Int, Long>? = null
    private var consecutiveErrorCount = 0
    private var restoredInitialSession = false
    private var persistShuffleEnabled = true
    private var crossfadeCurve = "s_curve"
    private var sleepTimerFadeOut = true
    private var seekGuardUntilMs = 0L

    private fun resolveEffectivePlaying(mc: MediaController): Boolean {
        val withinSeekWindow = System.currentTimeMillis() < seekGuardUntilMs &&
            mc.playWhenReady &&
            mc.playbackState != Player.STATE_IDLE &&
            mc.playbackState != Player.STATE_ENDED
        return if (withinSeekWindow) true else mc.isPlaying
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) consecutiveErrorCount = 0
            else if (System.currentTimeMillis() >= seekGuardUntilMs) flushListeningTime()
            syncFromPlayer()
            if (System.currentTimeMillis() >= seekGuardUntilMs) {
                persistSessionSnapshot()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncFromPlayer()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            flushListeningTime()
            _uiState.update { it.copy(abLoopStartMs = null, abLoopEndMs = null) }
            syncFromPlayer()
            currentListeningTrack = _uiState.value.currentTrack
            persistSessionSnapshot()
            mediaItem?.mediaId?.let { id ->
                scope.launch { repository.markTrackPlayed(id) }
            }
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _uiState.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
            persistSessionSnapshot()
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _uiState.update { it.copy(repeatMode = mapRepeatMode(repeatMode)) }
            persistSessionSnapshot()
        }

        override fun onPlayerError(error: PlaybackException) {
            _playbackErrors.tryEmit(error.localizedMessage ?: "Playback error")
            consecutiveErrorCount++
            val mc = controller ?: return
            if (consecutiveErrorCount <= 3 && mc.hasNextMediaItem()) {
                mc.seekToNextMediaItem()
                mc.prepare()
                mc.play()
            } else {
                consecutiveErrorCount = 0
                mc.pause()
                syncFromPlayer()
            }
        }
    }

    fun connect() {
        if (controller != null || controllerFuture != null) return
        val sessionToken = SessionToken(context, ComponentName(context, VolnaPlaybackService::class.java))
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching { future.get() }.onSuccess { mc ->
                    if (controllerFuture !== future || future.isCancelled) {
                        runCatching { mc.release() }
                        return@addListener
                    }
                    controller = mc
                    mc.addListener(playerListener)
                    applySpeedAndPitch(mc)
                    val pending = pendingPlayRequest
                    pendingPlayRequest = null
                    if (pending != null) {
                        playTracks(pending.first, pending.second, startPositionMs = pending.third)
                    } else {
                        syncFromPlayer()
                    }
                    startProgressLoop()
                }.onFailure {
                    if (controllerFuture === future) controllerFuture = null
                }
            },
            MoreExecutors.directExecutor()
        )
    }

    fun disconnect() {
        flushListeningTime()
        persistSessionSnapshot()
        progressJob?.cancel()
        progressJob = null
        controller?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        controller = null
    }

    fun release() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        disconnect()
        scope.cancel()
    }

    fun updateTrackCatalogSnapshot(tracks: List<Track>) {
        tracks.forEach { trackLookup[it.id] = it }
        _uiState.update { state ->
            val updatedCurrent = state.currentTrack?.let { trackLookup[it.id] ?: it }
            val updatedQueue = state.queue.map { trackLookup[it.id] ?: it }
            state.copy(currentTrack = updatedCurrent, queue = updatedQueue)
        }
        if (!restoredInitialSession && tracks.isNotEmpty() && _uiState.value.currentTrack == null) {
            restoredInitialSession = true
            scope.launch { restoreLastSessionInternal(tracks) }
        }
    }

    private suspend fun restoreLastSessionInternal(catalog: List<Track>) {
        if (_uiState.value.currentTrack != null) return
        val session = runCatching { repository.prefs.getPlaybackSession() }.getOrNull() ?: return
        val trackId = session.trackId ?: return
        val byId = catalog.associateBy { it.id }
        val restoredQueue = session.queueIds.mapNotNull { byId[it] }.ifEmpty {
            listOfNotNull(byId[trackId])
        }
        if (restoredQueue.isEmpty()) return
        val idx = restoredQueue.indexOfFirst { it.id == trackId }.let {
            if (it >= 0) it else session.queueIndex.coerceIn(0, restoredQueue.lastIndex)
        }
        val current = restoredQueue[idx]
        val pos = if (current.durationMs > 0L) {
            session.positionMs.coerceIn(0L, current.durationMs)
        } else {
            session.positionMs.coerceAtLeast(0L)
        }
        val repeatEnum = runCatching { RepeatMode.valueOf(session.repeatMode) }.getOrDefault(RepeatMode.OFF)
        val restoredShuffle = if (persistShuffleEnabled) session.shuffleEnabled else false

        _progress.value = PlaybackProgress(positionMs = pos, durationMs = current.durationMs)
        _uiState.update {
            it.copy(
                currentTrack = current,
                queue = restoredQueue,
                currentQueueIndex = idx,
                isPlaying = false,
                positionMs = pos,
                durationMs = current.durationMs,
                shuffleEnabled = restoredShuffle,
                repeatMode = repeatEnum,
                playbackSpeed = session.speed
            )
        }
        updateWidgetForTrack(current, isPlaying = false, positionMs = pos, durationMs = current.durationMs)

        controller?.let { mc ->
            val mediaItems = restoredQueue.mapNotNull { it.toMediaItem() }
            if (mediaItems.isNotEmpty()) {
                mc.setMediaItems(mediaItems, idx.coerceIn(0, mediaItems.lastIndex), pos)
                mc.shuffleModeEnabled = restoredShuffle
                mc.repeatMode = when (repeatEnum) {
                    RepeatMode.ALL -> Player.REPEAT_MODE_ALL
                    RepeatMode.ONE -> Player.REPEAT_MODE_ONE
                    RepeatMode.OFF -> Player.REPEAT_MODE_OFF
                }
                mc.prepare()
                mc.pause()
            }
        }
    }

    fun updatePersistShuffleEnabled(enabled: Boolean) {
        persistShuffleEnabled = enabled
    }

    fun updateOfflineOnlyState(enabled: Boolean) {
        _uiState.update { it.copy(isOfflineOnlyMode = enabled) }
    }

    fun updateDrivingMode(enabled: Boolean) {
        _uiState.update { it.copy(drivingModeEnabled = enabled) }
    }

    fun updateSkipSilenceState(enabled: Boolean) {
        _uiState.update { it.copy(skipSilenceEnabled = enabled) }
    }

    fun setCrossfadeSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(0, 8)
        _uiState.update { it.copy(crossfadeSec = clamped) }
        if (clamped == 0) {
            controller?.volume = 1f
        }
    }

    fun playTracks(tracks: List<Track>, startIndex: Int = 0, startPositionMs: Long = 0L) {
        val playable = filterPlayable(tracks)
        if (playable.isEmpty()) return

        val safeIndex = startIndex.coerceIn(0, playable.lastIndex)
        playable.forEach { trackLookup[it.id] = it }

        val mediaItems = playable.mapNotNull { it.toMediaItem() }
        if (mediaItems.isEmpty()) return

        consecutiveErrorCount = 0
        val mc = controller
        if (mc != null) {
            pendingPlayRequest = null
            mc.volume = 1f
            mc.setMediaItems(mediaItems, safeIndex, startPositionMs.coerceAtLeast(0L))
            if (!persistShuffleEnabled && mc.shuffleModeEnabled) {
                mc.shuffleModeEnabled = false
            }
            applySpeedAndPitch(mc)
            mc.prepare()
            mc.play()
        } else {
            pendingPlayRequest = Triple(playable, safeIndex, startPositionMs)
            connect()
        }

        val current = playable[safeIndex]
        val safeStartPos = startPositionMs.coerceAtLeast(0L)
        flushListeningTime()
        currentListeningTrack = current
        _progress.value = PlaybackProgress(positionMs = safeStartPos, durationMs = current.durationMs)
        _uiState.update {
            it.copy(
                currentTrack = current,
                queue = playable,
                currentQueueIndex = safeIndex,
                isPlaying = true,
                durationMs = current.durationMs,
                positionMs = safeStartPos,
                abLoopStartMs = null,
                abLoopEndMs = null
            )
        }
        updateWidgetForTrack(current, isPlaying = true, positionMs = safeStartPos, durationMs = current.durationMs)
        persistSessionSnapshot()
        scope.launch { repository.markTrackPlayed(current.id) }
    }

    fun playSingleTrack(track: Track, contextList: List<Track> = listOf(track)) {
        val idx = contextList.indexOfFirst { it.id == track.id }.let { if (it >= 0) it else 0 }
        val list = if (contextList.isEmpty()) listOf(track) else contextList
        playTracks(list, idx)
    }

    fun resumeIfHasTrackOrStart(fallbackTracks: List<Track>) {
        val state = _uiState.value
        val mc = controller
        if (state.currentTrack != null && !state.isPlaying) {
            if (mc != null && mc.mediaItemCount > 0) {
                mc.play()
                _uiState.update { it.copy(isPlaying = true) }
            } else {
                playTracks(
                    state.queue.ifEmpty { listOf(state.currentTrack) },
                    state.currentQueueIndex.coerceAtLeast(0),
                    _progress.value.positionMs
                )
            }
        } else if (state.currentTrack == null && fallbackTracks.isNotEmpty()) {
            playTracks(fallbackTracks, 0)
        }
    }

    fun addToQueue(track: Track, playNext: Boolean) {
        val mc = controller
        val item = track.toMediaItem() ?: return
        trackLookup[track.id] = track

        val currentQueue = _uiState.value.queue.toMutableList()
        if (currentQueue.isEmpty() || mc == null) {
            playSingleTrack(track, listOf(track))
            return
        }

        val insertIdx = if (playNext) {
            (_uiState.value.currentQueueIndex + 1).coerceIn(0, currentQueue.size)
        } else {
            currentQueue.size
        }
        currentQueue.add(insertIdx, track)
        mc.addMediaItem(insertIdx, item)
        _uiState.update { it.copy(queue = currentQueue) }
        persistSessionSnapshot()
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val mc = controller ?: return
        val currentQueue = _uiState.value.queue.toMutableList()
        if (fromIndex !in currentQueue.indices || toIndex !in currentQueue.indices || fromIndex == toIndex) return
        val item = currentQueue.removeAt(fromIndex)
        currentQueue.add(toIndex, item)
        mc.moveMediaItem(fromIndex, toIndex)
        _uiState.update {
            it.copy(
                queue = currentQueue,
                currentQueueIndex = mc.currentMediaItemIndex
            )
        }
        persistSessionSnapshot()
    }

    fun clearQueueExceptCurrent() {
        val mc = controller ?: return
        val currentIdx = mc.currentMediaItemIndex
        val currentTrack = _uiState.value.queue.getOrNull(currentIdx) ?: _uiState.value.currentTrack ?: return
        if (mc.mediaItemCount <= 1) return
        if (currentIdx + 1 < mc.mediaItemCount) {
            mc.removeMediaItems(currentIdx + 1, mc.mediaItemCount)
        }
        if (currentIdx > 0) {
            mc.removeMediaItems(0, currentIdx)
        }
        _uiState.update {
            it.copy(
                queue = listOf(currentTrack),
                currentQueueIndex = 0
            )
        }
        persistSessionSnapshot()
    }

    fun shuffleUpcomingQueue() {
        val mc = controller ?: return
        val currentIdx = mc.currentMediaItemIndex
        val queue = _uiState.value.queue
        if (queue.size <= 2 || currentIdx !in queue.indices) return
        val head = queue.take(currentIdx + 1)
        val upcomingShuffled = queue.drop(currentIdx + 1).shuffled()
        val rebuilt = head + upcomingShuffled
        val newItems = upcomingShuffled.mapNotNull { it.toMediaItem() }
        if (currentIdx + 1 < mc.mediaItemCount) {
            mc.removeMediaItems(currentIdx + 1, mc.mediaItemCount)
        }
        mc.addMediaItems(newItems)
        _uiState.update { it.copy(queue = rebuilt) }
        persistSessionSnapshot()
    }

    fun togglePlayPause() {
        val mc = controller ?: run {
            val state = _uiState.value
            if (state.queue.isNotEmpty()) {
                playTracks(state.queue, state.currentQueueIndex.coerceAtLeast(0), _progress.value.positionMs)
            }
            return
        }
        seekGuardUntilMs = 0L
        if (mc.isPlaying) {
            mc.pause()
            _uiState.update { it.copy(isPlaying = false) }
            updateWidgetForTrack(_uiState.value.currentTrack, false)
        } else {
            val state = _uiState.value
            if ((mc.playbackState == Player.STATE_IDLE || mc.mediaItemCount == 0) && state.queue.isNotEmpty()) {
                val idx = state.currentQueueIndex.coerceAtLeast(0)
                playTracks(state.queue, idx, _progress.value.positionMs)
            } else {
                mc.play()
                _uiState.update { it.copy(isPlaying = true) }
                updateWidgetForTrack(state.currentTrack, true)
            }
        }
    }

    fun stopPlayback() {
        val mc = controller ?: return
        mc.pause()
        mc.seekTo(0L)
        _progress.update { it.copy(positionMs = 0L) }
        _uiState.update { it.copy(isPlaying = false, positionMs = 0L) }
        updateWidgetForTrack(_uiState.value.currentTrack, false, positionMs = 0L)
    }

    fun dismissMiniPlayer() {
        pendingPlayRequest = null
        controller?.let { mc ->
            mc.stop()
            mc.clearMediaItems()
        }
        _progress.value = PlaybackProgress()
        _uiState.update {
            it.copy(
                currentTrack = null,
                queue = emptyList(),
                currentQueueIndex = 0,
                isPlaying = false,
                positionMs = 0L,
                durationMs = 0L,
                abLoopStartMs = null,
                abLoopEndMs = null
            )
        }
        updateWidgetForTrack(null, false, positionMs = 0L, durationMs = 0L)
        scope.launch(Dispatchers.IO + safeHandler) {
            repository.prefs.savePlaybackSession(PersistedPlaybackSession())
        }
    }

    fun seekTo(positionMs: Long) {
        val duration = _progress.value.durationMs.takeIf { it > 0L } ?: _uiState.value.durationMs.coerceAtLeast(0L)
        val clamped = if (duration > 0L) positionMs.coerceIn(0L, duration) else positionMs.coerceAtLeast(0L)
        seekGuardUntilMs = System.currentTimeMillis() + 900L
        val mc = controller
        if (mc != null && mc.mediaItemCount > 0) {
            mc.seekTo(clamped)
        }
        _progress.value = PlaybackProgress(positionMs = clamped, durationMs = duration)
        _uiState.update { it.copy(positionMs = clamped) }
    }

    fun seekByDelta(deltaMs: Long) {
        val current = controller?.currentPosition ?: _progress.value.positionMs
        seekTo(current + deltaMs)
    }

    fun skipNext() {
        val mc = controller ?: return
        if (mc.mediaItemCount == 0) return
        seekGuardUntilMs = System.currentTimeMillis() + 650L
        if (mc.hasNextMediaItem()) {
            mc.seekToNextMediaItem()
        } else if (_uiState.value.queue.isNotEmpty()) {
            mc.seekTo(0, 0L)
        }
    }

    fun skipPrevious() {
        val mc = controller ?: return
        if (mc.mediaItemCount == 0) return
        seekGuardUntilMs = System.currentTimeMillis() + 650L
        if (mc.currentPosition > 3000L) {
            mc.seekTo(0L)
        } else if (mc.hasPreviousMediaItem()) {
            mc.seekToPreviousMediaItem()
        } else {
            mc.seekTo(0L)
        }
    }

    fun jumpToQueueIndex(index: Int) {
        val mc = controller ?: return
        if (index in 0 until mc.mediaItemCount) {
            mc.seekTo(index, 0L)
            mc.play()
        }
    }

    fun removeFromQueue(index: Int) {
        val mc = controller ?: return
        val currentQueue = _uiState.value.queue.toMutableList()
        if (index in currentQueue.indices && currentQueue.size > 1) {
            currentQueue.removeAt(index)
            mc.removeMediaItem(index)
            val safeIdx = mc.currentMediaItemIndex.coerceIn(0, currentQueue.lastIndex)
            _uiState.update { it.copy(queue = currentQueue, currentQueueIndex = safeIdx) }
            syncFromPlayer()
            persistSessionSnapshot()
        }
    }

    fun toggleShuffle() {
        val mc = controller ?: return
        mc.shuffleModeEnabled = !mc.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val mc = controller ?: return
        mc.repeatMode = when (mc.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val safeSpeed = speed.coerceIn(0.5f, 2.0f)
        _uiState.update { it.copy(playbackSpeed = safeSpeed) }
        controller?.let { applySpeedAndPitch(it) }
    }

    fun setAudioPitch(pitch: Float) {
        val safePitch = pitch.coerceIn(0.75f, 1.25f)
        _uiState.update { it.copy(audioPitch = safePitch) }
        controller?.let { applySpeedAndPitch(it) }
    }

    private fun applySpeedAndPitch(mc: MediaController) {
        val s = _uiState.value
        mc.playbackParameters = PlaybackParameters(s.playbackSpeed, s.audioPitch)
    }

    fun cyclePlaybackSpeed() {
        val nextSpeed = when {
            _uiState.value.playbackSpeed < 1.1f -> 1.25f
            _uiState.value.playbackSpeed < 1.4f -> 1.5f
            _uiState.value.playbackSpeed < 1.8f -> 0.85f
            else -> 1.0f
        }
        setPlaybackSpeed(nextSpeed)
    }

    fun toggleAbLoopPoint() {
        val pos = controller?.currentPosition ?: _progress.value.positionMs
        val currentStart = _uiState.value.abLoopStartMs
        val currentEnd = _uiState.value.abLoopEndMs
        when {
            currentStart == null -> {
                _uiState.update { it.copy(abLoopStartMs = pos, abLoopEndMs = null) }
            }
            currentEnd == null -> {
                val safeEnd = (pos).coerceAtLeast(currentStart + 1500L)
                _uiState.update { it.copy(abLoopEndMs = safeEnd) }
            }
            else -> {
                _uiState.update { it.copy(abLoopStartMs = null, abLoopEndMs = null) }
            }
        }
    }

    fun clearAbLoop() {
        _uiState.update { it.copy(abLoopStartMs = null, abLoopEndMs = null) }
    }

    fun setCrossfadeCurve(curve: String) {
        crossfadeCurve = curve
    }

    fun setSleepTimerFadeOutEnabled(enabled: Boolean) {
        sleepTimerFadeOut = enabled
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        sleepTimerJob?.cancel()
        if (minutes == null || minutes <= 0) {
            controller?.volume = 1f
            _uiState.update { it.copy(sleepTimerRemainingSec = null) }
            return
        }
        var remaining = minutes * 60
        _uiState.update { it.copy(sleepTimerRemainingSec = remaining) }
        sleepTimerJob = scope.launch {
            while (remaining > 0 && isActive) {
                delay(1000L)
                remaining--
                // Optional smooth 10-second fade-out before sleeping
                if (sleepTimerFadeOut && remaining in 1..10) {
                    controller?.volume = (remaining / 10f).coerceIn(0.08f, 1f)
                } else if (!sleepTimerFadeOut && controller?.volume != 1f) {
                    controller?.volume = 1f
                }
                _uiState.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            if (remaining <= 0) {
                controller?.pause()
                controller?.volume = 1f
                _uiState.update { it.copy(isPlaying = false, sleepTimerRemainingSec = null) }
            }
        }
    }

    private fun filterPlayable(tracks: List<Track>): List<Track> {
        val offlineOnly = _uiState.value.isOfflineOnlyMode
        return tracks.filter { track ->
            val hasMedia = !track.localCachePath.isNullOrBlank() || !track.streamUri.isNullOrBlank()
            if (offlineOnly) track.isPlayableOffline else hasMedia
        }
    }

    private fun Track.toMediaItem(): MediaItem? {
        val uriString = when {
            !localCachePath.isNullOrBlank() -> {
                if (localCachePath.startsWith("content://") || localCachePath.startsWith("file://")) {
                    localCachePath
                } else {
                    Uri.fromFile(File(localCachePath)).toString()
                }
            }
            !streamUri.isNullOrBlank() -> streamUri
            else -> return null
        }

        val extras = Bundle().apply {
            artworkResName?.let { putString("artworkResName", it) }
            putString("audioFormat", audioFormat)
            putBoolean("isLiked", isLiked)
        }
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setExtras(extras)
            .build()

        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(uriString)
            .setMediaMetadata(metadata)
            .build()
    }

    private fun syncFromPlayer() {
        val mc = controller ?: return
        if (mc.mediaItemCount == 0 && _uiState.value.currentTrack != null) {
            // Keep restored paused snapshot when MediaController hasn't loaded items yet
            return
        }
        val currentMediaId = mc.currentMediaItem?.mediaId
        val matchedTrack = currentMediaId?.let { trackLookup[it] } ?: _uiState.value.currentTrack
        val duration = mc.duration.takeIf { it > 0L } ?: matchedTrack?.durationMs ?: 0L
        val pos = mc.currentPosition.coerceAtLeast(0L)
        val effectivePlaying = resolveEffectivePlaying(mc)
        _progress.value = PlaybackProgress(positionMs = pos, durationMs = duration)
        _uiState.update { state ->
            state.copy(
                currentTrack = matchedTrack,
                currentQueueIndex = mc.currentMediaItemIndex,
                isPlaying = effectivePlaying,
                isBuffering = mc.playbackState == Player.STATE_BUFFERING,
                positionMs = pos,
                durationMs = duration,
                shuffleEnabled = mc.shuffleModeEnabled,
                repeatMode = mapRepeatMode(mc.repeatMode)
            )
        }
        updateWidgetForTrack(
            track = matchedTrack,
            isPlaying = effectivePlaying,
            positionMs = pos,
            durationMs = duration,
            force = true
        )
    }

    private fun updateWidgetForTrack(
        track: Track?,
        isPlaying: Boolean,
        positionMs: Long = _progress.value.positionMs,
        durationMs: Long = track?.durationMs ?: _progress.value.durationMs,
        force: Boolean = true
    ) {
        scope.launch(Dispatchers.Default + safeHandler) {
            VolnaWidgetUpdater.updateState(
                context = context,
                trackId = track?.id,
                title = track?.title,
                artist = track?.artist,
                isPlaying = isPlaying,
                artworkResName = track?.artworkResName,
                audioFormat = track?.audioFormat,
                isLiked = track?.isLiked ?: false,
                positionMs = positionMs,
                durationMs = durationMs,
                force = force
            )
        }
    }

    private fun persistSessionSnapshot() {
        val state = _uiState.value
        val track = state.currentTrack ?: return
        val queueSnapshot = state.queue
        val queueIdx = state.currentQueueIndex.coerceAtLeast(0)
        val posMs = _progress.value.positionMs
        val shuffle = if (persistShuffleEnabled) state.shuffleEnabled else false
        val repeatName = state.repeatMode.name
        val speed = state.playbackSpeed
        scope.launch(Dispatchers.IO + safeHandler) {
            val snapshot = PersistedPlaybackSession(
                trackId = track.id,
                queueIds = queueSnapshot.map { it.id },
                queueIndex = queueIdx,
                positionMs = posMs,
                shuffleEnabled = shuffle,
                repeatMode = repeatName,
                speed = speed
            )
            repository.prefs.savePlaybackSession(snapshot)
        }
    }

    private fun flushListeningTime() {
        val delta = accumulatedListenMs
        val loggedTrack = currentListeningTrack ?: _uiState.value.currentTrack
        if (delta > 0L) {
            accumulatedListenMs = 0L
            scope.launch(Dispatchers.IO + safeHandler) {
                if (loggedTrack != null) {
                    repository.recordListeningSegment(loggedTrack, delta)
                } else {
                    repository.prefs.addListeningTimeMs(delta)
                }
            }
        }
    }

    private var lastAbSeekAtMs = 0L

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mc = controller
                if (mc != null && mc.isPlaying) {
                    val pos = mc.currentPosition.coerceAtLeast(0L)
                    val duration = mc.duration.takeIf { it > 0L }
                        ?: _progress.value.durationMs.takeIf { it > 0L }
                        ?: _uiState.value.durationMs

                    // A-B Loop enforcement with seek debounce to avoid stutter while buffering
                    val stateSnap = _uiState.value
                    val abStart = stateSnap.abLoopStartMs
                    val abEnd = stateSnap.abLoopEndMs
                    val nowMs = System.currentTimeMillis()
                    if (abStart != null && abEnd != null && pos >= abEnd && nowMs - lastAbSeekAtMs >= 800L) {
                        lastAbSeekAtMs = nowMs
                        mc.seekTo(abStart)
                    }

                    // Crossfade volume envelope (unless sleep timer fade-out active)
                    val sleepRem = stateSnap.sleepTimerRemainingSec
                    if (sleepRem == null || !sleepTimerFadeOut || sleepRem > 10) {
                        val cfMs = stateSnap.crossfadeSec * 1000L
                        if (cfMs > 0L && duration > cfMs * 2L) {
                            val tIn = (pos.toFloat() / (cfMs * 0.6f)).coerceIn(0f, 1f)
                            val remaining = (duration - pos).coerceAtLeast(0L)
                            val tOut = (remaining.toFloat() / cfMs.toFloat()).coerceIn(0f, 1f)
                            val t = minOf(tIn, tOut)
                            val curved = when (crossfadeCurve) {
                                "linear" -> t
                                "log" -> (kotlin.math.ln(1f + t * 9f) / kotlin.math.ln(10f))
                                else -> t * t * (3f - 2f * t) // S-curve smoothstep
                            }
                            mc.volume = curved.coerceIn(0.12f, 1f)
                        } else if (mc.volume < 0.99f) {
                            mc.volume = 1f
                        }
                    }

                    accumulatedListenMs += 250L
                    if (accumulatedListenMs >= 10_000L) {
                        flushListeningTime()
                    }
                    sessionSaveTick++
                    if (sessionSaveTick >= 20) {
                        sessionSaveTick = 0
                        persistSessionSnapshot()
                    }

                    val prevProg = _progress.value
                    if (prevProg.positionMs != pos || prevProg.durationMs != duration) {
                        _progress.value = PlaybackProgress(positionMs = pos, durationMs = duration)
                    }
                    updateWidgetForTrack(
                        track = stateSnap.currentTrack,
                        isPlaying = true,
                        positionMs = pos,
                        durationMs = duration,
                        force = false
                    )
                }
                delay(250L)
            }
        }
    }

    private fun mapRepeatMode(mode: Int): RepeatMode = when (mode) {
        Player.REPEAT_MODE_ALL -> RepeatMode.ALL
        Player.REPEAT_MODE_ONE -> RepeatMode.ONE
        else -> RepeatMode.OFF
    }
}
