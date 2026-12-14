package com.example.player

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.R
import com.example.data.MusicRepository
import com.example.data.model.Track
import com.example.widget.VolnaWidgetUpdater
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.File

/**
 * Media3 MediaSessionService with custom VolnaStereoDspProcessor (L/R balance, mono, normalize, beat meter),
 * consecutive error protection, wake lock, skipSilence sync, cold-start widget safety, and transport controls.
 */
class VolnaPlaybackService : MediaSessionService() {

    companion object {
        const val ACTION_WIDGET_PLAY_PAUSE = "com.example.volna.WIDGET_PLAY_PAUSE"
        const val ACTION_WIDGET_NEXT = "com.example.volna.WIDGET_NEXT"
        const val ACTION_WIDGET_PREV = "com.example.volna.WIDGET_PREV"
        const val ACTION_WIDGET_TOGGLE_LIKE = "com.example.volna.WIDGET_TOGGLE_LIKE"
        const val ACTION_WIDGET_SHUFFLE_ALL = "com.example.volna.WIDGET_SHUFFLE_ALL"
        const val ACTION_WIDGET_PLAY_LIKED = "com.example.volna.WIDGET_PLAY_LIKED"
        const val ACTION_WIDGET_PLAY_OFFLINE = "com.example.volna.WIDGET_PLAY_OFFLINE"
        private const val FALLBACK_CHANNEL_ID = "volna_playback_boot"
        private const val FALLBACK_NOTIF_ID = 9042
    }

    private var mediaSession: MediaSession? = null
    private var consecutiveErrors = 0
    @Volatile
    private var keepPlayingOnTaskRemove: Boolean = true
    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate + CoroutineExceptionHandler { _, _ -> }
    )

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()

        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                // Keep PCM 16-bit output so VolnaStereoDspProcessor always runs on all phones and tablets
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(false)
                    .setAudioProcessors(arrayOf(VolnaStereoDspProcessor))
                    .build()
            }
        }

        val dataSourceFactory = DefaultDataSource.Factory(this)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val player = ExoPlayer.Builder(this, renderersFactory)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        serviceScope.launch {
            AudioEffectsManager.state
                .map { it.skipSilenceEnabled }
                .distinctUntilChanged()
                .collect { enabled ->
                    player.skipSilenceEnabled = enabled
                }
        }

        serviceScope.launch {
            MusicRepository.getInstance(applicationContext).settingsFlow
                .map { it.keepPlayingOnTaskRemove }
                .distinctUntilChanged()
                .collect { keep ->
                    keepPlayingOnTaskRemove = keep
                }
        }

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                AudioEffectsManager.attachToSession(audioSessionId)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) consecutiveErrors = 0
                else VolnaStereoDspProcessor.resetMeter()
                pushWidgetSnapshot(player)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                pushWidgetSnapshot(player)
            }

            override fun onPlayerError(error: PlaybackException) {
                consecutiveErrors++
                if (consecutiveErrors <= 3 && player.hasNextMediaItem()) {
                    player.seekToNextMediaItem()
                    player.prepare()
                    player.play()
                } else {
                    consecutiveErrors = 0
                    player.pause()
                }
            }
        })

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivityPendingIntent)
            .build()
    }

    private fun pushWidgetSnapshot(player: Player) {
        val item = player.currentMediaItem
        val meta = item?.mediaMetadata
        val extras = meta?.extras
        VolnaWidgetUpdater.updateState(
            context = this,
            trackId = item?.mediaId,
            title = meta?.title?.toString(),
            artist = meta?.artist?.toString(),
            isPlaying = player.isPlaying,
            artworkResName = extras?.getString("artworkResName"),
            audioFormat = extras?.getString("audioFormat"),
            isLiked = extras?.getBoolean("isLiked", false) ?: false,
            positionMs = player.currentPosition.coerceAtLeast(0L),
            durationMs = player.duration.takeIf { it > 0L } ?: 0L,
            force = true
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val player = mediaSession?.player
        val action = intent?.action
        if (player != null && action != null) {
            val isMixAction = action == ACTION_WIDGET_SHUFFLE_ALL ||
                action == ACTION_WIDGET_PLAY_LIKED ||
                action == ACTION_WIDGET_PLAY_OFFLINE
            val isTransportAction = action == ACTION_WIDGET_PLAY_PAUSE ||
                action == ACTION_WIDGET_NEXT ||
                action == ACTION_WIDGET_PREV ||
                action == ACTION_WIDGET_TOGGLE_LIKE

            if (isMixAction || (isTransportAction && player.mediaItemCount == 0)) {
                // Immediately promote to foreground to avoid Android 12+ ForegroundServiceDidNotStartInTimeException
                ensureColdStartForegroundNotification()
                restoreAndRunWidgetAction(player, action)
            } else if (isTransportAction) {
                when (action) {
                    ACTION_WIDGET_PLAY_PAUSE -> {
                        if (player.isPlaying) player.pause()
                        else if (player.mediaItemCount > 0) {
                            if (player.playbackState == Player.STATE_IDLE) player.prepare()
                            player.play()
                        }
                    }
                    ACTION_WIDGET_NEXT -> {
                        if (player.hasNextMediaItem()) player.seekToNextMediaItem()
                        else if (player.mediaItemCount > 0) player.seekTo(0, 0L)
                    }
                    ACTION_WIDGET_PREV -> {
                        if (player.currentPosition > 3000L) player.seekTo(0L)
                        else if (player.hasPreviousMediaItem()) player.seekToPreviousMediaItem()
                        else player.seekTo(0L)
                    }
                    ACTION_WIDGET_TOGGLE_LIKE -> {
                        toggleCurrentTrackLikeFromWidget(player, wasColdStart = false)
                    }
                }
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    private fun toggleCurrentTrackLikeFromWidget(player: Player, wasColdStart: Boolean) {
        val trackId = player.currentMediaItem?.mediaId ?: VolnaWidgetUpdater.getCurrentSavedTrackId(this)
        if (trackId.isNullOrBlank()) {
            if (wasColdStart) {
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            return
        }
        serviceScope.launch {
            val repo = MusicRepository.getInstance(applicationContext)
            val allTracks = runCatching { repo.allTracksFlow.first() }.getOrDefault(emptyList())
            val track = allTracks.find { it.id == trackId }
            if (track != null) {
                val newLiked = !track.isLiked
                repo.toggleLike(track.id, track.isLiked)
                player.currentMediaItem?.mediaMetadata?.extras?.putBoolean("isLiked", newLiked)
                VolnaWidgetUpdater.updateLikeIfCurrent(applicationContext, track.id, newLiked)
            }
            if (wasColdStart && !player.isPlaying) {
                ServiceCompat.stopForeground(this@VolnaPlaybackService, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
    }

    private fun ensureColdStartForegroundNotification() {
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm != null) {
            if (nm.getNotificationChannel(FALLBACK_CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    FALLBACK_CHANNEL_ID,
                    getString(R.string.app_name),
                    NotificationManager.IMPORTANCE_LOW
                )
                nm.createNotificationChannel(ch)
            }
        }
        val notif = NotificationCompat.Builder(this, FALLBACK_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_volna_wave_notif)
            .setContentTitle(getString(R.string.app_name))
            .setOngoing(true)
            .setSilent(true)
            .build()

        runCatching {
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else 0
            ServiceCompat.startForeground(this, FALLBACK_NOTIF_ID, notif, type)
        }
    }

    private fun restoreAndRunWidgetAction(player: Player, action: String) {
        if (action == ACTION_WIDGET_TOGGLE_LIKE) {
            toggleCurrentTrackLikeFromWidget(player, wasColdStart = true)
            return
        }
        serviceScope.launch {
            val repo = MusicRepository.getInstance(applicationContext)
            val allTracks = runCatching { repo.allTracksFlow.first() }.getOrDefault(emptyList())
            val playableAll = allTracks.filter { !it.localCachePath.isNullOrBlank() || !it.streamUri.isNullOrBlank() }

            if (action == ACTION_WIDGET_SHUFFLE_ALL || action == ACTION_WIDGET_PLAY_LIKED || action == ACTION_WIDGET_PLAY_OFFLINE) {
                val chosen = when (action) {
                    ACTION_WIDGET_PLAY_LIKED -> playableAll.filter { it.isLiked }.ifEmpty { playableAll }
                    ACTION_WIDGET_PLAY_OFFLINE -> playableAll.filter { it.isPlayableOffline }.ifEmpty { playableAll }
                    else -> playableAll.shuffled()
                }
                val items = chosen.mapNotNull { it.toServiceMediaItem() }
                if (items.isEmpty()) {
                    ServiceCompat.stopForeground(this@VolnaPlaybackService, ServiceCompat.STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    return@launch
                }
                player.setMediaItems(items, 0, 0L)
                player.prepare()
                player.play()
                return@launch
            }

            val session = runCatching { repo.prefs.getPlaybackSession() }.getOrNull()
            val byId = allTracks.associateBy { it.id }

            val queue = if (session != null && session.queueIds.isNotEmpty()) {
                session.queueIds.mapNotNull { byId[it] }
            } else {
                listOfNotNull(session?.trackId?.let { byId[it] })
            }.ifEmpty { playableAll }

            val items = queue.mapNotNull { it.toServiceMediaItem() }
            if (items.isEmpty()) {
                ServiceCompat.stopForeground(this@VolnaPlaybackService, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
                return@launch
            }

            val baseIdx = session?.queueIndex?.coerceIn(0, items.lastIndex) ?: 0
            val targetIdx = when (action) {
                ACTION_WIDGET_NEXT -> (baseIdx + 1) % items.size
                ACTION_WIDGET_PREV -> if (baseIdx > 0) baseIdx - 1 else 0
                else -> baseIdx
            }
            val startPos = if (action == ACTION_WIDGET_PLAY_PAUSE) {
                (session?.positionMs ?: 0L).coerceAtLeast(0L)
            } else 0L

            player.setMediaItems(items, targetIdx, startPos)
            player.prepare()
            player.play()
        }
    }

    private fun Track.toServiceMediaItem(): MediaItem? {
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
        val meta = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setExtras(extras)
            .build()
        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(uriString)
            .setMediaMetadata(meta)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !keepPlayingOnTaskRemove || !player.playWhenReady || player.mediaItemCount == 0) {
            player?.pause()
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        VolnaStereoDspProcessor.resetMeter()
        AudioEffectsManager.release()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }
}
