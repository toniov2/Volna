package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.example.MainActivity
import com.example.R
import com.example.player.VolnaPlaybackService
import com.example.ui.components.resolveDrawableRes

object VolnaWidgetUpdater {

    private const val PREFS_NAME = "volna_widget_prefs"
    private const val KEY_TRACK_ID = "track_id"
    private const val KEY_TITLE = "title"
    private const val KEY_ARTIST = "artist"
    private const val KEY_IS_PLAYING = "is_playing"
    private const val KEY_ART_RES = "art_res"
    private const val KEY_FORMAT = "audio_format"
    private const val KEY_IS_LIKED = "is_liked"
    private const val KEY_POS_MS = "pos_ms"
    private const val KEY_DUR_MS = "dur_ms"

    const val ACTION_CMD_PLAY_PAUSE = "com.example.volna.WIDGET_CMD_PLAY_PAUSE"
    const val ACTION_CMD_NEXT = "com.example.volna.WIDGET_CMD_NEXT"
    const val ACTION_CMD_PREV = "com.example.volna.WIDGET_CMD_PREV"
    const val ACTION_CMD_TOGGLE_LIKE = "com.example.volna.WIDGET_CMD_TOGGLE_LIKE"
    const val ACTION_CMD_SHUFFLE_ALL = "com.example.volna.WIDGET_CMD_SHUFFLE_ALL"
    const val ACTION_CMD_PLAY_LIKED = "com.example.volna.WIDGET_CMD_PLAY_LIKED"
    const val ACTION_CMD_PLAY_OFFLINE = "com.example.volna.WIDGET_CMD_PLAY_OFFLINE"

    @Volatile
    private var lastWidgetPushAtMs = 0L

    fun updateState(
        context: Context,
        trackId: String?,
        title: String?,
        artist: String?,
        isPlaying: Boolean,
        artworkResName: String?,
        audioFormat: String? = null,
        isLiked: Boolean = false,
        positionMs: Long = 0L,
        durationMs: Long = 0L,
        force: Boolean = true
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val prevTitle = prefs.getString(KEY_TITLE, null)
        val prevPlaying = prefs.getBoolean(KEY_IS_PLAYING, false)
        val prevLiked = prefs.getBoolean(KEY_IS_LIKED, false)

        val now = System.currentTimeMillis()
        val metadataChanged = prevTitle != title || prevPlaying != isPlaying || prevLiked != isLiked
        if (!force && !metadataChanged && now - lastWidgetPushAtMs < 1500L) {
            return
        }
        lastWidgetPushAtMs = now

        prefs.edit {
            putString(KEY_TRACK_ID, trackId)
            putString(KEY_TITLE, title)
            putString(KEY_ARTIST, artist)
            putBoolean(KEY_IS_PLAYING, isPlaying)
            putString(KEY_ART_RES, artworkResName)
            putString(KEY_FORMAT, audioFormat)
            putBoolean(KEY_IS_LIKED, isLiked)
            putLong(KEY_POS_MS, positionMs.coerceAtLeast(0L))
            putLong(KEY_DUR_MS, durationMs.coerceAtLeast(0L))
        }

        refreshAllWidgetProviders(context)
    }

    fun updateLikeIfCurrent(context: Context, trackId: String, isLiked: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getString(KEY_TRACK_ID, null) == trackId) {
            prefs.edit { putBoolean(KEY_IS_LIKED, isLiked) }
            refreshAllWidgetProviders(context)
        }
    }

    fun getCurrentSavedTrackId(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_TRACK_ID, null)

    fun refreshAllWidgetProviders(context: Context) {
        val manager = AppWidgetManager.getInstance(context)

        val pillIds = manager.getAppWidgetIds(ComponentName(context, VolnaWidgetProvider::class.java))
        if (pillIds.isNotEmpty()) {
            val views = buildPillRemoteViews(context)
            pillIds.forEach { manager.updateAppWidget(it, views) }
        }

        val expandedIds = manager.getAppWidgetIds(ComponentName(context, VolnaExpandedWidgetProvider::class.java))
        if (expandedIds.isNotEmpty()) {
            val views = buildExpandedRemoteViews(context)
            expandedIds.forEach { manager.updateAppWidget(it, views) }
        }

        val squareIds = manager.getAppWidgetIds(ComponentName(context, VolnaSquareWidgetProvider::class.java))
        if (squareIds.isNotEmpty()) {
            val views = buildSquareRemoteViews(context)
            squareIds.forEach { manager.updateAppWidget(it, views) }
        }

        val mixIds = manager.getAppWidgetIds(ComponentName(context, VolnaMixWidgetProvider::class.java))
        if (mixIds.isNotEmpty()) {
            val views = buildMixRemoteViews(context)
            mixIds.forEach { manager.updateAppWidget(it, views) }
        }
    }

    fun handleBroadcast(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val serviceAction = when (action) {
            ACTION_CMD_PLAY_PAUSE -> VolnaPlaybackService.ACTION_WIDGET_PLAY_PAUSE
            ACTION_CMD_NEXT -> VolnaPlaybackService.ACTION_WIDGET_NEXT
            ACTION_CMD_PREV -> VolnaPlaybackService.ACTION_WIDGET_PREV
            ACTION_CMD_TOGGLE_LIKE -> VolnaPlaybackService.ACTION_WIDGET_TOGGLE_LIKE
            ACTION_CMD_SHUFFLE_ALL -> VolnaPlaybackService.ACTION_WIDGET_SHUFFLE_ALL
            ACTION_CMD_PLAY_LIKED -> VolnaPlaybackService.ACTION_WIDGET_PLAY_LIKED
            ACTION_CMD_PLAY_OFFLINE -> VolnaPlaybackService.ACTION_WIDGET_PLAY_OFFLINE
            else -> return
        }

        val isMixStarter = action == ACTION_CMD_SHUFFLE_ALL ||
            action == ACTION_CMD_PLAY_LIKED ||
            action == ACTION_CMD_PLAY_OFFLINE

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hasTrack = !prefs.getString(KEY_TITLE, null).isNullOrBlank()
        if (hasTrack || isMixStarter) {
            val svcIntent = Intent(context, VolnaPlaybackService::class.java).apply {
                this.action = serviceAction
            }
            runCatching {
                ContextCompat.startForegroundService(context, svcIntent)
            }.onFailure {
                openApp(context)
            }
        } else {
            openApp(context)
        }
    }

    private fun openApp(context: Context) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        runCatching { context.startActivity(launchIntent) }
    }

    private data class WidgetSnapshot(
        val title: String,
        val artist: String,
        val isPlaying: Boolean,
        val artworkRes: Int,
        val audioFormat: String,
        val isLiked: Boolean,
        val progressPercent: Int
    )

    private fun readSnapshot(context: Context): WidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val title = prefs.getString(KEY_TITLE, null)?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.app_name)
        val artist = prefs.getString(KEY_ARTIST, null)?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.cd_mini_player)
        val isPlaying = prefs.getBoolean(KEY_IS_PLAYING, false)
        val artRes = resolveDrawableRes(prefs.getString(KEY_ART_RES, null))
        val format = prefs.getString(KEY_FORMAT, null)?.takeIf { it.isNotBlank() } ?: "AUDIO"
        val isLiked = prefs.getBoolean(KEY_IS_LIKED, false)
        val pos = prefs.getLong(KEY_POS_MS, 0L)
        val dur = prefs.getLong(KEY_DUR_MS, 0L)
        val progressPct = if (dur > 0L) ((pos * 100L) / dur).toInt().coerceIn(0, 100) else 0
        return WidgetSnapshot(title, artist, isPlaying, artRes, format, isLiked, progressPct)
    }

    fun buildPillRemoteViews(context: Context): RemoteViews {
        val s = readSnapshot(context)
        return RemoteViews(context.packageName, R.layout.volna_widget).apply {
            setTextViewText(R.id.widget_title, s.title)
            setTextViewText(R.id.widget_artist, s.artist)
            setImageViewResource(R.id.widget_artwork, s.artworkRes)
            setImageViewResource(
                R.id.widget_btn_play_pause,
                if (s.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
            )
            setOnClickPendingIntent(R.id.widget_root, openAppPending(context, 100))
            setOnClickPendingIntent(R.id.widget_btn_play_pause, actionBroadcast(context, ACTION_CMD_PLAY_PAUSE, 101))
            setOnClickPendingIntent(R.id.widget_btn_prev, actionBroadcast(context, ACTION_CMD_PREV, 102))
            setOnClickPendingIntent(R.id.widget_btn_next, actionBroadcast(context, ACTION_CMD_NEXT, 103))
        }
    }

    fun buildExpandedRemoteViews(context: Context): RemoteViews {
        val s = readSnapshot(context)
        return RemoteViews(context.packageName, R.layout.volna_widget_expanded).apply {
            setTextViewText(R.id.widget_title, s.title)
            setTextViewText(R.id.widget_artist, s.artist)
            setTextViewText(R.id.widget_format_badge, s.audioFormat)
            setImageViewResource(R.id.widget_artwork, s.artworkRes)
            setProgressBar(R.id.widget_progress, 100, s.progressPercent, false)
            setImageViewResource(
                R.id.widget_btn_play_pause,
                if (s.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
            )
            setImageViewResource(
                R.id.widget_btn_like,
                if (s.isLiked) R.drawable.ic_widget_heart_filled else R.drawable.ic_widget_heart_outline
            )
            setOnClickPendingIntent(R.id.widget_root, openAppPending(context, 200))
            setOnClickPendingIntent(R.id.widget_btn_play_pause, actionBroadcast(context, ACTION_CMD_PLAY_PAUSE, 201))
            setOnClickPendingIntent(R.id.widget_btn_prev, actionBroadcast(context, ACTION_CMD_PREV, 202))
            setOnClickPendingIntent(R.id.widget_btn_next, actionBroadcast(context, ACTION_CMD_NEXT, 203))
            setOnClickPendingIntent(R.id.widget_btn_like, actionBroadcast(context, ACTION_CMD_TOGGLE_LIKE, 204))
        }
    }

    fun buildSquareRemoteViews(context: Context): RemoteViews {
        val s = readSnapshot(context)
        return RemoteViews(context.packageName, R.layout.volna_widget_square).apply {
            setTextViewText(R.id.widget_title, s.title)
            setTextViewText(R.id.widget_artist, s.artist)
            setImageViewResource(R.id.widget_artwork, s.artworkRes)
            setImageViewResource(
                R.id.widget_btn_play_pause,
                if (s.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
            )
            setImageViewResource(
                R.id.widget_btn_like,
                if (s.isLiked) R.drawable.ic_widget_heart_filled else R.drawable.ic_widget_heart_outline
            )
            setOnClickPendingIntent(R.id.widget_root, openAppPending(context, 300))
            setOnClickPendingIntent(R.id.widget_btn_play_pause, actionBroadcast(context, ACTION_CMD_PLAY_PAUSE, 301))
            setOnClickPendingIntent(R.id.widget_btn_next, actionBroadcast(context, ACTION_CMD_NEXT, 302))
            setOnClickPendingIntent(R.id.widget_btn_like, actionBroadcast(context, ACTION_CMD_TOGGLE_LIKE, 303))
        }
    }

    fun buildMixRemoteViews(context: Context): RemoteViews {
        val s = readSnapshot(context)
        return RemoteViews(context.packageName, R.layout.volna_widget_mix).apply {
            setTextViewText(R.id.widget_title, s.title)
            setTextViewText(R.id.widget_artist, s.artist)
            setImageViewResource(R.id.widget_artwork, s.artworkRes)
            setImageViewResource(
                R.id.widget_btn_play_pause,
                if (s.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
            )
            setOnClickPendingIntent(R.id.widget_root, openAppPending(context, 400))
            setOnClickPendingIntent(R.id.widget_btn_play_pause, actionBroadcast(context, ACTION_CMD_PLAY_PAUSE, 401))
            setOnClickPendingIntent(R.id.widget_mix_shuffle, actionBroadcast(context, ACTION_CMD_SHUFFLE_ALL, 402))
            setOnClickPendingIntent(R.id.widget_mix_liked, actionBroadcast(context, ACTION_CMD_PLAY_LIKED, 403))
            setOnClickPendingIntent(R.id.widget_mix_offline, actionBroadcast(context, ACTION_CMD_PLAY_OFFLINE, 404))
        }
    }

    private fun openAppPending(context: Context, reqCode: Int): PendingIntent {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            reqCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun actionBroadcast(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, VolnaWidgetProvider::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
