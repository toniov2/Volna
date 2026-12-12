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
data class VolnaSettingsState(
    val offlineOnlyMode: Boolean = false,
    val darkThemePref: String = "system", // "system", "dark", "light"
    val dynamicColorPref: Boolean = true,
    val languagePref: String = "ru", // "system", "ru", "en"
    val blurEnabled: Boolean = false,
    val blurRadiusDp: Float = 24f,
    val miniPlayerLuminousGlow: Boolean = true, // iOS 6 luminous non-transparent frosted dock
    val adaptivePaletteEnabled: Boolean = true,
    val playerCoverSizeDp: Float = 264f,
    val animationsLevel: String = "expressive", // "expressive", "standard", "minimal"
    val audioQuality: String = "lossless", // "auto", "normal", "high", "lossless"
    val crossfadeSec: Int = 0, // 0, 2, 4, 6, 8
    val eqEnabled: Boolean = false,
    val eqPresetName: String = EqPreset.NORMAL.name,
    val bassBoostStrength: Int = 0,
    val loudnessEnabled: Boolean = false,
    val loudnessGainMb: Int = 400,
    val virtualizerEnabled: Boolean = false,
    val virtualizerStrength: Int = 450,
    // New DSP & Audio engine settings
    val stereoBalance: Float = 0f, // -1f (L) .. +1f (R)
    val monoAudioEnabled: Boolean = false,
    val normalizeVolumeEnabled: Boolean = false,
    val skipSilenceEnabled: Boolean = false,
    val audioPitch: Float = 1.0f, // 0.75f .. 1.25f
    val skipStepSec: Int = 10, // 5, 10, 15, 30
    // Listening stats
    val totalListeningMs: Long = 0L,
    // Music management & auto-scan
    val autoScanEnabled: Boolean = true,
    val watchedFolderUris: Set<String> = emptySet(),
    val hideShortTracksEnabled: Boolean = true,
    val minTrackDurationSec: Int = 15, // 5, 15, 30, 60
    val hideBundledDemoTracks: Boolean = false,
    val librarySortMode: LibrarySortMode = LibrarySortMode.DATE_ADDED,
    // Behavior, gestures & Bluetooth
    val miniPlayerGesturesEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val autoPlayOnBluetooth: Boolean = false,
    val drivingModeEnabled: Boolean = false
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
        val LANGUAGE_PREF = stringPreferencesKey("language_pref")
        val BLUR_ENABLED = booleanPreferencesKey("blur_enabled")
        val BLUR_RADIUS_DP = floatPreferencesKey("blur_radius_dp")
        val MINI_PLAYER_GLOW = booleanPreferencesKey("mini_player_luminous_glow")
        val ADAPTIVE_PALETTE = booleanPreferencesKey("adaptive_palette_enabled")
        val PLAYER_COVER_SIZE_DP = floatPreferencesKey("player_cover_size_dp")
        val ANIMATIONS_LEVEL = stringPreferencesKey("animations_level")
        val AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val CROSSFADE_SEC = intPreferencesKey("crossfade_sec")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET_NAME = stringPreferencesKey("eq_preset_name")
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
        val TOTAL_LISTENING_MS = longPreferencesKey("total_listening_ms")
        val AUTO_SCAN_ENABLED = booleanPreferencesKey("auto_scan_enabled")
        val WATCHED_FOLDERS = stringSetPreferencesKey("watched_folder_uris")
        val HIDE_SHORT_TRACKS = booleanPreferencesKey("hide_short_tracks")
        val MIN_TRACK_DURATION_SEC = intPreferencesKey("min_track_duration_sec")
        val HIDE_BUNDLED_DEMO_TRACKS = booleanPreferencesKey("hide_bundled_demo_tracks")
        val LIBRARY_SORT_MODE = stringPreferencesKey("library_sort_mode")
        val MINI_PLAYER_GESTURES = booleanPreferencesKey("mini_player_gestures")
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
    }

    val isClientIdConfigured: Boolean
        get() {
            val id = BuildConfig.SPOTIFY_CLIENT_ID
            return id.isNotBlank() && id != "YOUR_SPOTIFY_CLIENT_ID"
        }

    val authStateFlow: Flow<SpotifyAuthState> = context.volnaDataStore.data.map { prefs ->
        val token = prefs[Keys.ACCESS_TOKEN]
        SpotifyAuthState(
            isConnected = !token.isNullOrBlank(),
            userDisplayName = prefs[Keys.USER_NAME],
            userEmail = prefs[Keys.USER_EMAIL],
            userAvatarUrl = prefs[Keys.USER_AVATAR],
            expiresAtEpochMs = prefs[Keys.EXPIRES_AT_MS] ?: 0L,
            isClientIdConfigured = isClientIdConfigured
        )
    }

    val settingsFlow: Flow<VolnaSettingsState> = context.volnaDataStore.data.map { prefs ->
        val sortMode = runCatching {
            LibrarySortMode.valueOf(prefs[Keys.LIBRARY_SORT_MODE] ?: LibrarySortMode.DATE_ADDED.name)
        }.getOrDefault(LibrarySortMode.DATE_ADDED)

        VolnaSettingsState(
            offlineOnlyMode = prefs[Keys.OFFLINE_ONLY_MODE] ?: false,
            darkThemePref = prefs[Keys.DARK_THEME_PREF] ?: "system",
            dynamicColorPref = prefs[Keys.DYNAMIC_COLOR_PREF] ?: true,
            languagePref = prefs[Keys.LANGUAGE_PREF] ?: "ru",
            blurEnabled = prefs[Keys.BLUR_ENABLED] ?: false,
            blurRadiusDp = (prefs[Keys.BLUR_RADIUS_DP] ?: 24f).coerceIn(8f, 48f),
            miniPlayerLuminousGlow = prefs[Keys.MINI_PLAYER_GLOW] ?: true,
            adaptivePaletteEnabled = prefs[Keys.ADAPTIVE_PALETTE] ?: true,
            playerCoverSizeDp = (prefs[Keys.PLAYER_COVER_SIZE_DP] ?: 264f).coerceIn(180f, 320f),
            animationsLevel = prefs[Keys.ANIMATIONS_LEVEL] ?: "expressive",
            audioQuality = prefs[Keys.AUDIO_QUALITY] ?: "lossless",
            crossfadeSec = (prefs[Keys.CROSSFADE_SEC] ?: 0).coerceIn(0, 8),
            eqEnabled = prefs[Keys.EQ_ENABLED] ?: false,
            eqPresetName = prefs[Keys.EQ_PRESET_NAME] ?: EqPreset.NORMAL.name,
            bassBoostStrength = (prefs[Keys.BASS_BOOST_STRENGTH] ?: 0).coerceIn(0, 1000),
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
            totalListeningMs = (prefs[Keys.TOTAL_LISTENING_MS] ?: 0L).coerceAtLeast(0L),
            autoScanEnabled = prefs[Keys.AUTO_SCAN_ENABLED] ?: true,
            watchedFolderUris = prefs[Keys.WATCHED_FOLDERS] ?: emptySet(),
            hideShortTracksEnabled = prefs[Keys.HIDE_SHORT_TRACKS] ?: true,
            minTrackDurationSec = (prefs[Keys.MIN_TRACK_DURATION_SEC] ?: 15).coerceIn(3, 120),
            hideBundledDemoTracks = prefs[Keys.HIDE_BUNDLED_DEMO_TRACKS] ?: false,
            librarySortMode = sortMode,
            miniPlayerGesturesEnabled = prefs[Keys.MINI_PLAYER_GESTURES] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            autoPlayOnBluetooth = prefs[Keys.AUTO_PLAY_BT] ?: false,
            drivingModeEnabled = prefs[Keys.DRIVING_MODE] ?: false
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

    suspend fun setPlayerCoverSizeDp(sizeDp: Float) {
        context.volnaDataStore.edit { it[Keys.PLAYER_COVER_SIZE_DP] = sizeDp.coerceIn(180f, 320f) }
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

    suspend fun addListeningTimeMs(deltaMs: Long) {
        if (deltaMs <= 0L) return
        context.volnaDataStore.edit { prefs ->
            val current = prefs[Keys.TOTAL_LISTENING_MS] ?: 0L
            prefs[Keys.TOTAL_LISTENING_MS] = current + deltaMs
        }
    }

    suspend fun saveAudioEffectsPrefs(
        eqEnabled: Boolean,
        presetName: String,
        bassStrength: Int,
        loudnessEnabled: Boolean,
        loudnessGainMb: Int,
        virtualizerEnabled: Boolean,
        virtualizerStrength: Int
    ) {
        context.volnaDataStore.edit {
            it[Keys.EQ_ENABLED] = eqEnabled
            it[Keys.EQ_PRESET_NAME] = presetName
            it[Keys.BASS_BOOST_STRENGTH] = bassStrength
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
