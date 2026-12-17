package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.LruCache
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.graphics.createBitmap
import com.example.MainActivity
import com.example.R
import com.example.player.VolnaPlaybackService
import com.example.ui.components.resolveDrawableRes
import kotlin.math.max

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
    private const val KEY_WIDGET_BG_PRESET = "widget_bg_preset"
    private const val KEY_WIDGET_OPACITY = "widget_opacity"
    private const val KEY_APP_ACCENT = "app_accent_preset"

    const val ACTION_CMD_PLAY_PAUSE = "com.example.volna.WIDGET_CMD_PLAY_PAUSE"
    const val ACTION_CMD_NEXT = "com.example.volna.WIDGET_CMD_NEXT"
    const val ACTION_CMD_PREV = "com.example.volna.WIDGET_CMD_PREV"
    const val ACTION_CMD_TOGGLE_LIKE = "com.example.volna.WIDGET_CMD_TOGGLE_LIKE"
    const val ACTION_CMD_SHUFFLE_ALL = "com.example.volna.WIDGET_CMD_SHUFFLE_ALL"
    const val ACTION_CMD_PLAY_LIKED = "com.example.volna.WIDGET_CMD_PLAY_LIKED"
    const val ACTION_CMD_PLAY_OFFLINE = "com.example.volna.WIDGET_CMD_PLAY_OFFLINE"

    @Volatile
    private var lastWidgetPushAtMs = 0L
    @Volatile
    private var lastCachedTitle: String? = null
    @Volatile
    private var lastCachedPlaying: Boolean? = null
    @Volatile
    private var lastCachedLiked: Boolean? = null
    @Volatile
    private var cachedHasActiveWidgets: Boolean? = null
    @Volatile
    private var lastWidgetPresenceCheckMs = 0L

    private val roundedArtworkCache = object : LruCache<String, Bitmap>(12) {}

    private fun hasActiveWidgets(context: Context, allowCache: Boolean): Boolean {
        val now = System.currentTimeMillis()
        val cached = cachedHasActiveWidgets
        if (allowCache && cached != null && now - lastWidgetPresenceCheckMs < 10_000L) {
            return cached
        }
        val manager = AppWidgetManager.getInstance(context)
        val active = manager.getAppWidgetIds(ComponentName(context, VolnaWidgetProvider::class.java)).isNotEmpty() ||
            manager.getAppWidgetIds(ComponentName(context, VolnaExpandedWidgetProvider::class.java)).isNotEmpty() ||
            manager.getAppWidgetIds(ComponentName(context, VolnaSquareWidgetProvider::class.java)).isNotEmpty() ||
            manager.getAppWidgetIds(ComponentName(context, VolnaMixWidgetProvider::class.java)).isNotEmpty()
        cachedHasActiveWidgets = active
        lastWidgetPresenceCheckMs = now
        return active
    }

    private fun buildRoundedArtworkBitmap(
        context: Context,
        artworkRes: Int,
        sizePx: Int,
        cornerFraction: Float
    ): Bitmap? {
        val key = "$artworkRes:$sizePx:$cornerFraction"
        roundedArtworkCache.get(key)?.let { cached ->
            if (!cached.isRecycled) return cached
        }
        return runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, artworkRes, boundsOpts)
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            var sample = 1
            while ((srcW / sample) > sizePx * 2 && (srcH / sample) > sizePx * 2) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = BitmapFactory.decodeResource(context.resources, artworkRes, decodeOpts)
                ?: return null

            val out = createBitmap(sizePx, sizePx)
            val canvas = Canvas(out)
            val shader = BitmapShader(decoded, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            val scale = max(sizePx.toFloat() / decoded.width, sizePx.toFloat() / decoded.height)
            val dx = (sizePx - decoded.width * scale) * 0.5f
            val dy = (sizePx - decoded.height * scale) * 0.5f
            val matrix = Matrix().apply {
                setScale(scale, scale)
                postTranslate(dx, dy)
            }
            shader.setLocalMatrix(matrix)

            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                this.shader = shader
            }
            val radius = sizePx * cornerFraction
            canvas.drawRoundRect(RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat()), radius, radius, paint)
            if (decoded != out) decoded.recycle()
            roundedArtworkCache.put(key, out)
            out
        }.getOrNull()
    }

    private fun RemoteViews.setRoundedArtwork(
        context: Context,
        artworkRes: Int,
        sizePx: Int,
        cornerFraction: Float
    ) {
        val rounded = buildRoundedArtworkBitmap(context, artworkRes, sizePx, cornerFraction)
        if (rounded != null) {
            setImageViewBitmap(R.id.widget_artwork, rounded)
        } else {
            setImageViewResource(R.id.widget_artwork, artworkRes)
        }
    }

    fun updateAppearance(
        context: Context,
        bgPreset: String,
        opacity: Float,
        accentPreset: String
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putString(KEY_WIDGET_BG_PRESET, bgPreset)
            putFloat(KEY_WIDGET_OPACITY, opacity.coerceIn(0.60f, 1.0f))
            putString(KEY_APP_ACCENT, accentPreset)
        }
        refreshAllWidgetProviders(context)
    }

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
        val now = System.currentTimeMillis()
        if (!force && !hasActiveWidgets(context, allowCache = true)) {
            return
        }
        if (!force &&
            lastCachedPlaying != null &&
            lastCachedTitle == title &&
            lastCachedPlaying == isPlaying &&
            lastCachedLiked == isLiked &&
            now - lastWidgetPushAtMs < 1500L
        ) {
            return
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val prevTitle = prefs.getString(KEY_TITLE, null)
        val prevPlaying = prefs.getBoolean(KEY_IS_PLAYING, false)
        val prevLiked = prefs.getBoolean(KEY_IS_LIKED, false)

        val metadataChanged = prevTitle != title || prevPlaying != isPlaying || prevLiked != isLiked
        if (!force && !metadataChanged && now - lastWidgetPushAtMs < 1500L) {
            lastCachedTitle = title
            lastCachedPlaying = isPlaying
            lastCachedLiked = isLiked
            return
        }
        lastWidgetPushAtMs = now
        lastCachedTitle = title
        lastCachedPlaying = isPlaying
        lastCachedLiked = isLiked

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
            lastCachedLiked = isLiked
            prefs.edit { putBoolean(KEY_IS_LIKED, isLiked) }
            refreshAllWidgetProviders(context)
        }
    }

    fun getCurrentSavedTrackId(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_TRACK_ID, null)

    fun refreshAllWidgetProviders(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        var anyActive = false

        val pillIds = manager.getAppWidgetIds(ComponentName(context, VolnaWidgetProvider::class.java))
        if (pillIds.isNotEmpty()) {
            anyActive = true
            val views = buildPillRemoteViews(context)
            pillIds.forEach { manager.updateAppWidget(it, views) }
        }

        val expandedIds = manager.getAppWidgetIds(ComponentName(context, VolnaExpandedWidgetProvider::class.java))
        if (expandedIds.isNotEmpty()) {
            anyActive = true
            val views = buildExpandedRemoteViews(context)
            expandedIds.forEach { manager.updateAppWidget(it, views) }
        }

        val squareIds = manager.getAppWidgetIds(ComponentName(context, VolnaSquareWidgetProvider::class.java))
        if (squareIds.isNotEmpty()) {
            anyActive = true
            val views = buildSquareRemoteViews(context)
            squareIds.forEach { manager.updateAppWidget(it, views) }
        }

        val mixIds = manager.getAppWidgetIds(ComponentName(context, VolnaMixWidgetProvider::class.java))
        if (mixIds.isNotEmpty()) {
            anyActive = true
            val views = buildMixRemoteViews(context)
            mixIds.forEach { manager.updateAppWidget(it, views) }
        }

        cachedHasActiveWidgets = anyActive
        lastWidgetPresenceCheckMs = System.currentTimeMillis()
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
        val progressPercent: Int,
        val bgRgb: Int,
        val bgAlpha: Int,
        val isDarkBg: Boolean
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

        val bgPreset = prefs.getString(KEY_WIDGET_BG_PRESET, "match_app") ?: "match_app"
        val opacity = prefs.getFloat(KEY_WIDGET_OPACITY, 0.92f).coerceIn(0.60f, 1.0f)
        val appAccent = prefs.getString(KEY_APP_ACCENT, "dynamic") ?: "dynamic"
        val isSystemDark = (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES

        val effectiveKey = if (bgPreset == "match_app") {
            if (isSystemDark) {
                when (appAccent) {
                    "ocean" -> "ocean"
                    "emerald" -> "emerald"
                    "sunset" -> "sunset"
                    "violet" -> "violet"
                    else -> "obsidian"
                }
            } else {
                "frost"
            }
        } else {
            bgPreset
        }

        val (bgRgb, isDarkBg) = when (effectiveKey) {
            "obsidian" -> 0xFF14181E.toInt() to true
            "ocean" -> 0xFF0E2130.toInt() to true
            "emerald" -> 0xFF0E241B.toInt() to true
            "sunset" -> 0xFF281912.toInt() to true
            "violet" -> 0xFF1E172E.toInt() to true
            "frost" -> 0xFFF3F5F8.toInt() to false
            else -> ContextCompat.getColor(context, R.color.widget_surface) to isSystemDark
        }
        val bgAlpha = (opacity * 255f).toInt().coerceIn(140, 255)

        return WidgetSnapshot(title, artist, isPlaying, artRes, format, isLiked, progressPct, bgRgb, bgAlpha, isDarkBg)
    }

    private fun applyWidgetBackground(views: RemoteViews, s: WidgetSnapshot, hasTextViews: Boolean = true) {
        views.setInt(R.id.widget_bg_layer, "setColorFilter", s.bgRgb)
        views.setInt(R.id.widget_bg_layer, "setImageAlpha", s.bgAlpha)
        if (hasTextViews) {
            val titleColor = if (s.isDarkBg) 0xFFF2F6FA.toInt() else 0xFF141B22.toInt()
            val subColor = if (s.isDarkBg) 0xFFB0C0CE.toInt() else 0xFF516070.toInt()
            views.setTextColor(R.id.widget_title, titleColor)
            views.setTextColor(R.id.widget_artist, subColor)
        }
    }

    fun buildPillRemoteViews(context: Context): RemoteViews {
        val s = readSnapshot(context)
        return RemoteViews(context.packageName, R.layout.volna_widget).apply {
            applyWidgetBackground(this, s)
            setTextViewText(R.id.widget_title, s.title)
            setTextViewText(R.id.widget_artist, s.artist)
            setRoundedArtwork(context, s.artworkRes, sizePx = 160, cornerFraction = 0.26f)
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
            applyWidgetBackground(this, s)
            setTextViewText(R.id.widget_title, s.title)
            setTextViewText(R.id.widget_artist, s.artist)
            setTextViewText(R.id.widget_format_badge, s.audioFormat)
            setRoundedArtwork(context, s.artworkRes, sizePx = 220, cornerFraction = 0.24f)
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
            applyWidgetBackground(this, s, hasTextViews = false)
            setInt(R.id.widget_artwork, "setImageAlpha", s.bgAlpha)
            setTextViewText(R.id.widget_title, s.title)
            setTextViewText(R.id.widget_artist, s.artist)
            setRoundedArtwork(context, s.artworkRes, sizePx = 320, cornerFraction = 0.14f)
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
            applyWidgetBackground(this, s)
            setTextViewText(R.id.widget_title, s.title)
            setTextViewText(R.id.widget_artist, s.artist)
            setRoundedArtwork(context, s.artworkRes, sizePx = 150, cornerFraction = 0.26f)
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
