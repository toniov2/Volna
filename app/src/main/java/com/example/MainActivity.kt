package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCompositionContext
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.StorageBreakdown
import com.example.data.local.DeviceEqProfile
import com.example.data.local.VolnaSettingsState
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.data.model.FolderGroup
import com.example.data.model.LibraryFilter
import com.example.data.model.PlaybackUiState
import com.example.data.model.Playlist
import com.example.data.model.SmartMixType
import com.example.data.model.SpotifyAuthState
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.data.model.VolnaWrappedSummary
import com.example.player.AudioCapabilitiesReport
import com.example.player.AudioEffectsState
import com.example.player.AudioMeterSnapshot
import com.example.player.BluetoothAudioDeviceInfo
import com.example.ui.VolnaViewModel
import com.example.ui.components.AnimatedBottomNavIcon
import com.example.ui.components.FloatingPixelNavPill
import com.example.ui.components.LiveAnimatedWaveBadge
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.NavTabItem
import com.example.ui.components.NavTabKind
import com.example.ui.components.PixelGroupedInfoRow
import com.example.ui.components.TabPerspectiveTurnContainer
import com.example.ui.components.TrackActionSheet
import com.example.ui.components.VolnaBackdropHostLayout
import com.example.ui.components.VolnaBottomToastHost
import com.example.ui.components.VolnaPixelDialog
import com.example.ui.components.VolnaToastEvent
import com.example.ui.components.pixelGroupShape
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.i18n.resolveAppStrings
import com.example.ui.screens.AccountProfileScreen
import com.example.ui.screens.AddToPlaylistSheet
import com.example.ui.screens.AppearanceSettingsActions
import com.example.ui.screens.BatchTrackEditorDialog
import com.example.ui.screens.BehaviorSettingsActions
import com.example.ui.screens.BookmarksBottomSheet
import com.example.ui.screens.CollectionTracksScreen
import com.example.ui.screens.EqualizerBottomSheet
import com.example.ui.screens.ExpressiveMiniPlayer
import com.example.ui.screens.FullScreenPlayerOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LibraryTabMode
import com.example.ui.screens.MusicSettingsActions
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlaybackSettingsActions
import com.example.ui.screens.PlayerOverlayActions
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.QueueBottomSheet
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsActions
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SleepTimerBottomSheet
import com.example.ui.screens.SplitScreenPlayerPane
import com.example.ui.screens.SystemSettingsActions
import com.example.ui.screens.TrackEditorDialog
import com.example.ui.screens.TrackInfoDialog
import com.example.ui.screens.WrappedStoryDialog
import com.example.ui.theme.VolnaTheme
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object SearchRoute

@Serializable
object LibraryRoute

@Serializable
object SettingsRoute

@Serializable
object ProfileRoute

@Serializable
data class PlaylistDetailRoute(val playlistId: String)

@Serializable
data class CollectionRoute(
    val kind: String,
    val key: String,
    val title: String,
    val subtitle: String
)

internal fun tabIndexForRoute(route: String?): Int? = when (route) {
    HomeRoute::class.qualifiedName -> 0
    SearchRoute::class.qualifiedName -> 1
    LibraryRoute::class.qualifiedName -> 2
    else -> null
}

internal fun computeDirectionalSlideSign(fromTab: Int?, toTab: Int?): Int? =
    if (fromTab != null && toTab != null && fromTab != toTab) {
        if (toTab > fromTab) 1 else -1
    } else {
        null
    }

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: VolnaViewModel
    private var configuredCoilMb: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureBoundedCoilCache(100)
        viewModel = ViewModelProvider(this)[VolnaViewModel::class.java]
        handleSpotifyRedirectIfPresent(intent)

        setContent {
            val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
            LaunchedEffect(settingsState.coverCacheLimitMb) {
                configureBoundedCoilCache(settingsState.coverCacheLimitMb)
            }
            val isDark = when (settingsState.darkThemePref) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            val appStrings = remember(settingsState.languagePref) {
                resolveAppStrings(settingsState.languagePref)
            }

            CompositionLocalProvider(LocalAppStrings provides appStrings) {
                VolnaTheme(
                    darkTheme = isDark,
                    dynamicColor = settingsState.dynamicColorPref,
                    accentPreset = settingsState.accentPalettePreset
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ) {
                        VolnaAppRoot(
                            viewModel = viewModel,
                            settingsState = settingsState
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSpotifyRedirectIfPresent(intent)
    }

    private fun handleSpotifyRedirectIfPresent(intent: Intent?) {
        val openAudioUri = intent?.getStringExtra(AudioPreviewActivity.EXTRA_OPEN_AUDIO_URI)
        if (!openAudioUri.isNullOrBlank()) {
            intent.removeExtra(AudioPreviewActivity.EXTRA_OPEN_AUDIO_URI)
            runCatching { openAudioUri.toUri() }.getOrNull()?.let { uri ->
                viewModel.importLocalAudio(listOf(uri))
            }
        }
        val data = intent?.data ?: return
        if (data.scheme == "volna" && data.host == "spotify-callback") {
            viewModel.handleSpotifyCallback(data)
        }
    }

    internal fun configureBoundedCoilCache(maxMb: Int) {
        val clamped = maxMb.coerceIn(25, 300)
        if (configuredCoilMb == clamped) return
        configuredCoilMb = clamped
        val loader = ImageLoader.Builder(applicationContext)
            .memoryCache {
                MemoryCache.Builder(applicationContext)
                    .maxSizePercent(0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(applicationContext.cacheDir.resolve("coil_cache"))
                    .maxSizeBytes(clamped.toLong() * 1024L * 1024L)
                    .build()
            }
            .crossfade(false)
            .build()
        Coil.setImageLoader(loader)
    }
}

@Stable
private class VolnaUiBridge(
    initialSettings: VolnaSettingsState,
    initialStrings: AppStrings
) {
    var settingsState by mutableStateOf(initialSettings)
    var appStrings by mutableStateOf(initialStrings)
    var navItems by mutableStateOf<List<NavTabItem>>(emptyList())
    var animDuration by mutableIntStateOf(280)
    var isLandscapeTablet by mutableStateOf(false)
    var supportsSplitPlayer by mutableStateOf(false)
    var showDockedSplitPlayer by mutableStateOf(false)
    var isSplitPlayerVisible by mutableStateOf(true)
    var hasMiniPlayer by mutableStateOf(false)
    var hasBottomNav by mutableStateOf(true)
    var hasMiniPlayerTrack by mutableStateOf(false)
    var showBottomNavSlot by mutableStateOf(true)
    var fullPlayerProgress by mutableFloatStateOf(0f)
    var rootWinLeft by mutableFloatStateOf(0f)
    var rootWinTop by mutableFloatStateOf(0f)
    var hasLiveBackdropBlur by mutableStateOf(false)
    var bottomOverlayPadding by mutableStateOf(98.dp)
    var currentRoute by mutableStateOf<String?>(null)

    var homeFilter by mutableStateOf(LibraryFilter.ALL)
    var homeTracks by mutableStateOf<List<Track>>(emptyList())
    var allTracks by mutableStateOf<List<Track>>(emptyList())
    var sortedAllTracks by mutableStateOf<List<Track>>(emptyList())
    var downloadedTracks by mutableStateOf<List<Track>>(emptyList())
    var sortedDownloadedTracks by mutableStateOf<List<Track>>(emptyList())
    var likedTracks by mutableStateOf<List<Track>>(emptyList())
    var sortedLikedTracks by mutableStateOf<List<Track>>(emptyList())
    var recentTracks by mutableStateOf<List<Track>>(emptyList())
    var mostPlayedTracks by mutableStateOf<List<Track>>(emptyList())
    var playlists by mutableStateOf<List<Playlist>>(emptyList())
    var albumGroups by mutableStateOf<List<AlbumGroup>>(emptyList())
    var artistGroups by mutableStateOf<List<ArtistGroup>>(emptyList())
    var folderGroups by mutableStateOf<List<FolderGroup>>(emptyList())
    var searchQuery by mutableStateOf("")
    var searchFilter by mutableStateOf(LibraryFilter.ALL)
    var searchResults by mutableStateOf<List<Track>>(emptyList())
    var recentSearches by mutableStateOf<List<String>>(emptyList())
    var isSearchingSpotify by mutableStateOf(false)
    var isSyncingSpotify by mutableStateOf(false)
    var isScanningFolders by mutableStateOf(false)
    var offlineStorageBytes by mutableLongStateOf(0L)
    var storageBreakdown by mutableStateOf(StorageBreakdown())
    var playbackState by mutableStateOf(PlaybackUiState())
    var listPlaybackState by mutableStateOf(PlaybackUiState())
    var authState by mutableStateOf(SpotifyAuthState())
    var bluetoothInfo by mutableStateOf(BluetoothAudioDeviceInfo())
    var totalPlays by mutableIntStateOf(0)
    var topFormat by mutableStateOf("FLAC")

    var isPlayerExpanded by mutableStateOf(false)
    var playerOpenWithLyrics by mutableStateOf(false)
    var showQueueSheet by mutableStateOf(false)
    var showEqualizerSheet by mutableStateOf(false)
    var showBluetoothSheet by mutableStateOf(false)
    var showSleepTimerSheet by mutableStateOf(false)
    var showBookmarksSheet by mutableStateOf(false)
    var showWrappedSheet by mutableStateOf(false)
    var showVersionDialog by mutableStateOf(false)
    var showOnboarding by mutableStateOf(false)
    var onboardingDismissedLocal by mutableStateOf(false)
    var manualOnboardingRequested by mutableStateOf(false)
    var deviceAutoScanChecked by mutableStateOf(false)
    var activeTrackActionSheet by mutableStateOf<Track?>(null)
    var tracksForPlaylistAdd by mutableStateOf<List<Track>>(emptyList())
    var tracksForBatchEditor by mutableStateOf<List<Track>>(emptyList())
    var trackForInfoDialog by mutableStateOf<Track?>(null)
    var trackForEditor by mutableStateOf<Track?>(null)
    var requestedLibraryTab by mutableStateOf<LibraryTabMode?>(null)

    var homeTapTick by mutableIntStateOf(0)
    var searchTapTick by mutableIntStateOf(0)
    var libraryTapTick by mutableIntStateOf(0)
    var activeTabIndex by mutableIntStateOf(0)
    var tabDirection by mutableIntStateOf(1)

    var miniLeft by mutableFloatStateOf(0f)
    var miniTop by mutableFloatStateOf(0f)
    var miniRight by mutableFloatStateOf(0f)
    var miniBottom by mutableFloatStateOf(0f)
    var lastMiniLeft by mutableFloatStateOf(0f)
    var lastMiniTop by mutableFloatStateOf(0f)
    var lastMiniRight by mutableFloatStateOf(0f)
    var lastMiniBottom by mutableFloatStateOf(0f)
    var navLeft by mutableFloatStateOf(0f)
    var navTop by mutableFloatStateOf(0f)
    var navRight by mutableFloatStateOf(0f)
    var navBottom by mutableFloatStateOf(0f)

    fun tapTickFor(kind: NavTabKind): Int = when (kind) {
        NavTabKind.HOME -> homeTapTick
        NavTabKind.SEARCH -> searchTapTick
        NavTabKind.LIBRARY -> libraryTapTick
    }
}

@Composable
private fun VolnaAppRoot(
    viewModel: VolnaViewModel,
    settingsState: VolnaSettingsState
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val strings = rememberAppStrings()
    val navController = rememberNavController()
    var activeToast by remember { mutableStateOf<VolnaToastEvent?>(null) }
    val bridge = remember {
        VolnaUiBridge(settingsState, strings).apply {
            activeTabIndex = when (settingsState.defaultStartTab) {
                "search" -> 1
                "library" -> 2
                else -> 0
            }
        }
    }

    val homeFilter by viewModel.homeFilter.collectAsStateWithLifecycle()
    val homeTracks by viewModel.filteredHomeTracks.collectAsStateWithLifecycle()
    val allTracks by viewModel.allTracks.collectAsStateWithLifecycle()
    val sortedAllTracks by viewModel.sortedAllTracks.collectAsStateWithLifecycle()
    val downloadedTracks by viewModel.downloadedTracks.collectAsStateWithLifecycle()
    val sortedDownloadedTracks by viewModel.sortedDownloadedTracks.collectAsStateWithLifecycle()
    val likedTracks by viewModel.likedTracks.collectAsStateWithLifecycle()
    val sortedLikedTracks by viewModel.sortedLikedTracks.collectAsStateWithLifecycle()
    val recentTracks by viewModel.recentTracks.collectAsStateWithLifecycle()
    val mostPlayedTracks by viewModel.mostPlayedTracks.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val albumGroups by viewModel.albumGroups.collectAsStateWithLifecycle()
    val artistGroups by viewModel.artistGroups.collectAsStateWithLifecycle()
    val folderGroups by viewModel.folderGroups.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val isSearchingSpotify by viewModel.isSearchingSpotify.collectAsStateWithLifecycle()
    val isSyncingSpotify by viewModel.isSyncingSpotify.collectAsStateWithLifecycle()
    val isSearchingLyrics by viewModel.isSearchingLyrics.collectAsStateWithLifecycle()
    val isScanningFolders by viewModel.isScanningFolders.collectAsStateWithLifecycle()
    val offlineStorageBytes by viewModel.offlineStorageBytes.collectAsStateWithLifecycle()
    val storageBreakdown by viewModel.storageBreakdown.collectAsStateWithLifecycle()
    val rootPlaybackFlow = remember(viewModel.playbackState) {
        viewModel.playbackState
            .map { it.copy(positionMs = 0L) }
            .distinctUntilChanged()
    }
    val playbackState by rootPlaybackFlow.collectAsStateWithLifecycle(
        initialValue = viewModel.playbackState.value.copy(positionMs = 0L)
    )
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val bluetoothInfo by viewModel.bluetoothDeviceInfo.collectAsStateWithLifecycle()
    val loadedSettings by viewModel.loadedSettingsState.collectAsStateWithLifecycle()
    val onboardingJustCompleted by viewModel.onboardingJustCompleted.collectAsStateWithLifecycle()

    if (loadedSettings == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    val shouldShowOnboarding = bridge.manualOnboardingRequested ||
        (!loadedSettings!!.hasCompletedOnboarding && !onboardingJustCompleted && !bridge.onboardingDismissedLocal)

    SideEffect {
        bridge.showOnboarding = shouldShowOnboarding
    }

    LaunchedEffect(allTracks) {
        val urls = allTracks.asSequence()
            .mapNotNull { it.artworkUrl?.takeIf { url -> url.isNotBlank() } }
            .distinct()
            .take(20)
            .toList()
        if (urls.isNotEmpty()) {
            delay(900L)
            val loader = Coil.imageLoader(context)
            urls.forEach { url ->
                loader.enqueue(
                    ImageRequest.Builder(context)
                        .data(url)
                        .size(360)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .build()
                )
                delay(25L)
            }
        }
    }

    DisposableEffect(Unit) {
        viewModel.connectMediaController()
        onDispose { viewModel.disconnectMediaController() }
    }

    DisposableEffect(settingsState.shakeToSkipEnabled, playbackState.isPlaying, settingsState.hapticsEnabled) {
        if (!settingsState.shakeToSkipEnabled || !playbackState.isPlaying) {
            onDispose { }
        } else {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (sensorManager == null || accel == null) {
                onDispose { }
            } else {
                var lastShakeAt = 0L
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        val gX = event.values[0] / SensorManager.GRAVITY_EARTH
                        val gY = event.values[1] / SensorManager.GRAVITY_EARTH
                        val gZ = event.values[2] / SensorManager.GRAVITY_EARTH
                        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)
                        if (gForce > 2.35f) {
                            val now = android.os.SystemClock.elapsedRealtime()
                            if (now - lastShakeAt > 1400L) {
                                lastShakeAt = now
                                if (settingsState.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                viewModel.skipNext()
                            }
                        }
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }
                sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
                onDispose {
                    sensorManager.unregisterListener(listener)
                }
            }
        }
    }

    val audioReadPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.scanDeviceAudioLibrary(showMessageIfZero = false)
        }
    }

    val bluetoothPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.refreshBluetoothState()
    }

    LaunchedEffect(Unit) {
        viewModel.refreshAudioCapabilities()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(shouldShowOnboarding, loadedSettings?.hasCompletedOnboarding) {
        if (loadedSettings?.hasCompletedOnboarding == true && !shouldShowOnboarding && !bridge.deviceAutoScanChecked) {
            bridge.deviceAutoScanChecked = true
            val granted = ContextCompat.checkSelfPermission(
                context,
                audioReadPermission
            ) == PackageManager.PERMISSION_GRANTED
            if (granted && settingsState.autoScanEnabled) {
                viewModel.scanDeviceAudioLibrary(showMessageIfZero = false)
            }
        }
    }

    fun handleBluetoothChipClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                bluetoothPermLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                return
            }
        }
        viewModel.refreshBluetoothState()
        bridge.showBluetoothSheet = true
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importLocalAudio(uris)
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            viewModel.importAudioFolder(treeUri)
        }
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }

    val backupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importBackup(uri)
    }

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateCustomAvatarFromUri(uri)
        }
    }

    val supportedAudioMimes = remember {
        arrayOf(
            "audio/*",
            "audio/flac",
            "audio/x-flac",
            "audio/mpeg",
            "audio/mp4",
            "audio/ogg",
            "audio/opus",
            "audio/wav",
            "audio/x-wav",
            "audio/aac",
            "application/ogg"
        )
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { event ->
            activeToast = event
        }
    }

    LaunchedEffect(activeToast?.id) {
        val current = activeToast ?: return@LaunchedEffect
        delay(if (current.actionLabel != null) 4500L else 3200L)
        if (activeToast?.id == current.id) {
            activeToast = null
        }
    }

    val startDestinationRoute: Any = remember {
        when (settingsState.defaultStartTab) {
            "search" -> SearchRoute
            "library" -> LibraryRoute
            else -> HomeRoute
        }
    }

    val navItems = remember(strings) {
        listOf(
            NavTabItem(
                routeObj = HomeRoute,
                qualifiedName = HomeRoute::class.qualifiedName.orEmpty(),
                label = strings.navHome,
                kind = NavTabKind.HOME,
                testTag = "nav_home",
                tabIndex = 0
            ),
            NavTabItem(
                routeObj = SearchRoute,
                qualifiedName = SearchRoute::class.qualifiedName.orEmpty(),
                label = strings.navSearch,
                kind = NavTabKind.SEARCH,
                testTag = "nav_search",
                tabIndex = 1
            ),
            NavTabItem(
                routeObj = LibraryRoute,
                qualifiedName = LibraryRoute::class.qualifiedName.orEmpty(),
                label = strings.navLibrary,
                kind = NavTabKind.LIBRARY,
                testTag = "nav_library",
                tabIndex = 2
            )
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isSubScreenRoute = currentRoute != null && (
        currentRoute == SettingsRoute::class.qualifiedName ||
            currentRoute == ProfileRoute::class.qualifiedName ||
            currentRoute.startsWith(PlaylistDetailRoute::class.qualifiedName.orEmpty()) ||
            currentRoute.startsWith(CollectionRoute::class.qualifiedName.orEmpty())
        )
    val routeTabIdx = when (currentRoute) {
        HomeRoute::class.qualifiedName -> 0
        SearchRoute::class.qualifiedName -> 1
        LibraryRoute::class.qualifiedName -> 2
        else -> null
    }
    LaunchedEffect(routeTabIdx) {
        if (routeTabIdx != null && routeTabIdx != bridge.activeTabIndex) {
            bridge.tabDirection = if (routeTabIdx > bridge.activeTabIndex) 1 else -1
            bridge.activeTabIndex = routeTabIdx
        }
    }

    fun navigateToTab(routeObj: Any) {
        val targetIdx = when (routeObj) {
            is HomeRoute -> {
                bridge.homeTapTick += 1
                0
            }
            is SearchRoute -> {
                bridge.searchTapTick += 1
                1
            }
            is LibraryRoute -> {
                bridge.libraryTapTick += 1
                2
            }
            else -> bridge.activeTabIndex
        }
        if (targetIdx != bridge.activeTabIndex) {
            bridge.tabDirection = if (targetIdx > bridge.activeTabIndex) 1 else -1
            bridge.activeTabIndex = targetIdx
        }
        navController.navigate(routeObj) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openSettingsScreen() {
        navController.navigate(SettingsRoute) {
            launchSingleTop = true
        }
    }

    fun openPlaylistFullScreen(playlistId: String) {
        navController.navigate(PlaylistDetailRoute(playlistId)) {
            launchSingleTop = true
        }
    }

    fun openCollectionFullScreen(kind: String, key: String, title: String, subtitle: String) {
        navController.navigate(CollectionRoute(kind, key, title, subtitle)) {
            launchSingleTop = true
        }
    }

    val animDuration = when (settingsState.animationsLevel) {
        "minimal" -> 120
        "standard" -> 235
        else -> 300
    }

    val totalPlays = remember(allTracks) { allTracks.sumOf { it.playCount } }
    val topFormat = remember(allTracks) {
        allTracks.groupingBy { it.audioFormat.uppercase() }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: "FLAC"
    }

    val playerActions = remember {
        PlayerOverlayActions(
            onBluetoothChipClick = { handleBluetoothChipClick() },
            onCollapse = {
                bridge.isPlayerExpanded = false
                bridge.playerOpenWithLyrics = false
            },
            onTogglePlayPause = viewModel::togglePlayPause,
            onSeekTo = viewModel::seekTo,
            onSkipNext = viewModel::skipNext,
            onSkipPrevious = viewModel::skipPrevious,
            onToggleShuffle = viewModel::toggleShuffle,
            onCycleRepeat = viewModel::cycleRepeatMode,
            onCycleSpeed = viewModel::cyclePlaybackSpeed,
            onToggleLike = viewModel::toggleLike,
            onToggleAbLoop = viewModel::toggleAbLoopPoint,
            onClearAbLoop = viewModel::clearAbLoop,
            onSaveLyrics = viewModel::updateTrackLyrics,
            onFindLyricsOnline = viewModel::fetchOnlineLyrics,
            onOpenQueue = { bridge.showQueueSheet = true },
            onOpenEqualizer = { bridge.showEqualizerSheet = true },
            onOpenSleepTimer = { bridge.showSleepTimerSheet = true },
            onOpenTrackActions = { bridge.activeTrackActionSheet = it }
        )
    }

    val settingsActions = remember {
        SettingsActions(
            music = MusicSettingsActions(
                onToggleAutoScan = viewModel::setAutoScanEnabled,
                onAddWatchedFolder = { folderPickerLauncher.launch(null) },
                onScanDeviceAudio = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        audioReadPermission
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        viewModel.scanDeviceAudioLibrary(showMessageIfZero = true)
                    } else {
                        audioPermLauncher.launch(audioReadPermission)
                    }
                },
                onRescanFolders = { viewModel.rescanWatchedFolders(showMessageIfZero = true) },
                onRescanAllLrc = viewModel::rescanAllLrcAndMetadata,
                onRebuildDb = viewModel::rebuildDatabaseIndex,
                onRemoveWatchedFolder = viewModel::removeWatchedFolder,
                onAddExcludedHint = viewModel::addExcludedFolderHint,
                onRemoveExcludedHint = viewModel::removeExcludedFolderHint,
                onToggleHideShortTracks = viewModel::setHideShortTracksEnabled,
                onSelectMinTrackDurationSec = viewModel::setMinTrackDurationSec,
                onSelectMinTracksPerAlbum = viewModel::setMinTracksPerAlbum,
                onSelectCoverCacheLimitMb = viewModel::setCoverCacheLimitMb,
                onToggleAutoScanLrc = viewModel::setAutoScanLrcEnabled,
                onToggleHideBundledDemoTracks = viewModel::setHideBundledDemoTracks,
                onPurgeBundledDemoTracks = viewModel::purgeBundledDemoTracks
            ),
            appearance = AppearanceSettingsActions(
                onSelectTheme = viewModel::setDarkThemePref,
                onToggleDynamicColor = viewModel::setDynamicColorPref,
                onSelectAccentPalette = viewModel::setAccentPalettePreset,
                onSelectLanguage = viewModel::setLanguagePref,
                onCoverSizeChange = viewModel::setPlayerCoverSizeDp,
                onToggleBlurEnabled = viewModel::setBlurEnabled,
                onBlurRadiusChange = viewModel::setBlurRadiusDp,
                onGlassOpacityChange = viewModel::setGlassOpacity,
                onSelectWidgetBgPreset = viewModel::setWidgetBgPreset,
                onWidgetOpacityChange = viewModel::setWidgetOpacity,
                onSelectAnimationsLevel = viewModel::setAnimationsLevel,
                onSelectNavTransitionStyle = viewModel::setNavTransitionStyle,
                onSelectPlayerArtworkStyle = viewModel::setPlayerArtworkStyle,
                onSelectLyricsFontSizeScale = viewModel::setLyricsFontSizeScale,
                onToggleLyricsCentered = viewModel::setLyricsCentered,
                onToggleShowMiniPlayerProgress = viewModel::setShowMiniPlayerProgress,
                onToggleMiniLuminousGlow = viewModel::setMiniPlayerLuminousGlow,
                onToggleAdaptivePalette = viewModel::setAdaptivePaletteEnabled,
                onToggleFrostedPlayerBackdrop = viewModel::setFrostedPlayerBackdrop,
                onToggleSmoothCorners = viewModel::setSmoothCornersEnabled,
                onToggleShowScrollbar = viewModel::setShowScrollbar,
                onToggleShowPlayerFileInfo = viewModel::setShowPlayerFileInfo,
                onSelectCollageTemplate = viewModel::setCollageTemplate,
                onToggleAutoSwitchCollage = viewModel::setAutoSwitchCollage,
                onSelectNavBarStyle = viewModel::setNavBarStyle,
                onToggleNavBarCompact = viewModel::setNavBarCompact,
                onNavBarCornerRadiusChange = viewModel::setNavBarCornerRadiusDp,
                onToggleImmersiveLyricsMode = viewModel::setImmersiveLyricsMode,
                onSelectDefaultStartTab = viewModel::setDefaultStartTab,
                onToggleLibraryGridFolders = viewModel::setLibraryGridFolders,
                onTogglePlaylistCoverZoomOnPause = viewModel::setPlaylistCoverZoomOnPause,
                onTogglePlayerVisualizer = viewModel::setPlayerVisualizerEnabled,
                onSelectPlayerVisualizerStyle = viewModel::setPlayerVisualizerStyle,
                onToggleMotionBlur = viewModel::setMotionBlurEnabled
            ),
            playback = PlaybackSettingsActions(
                onSelectAudioQuality = viewModel::setAudioQuality,
                onSelectCrossfadeSec = viewModel::setCrossfadeSec,
                onSelectCrossfadeCurve = viewModel::setCrossfadeCurve,
                onToggleSleepTimerFadeOut = viewModel::setSleepTimerFadeOut,
                onSelectSkipStepSec = viewModel::setSkipStepSec,
                onSelectDefaultPlaybackSpeed = viewModel::setDefaultPlaybackSpeed,
                onToggleKeepPlayingOnTaskRemove = viewModel::setKeepPlayingOnTaskRemove,
                onTogglePersistShuffle = viewModel::setPersistShuffleEnabled,
                onToggleShowQueueHistory = viewModel::setShowQueueHistory,
                onToggleOfflineOnly = viewModel::setOfflineOnlyMode,
                onToggleSkipSilence = viewModel::setSkipSilenceEnabled,
                onToggleNormalizeVolume = viewModel::setNormalizeVolumeEnabled,
                onToggleResumeOnHeadphonesReconnect = viewModel::setResumeOnHeadphonesReconnect
            ),
            behavior = BehaviorSettingsActions(
                onToggleMiniPlayerGestures = viewModel::setMiniPlayerGesturesEnabled,
                onToggleBackGestureFolders = viewModel::setBackGestureNavigatesFolders,
                onToggleTapBgDismissPlayer = viewModel::setTapBackgroundDismissesPlayer,
                onToggleHaptics = viewModel::setHapticsEnabled,
                onToggleAutoPlayBt = viewModel::setAutoPlayOnBluetooth,
                onToggleDrivingMode = viewModel::setDrivingModeEnabled,
                onToggleKeepScreenOn = viewModel::setKeepScreenOnInPlayer,
                onToggleShakeToSkip = viewModel::setShakeToSkipEnabled,
                onToggleSwipeCoverToSkip = viewModel::setSwipeCoverToSkipEnabled
            ),
            system = SystemSettingsActions(
                onOpenEqualizerSheet = { bridge.showEqualizerSheet = true },
                onResetDsp = viewModel::resetDspToFlat,
                onRefreshCapabilities = viewModel::refreshAudioCapabilities,
                onClearCache = viewModel::clearDownloadedCache,
                onClearCoverCache = viewModel::clearCoverArtCache,
                onClearSearchHistory = viewModel::clearSearchHistory,
                onExportBackup = { backupExportLauncher.launch("volna_backup.json") },
                onImportBackup = { backupImportLauncher.launch(arrayOf("application/json", "*/*")) },
                onConnectSpotify = viewModel::startSpotifyLogin,
                onSyncSpotify = viewModel::syncSpotifyLibrary,
                onDisconnectSpotify = viewModel::disconnectSpotify,
                onSaveCustomSpotifyClientId = viewModel::setCustomSpotifyClientId,
                onSaveAndConnectSpotify = viewModel::saveClientIdAndConnectSpotify,
                onOpenWelcomeScreen = { bridge.manualOnboardingRequested = true }
            )
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    val pos = coords.positionInWindow()
                    if (abs(bridge.rootWinLeft - pos.x) > 0.5f) bridge.rootWinLeft = pos.x
                    if (abs(bridge.rootWinTop - pos.y) > 0.5f) bridge.rootWinTop = pos.y
                }
            }
    ) {
        val isLandscapeTablet = maxWidth >= 700.dp && maxWidth > maxHeight
        val supportsSplitPlayer = maxWidth >= 840.dp && maxWidth > maxHeight
        val showDockedSplitPlayer = supportsSplitPlayer &&
            bridge.isSplitPlayerVisible &&
            playbackState.currentTrack != null &&
            !isSubScreenRoute &&
            !bridge.isPlayerExpanded
        val hasMiniPlayerTrack = playbackState.currentTrack != null && !showDockedSplitPlayer
        val showBottomNavSlot = !isSubScreenRoute
        val hasMiniPlayer = hasMiniPlayerTrack && !bridge.isPlayerExpanded
        val hasBottomNav = showBottomNavSlot && !bridge.isPlayerExpanded
        val hasLiveBackdropBlur = settingsState.blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

        val listPlaybackState = remember(
            playbackState.currentTrack?.id,
            playbackState.currentTrack?.isLiked,
            playbackState.currentTrack?.downloadStatus,
            playbackState.currentTrack?.artworkUrl,
            playbackState.currentTrack?.title,
            playbackState.currentTrack?.artist,
            playbackState.isPlaying,
            playbackState.shuffleEnabled,
            playbackState.repeatMode,
            playbackState.playbackSpeed,
            playbackState.abLoopStartMs,
            playbackState.abLoopEndMs
        ) {
            playbackState.copy(positionMs = 0L)
        }

        LaunchedEffect(playbackState.currentTrack == null) {
            if (playbackState.currentTrack == null) {
                bridge.lastMiniLeft = 0f
                bridge.lastMiniTop = 0f
                bridge.lastMiniRight = 0f
                bridge.lastMiniBottom = 0f
            }
        }
        LaunchedEffect(hasBottomNav) {
            if (!hasBottomNav) {
                bridge.navLeft = 0f
                bridge.navTop = 0f
                bridge.navRight = 0f
                bridge.navBottom = 0f
            }
        }

        val sysNavBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val bottomOverlayPadding = sysNavBottomInset + when {
            isLandscapeTablet -> {
                if (showBottomNavSlot || hasMiniPlayerTrack) {
                    if (settingsState.navBarCompact) 76.dp else 88.dp
                } else {
                    16.dp
                }
            }
            showBottomNavSlot && hasMiniPlayerTrack -> {
                val navH = if (settingsState.navBarStyle == "pill") {
                    if (settingsState.navBarCompact) 66.dp else 78.dp
                } else {
                    if (settingsState.navBarCompact) 74.dp else 90.dp
                }
                navH + 84.dp
            }
            showBottomNavSlot -> if (settingsState.navBarCompact) 68.dp else 84.dp
            hasMiniPlayerTrack -> 92.dp
            else -> 16.dp
        }

        SideEffect {
            bridge.settingsState = settingsState
            bridge.appStrings = strings
            bridge.navItems = navItems
            bridge.animDuration = animDuration
            bridge.isLandscapeTablet = isLandscapeTablet
            bridge.supportsSplitPlayer = supportsSplitPlayer
            bridge.showDockedSplitPlayer = showDockedSplitPlayer
            bridge.hasMiniPlayer = hasMiniPlayer
            bridge.hasBottomNav = hasBottomNav
            bridge.hasMiniPlayerTrack = hasMiniPlayerTrack
            bridge.showBottomNavSlot = showBottomNavSlot
            bridge.hasLiveBackdropBlur = hasLiveBackdropBlur
            bridge.bottomOverlayPadding = bottomOverlayPadding
            bridge.currentRoute = currentRoute
            bridge.homeFilter = homeFilter
            bridge.homeTracks = homeTracks
            bridge.allTracks = allTracks
            bridge.sortedAllTracks = sortedAllTracks
            bridge.downloadedTracks = downloadedTracks
            bridge.sortedDownloadedTracks = sortedDownloadedTracks
            bridge.likedTracks = likedTracks
            bridge.sortedLikedTracks = sortedLikedTracks
            bridge.recentTracks = recentTracks
            bridge.mostPlayedTracks = mostPlayedTracks
            bridge.playlists = playlists
            bridge.albumGroups = albumGroups
            bridge.artistGroups = artistGroups
            bridge.folderGroups = folderGroups
            bridge.searchQuery = searchQuery
            bridge.searchFilter = searchFilter
            bridge.searchResults = searchResults
            bridge.recentSearches = recentSearches
            bridge.isSearchingSpotify = isSearchingSpotify
            bridge.isSyncingSpotify = isSyncingSpotify
            bridge.isScanningFolders = isScanningFolders
            bridge.offlineStorageBytes = offlineStorageBytes
            bridge.storageBreakdown = storageBreakdown
            bridge.playbackState = playbackState
            bridge.listPlaybackState = listPlaybackState
            bridge.authState = authState
            bridge.bluetoothInfo = bluetoothInfo
            bridge.totalPlays = totalPlays
            bridge.topFormat = topFormat
        }

        var backdropHost by remember { mutableStateOf<VolnaBackdropHostLayout?>(null) }

        LaunchedEffect(backdropHost) {
            backdropHost?.updateMiniPlayerBlurSpec(
                enabled = false,
                radiusPx = 0f,
                cornerRadiusPx = 0f,
                windowLeft = 0f,
                windowTop = 0f,
                windowRight = 0f,
                windowBottom = 0f
            )
            backdropHost?.updateNavBarBlurSpec(
                enabled = false,
                radiusPx = 0f,
                cornerRadiusPx = 0f,
                windowLeft = 0f,
                windowTop = 0f,
                windowRight = 0f,
                windowBottom = 0f
            )
        }

        val anyOverlayOrSheetOpen = bridge.showOnboarding ||
            bridge.showWrappedSheet ||
            bridge.showQueueSheet ||
            bridge.showEqualizerSheet ||
            bridge.showBluetoothSheet ||
            bridge.showSleepTimerSheet ||
            bridge.showBookmarksSheet ||
            bridge.showVersionDialog ||
            bridge.activeTrackActionSheet != null ||
            bridge.tracksForPlaylistAdd.isNotEmpty() ||
            bridge.tracksForBatchEditor.isNotEmpty() ||
            bridge.trackForInfoDialog != null ||
            bridge.trackForEditor != null

        val overlayBlurFraction by animateFloatAsState(
            targetValue = if (anyOverlayOrSheetOpen && hasLiveBackdropBlur && !bridge.isPlayerExpanded) 1f else 0f,
            animationSpec = tween(
                durationMillis = if (settingsState.animationsLevel == "minimal") 110 else 240
            ),
            label = "overlayBackdropBlur"
        )

        LaunchedEffect(
            backdropHost,
            overlayBlurFraction,
            settingsState.blurRadiusDp,
            bridge.isPlayerExpanded
        ) {
            backdropHost?.setBackgroundBlurFraction(
                fraction = if (bridge.isPlayerExpanded) 0f else overlayBlurFraction,
                maxRadiusDp = settingsState.blurRadiusDp.coerceIn(10f, 26f),
                isOpaqueFullOverlay = bridge.isPlayerExpanded
            )
        }

        CompositionLocalProvider(
            LocalHapticsEnabled provides settingsState.hapticsEnabled,
            LocalBottomOverlayPadding provides bottomOverlayPadding
        ) {
            val parentContext = rememberCompositionContext()

            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx ->
                        VolnaBackdropHostLayout(ctx).also { host ->
                            backdropHost = host
                            host.contentComposeView.setParentCompositionContext(parentContext)
                            host.contentComposeView.setContent {
                                CompositionLocalProvider(
                                    LocalAppStrings provides bridge.appStrings,
                                    LocalHapticsEnabled provides bridge.settingsState.hapticsEnabled,
                                    LocalBottomOverlayPadding provides bridge.bottomOverlayPadding
                                ) {
                                    val s = bridge.appStrings
                                    val dur = bridge.animDuration
                                    val animLv = bridge.settingsState.animationsLevel
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        ) {
                                            val motionBlurDp = remember { Animatable(0f) }
                                            LaunchedEffect(bridge.activeTabIndex, bridge.settingsState.motionBlurEnabled, bridge.settingsState.blurEnabled, animLv) {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                                                    bridge.settingsState.motionBlurEnabled &&
                                                    bridge.settingsState.blurEnabled &&
                                                    animLv != "minimal"
                                                ) {
                                                    motionBlurDp.snapTo(6f)
                                                    motionBlurDp.animateTo(0f, tween(175, easing = FastOutSlowInEasing))
                                                } else if (motionBlurDp.value != 0f) {
                                                    motionBlurDp.snapTo(0f)
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .widthIn(max = if (bridge.showDockedSplitPlayer) 860.dp else 980.dp)
                                                    .fillMaxSize()
                                                    .then(
                                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && motionBlurDp.value > 0.25f) {
                                                            Modifier.blur(motionBlurDp.value.dp)
                                                        } else {
                                                            Modifier
                                                        }
                                                    )
                                            ) {
                                                val pixelEase = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
                                                NavHost(
                                                    navController = navController,
                                                    startDestination = startDestinationRoute,
                                                    enterTransition = {
                                                        val transStyle = bridge.settingsState.navTransitionStyle
                                                        val tabSign = computeDirectionalSlideSign(
                                                            tabIndexForRoute(initialState.destination.route),
                                                            tabIndexForRoute(targetState.destination.route)
                                                        )
                                                        when {
                                                            animLv == "minimal" || transStyle == "fade" -> fadeIn(tween(dur))
                                                            tabSign != null && transStyle == "scale" -> {
                                                                fadeIn(tween(dur)) + scaleIn(
                                                                    initialScale = 0.94f,
                                                                    animationSpec = tween(dur, easing = pixelEase)
                                                                )
                                                            }
                                                            tabSign != null -> {
                                                                slideInHorizontally(
                                                                    tween(dur, easing = pixelEase)
                                                                ) { (it * 0.24f).roundToInt() * tabSign } +
                                                                    fadeIn(tween((dur * 0.85f).toInt())) +
                                                                    scaleIn(
                                                                        initialScale = 0.965f,
                                                                        animationSpec = tween(dur, easing = pixelEase)
                                                                    )
                                                            }
                                                            else -> {
                                                                slideInHorizontally(
                                                                    tween(dur, easing = pixelEase)
                                                                ) { (it * 0.28f).roundToInt() } +
                                                                    fadeIn(tween((dur * 0.85f).toInt())) +
                                                                    scaleIn(
                                                                        initialScale = 0.965f,
                                                                        animationSpec = tween(dur, easing = pixelEase)
                                                                    )
                                                            }
                                                        }
                                                    },
                                                    exitTransition = {
                                                        val transStyle = bridge.settingsState.navTransitionStyle
                                                        val outDur = (dur * 0.82f).toInt()
                                                        val tabSign = computeDirectionalSlideSign(
                                                            tabIndexForRoute(initialState.destination.route),
                                                            tabIndexForRoute(targetState.destination.route)
                                                        )
                                                        when {
                                                            animLv == "minimal" || transStyle == "fade" || (tabSign != null && transStyle == "scale") ->
                                                                fadeOut(tween(outDur))
                                                            tabSign != null -> {
                                                                slideOutHorizontally(
                                                                    tween(outDur, easing = pixelEase)
                                                                ) { -(it * 0.14f).roundToInt() * tabSign } +
                                                                    fadeOut(tween((outDur * 0.85f).toInt()))
                                                            }
                                                            else -> {
                                                                slideOutHorizontally(
                                                                    tween(outDur, easing = pixelEase)
                                                                ) { -(it * 0.14f).roundToInt() } +
                                                                    fadeOut(tween((outDur * 0.85f).toInt())) +
                                                                    scaleOut(
                                                                        targetScale = 0.97f,
                                                                        animationSpec = tween(outDur, easing = pixelEase)
                                                                    )
                                                            }
                                                        }
                                                    },
                                                    popEnterTransition = {
                                                        val transStyle = bridge.settingsState.navTransitionStyle
                                                        val tabSign = computeDirectionalSlideSign(
                                                            tabIndexForRoute(initialState.destination.route),
                                                            tabIndexForRoute(targetState.destination.route)
                                                        )
                                                        when {
                                                            animLv == "minimal" || transStyle == "fade" -> fadeIn(tween(dur))
                                                            tabSign != null && transStyle == "scale" -> {
                                                                fadeIn(tween(dur)) + scaleIn(
                                                                    initialScale = 0.94f,
                                                                    animationSpec = tween(dur, easing = pixelEase)
                                                                )
                                                            }
                                                            tabSign != null -> {
                                                                slideInHorizontally(
                                                                    tween(dur, easing = pixelEase)
                                                                ) { (it * 0.24f).roundToInt() * tabSign } +
                                                                    fadeIn(tween((dur * 0.85f).toInt())) +
                                                                    scaleIn(
                                                                        initialScale = 0.965f,
                                                                        animationSpec = tween(dur, easing = pixelEase)
                                                                    )
                                                            }
                                                            else -> {
                                                                slideInHorizontally(
                                                                    tween(dur, easing = pixelEase)
                                                                ) { -(it * 0.16f).roundToInt() } +
                                                                    fadeIn(tween((dur * 0.85f).toInt())) +
                                                                    scaleIn(
                                                                        initialScale = 0.97f,
                                                                        animationSpec = tween(dur, easing = pixelEase)
                                                                    )
                                                            }
                                                        }
                                                    },
                                                    popExitTransition = {
                                                        val transStyle = bridge.settingsState.navTransitionStyle
                                                        val outDur = (dur * 0.82f).toInt()
                                                        val tabSign = computeDirectionalSlideSign(
                                                            tabIndexForRoute(initialState.destination.route),
                                                            tabIndexForRoute(targetState.destination.route)
                                                        )
                                                        when {
                                                            animLv == "minimal" || transStyle == "fade" || (tabSign != null && transStyle == "scale") ->
                                                                fadeOut(tween(outDur))
                                                            tabSign != null -> {
                                                                slideOutHorizontally(
                                                                    tween(outDur, easing = pixelEase)
                                                                ) { -(it * 0.14f).roundToInt() * tabSign } +
                                                                    fadeOut(tween((outDur * 0.85f).toInt()))
                                                            }
                                                            else -> {
                                                                slideOutHorizontally(
                                                                    tween(outDur, easing = pixelEase)
                                                                ) { (it * 0.28f).roundToInt() } +
                                                                    fadeOut(tween((outDur * 0.85f).toInt()))
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .statusBarsPadding()
                                                ) {
                                                    composable<HomeRoute> {
                                                        val liveHomeFilter by viewModel.homeFilter.collectAsStateWithLifecycle()
                                                        val liveHomeTracks by viewModel.filteredHomeTracks.collectAsStateWithLifecycle()
                                                        val liveDownloadedTracks by viewModel.downloadedTracks.collectAsStateWithLifecycle()
                                                        val liveLikedTracks by viewModel.likedTracks.collectAsStateWithLifecycle()
                                                        val liveRecentTracks by viewModel.recentTracks.collectAsStateWithLifecycle()
                                                        val liveMostPlayed by viewModel.mostPlayedTracks.collectAsStateWithLifecycle()
                                                        val livePlaylists by viewModel.playlists.collectAsStateWithLifecycle()
                                                        val liveAllTracks by viewModel.allTracks.collectAsStateWithLifecycle()
                                                        TabPerspectiveTurnContainer(
                                                            tabIndex = 0,
                                                            activeTabIndex = bridge.activeTabIndex,
                                                            tabDirection = bridge.tabDirection,
                                                            transitionStyle = bridge.settingsState.navTransitionStyle,
                                                            animationsLevel = animLv
                                                        ) {
                                                            HomeScreen(
                                                                tracks = liveHomeTracks,
                                                                downloadedTracks = liveDownloadedTracks,
                                                                likedTracks = liveLikedTracks,
                                                                recentTracks = liveRecentTracks,
                                                                mostPlayedTracks = liveMostPlayed,
                                                                playlists = livePlaylists,
                                                                selectedFilter = liveHomeFilter,
                                                                playbackState = bridge.listPlaybackState,
                                                                authState = bridge.authState,
                                                                offlineOnlyMode = bridge.settingsState.offlineOnlyMode,
                                                                blurEnabled = bridge.settingsState.blurEnabled,
                                                                isAmbientActive = !bridge.isPlayerExpanded && bridge.fullPlayerProgress < 0.98f,
                                                                bluetoothInfo = bridge.bluetoothInfo,
                                                                onBluetoothChipClick = { handleBluetoothChipClick() },
                                                                onSelectFilter = viewModel::setHomeFilter,
                                                                onPlayTrack = viewModel::playTrack,
                                                                onOpenPlaylist = { openPlaylistFullScreen(it.id) },
                                                                onOpenSmartMix = { mixType ->
                                                                    val mixTitle = when (mixType) {
                                                                        SmartMixType.RECENTLY_ADDED -> s.smartMixRecentAdded
                                                                        SmartMixType.FORGOTTEN_GEMS -> s.smartMixForgottenGems
                                                                        SmartMixType.HIRES_LOSSLESS -> s.smartMixLossless
                                                                        SmartMixType.LIKED_FAVORITES -> s.likedFullTitle
                                                                        SmartMixType.NIGHT_CHILL -> s.smartMixNightChill
                                                                    }
                                                                    openCollectionFullScreen(
                                                                        "smart_mix",
                                                                        mixType.name,
                                                                        mixTitle,
                                                                        s.sectionQuickMixes
                                                                    )
                                                                },
                                                                onOpenLikedCollection = {
                                                                    bridge.requestedLibraryTab = LibraryTabMode.LIKED
                                                                    navigateToTab(LibraryRoute)
                                                                },
                                                                onShuffleAll = { viewModel.playPlaylist(liveAllTracks, shuffled = true) },
                                                                onPlayOfflineCollection = viewModel::playOfflineCollection,
                                                                onLikeTrack = viewModel::toggleLike,
                                                                onDownloadTrack = viewModel::toggleOfflineDownload,
                                                                onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                                onImportAudioClick = { audioPickerLauncher.launch(supportedAudioMimes) },
                                                                onOpenEqualizer = { bridge.showEqualizerSheet = true },
                                                                onOpenSettings = { openSettingsScreen() },
                                                                onOpenAccountMenu = {
                                                                    navController.navigate(ProfileRoute) {
                                                                        launchSingleTop = true
                                                                    }
                                                                },
                                                                onOpenVersionDialog = { bridge.showVersionDialog = true },
                                                                onAddToQueueNext = { track -> viewModel.addToQueue(track, true) },
                                                                collageTemplate = bridge.settingsState.collageTemplate,
                                                                autoSwitchCollage = bridge.settingsState.autoSwitchCollage,
                                                                smoothCornersEnabled = bridge.settingsState.smoothCornersEnabled,
                                                                animationsLevel = animLv,
                                                                customDisplayName = bridge.settingsState.userCustomName,
                                                                customAvatarUri = bridge.settingsState.userCustomAvatarUri
                                                            )
                                                        }
                                                    }

                                                    composable<SearchRoute> {
                                                        val liveSearchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                                                        val liveSearchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
                                                        val liveSearchResults by viewModel.searchResults.collectAsStateWithLifecycle()
                                                        val liveRecentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
                                                        val liveSearchingSpotify by viewModel.isSearchingSpotify.collectAsStateWithLifecycle()
                                                        TabPerspectiveTurnContainer(
                                                            tabIndex = 1,
                                                            activeTabIndex = bridge.activeTabIndex,
                                                            tabDirection = bridge.tabDirection,
                                                            transitionStyle = bridge.settingsState.navTransitionStyle,
                                                            animationsLevel = animLv
                                                        ) {
                                                            SearchScreen(
                                                                query = liveSearchQuery,
                                                                selectedFilter = liveSearchFilter,
                                                                results = liveSearchResults,
                                                                recentSearches = liveRecentSearches,
                                                                genres = viewModel.genres,
                                                                isSearchingSpotify = liveSearchingSpotify,
                                                                authState = bridge.authState,
                                                                playbackState = bridge.listPlaybackState,
                                                                blurEnabled = bridge.settingsState.blurEnabled,
                                                                onQueryChange = viewModel::setSearchQuery,
                                                                onSelectFilter = viewModel::setSearchFilter,
                                                                onPlayTrack = viewModel::playTrack,
                                                                onLikeTrack = viewModel::toggleLike,
                                                                onDownloadTrack = viewModel::toggleOfflineDownload,
                                                                onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                                onAddToQueueNext = { track -> viewModel.addToQueue(track, true) },
                                                                onSearchSubmit = viewModel::submitSearchQuery
                                                            )
                                                        }
                                                    }

                                                    composable<LibraryRoute> {
                                                        TabPerspectiveTurnContainer(
                                                            tabIndex = 2,
                                                            activeTabIndex = bridge.activeTabIndex,
                                                            tabDirection = bridge.tabDirection,
                                                            transitionStyle = bridge.settingsState.navTransitionStyle,
                                                            animationsLevel = animLv
                                                        ) {
                                                            LibraryScreen(
                                                                playlists = bridge.playlists,
                                                                allTracks = bridge.sortedAllTracks,
                                                                likedTracks = bridge.sortedLikedTracks,
                                                                downloadedTracks = bridge.sortedDownloadedTracks,
                                                                albums = bridge.albumGroups,
                                                                artists = bridge.artistGroups,
                                                                folders = bridge.folderGroups,
                                                                sortMode = bridge.settingsState.librarySortMode,
                                                                authState = bridge.authState,
                                                                isSyncingSpotify = bridge.isSyncingSpotify,
                                                                playbackState = bridge.listPlaybackState,
                                                                requestedTab = bridge.requestedLibraryTab,
                                                                onConsumedRequestedTab = { bridge.requestedLibraryTab = null },
                                                                onSelectSortMode = viewModel::setLibrarySortMode,
                                                                onImportAudioClick = { audioPickerLauncher.launch(supportedAudioMimes) },
                                                                onImportFolderClick = { folderPickerLauncher.launch(null) },
                                                                onCreatePlaylist = viewModel::createPlaylist,
                                                                onDeletePlaylist = viewModel::deletePlaylist,
                                                                onOpenPlaylist = { openPlaylistFullScreen(it.id) },
                                                                onOpenAlbum = { album ->
                                                                    openCollectionFullScreen("album", album.title, album.title, album.artist)
                                                                },
                                                                onOpenArtist = { artist ->
                                                                    openCollectionFullScreen("artist", artist.name, artist.name, s.tabArtists)
                                                                },
                                                                onOpenFolder = { folder ->
                                                                    openCollectionFullScreen("folder", folder.name, folder.name, s.tabFolders)
                                                                },
                                                                onOpenAccountMenu = {
                                                                    navController.navigate(ProfileRoute) {
                                                                        launchSingleTop = true
                                                                    }
                                                                },
                                                                onOpenSettings = { openSettingsScreen() },
                                                                onSyncSpotify = viewModel::syncSpotifyLibrary,
                                                                onPlayTrack = viewModel::playTrack,
                                                                onLikeTrack = viewModel::toggleLike,
                                                                onDownloadTrack = viewModel::toggleOfflineDownload,
                                                                onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                                onBatchLike = { ids -> viewModel.likeTracksBatch(ids, liked = true) },
                                                                onBatchAddToQueue = viewModel::addTracksToQueueBatch,
                                                                onBatchAddToPlaylist = { selected -> bridge.tracksForPlaylistAdd = selected },
                                                                onBatchEditTags = { selected -> bridge.tracksForBatchEditor = selected },
                                                                onBatchDeleteTracks = viewModel::deleteTracksBatch,
                                                                onAddToQueueNext = { track -> viewModel.addToQueue(track, true) },
                                                                libraryGridFolders = bridge.settingsState.libraryGridFolders,
                                                                backGestureNavigatesFolders = bridge.settingsState.backGestureNavigatesFolders,
                                                                smoothCornersEnabled = bridge.settingsState.smoothCornersEnabled,
                                                                showScrollbar = bridge.settingsState.showScrollbar
                                                            )
                                                        }
                                                    }

                                                    composable<PlaylistDetailRoute>(
                                                        enterTransition = {
                                                            slideInHorizontally(tween(dur, easing = pixelEase)) { (it * 0.28f).roundToInt() } +
                                                                fadeIn(tween((dur * 0.85f).toInt())) +
                                                                scaleIn(initialScale = 0.965f, animationSpec = tween(dur, easing = pixelEase))
                                                        },
                                                        exitTransition = {
                                                            val outDur = (dur * 0.82f).toInt()
                                                            slideOutHorizontally(tween(outDur, easing = pixelEase)) { -(it * 0.14f).roundToInt() } +
                                                                fadeOut(tween((outDur * 0.85f).toInt())) +
                                                                scaleOut(targetScale = 0.975f, animationSpec = tween(outDur, easing = pixelEase))
                                                        },
                                                        popEnterTransition = {
                                                            slideInHorizontally(tween(dur, easing = pixelEase)) { -(it * 0.16f).roundToInt() } +
                                                                fadeIn(tween((dur * 0.85f).toInt())) +
                                                                scaleIn(initialScale = 0.975f, animationSpec = tween(dur, easing = pixelEase))
                                                        },
                                                        popExitTransition = {
                                                            val outDur = (dur * 0.82f).toInt()
                                                            slideOutHorizontally(tween(outDur, easing = pixelEase)) { (it * 0.28f).roundToInt() } +
                                                                fadeOut(tween((outDur * 0.85f).toInt()))
                                                        }
                                                    ) { backStack ->
                                                        val route = backStack.toRoute<PlaylistDetailRoute>()
                                                        val playlistFlow = remember(route.playlistId) {
                                                            viewModel.observePlaylistById(route.playlistId)
                                                        }
                                                        val tracksFlow = remember(route.playlistId) {
                                                            viewModel.observePlaylistTracks(route.playlistId)
                                                        }
                                                        val playlist by playlistFlow.collectAsStateWithLifecycle(
                                                            initialValue = bridge.playlists.find { it.id == route.playlistId }
                                                        )
                                                        val playlistTracks by tracksFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                                                        PlaylistDetailScreen(
                                                            playlist = playlist,
                                                            playlistTracks = playlistTracks,
                                                            allCatalogTracks = bridge.allTracks,
                                                            playbackState = bridge.listPlaybackState,
                                                            blurEnabled = bridge.settingsState.blurEnabled,
                                                            blurRadiusDp = bridge.settingsState.blurRadiusDp,
                                                            adaptivePaletteEnabled = bridge.settingsState.adaptivePaletteEnabled,
                                                            onBack = { navController.popBackStack() },
                                                            onPlayAll = { list, shuffled ->
                                                                viewModel.playPlaylist(list, shuffled)
                                                                bridge.isPlayerExpanded = true
                                                            },
                                                            onDownloadAll = viewModel::downloadPlaylistOffline,
                                                            onUpdatePlaylistDetails = viewModel::updatePlaylistDetails,
                                                            onDeletePlaylist = viewModel::deletePlaylist,
                                                            onAddTracksToPlaylist = viewModel::addTracksToPlaylist,
                                                            onReorderTracks = viewModel::reorderPlaylistTracks,
                                                            onRemoveTrackFromPlaylist = viewModel::removeTrackFromPlaylist,
                                                            onPlayTrack = viewModel::playTrack,
                                                            onLikeTrack = viewModel::toggleLike,
                                                            onDownloadTrack = viewModel::toggleOfflineDownload,
                                                            onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                            onBatchLike = { ids -> viewModel.likeTracksBatch(ids, liked = true) },
                                                            onBatchAddToQueue = viewModel::addTracksToQueueBatch,
                                                            onBatchEditTags = { selected -> bridge.tracksForBatchEditor = selected },
                                                            onAddToQueueNext = { track -> viewModel.addToQueue(track, true) },
                                                            coverZoomOnPause = bridge.settingsState.playlistCoverZoomOnPause
                                                        )
                                                    }

                                                    composable<CollectionRoute>(
                                                        enterTransition = {
                                                            slideInHorizontally(tween(dur, easing = pixelEase)) { (it * 0.28f).roundToInt() } +
                                                                fadeIn(tween((dur * 0.85f).toInt())) +
                                                                scaleIn(initialScale = 0.965f, animationSpec = tween(dur, easing = pixelEase))
                                                        },
                                                        exitTransition = {
                                                            val outDur = (dur * 0.82f).toInt()
                                                            slideOutHorizontally(tween(outDur, easing = pixelEase)) { -(it * 0.14f).roundToInt() } +
                                                                fadeOut(tween((outDur * 0.85f).toInt())) +
                                                                scaleOut(targetScale = 0.975f, animationSpec = tween(outDur, easing = pixelEase))
                                                        },
                                                        popEnterTransition = {
                                                            slideInHorizontally(tween(dur, easing = pixelEase)) { -(it * 0.16f).roundToInt() } +
                                                                fadeIn(tween((dur * 0.85f).toInt())) +
                                                                scaleIn(initialScale = 0.975f, animationSpec = tween(dur, easing = pixelEase))
                                                        },
                                                        popExitTransition = {
                                                            val outDur = (dur * 0.82f).toInt()
                                                            slideOutHorizontally(tween(outDur, easing = pixelEase)) { (it * 0.28f).roundToInt() } +
                                                                fadeOut(tween((outDur * 0.85f).toInt()))
                                                        }
                                                    ) { backStack ->
                                                        val route = backStack.toRoute<CollectionRoute>()
                                                        val collectionTracks = remember(
                                                            route,
                                                            bridge.albumGroups,
                                                            bridge.artistGroups,
                                                            bridge.folderGroups,
                                                            bridge.allTracks
                                                        ) {
                                                            when (route.kind) {
                                                                "album" -> bridge.albumGroups.find { it.title == route.key }?.tracks.orEmpty()
                                                                "artist" -> bridge.artistGroups.find { it.name == route.key }?.tracks.orEmpty()
                                                                "folder" -> bridge.folderGroups.find { it.name == route.key }?.tracks.orEmpty()
                                                                "smart_mix" -> {
                                                                    val mixType = runCatching { SmartMixType.valueOf(route.key) }.getOrNull()
                                                                    if (mixType != null) viewModel.getSmartMixTracks(mixType) else emptyList()
                                                                }
                                                                else -> emptyList()
                                                            }
                                                        }
                                                        CollectionTracksScreen(
                                                            title = route.title,
                                                            subtitle = route.subtitle,
                                                            tracks = collectionTracks,
                                                            playbackState = bridge.listPlaybackState,
                                                            onBack = { navController.popBackStack() },
                                                            onPlayAll = { list, shuffled ->
                                                                viewModel.playPlaylist(list, shuffled)
                                                                bridge.isPlayerExpanded = true
                                                            },
                                                            onPlayTrack = viewModel::playTrack,
                                                            onLikeTrack = viewModel::toggleLike,
                                                            onDownloadTrack = viewModel::toggleOfflineDownload,
                                                            onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                            onAddToQueueNext = { track -> viewModel.addToQueue(track, true) }
                                                        )
                                                    }

                                                    composable<SettingsRoute>(
                                                        enterTransition = {
                                                            if (animLv == "minimal") {
                                                                fadeIn(tween(130))
                                                            } else {
                                                                slideInHorizontally(
                                                                    spring(dampingRatio = 0.80f, stiffness = 270f)
                                                                ) { (it * 0.68f).roundToInt() } +
                                                                    fadeIn(tween(240)) +
                                                                    scaleIn(
                                                                        initialScale = 0.88f,
                                                                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 270f)
                                                                    )
                                                            }
                                                        },
                                                        exitTransition = {
                                                            val outDur = if (animLv == "minimal") 120 else 300
                                                            if (animLv == "minimal") {
                                                                fadeOut(tween(outDur))
                                                            } else {
                                                                slideOutHorizontally(tween(outDur, easing = pixelEase)) { -(it * 0.24f).roundToInt() } +
                                                                    fadeOut(tween((outDur * 0.85f).toInt())) +
                                                                    scaleOut(targetScale = 0.93f, animationSpec = tween(outDur, easing = pixelEase))
                                                            }
                                                        },
                                                        popEnterTransition = {
                                                            if (animLv == "minimal") {
                                                                fadeIn(tween(130))
                                                            } else {
                                                                slideInHorizontally(
                                                                    spring(dampingRatio = 0.82f, stiffness = 285f)
                                                                ) { -(it * 0.28f).roundToInt() } +
                                                                    fadeIn(tween(240)) +
                                                                    scaleIn(
                                                                        initialScale = 0.93f,
                                                                        animationSpec = spring(dampingRatio = 0.76f, stiffness = 285f)
                                                                    )
                                                            }
                                                        },
                                                        popExitTransition = {
                                                            val outDur = if (animLv == "minimal") 120 else 285
                                                            if (animLv == "minimal") {
                                                                fadeOut(tween(outDur))
                                                            } else {
                                                                slideOutHorizontally(tween(outDur, easing = pixelEase)) { (it * 0.68f).roundToInt() } +
                                                                    fadeOut(tween((outDur * 0.85f).toInt())) +
                                                                    scaleOut(targetScale = 0.91f, animationSpec = tween(outDur, easing = pixelEase))
                                                            }
                                                        }
                                                    ) {
                                                        val caps by viewModel.audioCapabilities.collectAsStateWithLifecycle()
                                                        LaunchedEffect(Unit) {
                                                            delay(340L)
                                                            viewModel.refreshOfflineStorageSize()
                                                            if (viewModel.audioCapabilities.value.outputDevices.isEmpty()) {
                                                                viewModel.refreshAudioCapabilities()
                                                            }
                                                        }
                                                        SettingsScreen(
                                                            settings = bridge.settingsState,
                                                            authState = bridge.authState,
                                                            isSyncing = bridge.isSyncingSpotify,
                                                            isScanningFolders = bridge.isScanningFolders,
                                                            offlineStorageBytes = bridge.offlineStorageBytes,
                                                            storageBreakdown = bridge.storageBreakdown,
                                                            audioCapabilities = caps,
                                                            actions = settingsActions,
                                                            onBack = { navController.popBackStack() }
                                                        )
                                                    }

                                                    composable<ProfileRoute>(
                                                        enterTransition = {
                                                            if (animLv == "minimal") {
                                                                fadeIn(tween(130))
                                                            } else {
                                                                slideInHorizontally(
                                                                    spring(dampingRatio = 0.80f, stiffness = 270f)
                                                                ) { (it * 0.68f).roundToInt() } +
                                                                    fadeIn(tween(240)) +
                                                                    scaleIn(
                                                                        initialScale = 0.88f,
                                                                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 270f)
                                                                    )
                                                            }
                                                        },
                                                        exitTransition = {
                                                            val outDur = if (animLv == "minimal") 120 else 300
                                                            if (animLv == "minimal") {
                                                                fadeOut(tween(outDur))
                                                            } else {
                                                                slideOutHorizontally(tween(outDur, easing = pixelEase)) { -(it * 0.24f).roundToInt() } +
                                                                    fadeOut(tween((outDur * 0.85f).toInt())) +
                                                                    scaleOut(targetScale = 0.93f, animationSpec = tween(outDur, easing = pixelEase))
                                                            }
                                                        },
                                                        popEnterTransition = {
                                                            if (animLv == "minimal") {
                                                                fadeIn(tween(130))
                                                            } else {
                                                                slideInHorizontally(
                                                                    spring(dampingRatio = 0.82f, stiffness = 285f)
                                                                ) { -(it * 0.28f).roundToInt() } +
                                                                    fadeIn(tween(240)) +
                                                                    scaleIn(
                                                                        initialScale = 0.93f,
                                                                        animationSpec = spring(dampingRatio = 0.76f, stiffness = 285f)
                                                                    )
                                                            }
                                                        },
                                                        popExitTransition = {
                                                            val outDur = if (animLv == "minimal") 120 else 285
                                                            if (animLv == "minimal") {
                                                                fadeOut(tween(outDur))
                                                            } else {
                                                                slideOutHorizontally(tween(outDur, easing = pixelEase)) { (it * 0.68f).roundToInt() } +
                                                                    fadeOut(tween((outDur * 0.85f).toInt())) +
                                                                    scaleOut(targetScale = 0.91f, animationSpec = tween(outDur, easing = pixelEase))
                                                            }
                                                        }
                                                    ) {
                                                        val wrapped by viewModel.wrappedSummary.collectAsStateWithLifecycle()
                                                        AccountProfileScreen(
                                                            authState = bridge.authState,
                                                            isSyncing = bridge.isSyncingSpotify,
                                                            offlineOnlyMode = bridge.settingsState.offlineOnlyMode,
                                                            totalTracksCount = bridge.allTracks.size,
                                                            likedCount = bridge.likedTracks.size,
                                                            offlineCount = bridge.downloadedTracks.size,
                                                            totalListeningMs = bridge.settingsState.totalListeningMs,
                                                            totalPlays = bridge.totalPlays,
                                                            topFormat = bridge.topFormat,
                                                            onBack = { navController.popBackStack() },
                                                            onOpenSettings = { openSettingsScreen() },
                                                            onOpenEqualizer = { bridge.showEqualizerSheet = true },
                                                            wrappedYear = wrapped.year,
                                                            isDecemberSeason = wrapped.isDecemberSeason,
                                                            customSpotifyClientId = bridge.settingsState.customSpotifyClientId,
                                                            customDisplayName = bridge.settingsState.userCustomName,
                                                            customAvatarUri = bridge.settingsState.userCustomAvatarUri,
                                                            onOpenWrapped = { bridge.showWrappedSheet = true },
                                                            onSaveClientIdAndConnect = viewModel::saveClientIdAndConnectSpotify,
                                                            onSaveProfileName = viewModel::setCustomProfileName,
                                                            onPickProfileAvatar = {
                                                                avatarPickerLauncher.launch(
                                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                                )
                                                            },
                                                            onClearProfileAvatar = viewModel::clearCustomAvatar,
                                                            onToggleOfflineOnly = viewModel::setOfflineOnlyMode,
                                                            onConnectSpotify = viewModel::startSpotifyLogin,
                                                            onSyncSpotify = viewModel::syncSpotifyLibrary,
                                                            onDisconnectSpotify = viewModel::disconnectSpotify,
                                                            onImportFiles = { audioPickerLauncher.launch(supportedAudioMimes) },
                                                            onImportFolder = { folderPickerLauncher.launch(null) }
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        AnimatedVisibility(
                                            visible = bridge.showDockedSplitPlayer,
                                            enter = slideInHorizontally(tween(240)) { it / 2 } + fadeIn(tween(220)),
                                            exit = slideOutHorizontally(tween(190)) { it / 2 } + fadeOut(tween(160))
                                        ) {
                                            SplitScreenPlayerPane(
                                                playbackState = bridge.playbackState,
                                                settings = bridge.settingsState,
                                                bluetoothInfo = bridge.bluetoothInfo,
                                                actions = playerActions,
                                                audioMeterFlow = viewModel.audioMeter,
                                                progressFlow = viewModel.playbackProgress,
                                                onExpandFullscreen = { openLyrics ->
                                                    bridge.playerOpenWithLyrics = openLyrics
                                                    bridge.isPlayerExpanded = true
                                                },
                                                onHideSplitPane = { bridge.isSplitPlayerVisible = false },
                                                modifier = Modifier
                                                    .width(376.dp)
                                                    .fillMaxHeight()
                                                    .statusBarsPadding()
                                                    .navigationBarsPadding()
                                                    .padding(top = 10.dp, end = 14.dp, bottom = 12.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            host.bottomOverlayComposeView.setParentCompositionContext(parentContext)
                            host.bottomOverlayComposeView.setContent {
                                CompositionLocalProvider(
                                    LocalAppStrings provides bridge.appStrings,
                                    LocalHapticsEnabled provides bridge.settingsState.hapticsEnabled,
                                    LocalBottomOverlayPadding provides bridge.bottomOverlayPadding
                                ) {
                                    val cornerDp = bridge.settingsState.navBarCornerRadiusDp.coerceIn(12f, 34f).dp
                                    if (bridge.isLandscapeTablet) {
                                        BoxWithConstraints(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .navigationBarsPadding()
                                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                        ) {
                                            val navMaxWidth = if (bridge.hasMiniPlayerTrack) {
                                                (maxWidth * 0.46f).coerceIn(220.dp, 380.dp)
                                            } else {
                                                maxWidth
                                            }
                                            val miniMaxWidth = if (bridge.showBottomNavSlot) {
                                                (maxWidth - navMaxWidth - 14.dp).coerceIn(240.dp, 420.dp)
                                            } else {
                                                minOf(maxWidth, 440.dp)
                                            }
                                            Row(
                                                verticalAlignment = Alignment.Bottom,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .widthIn(max = navMaxWidth)
                                                        .graphicsLayer {
                                                            val navVis = 1f - (bridge.fullPlayerProgress / 0.34f).coerceIn(0f, 1f)
                                                            alpha = navVis
                                                            translationY = (1f - navVis) * 20.dp.toPx()
                                                        }
                                                ) {
                                                    androidx.compose.animation.AnimatedVisibility(
                                                        visible = bridge.showBottomNavSlot,
                                                        enter = slideInVertically(tween(220)) { it } + fadeIn(tween(200)),
                                                        exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(150))
                                                    ) {
                                                        FloatingPixelNavPill(
                                                            items = bridge.navItems,
                                                            currentRoute = bridge.currentRoute,
                                                            compact = bridge.settingsState.navBarCompact,
                                                            cornerRadius = cornerDp,
                                                            animationsLevel = bridge.settingsState.animationsLevel,
                                                            tapTickFor = bridge::tapTickFor,
                                                            onNavigate = ::navigateToTab,
                                                            hasLiveBackdropBlur = bridge.hasLiveBackdropBlur,
                                                            glassOpacity = bridge.settingsState.glassOpacity,
                                                            onPillBoundsInWindow = { l, t, r, b ->
                                                                if (abs(bridge.navLeft - l) > 0.5f) bridge.navLeft = l
                                                                if (abs(bridge.navTop - t) > 0.5f) bridge.navTop = t
                                                                if (abs(bridge.navRight - r) > 0.5f) bridge.navRight = r
                                                                if (abs(bridge.navBottom - b) > 0.5f) bridge.navBottom = b
                                                            }
                                                        )
                                                    }
                                                }

                                                AnimatedVisibility(
                                                    visible = bridge.hasMiniPlayerTrack,
                                                    enter = slideInVertically(
                                                        initialOffsetY = { it },
                                                        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
                                                    ) + fadeIn(tween(200)),
                                                    exit = slideOutVertically(
                                                        targetOffsetY = { it },
                                                        animationSpec = tween(160)
                                                    ) + fadeOut(tween(150)),
                                                    modifier = Modifier.graphicsLayer {
                                                        val mpVis = 1f - (bridge.fullPlayerProgress / 0.22f).coerceIn(0f, 1f)
                                                        alpha = mpVis
                                                        val settle = 0.96f + 0.04f * mpVis
                                                        scaleX = settle
                                                        scaleY = settle
                                                    }
                                                ) {
                                                    ExpressiveMiniPlayer(
                                                        playbackState = bridge.playbackState,
                                                        onToggleLike = viewModel::toggleLike,
                                                        horizontalPadding = 0.dp,
                                                        progressFlow = viewModel.playbackProgress,
                                                        gesturesEnabled = bridge.settingsState.miniPlayerGesturesEnabled,
                                                        animationsLevel = bridge.settingsState.animationsLevel,
                                                        luminousGlow = bridge.settingsState.miniPlayerLuminousGlow,
                                                        hasLiveBackdropBlur = bridge.hasLiveBackdropBlur,
                                                        glassOpacity = bridge.settingsState.glassOpacity,
                                                        adaptivePaletteEnabled = bridge.settingsState.adaptivePaletteEnabled,
                                                        showProgressBar = bridge.settingsState.showMiniPlayerProgress,
                                                        onPillBoundsInWindow = { l, t, r, b ->
                                                            if (abs(bridge.miniLeft - l) > 0.5f) bridge.miniLeft = l
                                                            if (abs(bridge.miniTop - t) > 0.5f) bridge.miniTop = t
                                                            if (abs(bridge.miniRight - r) > 0.5f) bridge.miniRight = r
                                                            if (abs(bridge.miniBottom - b) > 0.5f) bridge.miniBottom = b
                                                            if ((r - l) > 1f && (b - t) > 1f) {
                                                                if (abs(bridge.lastMiniLeft - l) > 0.5f) bridge.lastMiniLeft = l
                                                                if (abs(bridge.lastMiniTop - t) > 0.5f) bridge.lastMiniTop = t
                                                                if (abs(bridge.lastMiniRight - r) > 0.5f) bridge.lastMiniRight = r
                                                                if (abs(bridge.lastMiniBottom - b) > 0.5f) bridge.lastMiniBottom = b
                                                            }
                                                        },
                                                        onExpand = {
                                                            if (!bridge.isPlayerExpanded && bridge.fullPlayerProgress < 0.15f) {
                                                                if (bridge.supportsSplitPlayer) {
                                                                    bridge.isSplitPlayerVisible = true
                                                                } else {
                                                                    bridge.playerOpenWithLyrics = false
                                                                    bridge.isPlayerExpanded = true
                                                                }
                                                            }
                                                        },
                                                        onDismissMiniPlayer = viewModel::dismissMiniPlayer,
                                                        onTogglePlayPause = viewModel::togglePlayPause,
                                                        onSkipNext = viewModel::skipNext,
                                                        onSkipPrevious = viewModel::skipPrevious,
                                                        modifier = Modifier.widthIn(max = miniMaxWidth)
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        val isMinimalAnim = bridge.settingsState.animationsLevel == "minimal"
                                        val barAnimDur = if (isMinimalAnim) 120 else 250
                                        val sysBottomPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                                        val miniBottomGap by animateDpAsState(
                                            targetValue = if (bridge.showBottomNavSlot) 6.dp else sysBottomPad + 10.dp,
                                            animationSpec = tween(barAnimDur, easing = FastOutSlowInEasing),
                                            label = "portraitMiniBottomGap"
                                        )

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            AnimatedVisibility(
                                                visible = bridge.hasMiniPlayerTrack,
                                                enter = slideInVertically(
                                                    initialOffsetY = { it },
                                                    animationSpec = if (isMinimalAnim) {
                                                        tween(120)
                                                    } else {
                                                        spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow)
                                                    }
                                                ) + expandVertically(
                                                    expandFrom = Alignment.Bottom,
                                                    animationSpec = tween(barAnimDur, easing = FastOutSlowInEasing)
                                                ) + fadeIn(tween(barAnimDur)),
                                                exit = slideOutVertically(
                                                    targetOffsetY = { it },
                                                    animationSpec = tween((barAnimDur * 0.82f).toInt(), easing = FastOutSlowInEasing)
                                                ) + shrinkVertically(
                                                    shrinkTowards = Alignment.Bottom,
                                                    animationSpec = tween((barAnimDur * 0.82f).toInt(), easing = FastOutSlowInEasing)
                                                ) + fadeOut(tween((barAnimDur * 0.72f).toInt())),
                                                modifier = Modifier.graphicsLayer {
                                                    val mpVis = 1f - (bridge.fullPlayerProgress / 0.22f).coerceIn(0f, 1f)
                                                    alpha = mpVis
                                                    val settle = 0.96f + 0.04f * mpVis
                                                    scaleX = settle
                                                    scaleY = settle
                                                }
                                            ) {
                                                ExpressiveMiniPlayer(
                                                    playbackState = bridge.playbackState,
                                                    onToggleLike = viewModel::toggleLike,
                                                    progressFlow = viewModel.playbackProgress,
                                                    gesturesEnabled = bridge.settingsState.miniPlayerGesturesEnabled,
                                                    animationsLevel = bridge.settingsState.animationsLevel,
                                                    luminousGlow = bridge.settingsState.miniPlayerLuminousGlow,
                                                    hasLiveBackdropBlur = bridge.hasLiveBackdropBlur,
                                                    glassOpacity = bridge.settingsState.glassOpacity,
                                                    adaptivePaletteEnabled = bridge.settingsState.adaptivePaletteEnabled,
                                                    showProgressBar = bridge.settingsState.showMiniPlayerProgress,
                                                    onPillBoundsInWindow = { l, t, r, b ->
                                                        if (abs(bridge.miniLeft - l) > 0.5f) bridge.miniLeft = l
                                                        if (abs(bridge.miniTop - t) > 0.5f) bridge.miniTop = t
                                                        if (abs(bridge.miniRight - r) > 0.5f) bridge.miniRight = r
                                                        if (abs(bridge.miniBottom - b) > 0.5f) bridge.miniBottom = b
                                                        if ((r - l) > 1f && (b - t) > 1f) {
                                                            if (abs(bridge.lastMiniLeft - l) > 0.5f) bridge.lastMiniLeft = l
                                                            if (abs(bridge.lastMiniTop - t) > 0.5f) bridge.lastMiniTop = t
                                                            if (abs(bridge.lastMiniRight - r) > 0.5f) bridge.lastMiniRight = r
                                                            if (abs(bridge.lastMiniBottom - b) > 0.5f) bridge.lastMiniBottom = b
                                                        }
                                                    },
                                                    onExpand = {
                                                        if (!bridge.isPlayerExpanded && bridge.fullPlayerProgress < 0.15f) {
                                                            bridge.playerOpenWithLyrics = false
                                                            bridge.isPlayerExpanded = true
                                                        }
                                                    },
                                                    onDismissMiniPlayer = viewModel::dismissMiniPlayer,
                                                    onTogglePlayPause = viewModel::togglePlayPause,
                                                    onSkipNext = viewModel::skipNext,
                                                    onSkipPrevious = viewModel::skipPrevious,
                                                    modifier = Modifier.padding(bottom = miniBottomGap)
                                                )
                                            }

                                            AnimatedVisibility(
                                                visible = bridge.showBottomNavSlot,
                                                enter = slideInVertically(
                                                    initialOffsetY = { it },
                                                    animationSpec = tween(barAnimDur, easing = FastOutSlowInEasing)
                                                ) + expandVertically(
                                                    expandFrom = Alignment.Bottom,
                                                    animationSpec = tween(barAnimDur, easing = FastOutSlowInEasing)
                                                ) + fadeIn(tween(barAnimDur)),
                                                exit = slideOutVertically(
                                                    targetOffsetY = { it },
                                                    animationSpec = tween((barAnimDur * 0.82f).toInt(), easing = FastOutSlowInEasing)
                                                ) + shrinkVertically(
                                                    shrinkTowards = Alignment.Bottom,
                                                    animationSpec = tween((barAnimDur * 0.82f).toInt(), easing = FastOutSlowInEasing)
                                                ) + fadeOut(tween((barAnimDur * 0.72f).toInt()))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .graphicsLayer {
                                                            val navVis = 1f - (bridge.fullPlayerProgress / 0.32f).coerceIn(0f, 1f)
                                                            alpha = navVis
                                                            translationY = (1f - navVis) * 24.dp.toPx()
                                                        },
                                                    contentAlignment = Alignment.BottomCenter
                                                ) {
                                                    if (bridge.settingsState.navBarStyle == "pill") {
                                                        FloatingPixelNavPill(
                                                            items = bridge.navItems,
                                                            currentRoute = bridge.currentRoute,
                                                            compact = bridge.settingsState.navBarCompact,
                                                            cornerRadius = cornerDp,
                                                            animationsLevel = bridge.settingsState.animationsLevel,
                                                            tapTickFor = bridge::tapTickFor,
                                                            onNavigate = ::navigateToTab,
                                                            hasLiveBackdropBlur = bridge.hasLiveBackdropBlur,
                                                            glassOpacity = bridge.settingsState.glassOpacity,
                                                            onPillBoundsInWindow = { l, t, r, b ->
                                                                if (abs(bridge.navLeft - l) > 0.5f) bridge.navLeft = l
                                                                if (abs(bridge.navTop - t) > 0.5f) bridge.navTop = t
                                                                if (abs(bridge.navRight - r) > 0.5f) bridge.navRight = r
                                                                if (abs(bridge.navBottom - b) > 0.5f) bridge.navBottom = b
                                                            },
                                                            modifier = Modifier
                                                                .navigationBarsPadding()
                                                                .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 6.dp)
                                                        )
                                                    } else {
                                                        DisposableEffect(Unit) {
                                                            onDispose {
                                                                bridge.navLeft = 0f
                                                                bridge.navTop = 0f
                                                                bridge.navRight = 0f
                                                                bridge.navBottom = 0f
                                                            }
                                                        }
                                                        val navShape = RoundedCornerShape(topStart = cornerDp, topEnd = cornerDp)
                                                        Surface(
                                                            shape = navShape,
                                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                                            tonalElevation = 6.dp,
                                                            shadowElevation = 6.dp,
                                                            border = BorderStroke(
                                                                width = 0.8.dp,
                                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
                                                            ),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            NavigationBar(
                                                                containerColor = Color.Transparent,
                                                                tonalElevation = 0.dp,
                                                                windowInsets = NavigationBarDefaults.windowInsets,
                                                                modifier = if (bridge.settingsState.navBarCompact) {
                                                                    Modifier.height(70.dp)
                                                                } else {
                                                                    Modifier
                                                                }
                                                            ) {
                                                                bridge.navItems.forEach { item ->
                                                                    val selected = bridge.currentRoute == item.qualifiedName
                                                                    NavigationBarItem(
                                                                        selected = selected,
                                                                        onClick = { navigateToTab(item.routeObj) },
                                                                        icon = {
                                                                            AnimatedBottomNavIcon(
                                                                                kind = item.kind,
                                                                                selected = selected,
                                                                                tapTick = bridge.tapTickFor(item.kind),
                                                                                tint = LocalContentColor.current,
                                                                                animationsLevel = bridge.settingsState.animationsLevel
                                                                            )
                                                                        },
                                                                        label = if (bridge.settingsState.navBarCompact) null else {
                                                                            { Text(item.label) }
                                                                        },
                                                                        modifier = Modifier.testTag(item.testTag)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        val hasAnchoredMini = (bridge.lastMiniRight - bridge.lastMiniLeft) > 48f &&
            (bridge.lastMiniBottom - bridge.lastMiniTop) > 24f
        FullScreenPlayerOverlay(
            visible = bridge.isPlayerExpanded,
            playbackState = playbackState,
            settings = settingsState,
            bluetoothInfo = bluetoothInfo,
            actions = playerActions,
            audioMeterFlow = viewModel.audioMeter,
            progressFlow = viewModel.playbackProgress,
            initialShowLyrics = bridge.playerOpenWithLyrics,
            miniLeft = if (hasAnchoredMini) bridge.lastMiniLeft - bridge.rootWinLeft else 0f,
            miniTop = if (hasAnchoredMini) bridge.lastMiniTop - bridge.rootWinTop else 0f,
            miniRight = if (hasAnchoredMini) bridge.lastMiniRight - bridge.rootWinLeft else 0f,
            miniBottom = if (hasAnchoredMini) bridge.lastMiniBottom - bridge.rootWinTop else 0f,
            isSearchingOnlineLyrics = isSearchingLyrics,
            onExpandProgressChanged = { next ->
                if (abs(bridge.fullPlayerProgress - next) > 0.002f ||
                    (next == 0f && bridge.fullPlayerProgress != 0f) ||
                    (next == 1f && bridge.fullPlayerProgress != 1f)
                ) {
                    bridge.fullPlayerProgress = next
                }
            }
        )

        VolnaBottomToastHost(
            toast = activeToast,
            onDismiss = { activeToast = null },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp)
                .padding(
                    bottom = if (bridge.isPlayerExpanded) sysNavBottomInset + 16.dp
                    else bottomOverlayPadding + 8.dp
                )
        )

        BackHandler(enabled = shouldShowOnboarding) {
            viewModel.setHasCompletedOnboarding(true)
            bridge.onboardingDismissedLocal = true
            bridge.manualOnboardingRequested = false
        }
        val hasAudioPerm = ContextCompat.checkSelfPermission(
            context,
            audioReadPermission
        ) == PackageManager.PERMISSION_GRANTED
        AnimatedVisibility(
            visible = shouldShowOnboarding,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.96f),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.96f)
        ) {
            OnboardingScreen(
                localTrackCount = allTracks.count { it.sourceType == TrackSource.LOCAL_FILE },
                customSpotifyClientId = settingsState.customSpotifyClientId,
                authState = authState,
                onImportFolder = { folderPickerLauncher.launch(null) },
                onImportFiles = { audioPickerLauncher.launch(supportedAudioMimes) },
                onSaveCustomClientId = viewModel::setCustomSpotifyClientId,
                onConnectSpotify = viewModel::startSpotifyLogin,
                onComplete = {
                    viewModel.setHasCompletedOnboarding(true)
                    bridge.onboardingDismissedLocal = true
                    bridge.manualOnboardingRequested = false
                },
                hasAudioPermission = hasAudioPerm,
                onRequestAudioPermission = { audioPermLauncher.launch(audioReadPermission) },
                onScanDeviceAudio = { viewModel.scanDeviceAudioLibrary(showMessageIfZero = true) }
            )
        }
    }

    bridge.activeTrackActionSheet?.let { track ->
        val liveTrack = remember(track.id, allTracks, playbackState.currentTrack) {
            allTracks.find { it.id == track.id }
                ?: playbackState.currentTrack?.takeIf { it.id == track.id }
                ?: track
        }
        TrackActionSheet(
            track = liveTrack,
            onDismiss = { bridge.activeTrackActionSheet = null },
            onPlayNow = { selected ->
                val list = allTracks.ifEmpty { listOf(selected) }
                viewModel.playTrack(selected, list)
            },
            onToggleLike = viewModel::toggleLike,
            onAddToQueueEnd = { selected -> viewModel.addToQueue(selected, playNext = false) },
            onPlayNext = { selected -> viewModel.addToQueue(selected, playNext = true) },
            onAddToPlaylist = { selected -> bridge.tracksForPlaylistAdd = listOf(selected) },
            onDeleteTrack = viewModel::deleteTrack,
            onToggleOfflineDownload = viewModel::toggleOfflineDownload,
            onOpenEqualizer = { bridge.showEqualizerSheet = true },
            onOpenInfo = { selected -> bridge.trackForInfoDialog = selected },
            onEditTrack = { selected -> bridge.trackForEditor = selected }
        )
    }

    if (bridge.tracksForPlaylistAdd.isNotEmpty()) {
        AddToPlaylistSheet(
            tracksToAdd = bridge.tracksForPlaylistAdd,
            playlists = playlists,
            onDismiss = { bridge.tracksForPlaylistAdd = emptyList() },
            onSelectPlaylist = { pl ->
                viewModel.addTracksToPlaylist(pl.id, bridge.tracksForPlaylistAdd.map { it.id })
                bridge.tracksForPlaylistAdd = emptyList()
            }
        )
    }

    bridge.trackForInfoDialog?.let { track ->
        TrackInfoDialog(
            track = track,
            onDismiss = { bridge.trackForInfoDialog = null }
        )
    }

    bridge.trackForEditor?.let { track ->
        TrackEditorDialog(
            track = track,
            onCopyCoverUri = viewModel::copyCoverArtFromUri,
            onDismiss = { bridge.trackForEditor = null },
            onSave = { title, artist, album, genreTag, artworkUrl ->
                viewModel.updateTrackMetadata(
                    trackId = track.id,
                    title = title,
                    artist = artist,
                    album = album,
                    genreTag = genreTag,
                    artworkUrl = artworkUrl
                )
                bridge.trackForEditor = null
            }
        )
    }

    if (bridge.tracksForBatchEditor.isNotEmpty()) {
        BatchTrackEditorDialog(
            tracks = bridge.tracksForBatchEditor,
            onCopyCoverUri = viewModel::copyCoverArtFromUri,
            onDismiss = { bridge.tracksForBatchEditor = emptyList() },
            onSave = { artist, album, genreTag, artworkUrl ->
                viewModel.updateTracksBatchMetadata(
                    trackIds = bridge.tracksForBatchEditor.map { it.id },
                    artist = artist,
                    album = album,
                    genreTag = genreTag,
                    artworkUrl = artworkUrl
                )
                bridge.tracksForBatchEditor = emptyList()
            }
        )
    }

    if (bridge.showEqualizerSheet) {
        val eqState by viewModel.audioEffectsState.collectAsStateWithLifecycle()
        val savedDeviceProfiles by viewModel.savedDeviceProfiles.collectAsStateWithLifecycle()
        EqualizerBottomSheet(
            eqState = eqState,
            btDeviceName = bluetoothInfo.deviceName,
            savedDeviceProfiles = savedDeviceProfiles,
            onSaveProfileForDevice = viewModel::saveCurrentEqProfileForDevice,
            onApplyDeviceProfile = viewModel::applyEqProfileForDevice,
            onDeleteDeviceProfile = viewModel::deleteDeviceEqProfile,
            onDismiss = { bridge.showEqualizerSheet = false },
            onToggleEnabled = viewModel::toggleEqEnabled,
            onSelectPreset = viewModel::selectEqPreset,
            onBandChange = viewModel::setEqBandLevel,
            onToggleBassBoost = viewModel::setBassBoostEnabled,
            onBassBoostChange = viewModel::setBassBoost,
            onToggleLoudness = viewModel::setLoudnessEnabled,
            onLoudnessGainChange = viewModel::setLoudnessGain,
            onToggleVirtualizer = viewModel::setVirtualizerEnabled,
            onVirtualizerStrengthChange = viewModel::setVirtualizerStrength,
            onStereoBalanceChange = viewModel::setStereoBalance,
            onToggleMonoAudio = viewModel::setMonoAudioEnabled,
            onToggleNormalizeVolume = viewModel::setNormalizeVolumeEnabled,
            onToggleSkipSilence = viewModel::setSkipSilenceEnabled,
            onAudioPitchChange = viewModel::setAudioPitch,
            onResetDsp = viewModel::resetDspToFlat
        )
    }

    if (bridge.showBluetoothSheet) {
        val audioCaps by viewModel.audioCapabilities.collectAsStateWithLifecycle()
        val savedDeviceProfiles by viewModel.savedDeviceProfiles.collectAsStateWithLifecycle()
        com.example.ui.screens.BluetoothAudioDeviceSheet(
            btInfo = bluetoothInfo,
            audioCapabilities = audioCaps,
            savedDeviceProfiles = savedDeviceProfiles,
            autoPlayOnBluetooth = settingsState.autoPlayOnBluetooth,
            onToggleAutoPlay = viewModel::setAutoPlayOnBluetooth,
            onApplyDeviceProfile = viewModel::applyEqProfileForDevice,
            onSaveProfileForDevice = viewModel::saveCurrentEqProfileForDevice,
            onDeleteDeviceProfile = viewModel::deleteDeviceEqProfile,
            onRefreshBattery = {
                viewModel.refreshBluetoothState()
                viewModel.refreshAudioCapabilities()
            },
            onOpenEqualizer = { bridge.showEqualizerSheet = true },
            onOpenBluetoothSettings = {
                runCatching {
                    context.startActivity(
                        Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            },
            onDismiss = { bridge.showBluetoothSheet = false }
        )
    }

    if (bridge.showSleepTimerSheet) {
        SleepTimerBottomSheet(
            remainingSec = playbackState.sleepTimerRemainingSec,
            fadeOutEnabled = settingsState.sleepTimerFadeOut,
            onToggleFadeOut = viewModel::setSleepTimerFadeOut,
            onDismiss = { bridge.showSleepTimerSheet = false },
            onSelectMinutes = viewModel::setSleepTimer
        )
    }

    if (bridge.showQueueSheet) {
        QueueBottomSheet(
            playbackState = playbackState,
            showQueueHistory = settingsState.showQueueHistory,
            onDismiss = { bridge.showQueueSheet = false },
            onSelectIndex = viewModel::jumpToQueueIndex,
            onMoveItem = viewModel::moveQueueItem,
            onRemoveIndex = viewModel::removeFromQueue,
            onShuffleUpcoming = viewModel::shuffleUpcomingQueue,
            onClearUpcoming = viewModel::clearQueueExceptCurrent,
            onSaveAsPlaylist = viewModel::saveQueueAsPlaylist
        )
    }

    if (bridge.showWrappedSheet) {
        val wrappedSummary by viewModel.wrappedSummary.collectAsStateWithLifecycle()
        WrappedStoryDialog(
            summary = wrappedSummary,
            onDismiss = { bridge.showWrappedSheet = false },
            onPlayTrackById = { trackId ->
                val target = allTracks.find { it.id == trackId }
                if (target != null) {
                    viewModel.playTrack(target, allTracks)
                }
            }
        )
    }

    val currentTrack = playbackState.currentTrack
    if (bridge.showBookmarksSheet && currentTrack != null) {
        val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
        BookmarksBottomSheet(
            track = currentTrack,
            bookmarks = bookmarks,
            progressFlow = viewModel.playbackProgress,
            onDismiss = { bridge.showBookmarksSheet = false },
            onAddBookmark = { label -> viewModel.addBookmarkForCurrentTrack(label) },
            onSeekToBookmark = { pos -> viewModel.seekTo(pos) },
            onDeleteBookmark = viewModel::removeBookmark
        )
    }

    if (bridge.showVersionDialog) {
        VolnaVersionDialog(
            onDismiss = { bridge.showVersionDialog = false }
        )
    }
}

@Composable
private fun VolnaVersionDialog(
    onDismiss: () -> Unit
) {
    val strings = rememberAppStrings()
    VolnaPixelDialog(
        onDismissRequest = onDismiss,
        title = strings.versionDialogTitle,
        subtitle = "${strings.appName} v${BuildConfig.VERSION_NAME} • ${strings.versionBetaBadge}",
        centerHeader = true,
        customBadge = {
            LiveAnimatedWaveBadge(
                badgeSize = 58.dp,
                isAnimated = true
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = CircleShape,
                modifier = Modifier.testTag("version_dialog_ok_button")
            ) {
                Text(strings.versionOkBtn, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            PixelGroupedInfoRow(
                label = strings.versionBuildLabel,
                value = "#${BuildConfig.VERSION_CODE} (${strings.versionBetaBadge})",
                shape = pixelGroupShape(0, 2)
            )
            PixelGroupedInfoRow(
                label = strings.aboutEngineTitle,
                value = "Media3 ExoPlayer • 64-bit DSP",
                shape = pixelGroupShape(1, 2)
            )
        }
    }
}
