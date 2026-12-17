package com.example.data.local

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.data.model.LibrarySortMode
import com.example.data.model.SpotifyAuthState
import com.example.data.model.TrackBookmark
import com.example.player.EqPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.volnaDataStore: DataStore<Preferences> by preferencesDataStore(name = "volna_prefs")

@Immutable
data class DeviceEqProfile(
    val deviceName: String,
    val eqEnabled: Boolean = true,
    val presetName: String = EqPreset.NORMAL.name,
    val bandLevelsMillibels: List<Int> = listOf(0, 0, 0, 0, 0),
    val bassBoostStrength: Int = 0,
    val bassBoostEnabled: Boolean = bassBoostStrength > 0,
    val loudnessEnabled: Boolean = false,
    val loudnessGainMb: Int = 400,
    val virtualizerEnabled: Boolean = false,
    val virtualizerStrength: Int = 450,
    val stereoBalance: Float = 0f,
    val monoAudioEnabled: Boolean = false,
    val normalizeVolumeEnabled: Boolean = false
)

fun parseDeviceEqProfilesJson(raw: String): Map<String, DeviceEqProfile> {
    if (raw.isBlank() || raw == "{}") return emptyMap()
    return runCatching {
        val root = org.json.JSONObject(raw)
        val result = linkedMapOf<String, DeviceEqProfile>()
        val keys = root.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val obj = root.optJSONObject(key) ?: continue
            val bandsArr = obj.optJSONArray("bands")
            val bands = if (bandsArr != null && bandsArr.length() > 0) {
                List(bandsArr.length()) { idx -> bandsArr.optInt(idx, 0) }
            } else {
                listOf(0, 0, 0, 0, 0)
            }
            result[key] = DeviceEqProfile(
                deviceName = key,
                eqEnabled = obj.optBoolean("eqEnabled", true),
                presetName = obj.optString("preset", EqPreset.NORMAL.name),
                bandLevelsMillibels = bands,
                bassBoostStrength = obj.optInt("bass", 0).coerceIn(0, 1000),
                bassBoostEnabled = if (obj.has("bassEnabled")) {
                    obj.optBoolean("bassEnabled", false)
                } else {
                    obj.optInt("bass", 0) > 0
                },
                loudnessEnabled = obj.optBoolean("loudness", false),
                loudnessGainMb = obj.optInt("loudnessGain", 400).coerceIn(0, 1500),
                virtualizerEnabled = obj.optBoolean("virtualizer", false),
                virtualizerStrength = obj.optInt("virtStrength", 450).coerceIn(0, 1000),
                stereoBalance = obj.optDouble("balance", 0.0).toFloat().coerceIn(-1f, 1f),
                monoAudioEnabled = obj.optBoolean("mono", false),
                normalizeVolumeEnabled = obj.optBoolean("normalize", false)
            )
        }
        result
    }.getOrDefault(emptyMap())
}

fun serializeDeviceEqProfilesJson(profiles: Map<String, DeviceEqProfile>): String {
    val root = org.json.JSONObject()
    profiles.forEach { (key, profile) ->
        val obj = org.json.JSONObject().apply {
            put("eqEnabled", profile.eqEnabled)
            put("preset", profile.presetName)
            val bandsArr = org.json.JSONArray()
            profile.bandLevelsMillibels.forEach { bandsArr.put(it) }
            put("bands", bandsArr)
            put("bass", profile.bassBoostStrength)
            put("bassEnabled", profile.bassBoostEnabled)
            put("loudness", profile.loudnessEnabled)
            put("loudnessGain", profile.loudnessGainMb)
            put("virtualizer", profile.virtualizerEnabled)
            put("virtStrength", profile.virtualizerStrength)
            put("balance", profile.stereoBalance.toDouble())
            put("mono", profile.monoAudioEnabled)
            put("normalize", profile.normalizeVolumeEnabled)
        }
        root.put(key, obj)
    }
    return root.toString()
}

@Immutable
data class VolnaSettingsState(
    val offlineOnlyMode: Boolean = false,
    val darkThemePref: String = "system", // "system", "dark", "light"
    val dynamicColorPref: Boolean = true,
    val accentPalettePreset: String = "dynamic", // "dynamic", "ocean", "emerald", "sunset", "violet"
    val languagePref: String = "ru", // "system", "ru", "en"
    val blurEnabled: Boolean = false,
    val blurRadiusDp: Float = 24f,
    val glassOpacity: Float = 0.72f, // 0.45f .. 0.95f
    val miniPlayerLuminousGlow: Boolean = true, // iOS 6 luminous non-transparent frosted dock
    val adaptivePaletteEnabled: Boolean = true,
    val frostedPlayerBackdrop: Boolean = false,
    val playerCoverSizeDp: Float = 340f, // 220f .. 390f
    val animationsLevel: String = "expressive", // "expressive", "standard", "minimal"
    val audioQuality: String = "lossless", // "auto", "normal", "high", "lossless"
    val crossfadeSec: Int = 0, // 0, 2, 4, 6, 8
    val crossfadeCurve: String = "s_curve", // "s_curve", "linear", "log"
    val sleepTimerFadeOut: Boolean = true,
    val eqEnabled: Boolean = false,
    val eqPresetName: String = EqPreset.NORMAL.name,
    val eqBandLevelsMillibels: List<Int> = listOf(0, 0, 0, 0, 0),
    val bassBoostEnabled: Boolean = false,
    val bassBoostStrength: Int = 0,
    val loudnessEnabled: Boolean = false,
    val loudnessGainMb: Int = 400,
    val virtualizerEnabled: Boolean = false,
    val virtualizerStrength: Int = 450,
    // DSP & Audio engine settings
    val stereoBalance: Float = 0f, // -1f (L) .. +1f (R)
    val monoAudioEnabled: Boolean = false,
    val normalizeVolumeEnabled: Boolean = false,
    val skipSilenceEnabled: Boolean = false,
    val audioPitch: Float = 1.0f, // 0.75f .. 1.25f
    val skipStepSec: Int = 10, // 5, 10, 15, 30
    val deviceEqProfilesJson: String = "{}",
    // Listening stats
    val totalListeningMs: Long = 0L,
    // Music management & auto-scan (Pixel Player parity)
    val autoScanEnabled: Boolean = true,
    val watchedFolderUris: Set<String> = emptySet(),
    val excludedFolderHints: Set<String> = emptySet(),
    val hideShortTracksEnabled: Boolean = true,
    val minTrackDurationSec: Int = 15, // 5, 15, 30, 60
    val minTracksPerAlbum: Int = 1, // 1..5
    val coverCacheLimitMb: Int = 100, // 25..300 MB
    val autoScanLrcEnabled: Boolean = true,
    val hideBundledDemoTracks: Boolean = false,
    val librarySortMode: LibrarySortMode = LibrarySortMode.DATE_ADDED,
    // Playback lifecycle (Pixel Player parity)
    val keepPlayingOnTaskRemove: Boolean = true,
    val persistShuffleEnabled: Boolean = true,
    val showQueueHistory: Boolean = false,
    val resumeOnHeadphonesReconnect: Boolean = true,
    // Appearance & navigation bar customization (Pixel Player parity)
    val smoothCornersEnabled: Boolean = true,
    val showScrollbar: Boolean = true,
    val showPlayerFileInfo: Boolean = true,
    val collageTemplate: String = "cosmic_swirl", // cosmic_swirl, vinyl_stack, wave_mosaic, bento_grid
    val autoSwitchCollage: Boolean = false,
    val navBarStyle: String = "pill", // "pill", "default"
    val navBarCompact: Boolean = false,
    val navBarCornerRadiusDp: Float = 26f,
    val immersiveLyricsMode: Boolean = false,
    val defaultStartTab: String = "home", // "home", "search", "library"
    val libraryGridFolders: Boolean = false,
    // Behavior, gestures & Bluetooth
    val miniPlayerGesturesEnabled: Boolean = true,
    val backGestureNavigatesFolders: Boolean = true,
    val tapBackgroundDismissesPlayer: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val autoPlayOnBluetooth: Boolean = false,
    val drivingModeEnabled: Boolean = false,
    // Extended Pixel Player & UX customizations
    val navTransitionStyle: String = "slide", // "slide", "scale", "fade"
    val playerArtworkStyle: String = "rounded", // "rounded", "vinyl", "circle", "squircle"
    val lyricsFontSizeScale: Float = 1.0f, // 0.88f, 1.0f, 1.18f
    val lyricsCentered: Boolean = false,
    val keepScreenOnInPlayer: Boolean = false,
    val shakeToSkipEnabled: Boolean = false,
    val swipeCoverToSkipEnabled: Boolean = true,
    val showMiniPlayerProgress: Boolean = true,
    val defaultPlaybackSpeed: Float = 1.0f,
    // Widget appearance customization
    val widgetBgPreset: String = "match_app", // "match_app", "obsidian", "ocean", "emerald", "frost"
    val widgetOpacity: Float = 0.92f, // 0.60f .. 1.0f
    // Onboarding & custom Spotify Client ID
    val hasCompletedOnboarding: Boolean = false,
    val customSpotifyClientId: String = "",
    val playlistCoverZoomOnPause: Boolean = true,
    // Player visualizers & motion effects
    val playerVisualizerEnabled: Boolean = true,
    val playerVisualizerStyle: String = "wave", // "wave", "bars", "aurora"
    val motionBlurEnabled: Boolean = true,
    // Editable local user profile
    val userCustomName: String = "",
    val userCustomAvatarUri: String? = null
)

data class PersistedPlaybackSession(
    val trackId: String? = null,
    val queueIds: List<String> = emptyList(),
    val queueIndex: Int = 0,
    val positionMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: String = "OFF",
    val speed: Float = 1.0f
)

class PrefsDataStore(private val context: Context) {

    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("spotify_access_token")
        val REFRESH_TOKEN = stringPreferencesKey("spotify_refresh_token")
        val EXPIRES_AT_MS = longPreferencesKey("spotify_expires_at_ms")
        val USER_NAME = stringPreferencesKey("spotify_user_name")
        val USER_EMAIL = stringPreferencesKey("spotify_user_email")
        val USER_AVATAR = stringPreferencesKey("spotify_user_avatar")
        val PKCE_VERIFIER = stringPreferencesKey("spotify_pkce_verifier")
        val PKCE_STATE = stringPreferencesKey("spotify_pkce_state")
        val OFFLINE_ONLY_MODE = booleanPreferencesKey("offline_only_mode")
        val DARK_THEME_PREF = stringPreferencesKey("dark_theme_pref")
        val DYNAMIC_COLOR_PREF = booleanPreferencesKey("dynamic_color_pref")
        val ACCENT_PALETTE_PRESET = stringPreferencesKey("accent_palette_preset")
        val LANGUAGE_PREF = stringPreferencesKey("language_pref")
        val BLUR_ENABLED = booleanPreferencesKey("blur_enabled")
        val BLUR_RADIUS_DP = floatPreferencesKey("blur_radius_dp")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val MINI_PLAYER_GLOW = booleanPreferencesKey("mini_player_luminous_glow")
        val ADAPTIVE_PALETTE = booleanPreferencesKey("adaptive_palette_enabled")
        val FROSTED_PLAYER_BACKDROP = booleanPreferencesKey("frosted_player_backdrop")
        val PLAYER_COVER_SIZE_DP = floatPreferencesKey("player_cover_size_dp")
        val ANIMATIONS_LEVEL = stringPreferencesKey("animations_level")
        val AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val CROSSFADE_SEC = intPreferencesKey("crossfade_sec")
        val CROSSFADE_CURVE = stringPreferencesKey("crossfade_curve")
        val SLEEP_TIMER_FADE_OUT = booleanPreferencesKey("sleep_timer_fade_out")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET_NAME = stringPreferencesKey("eq_preset_name")
        val EQ_BAND_LEVELS_JSON = stringPreferencesKey("eq_band_levels_json")
        val BASS_BOOST_ENABLED = booleanPreferencesKey("bass_boost_enabled")
        val BASS_BOOST_STRENGTH = intPreferencesKey("bass_boost_strength")
        val LOUDNESS_ENABLED = booleanPreferencesKey("loudness_enabled")
        val LOUDNESS_GAIN_MB = intPreferencesKey("loudness_gain_mb")
        val VIRTUALIZER_ENABLED = booleanPreferencesKey("virtualizer_enabled")
        val VIRTUALIZER_STRENGTH = intPreferencesKey("virtualizer_strength")
        val STEREO_BALANCE = floatPreferencesKey("stereo_balance")
        val MONO_AUDIO_ENABLED = booleanPreferencesKey("mono_audio_enabled")
        val NORMALIZE_VOLUME = booleanPreferencesKey("normalize_volume_enabled")
        val SKIP_SILENCE = booleanPreferencesKey("skip_silence_enabled")
        val AUDIO_PITCH = floatPreferencesKey("audio_pitch")
        val SKIP_STEP_SEC = intPreferencesKey("skip_step_sec")
        val DEVICE_EQ_PROFILES_JSON = stringPreferencesKey("device_eq_profiles_json")
        val TOTAL_LISTENING_MS = longPreferencesKey("total_listening_ms")
        val AUTO_SCAN_ENABLED = booleanPreferencesKey("auto_scan_enabled")
        val WATCHED_FOLDERS = stringSetPreferencesKey("watched_folder_uris")
        val EXCLUDED_FOLDER_HINTS = stringSetPreferencesKey("excluded_folder_hints")
        val HIDE_SHORT_TRACKS = booleanPreferencesKey("hide_short_tracks")
        val MIN_TRACK_DURATION_SEC = intPreferencesKey("min_track_duration_sec")
        val MIN_TRACKS_PER_ALBUM = intPreferencesKey("min_tracks_per_album")
        val COVER_CACHE_LIMIT_MB = intPreferencesKey("cover_cache_limit_mb")
        val AUTO_SCAN_LRC = booleanPreferencesKey("auto_scan_lrc")
        val HIDE_BUNDLED_DEMO_TRACKS = booleanPreferencesKey("hide_bundled_demo_tracks")
        val LIBRARY_SORT_MODE = stringPreferencesKey("library_sort_mode")
        val KEEP_PLAYING_ON_TASK_REMOVE = booleanPreferencesKey("keep_playing_on_task_remove")
        val PERSIST_SHUFFLE = booleanPreferencesKey("persist_shuffle_enabled")
        val SHOW_QUEUE_HISTORY = booleanPreferencesKey("show_queue_history")
        val RESUME_ON_HEADPHONES_RECONNECT = booleanPreferencesKey("resume_on_headphones_reconnect")
        val SMOOTH_CORNERS = booleanPreferencesKey("smooth_corners_enabled")
        val SHOW_SCROLLBAR = booleanPreferencesKey("show_scrollbar")
        val SHOW_PLAYER_FILE_INFO = booleanPreferencesKey("show_player_file_info")
        val COLLAGE_TEMPLATE = stringPreferencesKey("collage_template")
        val AUTO_SWITCH_COLLAGE = booleanPreferencesKey("auto_switch_collage")
        val NAV_BAR_STYLE = stringPreferencesKey("nav_bar_style")
        val NAV_BAR_COMPACT = booleanPreferencesKey("nav_bar_compact")
        val NAV_BAR_CORNER_RADIUS_DP = floatPreferencesKey("nav_bar_corner_radius_dp")
        val IMMERSIVE_LYRICS_MODE = booleanPreferencesKey("immersive_lyrics_mode")
        val DEFAULT_START_TAB = stringPreferencesKey("default_start_tab")
        val LIBRARY_GRID_FOLDERS = booleanPreferencesKey("library_grid_folders")
        val MINI_PLAYER_GESTURES = booleanPreferencesKey("mini_player_gestures")
        val BACK_GESTURE_FOLDERS = booleanPreferencesKey("back_gesture_navigates_folders")
        val TAP_BG_DISMISS_PLAYER = booleanPreferencesKey("tap_background_dismisses_player")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val AUTO_PLAY_BT = booleanPreferencesKey("auto_play_on_bluetooth")
        val DRIVING_MODE = booleanPreferencesKey("driving_mode_enabled")
        // Session & bookmarks
        val LAST_TRACK_ID = stringPreferencesKey("last_track_id")
        val LAST_QUEUE_IDS = stringPreferencesKey("last_queue_ids")
        val LAST_QUEUE_INDEX = intPreferencesKey("last_queue_index")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")
        val LAST_SHUFFLE = booleanPreferencesKey("last_shuffle")
        val LAST_REPEAT = stringPreferencesKey("last_repeat")
        val LAST_SPEED = floatPreferencesKey("last_speed")
        val BOOKMARKS_SET = stringSetPreferencesKey("track_bookmarks_v1")
        val NAV_TRANSITION_STYLE = stringPreferencesKey("nav_transition_style")
        val PLAYER_ARTWORK_STYLE = stringPreferencesKey("player_artwork_style")
        val LYRICS_FONT_SIZE_SCALE = floatPreferencesKey("lyrics_font_size_scale")
        val LYRICS_CENTERED = booleanPreferencesKey("lyrics_centered")
        val KEEP_SCREEN_ON_IN_PLAYER = booleanPreferencesKey("keep_screen_on_in_player")
        val SHAKE_TO_SKIP = booleanPreferencesKey("shake_to_skip_enabled")
        val SWIPE_COVER_TO_SKIP = booleanPreferencesKey("swipe_cover_to_skip_enabled")
        val SHOW_MINI_PLAYER_PROGRESS = booleanPreferencesKey("show_mini_player_progress")
        val DEFAULT_PLAYBACK_SPEED = floatPreferencesKey("default_playback_speed")
        val WIDGET_BG_PRESET = stringPreferencesKey("widget_bg_preset")
        val WIDGET_OPACITY = floatPreferencesKey("widget_opacity")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val CUSTOM_SPOTIFY_CLIENT_ID = stringPreferencesKey("custom_spotify_client_id")
        val PLAYLIST_COVER_ZOOM_ON_PAUSE = booleanPreferencesKey("playlist_cover_zoom_on_pause")
        val PLAYER_VISUALIZER_ENABLED = booleanPreferencesKey("player_visualizer_enabled")
        val PLAYER_VISUALIZER_STYLE = stringPreferencesKey("player_visualizer_style")
        val MOTION_BLUR_ENABLED = booleanPreferencesKey("motion_blur_enabled")
        val USER_CUSTOM_NAME = stringPreferencesKey("user_custom_name")
        val USER_CUSTOM_AVATAR_URI = stringPreferencesKey("user_custom_avatar_uri")
    }

    private fun resolveEffectiveClientId(customId: String?): String {
        val cleaned = customId?.trim().orEmpty()
        return if (cleaned.isNotBlank()) cleaned else BuildConfig.SPOTIFY_CLIENT_ID
    }

    companion object {
        fun isValidClientId(id: String): Boolean =
            id.isNotBlank() && id != "YOUR_SPOTIFY_CLIENT_ID"
    }

    val isClientIdConfigured: Boolean
        get() = isValidClientId(BuildConfig.SPOTIFY_CLIENT_ID)

    suspend fun getEffectiveSpotifyClientId(): String {
        val prefs = context.volnaDataStore.data.first()
        return resolveEffectiveClientId(prefs[Keys.CUSTOM_SPOTIFY_CLIENT_ID])
    }

    val authStateFlow: Flow<SpotifyAuthState> = context.volnaDataStore.data.map { prefs ->
        val token = prefs[Keys.ACCESS_TOKEN]
        val effectiveId = resolveEffectiveClientId(prefs[Keys.CUSTOM_SPOTIFY_CLIENT_ID])
        SpotifyAuthState(
            isConnected = !token.isNullOrBlank(),
            userDisplayName = prefs[Keys.USER_NAME],
            userEmail = prefs[Keys.USER_EMAIL],
            userAvatarUrl = prefs[Keys.USER_AVATAR],
            expiresAtEpochMs = prefs[Keys.EXPIRES_AT_MS] ?: 0L,
            isClientIdConfigured = isValidClientId(effectiveId)
        )
    }

    val settingsFlow: Flow<VolnaSettingsState> = context.volnaDataStore.data.map { prefs ->
        val sortMode = runCatching {
            LibrarySortMode.valueOf(prefs[Keys.LIBRARY_SORT_MODE] ?: LibrarySortMode.DATE_ADDED.name)
        }.getOrDefault(LibrarySortMode.DATE_ADDED)

        val rawTransition = prefs[Keys.NAV_TRANSITION_STYLE] ?: "slide"
        val normalizedTransition = if (rawTransition == "turn") "slide" else rawTransition

            val savedBass = (prefs[Keys.BASS_BOOST_STRENGTH] ?: 0).coerceIn(0, 1000)
            val savedBandsRaw = prefs[Keys.EQ_BAND_LEVELS_JSON]
            val parsedBands = if (!savedBandsRaw.isNullOrBlank()) {
                savedBandsRaw.split(",").mapNotNull { it.trim().toIntOrNull() }
                    .takeIf { it.size == 5 }
            } else null

        VolnaSettingsState(
            offlineOnlyMode = prefs[Keys.OFFLINE_ONLY_MODE] ?: false,
            darkThemePref = prefs[Keys.DARK_THEME_PREF] ?: "system",
            dynamicColorPref = prefs[Keys.DYNAMIC_COLOR_PREF] ?: true,
            accentPalettePreset = prefs[Keys.ACCENT_PALETTE_PRESET] ?: "dynamic",
            languagePref = prefs[Keys.LANGUAGE_PREF] ?: "ru",
            blurEnabled = prefs[Keys.BLUR_ENABLED] ?: false,
            blurRadiusDp = (prefs[Keys.BLUR_RADIUS_DP] ?: 24f).coerceIn(8f, 48f),
            glassOpacity = (prefs[Keys.GLASS_OPACITY] ?: 0.72f).coerceIn(0.45f, 0.95f),
            miniPlayerLuminousGlow = prefs[Keys.MINI_PLAYER_GLOW] ?: true,
            adaptivePaletteEnabled = prefs[Keys.ADAPTIVE_PALETTE] ?: true,
            frostedPlayerBackdrop = prefs[Keys.FROSTED_PLAYER_BACKDROP] ?: false,
            playerCoverSizeDp = (prefs[Keys.PLAYER_COVER_SIZE_DP] ?: 340f).coerceIn(220f, 390f),
            animationsLevel = prefs[Keys.ANIMATIONS_LEVEL] ?: "expressive",
            audioQuality = prefs[Keys.AUDIO_QUALITY] ?: "lossless",
            crossfadeSec = (prefs[Keys.CROSSFADE_SEC] ?: 0).coerceIn(0, 8),
            crossfadeCurve = prefs[Keys.CROSSFADE_CURVE] ?: "s_curve",
            sleepTimerFadeOut = prefs[Keys.SLEEP_TIMER_FADE_OUT] ?: true,
            eqEnabled = prefs[Keys.EQ_ENABLED] ?: false,
            eqPresetName = prefs[Keys.EQ_PRESET_NAME] ?: EqPreset.NORMAL.name,
            eqBandLevelsMillibels = parsedBands ?: listOf(0, 0, 0, 0, 0),
            bassBoostEnabled = prefs[Keys.BASS_BOOST_ENABLED] ?: (savedBass > 0),
            bassBoostStrength = savedBass,
            loudnessEnabled = prefs[Keys.LOUDNESS_ENABLED] ?: false,
            loudnessGainMb = (prefs[Keys.LOUDNESS_GAIN_MB] ?: 400).coerceIn(0, 1500),
            virtualizerEnabled = prefs[Keys.VIRTUALIZER_ENABLED] ?: false,
            virtualizerStrength = (prefs[Keys.VIRTUALIZER_STRENGTH] ?: 450).coerceIn(0, 1000),
            stereoBalance = (prefs[Keys.STEREO_BALANCE] ?: 0f).coerceIn(-1f, 1f),
            monoAudioEnabled = prefs[Keys.MONO_AUDIO_ENABLED] ?: false,
            normalizeVolumeEnabled = prefs[Keys.NORMALIZE_VOLUME] ?: false,
            skipSilenceEnabled = prefs[Keys.SKIP_SILENCE] ?: false,
            audioPitch = (prefs[Keys.AUDIO_PITCH] ?: 1.0f).coerceIn(0.75f, 1.25f),
            skipStepSec = (prefs[Keys.SKIP_STEP_SEC] ?: 10).coerceIn(5, 30),
            deviceEqProfilesJson = prefs[Keys.DEVICE_EQ_PROFILES_JSON] ?: "{}",
            totalListeningMs = (prefs[Keys.TOTAL_LISTENING_MS] ?: 0L).coerceAtLeast(0L),
            autoScanEnabled = prefs[Keys.AUTO_SCAN_ENABLED] ?: true,
            watchedFolderUris = prefs[Keys.WATCHED_FOLDERS] ?: emptySet(),
            excludedFolderHints = prefs[Keys.EXCLUDED_FOLDER_HINTS] ?: emptySet(),
            hideShortTracksEnabled = prefs[Keys.HIDE_SHORT_TRACKS] ?: true,
            minTrackDurationSec = (prefs[Keys.MIN_TRACK_DURATION_SEC] ?: 15).coerceIn(3, 120),
            minTracksPerAlbum = (prefs[Keys.MIN_TRACKS_PER_ALBUM] ?: 1).coerceIn(1, 5),
            coverCacheLimitMb = (prefs[Keys.COVER_CACHE_LIMIT_MB] ?: 100).coerceIn(25, 300),
            autoScanLrcEnabled = prefs[Keys.AUTO_SCAN_LRC] ?: true,
            hideBundledDemoTracks = prefs[Keys.HIDE_BUNDLED_DEMO_TRACKS] ?: false,
            librarySortMode = sortMode,
            keepPlayingOnTaskRemove = prefs[Keys.KEEP_PLAYING_ON_TASK_REMOVE] ?: true,
            persistShuffleEnabled = prefs[Keys.PERSIST_SHUFFLE] ?: true,
            showQueueHistory = prefs[Keys.SHOW_QUEUE_HISTORY] ?: false,
            resumeOnHeadphonesReconnect = prefs[Keys.RESUME_ON_HEADPHONES_RECONNECT] ?: true,
            smoothCornersEnabled = prefs[Keys.SMOOTH_CORNERS] ?: true,
            showScrollbar = prefs[Keys.SHOW_SCROLLBAR] ?: true,
            showPlayerFileInfo = prefs[Keys.SHOW_PLAYER_FILE_INFO] ?: true,
            collageTemplate = prefs[Keys.COLLAGE_TEMPLATE] ?: "cosmic_swirl",
            autoSwitchCollage = prefs[Keys.AUTO_SWITCH_COLLAGE] ?: false,
            navBarStyle = prefs[Keys.NAV_BAR_STYLE] ?: "pill",
            navBarCompact = prefs[Keys.NAV_BAR_COMPACT] ?: false,
            navBarCornerRadiusDp = (prefs[Keys.NAV_BAR_CORNER_RADIUS_DP] ?: 26f).coerceIn(12f, 34f),
            immersiveLyricsMode = prefs[Keys.IMMERSIVE_LYRICS_MODE] ?: false,
            defaultStartTab = prefs[Keys.DEFAULT_START_TAB] ?: "home",
            libraryGridFolders = prefs[Keys.LIBRARY_GRID_FOLDERS] ?: false,
            miniPlayerGesturesEnabled = prefs[Keys.MINI_PLAYER_GESTURES] ?: true,
            backGestureNavigatesFolders = prefs[Keys.BACK_GESTURE_FOLDERS] ?: true,
            tapBackgroundDismissesPlayer = prefs[Keys.TAP_BG_DISMISS_PLAYER] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            autoPlayOnBluetooth = prefs[Keys.AUTO_PLAY_BT] ?: false,
            drivingModeEnabled = prefs[Keys.DRIVING_MODE] ?: false,
            navTransitionStyle = normalizedTransition,
            playerArtworkStyle = prefs[Keys.PLAYER_ARTWORK_STYLE] ?: "rounded",
            lyricsFontSizeScale = (prefs[Keys.LYRICS_FONT_SIZE_SCALE] ?: 1.0f).coerceIn(0.82f, 1.25f),
            lyricsCentered = prefs[Keys.LYRICS_CENTERED] ?: false,
            keepScreenOnInPlayer = prefs[Keys.KEEP_SCREEN_ON_IN_PLAYER] ?: false,
            shakeToSkipEnabled = prefs[Keys.SHAKE_TO_SKIP] ?: false,
            swipeCoverToSkipEnabled = prefs[Keys.SWIPE_COVER_TO_SKIP] ?: true,
            showMiniPlayerProgress = prefs[Keys.SHOW_MINI_PLAYER_PROGRESS] ?: true,
            defaultPlaybackSpeed = (prefs[Keys.DEFAULT_PLAYBACK_SPEED] ?: 1.0f).coerceIn(0.5f, 2.0f),
            widgetBgPreset = prefs[Keys.WIDGET_BG_PRESET] ?: "match_app",
            widgetOpacity = (prefs[Keys.WIDGET_OPACITY] ?: 0.92f).coerceIn(0.60f, 1.0f),
            hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
            customSpotifyClientId = prefs[Keys.CUSTOM_SPOTIFY_CLIENT_ID] ?: "",
            playlistCoverZoomOnPause = prefs[Keys.PLAYLIST_COVER_ZOOM_ON_PAUSE] ?: true,
            playerVisualizerEnabled = prefs[Keys.PLAYER_VISUALIZER_ENABLED] ?: true,
            playerVisualizerStyle = prefs[Keys.PLAYER_VISUALIZER_STYLE] ?: "wave",
            motionBlurEnabled = prefs[Keys.MOTION_BLUR_ENABLED] ?: true,
            userCustomName = prefs[Keys.USER_CUSTOM_NAME] ?: "",
            userCustomAvatarUri = prefs[Keys.USER_CUSTOM_AVATAR_URI]
        )
    }

    val bookmarksFlow: Flow<List<TrackBookmark>> = context.volnaDataStore.data.map { prefs ->
        val raw = prefs[Keys.BOOKMARKS_SET] ?: emptySet()
        raw.mapNotNull { entry ->
            val parts = entry.split("|", limit = 4)
            if (parts.size >= 4) {
                val pos = parts[2].toLongOrNull() ?: return@mapNotNull null
                TrackBookmark(
                    id = parts[0],
                    trackId = parts[1],
                    positionMs = pos,
                    label = parts[3]
                )
            } else null
        }.sortedBy { it.positionMs }
    }

    val offlineOnlyFlow: Flow<Boolean> = context.volnaDataStore.data.map { prefs ->
        prefs[Keys.OFFLINE_ONLY_MODE] ?: false
    }

    val darkThemePrefFlow: Flow<String> = settingsFlow.map { it.darkThemePref }

    val dynamicColorPrefFlow: Flow<Boolean> = settingsFlow.map { it.dynamicColorPref }

    suspend fun savePkcePending(verifier: String, state: String) {
        context.volnaDataStore.edit { prefs ->
            prefs[Keys.PKCE_VERIFIER] = verifier
            prefs[Keys.PKCE_STATE] = state
        }
    }

    suspend fun getPkcePending(): Pair<String?, String?> {
        val prefs = context.volnaDataStore.data.first()
        return prefs[Keys.PKCE_VERIFIER] to prefs[Keys.PKCE_STATE]
    }

    suspend fun saveTokens(
        accessToken: String,
        refreshToken: String?,
        expiresInSeconds: Long
    ) {
        context.volnaDataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            if (!refreshToken.isNullOrBlank()) {
                prefs[Keys.REFRESH_TOKEN] = refreshToken
            }
            prefs[Keys.EXPIRES_AT_MS] = System.currentTimeMillis() + (expiresInSeconds * 1000L)
        }
    }

    suspend fun saveUserProfile(name: String?, email: String?, avatarUrl: String?) {
        context.volnaDataStore.edit { prefs ->
            if (name != null) prefs[Keys.USER_NAME] = name
            if (email != null) prefs[Keys.USER_EMAIL] = email
            if (avatarUrl != null) prefs[Keys.USER_AVATAR] = avatarUrl
        }
    }

    suspend fun getAccessToken(): String? = context.volnaDataStore.data.first()[Keys.ACCESS_TOKEN]
    suspend fun getRefreshToken(): String? = context.volnaDataStore.data.first()[Keys.REFRESH_TOKEN]
    suspend fun getExpiresAtMs(): Long = context.volnaDataStore.data.first()[Keys.EXPIRES_AT_MS] ?: 0L

    suspend fun clearAuth() {
        context.volnaDataStore.edit { prefs ->
            prefs.remove(Keys.ACCESS_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.EXPIRES_AT_MS)
            prefs.remove(Keys.USER_NAME)
            prefs.remove(Keys.USER_EMAIL)
            prefs.remove(Keys.USER_AVATAR)
            prefs.remove(Keys.PKCE_VERIFIER)
            prefs.remove(Keys.PKCE_STATE)
        }
    }

    suspend fun setOfflineOnlyMode(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.OFFLINE_ONLY_MODE] = enabled }
    }

    suspend fun setDarkThemePref(mode: String) {
        context.volnaDataStore.edit { it[Keys.DARK_THEME_PREF] = mode }
    }

    suspend fun setDynamicColorPref(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.DYNAMIC_COLOR_PREF] = enabled }
    }

    suspend fun setLanguagePref(lang: String) {
        context.volnaDataStore.edit { it[Keys.LANGUAGE_PREF] = lang }
    }

    suspend fun setBlurEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.BLUR_ENABLED] = enabled }
    }

    suspend fun setBlurRadiusDp(radiusDp: Float) {
        context.volnaDataStore.edit { it[Keys.BLUR_RADIUS_DP] = radiusDp.coerceIn(8f, 48f) }
    }

    suspend fun setMiniPlayerLuminousGlow(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.MINI_PLAYER_GLOW] = enabled }
    }

    suspend fun setAdaptivePaletteEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.ADAPTIVE_PALETTE] = enabled }
    }

    suspend fun setFrostedPlayerBackdrop(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.FROSTED_PLAYER_BACKDROP] = enabled }
    }

    suspend fun setPlayerCoverSizeDp(sizeDp: Float) {
        context.volnaDataStore.edit { it[Keys.PLAYER_COVER_SIZE_DP] = sizeDp.coerceIn(220f, 390f) }
    }

    suspend fun setAccentPalettePreset(preset: String) {
        context.volnaDataStore.edit { it[Keys.ACCENT_PALETTE_PRESET] = preset }
    }

    suspend fun setGlassOpacity(opacity: Float) {
        context.volnaDataStore.edit { it[Keys.GLASS_OPACITY] = opacity.coerceIn(0.45f, 0.95f) }
    }

    suspend fun setWidgetBgPreset(preset: String) {
        context.volnaDataStore.edit { it[Keys.WIDGET_BG_PRESET] = preset }
    }

    suspend fun setWidgetOpacity(opacity: Float) {
        context.volnaDataStore.edit { it[Keys.WIDGET_OPACITY] = opacity.coerceIn(0.60f, 1.0f) }
    }

    suspend fun setHasCompletedOnboarding(completed: Boolean) {
        context.volnaDataStore.edit { it[Keys.HAS_COMPLETED_ONBOARDING] = completed }
    }

    suspend fun setCustomSpotifyClientId(clientId: String) {
        context.volnaDataStore.edit { it[Keys.CUSTOM_SPOTIFY_CLIENT_ID] = clientId.trim() }
    }

    suspend fun setPlaylistCoverZoomOnPause(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.PLAYLIST_COVER_ZOOM_ON_PAUSE] = enabled }
    }

    suspend fun setCrossfadeCurve(curve: String) {
        context.volnaDataStore.edit { it[Keys.CROSSFADE_CURVE] = curve }
    }

    suspend fun setSleepTimerFadeOut(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.SLEEP_TIMER_FADE_OUT] = enabled }
    }

    suspend fun saveDeviceEqProfile(profile: DeviceEqProfile) {
        val cleanName = profile.deviceName.trim()
        if (cleanName.isBlank()) return
        context.volnaDataStore.edit { prefs ->
            val current = parseDeviceEqProfilesJson(prefs[Keys.DEVICE_EQ_PROFILES_JSON] ?: "{}").toMutableMap()
            current[cleanName] = profile.copy(deviceName = cleanName)
            prefs[Keys.DEVICE_EQ_PROFILES_JSON] = serializeDeviceEqProfilesJson(current)
        }
    }

    suspend fun removeDeviceEqProfile(deviceName: String) {
        context.volnaDataStore.edit { prefs ->
            val current = parseDeviceEqProfilesJson(prefs[Keys.DEVICE_EQ_PROFILES_JSON] ?: "{}").toMutableMap()
            current.remove(deviceName)
            prefs[Keys.DEVICE_EQ_PROFILES_JSON] = serializeDeviceEqProfilesJson(current)
        }
    }

    suspend fun setAnimationsLevel(level: String) {
        context.volnaDataStore.edit { it[Keys.ANIMATIONS_LEVEL] = level }
    }

    suspend fun setAudioQuality(quality: String) {
        context.volnaDataStore.edit { it[Keys.AUDIO_QUALITY] = quality }
    }

    suspend fun setCrossfadeSec(seconds: Int) {
        context.volnaDataStore.edit { it[Keys.CROSSFADE_SEC] = seconds.coerceIn(0, 8) }
    }

    suspend fun setStereoBalance(balance: Float) {
        context.volnaDataStore.edit { it[Keys.STEREO_BALANCE] = balance.coerceIn(-1f, 1f) }
    }

    suspend fun setMonoAudioEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.MONO_AUDIO_ENABLED] = enabled }
    }

    suspend fun setNormalizeVolumeEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.NORMALIZE_VOLUME] = enabled }
    }

    suspend fun setSkipSilenceEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.SKIP_SILENCE] = enabled }
    }

    suspend fun setAudioPitch(pitch: Float) {
        context.volnaDataStore.edit { it[Keys.AUDIO_PITCH] = pitch.coerceIn(0.75f, 1.25f) }
    }

    suspend fun setSkipStepSec(seconds: Int) {
        context.volnaDataStore.edit { it[Keys.SKIP_STEP_SEC] = seconds.coerceIn(5, 30) }
    }

    suspend fun setAutoScanEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.AUTO_SCAN_ENABLED] = enabled }
    }

    suspend fun addWatchedFolderUri(uriString: String) {
        context.volnaDataStore.edit { prefs ->
            val current = prefs[Keys.WATCHED_FOLDERS] ?: emptySet()
            prefs[Keys.WATCHED_FOLDERS] = current + uriString
        }
    }

    suspend fun removeWatchedFolderUri(uriString: String) {
        context.volnaDataStore.edit { prefs ->
            val current = prefs[Keys.WATCHED_FOLDERS] ?: emptySet()
            prefs[Keys.WATCHED_FOLDERS] = current - uriString
        }
    }

    suspend fun setHideShortTracksEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.HIDE_SHORT_TRACKS] = enabled }
    }

    suspend fun setMinTrackDurationSec(seconds: Int) {
        context.volnaDataStore.edit { it[Keys.MIN_TRACK_DURATION_SEC] = seconds.coerceIn(3, 120) }
    }

    suspend fun setHideBundledDemoTracks(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.HIDE_BUNDLED_DEMO_TRACKS] = enabled }
    }

    suspend fun setLibrarySortMode(mode: LibrarySortMode) {
        context.volnaDataStore.edit { it[Keys.LIBRARY_SORT_MODE] = mode.name }
    }

    suspend fun setMiniPlayerGesturesEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.MINI_PLAYER_GESTURES] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setAutoPlayOnBluetooth(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.AUTO_PLAY_BT] = enabled }
    }

    suspend fun setDrivingModeEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.DRIVING_MODE] = enabled }
    }

    suspend fun addExcludedFolderHint(hint: String) {
        val cleaned = hint.trim()
        if (cleaned.isBlank()) return
        context.volnaDataStore.edit { prefs ->
            val current = prefs[Keys.EXCLUDED_FOLDER_HINTS] ?: emptySet()
            prefs[Keys.EXCLUDED_FOLDER_HINTS] = current + cleaned
        }
    }

    suspend fun removeExcludedFolderHint(hint: String) {
        context.volnaDataStore.edit { prefs ->
            val current = prefs[Keys.EXCLUDED_FOLDER_HINTS] ?: emptySet()
            prefs[Keys.EXCLUDED_FOLDER_HINTS] = current - hint
        }
    }

    suspend fun setMinTracksPerAlbum(count: Int) {
        context.volnaDataStore.edit { it[Keys.MIN_TRACKS_PER_ALBUM] = count.coerceIn(1, 5) }
    }

    suspend fun setCoverCacheLimitMb(mb: Int) {
        context.volnaDataStore.edit { it[Keys.COVER_CACHE_LIMIT_MB] = mb.coerceIn(25, 300) }
    }

    suspend fun setAutoScanLrcEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.AUTO_SCAN_LRC] = enabled }
    }

    suspend fun setKeepPlayingOnTaskRemove(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.KEEP_PLAYING_ON_TASK_REMOVE] = enabled }
    }

    suspend fun setPersistShuffleEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.PERSIST_SHUFFLE] = enabled }
    }

    suspend fun setShowQueueHistory(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.SHOW_QUEUE_HISTORY] = enabled }
    }

    suspend fun setResumeOnHeadphonesReconnect(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.RESUME_ON_HEADPHONES_RECONNECT] = enabled }
    }

    suspend fun setSmoothCornersEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.SMOOTH_CORNERS] = enabled }
    }

    suspend fun setShowScrollbar(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.SHOW_SCROLLBAR] = enabled }
    }

    suspend fun setShowPlayerFileInfo(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.SHOW_PLAYER_FILE_INFO] = enabled }
    }

    suspend fun setCollageTemplate(template: String) {
        context.volnaDataStore.edit { it[Keys.COLLAGE_TEMPLATE] = template }
    }

    suspend fun setAutoSwitchCollage(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.AUTO_SWITCH_COLLAGE] = enabled }
    }

    suspend fun setNavBarStyle(style: String) {
        context.volnaDataStore.edit { it[Keys.NAV_BAR_STYLE] = style }
    }

    suspend fun setNavBarCompact(compact: Boolean) {
        context.volnaDataStore.edit { it[Keys.NAV_BAR_COMPACT] = compact }
    }

    suspend fun setNavBarCornerRadiusDp(radiusDp: Float) {
        context.volnaDataStore.edit { it[Keys.NAV_BAR_CORNER_RADIUS_DP] = radiusDp.coerceIn(12f, 34f) }
    }

    suspend fun setImmersiveLyricsMode(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.IMMERSIVE_LYRICS_MODE] = enabled }
    }

    suspend fun setDefaultStartTab(tab: String) {
        context.volnaDataStore.edit { it[Keys.DEFAULT_START_TAB] = tab }
    }

    suspend fun setLibraryGridFolders(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.LIBRARY_GRID_FOLDERS] = enabled }
    }

    suspend fun setBackGestureNavigatesFolders(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.BACK_GESTURE_FOLDERS] = enabled }
    }

    suspend fun setTapBackgroundDismissesPlayer(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.TAP_BG_DISMISS_PLAYER] = enabled }
    }

    suspend fun setNavTransitionStyle(style: String) {
        context.volnaDataStore.edit { it[Keys.NAV_TRANSITION_STYLE] = style }
    }

    suspend fun setPlayerArtworkStyle(style: String) {
        context.volnaDataStore.edit { it[Keys.PLAYER_ARTWORK_STYLE] = style }
    }

    suspend fun setLyricsFontSizeScale(scale: Float) {
        context.volnaDataStore.edit { it[Keys.LYRICS_FONT_SIZE_SCALE] = scale.coerceIn(0.82f, 1.25f) }
    }

    suspend fun setLyricsCentered(centered: Boolean) {
        context.volnaDataStore.edit { it[Keys.LYRICS_CENTERED] = centered }
    }

    suspend fun setKeepScreenOnInPlayer(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.KEEP_SCREEN_ON_IN_PLAYER] = enabled }
    }

    suspend fun setShakeToSkipEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.SHAKE_TO_SKIP] = enabled }
    }

    suspend fun setSwipeCoverToSkipEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.SWIPE_COVER_TO_SKIP] = enabled }
    }

    suspend fun setShowMiniPlayerProgress(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.SHOW_MINI_PLAYER_PROGRESS] = enabled }
    }

    suspend fun setDefaultPlaybackSpeed(speed: Float) {
        context.volnaDataStore.edit { it[Keys.DEFAULT_PLAYBACK_SPEED] = speed.coerceIn(0.5f, 2.0f) }
    }

    suspend fun setPlayerVisualizerEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.PLAYER_VISUALIZER_ENABLED] = enabled }
    }

    suspend fun setPlayerVisualizerStyle(style: String) {
        val safeStyle = if (style in setOf("wave", "bars", "aurora")) style else "wave"
        context.volnaDataStore.edit { it[Keys.PLAYER_VISUALIZER_STYLE] = safeStyle }
    }

    suspend fun setMotionBlurEnabled(enabled: Boolean) {
        context.volnaDataStore.edit { it[Keys.MOTION_BLUR_ENABLED] = enabled }
    }

    suspend fun addListeningTimeMs(deltaMs: Long) {
        if (deltaMs <= 0L) return
        context.volnaDataStore.edit { prefs ->
            val current = prefs[Keys.TOTAL_LISTENING_MS] ?: 0L
            prefs[Keys.TOTAL_LISTENING_MS] = current + deltaMs
        }
    }

    suspend fun setCustomProfileName(name: String) {
        val cleaned = name.trim()
        context.volnaDataStore.edit {
            if (cleaned.isBlank()) it.remove(Keys.USER_CUSTOM_NAME)
            else it[Keys.USER_CUSTOM_NAME] = cleaned
        }
    }

    suspend fun setCustomProfileAvatarUri(uriString: String?) {
        context.volnaDataStore.edit {
            if (uriString.isNullOrBlank()) it.remove(Keys.USER_CUSTOM_AVATAR_URI)
            else it[Keys.USER_CUSTOM_AVATAR_URI] = uriString
        }
    }

    suspend fun saveAudioEffectsPrefs(
        eqEnabled: Boolean,
        presetName: String,
        bassStrength: Int,
        loudnessEnabled: Boolean,
        loudnessGainMb: Int,
        virtualizerEnabled: Boolean,
        virtualizerStrength: Int,
        bassBoostEnabled: Boolean = bassStrength > 0,
        bandLevelsMillibels: List<Int> = emptyList()
    ) {
        context.volnaDataStore.edit {
            it[Keys.EQ_ENABLED] = eqEnabled
            it[Keys.EQ_PRESET_NAME] = presetName
            it[Keys.BASS_BOOST_ENABLED] = bassBoostEnabled
            it[Keys.BASS_BOOST_STRENGTH] = bassStrength
            if (bandLevelsMillibels.isNotEmpty()) {
                it[Keys.EQ_BAND_LEVELS_JSON] = bandLevelsMillibels.joinToString(",")
            }
            it[Keys.LOUDNESS_ENABLED] = loudnessEnabled
            it[Keys.LOUDNESS_GAIN_MB] = loudnessGainMb
            it[Keys.VIRTUALIZER_ENABLED] = virtualizerEnabled
            it[Keys.VIRTUALIZER_STRENGTH] = virtualizerStrength
        }
    }

    suspend fun savePlaybackSession(session: PersistedPlaybackSession) {
        context.volnaDataStore.edit { prefs ->
            if (session.trackId.isNullOrBlank()) {
                prefs.remove(Keys.LAST_TRACK_ID)
                prefs.remove(Keys.LAST_QUEUE_IDS)
                prefs[Keys.LAST_POSITION_MS] = 0L
            } else {
                prefs[Keys.LAST_TRACK_ID] = session.trackId
                prefs[Keys.LAST_QUEUE_IDS] = session.queueIds.take(120).joinToString(",")
                prefs[Keys.LAST_QUEUE_INDEX] = session.queueIndex
                prefs[Keys.LAST_POSITION_MS] = session.positionMs.coerceAtLeast(0L)
                prefs[Keys.LAST_SHUFFLE] = session.shuffleEnabled
                prefs[Keys.LAST_REPEAT] = session.repeatMode
                prefs[Keys.LAST_SPEED] = session.speed
            }
        }
    }

    suspend fun getPlaybackSession(): PersistedPlaybackSession {
        val prefs = context.volnaDataStore.data.first()
        val queueRaw = prefs[Keys.LAST_QUEUE_IDS].orEmpty()
        val ids = if (queueRaw.isBlank()) emptyList() else queueRaw.split(",").filter { it.isNotBlank() }
        return PersistedPlaybackSession(
            trackId = prefs[Keys.LAST_TRACK_ID],
            queueIds = ids,
            queueIndex = prefs[Keys.LAST_QUEUE_INDEX] ?: 0,
            positionMs = prefs[Keys.LAST_POSITION_MS] ?: 0L,
            shuffleEnabled = prefs[Keys.LAST_SHUFFLE] ?: false,
            repeatMode = prefs[Keys.LAST_REPEAT] ?: "OFF",
            speed = (prefs[Keys.LAST_SPEED] ?: 1.0f).coerceIn(0.5f, 2.0f)
        )
    }

    suspend fun addBookmark(bookmark: TrackBookmark) {
        context.volnaDataStore.edit { prefs ->
            val current = (prefs[Keys.BOOKMARKS_SET] ?: emptySet()).toMutableSet()
            val safeLabel = bookmark.label.replace("|", " ").trim().ifBlank { "Moment" }
            current.add("${bookmark.id}|${bookmark.trackId}|${bookmark.positionMs}|$safeLabel")
            prefs[Keys.BOOKMARKS_SET] = current
        }
    }

    suspend fun removeBookmark(bookmarkId: String) {
        context.volnaDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKS_SET] ?: emptySet()
            prefs[Keys.BOOKMARKS_SET] = current.filterNot { it.startsWith("$bookmarkId|") }.toSet()
        }
    }
}
