package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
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
import com.example.data.model.VolnaWrappedSummary
import com.example.player.AudioEffectsState
import com.example.player.AudioMeterSnapshot
import com.example.player.BluetoothAudioDeviceInfo
import com.example.ui.VolnaViewModel
import com.example.ui.components.AnimatedBottomNavIcon
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.NavTabKind
import com.example.ui.components.TrackActionSheet
import com.example.ui.components.VolnaBackdropHostLayout
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.i18n.resolveAppStrings
import com.example.ui.screens.AccountMenuSheet
import com.example.ui.screens.AddToPlaylistSheet
import com.example.ui.screens.BookmarksBottomSheet
import com.example.ui.screens.CollectionTracksScreen
import com.example.ui.screens.EqualizerBottomSheet
import com.example.ui.screens.ExpressiveMiniPlayer
import com.example.ui.screens.FullScreenPlayerOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LibraryTabMode
import com.example.ui.screens.ListeningInsightsSheet
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.QueueBottomSheet
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SleepTimerBottomSheet
import com.example.ui.screens.TrackEditorDialog
import com.example.ui.screens.TrackInfoDialog
import com.example.ui.screens.WrappedStoryDialog
import com.example.ui.theme.VolnaTheme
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
data class PlaylistDetailRoute(val playlistId: String)

@Serializable
data class CollectionRoute(
    val kind: String,
    val key: String,
    val title: String,
    val subtitle: String
)

private data class NavTabItem(
    val routeObj: Any,
    val qualifiedName: String,
    val label: String,
    val kind: NavTabKind,
    val testTag: String
)

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: VolnaViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureBoundedCoilCache()
        viewModel = ViewModelProvider(this)[VolnaViewModel::class.java]
        handleSpotifyRedirectIfPresent(intent)

        setContent {
            val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
            val isDark = when (settingsState.darkThemePref) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            val appStrings = remember(settingsState.languagePref) {
                resolveAppStrings(settingsState.languagePref)
            }

            CompositionLocalProvider(LocalAppStrings provides appStrings) {
                VolnaTheme(darkTheme = isDark, dynamicColor = settingsState.dynamicColorPref) {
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
            runCatching { android.net.Uri.parse(openAudioUri) }.getOrNull()?.let { uri ->
                viewModel.importLocalAudio(listOf(uri))
            }
        }
        val data = intent?.data ?: return
        if (data.scheme == "volna" && data.host == "spotify-callback") {
            viewModel.handleSpotifyCallback(data)
        }
    }

    private fun configureBoundedCoilCache() {
        val loader = ImageLoader.Builder(applicationContext)
            .memoryCache {
                MemoryCache.Builder(applicationContext)
                    .maxSizePercent(0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(applicationContext.cacheDir.resolve("coil_cache"))
                    .maxSizeBytes(32L * 1024L * 1024L)
                    .build()
            }
            .crossfade(true)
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
    var hasMiniPlayer by mutableStateOf(false)
    var hasBottomNav by mutableStateOf(false)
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
    var playbackState by mutableStateOf(PlaybackUiState())
    var eqState by mutableStateOf(AudioEffectsState())
    var authState by mutableStateOf(SpotifyAuthState())
    var bluetoothInfo by mutableStateOf(BluetoothAudioDeviceInfo())
    var wrappedSummary by mutableStateOf(VolnaWrappedSummary())

    var isPlayerExpanded by mutableStateOf(false)
    var showQueueSheet by mutableStateOf(false)
    var showAccountSheet by mutableStateOf(false)
    var showEqualizerSheet by mutableStateOf(false)
    var showSleepTimerSheet by mutableStateOf(false)
    var showInsightsSheet by mutableStateOf(false)
    var showBookmarksSheet by mutableStateOf(false)
    var showWrappedSheet by mutableStateOf(false)
    var activeTrackActionSheet by mutableStateOf<Track?>(null)
    var tracksForPlaylistAdd by mutableStateOf<List<Track>>(emptyList())
    var trackForInfoDialog by mutableStateOf<Track?>(null)
    var trackForEditor by mutableStateOf<Track?>(null)
    var requestedLibraryTab by mutableStateOf<LibraryTabMode?>(null)

    var homeTapTick by mutableIntStateOf(0)
    var searchTapTick by mutableIntStateOf(0)
    var libraryTapTick by mutableIntStateOf(0)

    var miniLeft by mutableFloatStateOf(0f)
    var miniTop by mutableFloatStateOf(0f)
    var miniRight by mutableFloatStateOf(0f)
    var miniBottom by mutableFloatStateOf(0f)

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
    val strings = rememberAppStrings()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val bridge = remember { VolnaUiBridge(settingsState, strings) }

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
    val isScanningFolders by viewModel.isScanningFolders.collectAsStateWithLifecycle()
    val offlineStorageBytes by viewModel.offlineStorageBytes.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val eqState by viewModel.audioEffectsState.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val bluetoothInfo by viewModel.bluetoothDeviceInfo.collectAsStateWithLifecycle()
    val audioMeter by viewModel.audioMeter.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val wrappedSummary by viewModel.wrappedSummary.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        viewModel.connectMediaController()
        onDispose { viewModel.disconnectMediaController() }
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val bluetoothPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.refreshBluetoothState()
    }

    LaunchedEffect(Unit) {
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
        bridge.showEqualizerSheet = true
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
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navItems = remember(strings) {
        listOf(
            NavTabItem(
                routeObj = HomeRoute,
                qualifiedName = HomeRoute::class.qualifiedName.orEmpty(),
                label = strings.navHome,
                kind = NavTabKind.HOME,
                testTag = "nav_home"
            ),
            NavTabItem(
                routeObj = SearchRoute,
                qualifiedName = SearchRoute::class.qualifiedName.orEmpty(),
                label = strings.navSearch,
                kind = NavTabKind.SEARCH,
                testTag = "nav_search"
            ),
            NavTabItem(
                routeObj = LibraryRoute,
                qualifiedName = LibraryRoute::class.qualifiedName.orEmpty(),
                label = strings.navLibrary,
                kind = NavTabKind.LIBRARY,
                testTag = "nav_library"
            )
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isSubScreenRoute = currentRoute != null && (
        currentRoute == SettingsRoute::class.qualifiedName ||
            currentRoute.startsWith(PlaylistDetailRoute::class.qualifiedName.orEmpty()) ||
            currentRoute.startsWith(CollectionRoute::class.qualifiedName.orEmpty())
        )

    fun navigateToTab(routeObj: Any) {
        when (routeObj) {
            is HomeRoute -> bridge.homeTapTick += 1
            is SearchRoute -> bridge.searchTapTick += 1
            is LibraryRoute -> bridge.libraryTapTick += 1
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
        viewModel.refreshOfflineStorageSize()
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
        "minimal" -> 110
        "standard" -> 200
        else -> 280
    }

    val totalPlays = remember(allTracks) { allTracks.sumOf { it.playCount } }
    val topFormat = remember(allTracks) {
        allTracks.groupingBy { it.audioFormat.uppercase() }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: "FLAC"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val hasMiniPlayer = playbackState.currentTrack != null && !bridge.isPlayerExpanded
        val hasBottomNav = !useRail && !isSubScreenRoute
        val hasLiveBackdropBlur = settingsState.blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val bottomOverlayPadding = when {
            hasBottomNav && hasMiniPlayer -> 182.dp
            hasBottomNav -> 98.dp
            hasMiniPlayer -> 96.dp
            else -> 24.dp
        }

        SideEffect {
            bridge.settingsState = settingsState
            bridge.appStrings = strings
            bridge.navItems = navItems
            bridge.animDuration = animDuration
            bridge.hasMiniPlayer = hasMiniPlayer
            bridge.hasBottomNav = hasBottomNav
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
            bridge.playbackState = playbackState
            bridge.eqState = eqState
            bridge.authState = authState
            bridge.bluetoothInfo = bluetoothInfo
            bridge.wrappedSummary = wrappedSummary
        }

        var backdropHost by remember { mutableStateOf<VolnaBackdropHostLayout?>(null) }

        LaunchedEffect(
            backdropHost,
            hasMiniPlayer,
            hasLiveBackdropBlur,
            settingsState.blurRadiusDp,
            bridge.miniLeft,
            bridge.miniTop,
            bridge.miniRight,
            bridge.miniBottom
        ) {
            backdropHost?.updateMiniPlayerBlurSpec(
                enabled = hasMiniPlayer && hasLiveBackdropBlur,
                radiusPx = with(density) { settingsState.blurRadiusDp.coerceIn(10f, 30f).dp.toPx() },
                cornerRadiusPx = with(density) { 22.dp.toPx() },
                windowLeft = bridge.miniLeft,
                windowTop = bridge.miniTop,
                windowRight = bridge.miniRight,
                windowBottom = bridge.miniBottom
            )
        }

        CompositionLocalProvider(
            LocalHapticsEnabled provides settingsState.hapticsEnabled,
            LocalBottomOverlayPadding provides bottomOverlayPadding
        ) {
            val parentContext = rememberCompositionContext()

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.qualifiedName
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.routeObj) },
                                icon = {
                                    AnimatedBottomNavIcon(
                                        kind = item.kind,
                                        selected = selected,
                                        tapTick = bridge.tapTickFor(item.kind),
                                        tint = LocalContentColor.current,
                                        animationsLevel = settingsState.animationsLevel
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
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
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .widthIn(max = 920.dp)
                                                    .fillMaxSize()
                                            ) {
                                                NavHost(
                                                    navController = navController,
                                                    startDestination = HomeRoute,
                                                    enterTransition = {
                                                        if (animLv == "minimal") {
                                                            fadeIn(tween(dur))
                                                        } else {
                                                            fadeIn(tween(dur)) + scaleIn(
                                                                initialScale = 0.96f,
                                                                animationSpec = tween(dur)
                                                            )
                                                        }
                                                    },
                                                    exitTransition = {
                                                        fadeOut(tween((dur * 0.7f).toInt()))
                                                    },
                                                    popEnterTransition = {
                                                        if (animLv == "minimal") {
                                                            fadeIn(tween(dur))
                                                        } else {
                                                            fadeIn(tween(dur)) + scaleIn(
                                                                initialScale = 0.97f,
                                                                animationSpec = tween(dur)
                                                            )
                                                        }
                                                    },
                                                    popExitTransition = {
                                                        fadeOut(tween((dur * 0.7f).toInt()))
                                                    },
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .statusBarsPadding()
                                                ) {
                                                    composable<HomeRoute> {
                                                        HomeScreen(
                                                            tracks = bridge.homeTracks,
                                                            downloadedTracks = bridge.downloadedTracks,
                                                            likedTracks = bridge.likedTracks,
                                                            recentTracks = bridge.recentTracks,
                                                            mostPlayedTracks = bridge.mostPlayedTracks,
                                                            playlists = bridge.playlists,
                                                            selectedFilter = bridge.homeFilter,
                                                            playbackState = bridge.playbackState,
                                                            authState = bridge.authState,
                                                            offlineOnlyMode = bridge.settingsState.offlineOnlyMode,
                                                            blurEnabled = bridge.settingsState.blurEnabled,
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
                                                            onShuffleAll = { viewModel.playPlaylist(bridge.allTracks, shuffled = true) },
                                                            onPlayOfflineCollection = viewModel::playOfflineCollection,
                                                            onLikeTrack = viewModel::toggleLike,
                                                            onDownloadTrack = viewModel::toggleOfflineDownload,
                                                            onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                            onImportAudioClick = { audioPickerLauncher.launch(supportedAudioMimes) },
                                                            onOpenEqualizer = { bridge.showEqualizerSheet = true },
                                                            onOpenInsights = { bridge.showInsightsSheet = true },
                                                            onOpenSettings = { openSettingsScreen() },
                                                            onOpenAccountMenu = { bridge.showAccountSheet = true },
                                                            wrappedSummary = bridge.wrappedSummary,
                                                            onOpenWrapped = { bridge.showWrappedSheet = true }
                                                        )
                                                    }

                                                    composable<SearchRoute> {
                                                        SearchScreen(
                                                            query = bridge.searchQuery,
                                                            selectedFilter = bridge.searchFilter,
                                                            results = bridge.searchResults,
                                                            recentSearches = bridge.recentSearches,
                                                            genres = viewModel.genres,
                                                            isSearchingSpotify = bridge.isSearchingSpotify,
                                                            authState = bridge.authState,
                                                            playbackState = bridge.playbackState,
                                                            blurEnabled = bridge.settingsState.blurEnabled,
                                                            onQueryChange = viewModel::setSearchQuery,
                                                            onSelectFilter = viewModel::setSearchFilter,
                                                            onPlayTrack = viewModel::playTrack,
                                                            onLikeTrack = viewModel::toggleLike,
                                                            onDownloadTrack = viewModel::toggleOfflineDownload,
                                                            onOpenTrackActions = { bridge.activeTrackActionSheet = it }
                                                        )
                                                    }

                                                    composable<LibraryRoute> {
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
                                                            playbackState = bridge.playbackState,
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
                                                            onOpenInsights = { bridge.showInsightsSheet = true },
                                                            onOpenAccountMenu = { bridge.showAccountSheet = true },
                                                            onOpenSettings = { openSettingsScreen() },
                                                            onSyncSpotify = viewModel::syncSpotifyLibrary,
                                                            onPlayTrack = viewModel::playTrack,
                                                            onLikeTrack = viewModel::toggleLike,
                                                            onDownloadTrack = viewModel::toggleOfflineDownload,
                                                            onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                            onBatchLike = { ids -> viewModel.likeTracksBatch(ids, liked = true) },
                                                            onBatchAddToQueue = viewModel::addTracksToQueueBatch,
                                                            onBatchAddToPlaylist = { selected -> bridge.tracksForPlaylistAdd = selected },
                                                            onBatchDeleteTracks = viewModel::deleteTracksBatch
                                                        )
                                                    }

                                                    composable<PlaylistDetailRoute>(
                                                        enterTransition = {
                                                            slideInHorizontally(tween(dur)) { it / 3 } + fadeIn(tween(dur))
                                                        },
                                                        exitTransition = {
                                                            slideOutHorizontally(tween(dur)) { it / 3 } + fadeOut(tween(dur))
                                                        },
                                                        popEnterTransition = {
                                                            slideInHorizontally(tween(dur)) { -it / 4 } + fadeIn(tween(dur))
                                                        },
                                                        popExitTransition = {
                                                            slideOutHorizontally(tween(dur)) { it / 3 } + fadeOut(tween(dur))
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
                                                            playbackState = bridge.playbackState,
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
                                                            onBatchAddToQueue = viewModel::addTracksToQueueBatch
                                                        )
                                                    }

                                                    composable<CollectionRoute>(
                                                        enterTransition = {
                                                            slideInHorizontally(tween(dur)) { it / 3 } + fadeIn(tween(dur))
                                                        },
                                                        exitTransition = {
                                                            slideOutHorizontally(tween(dur)) { it / 3 } + fadeOut(tween(dur))
                                                        },
                                                        popEnterTransition = {
                                                            slideInHorizontally(tween(dur)) { -it / 4 } + fadeIn(tween(dur))
                                                        },
                                                        popExitTransition = {
                                                            slideOutHorizontally(tween(dur)) { it / 3 } + fadeOut(tween(dur))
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
                                                            playbackState = bridge.playbackState,
                                                            onBack = { navController.popBackStack() },
                                                            onPlayAll = { list, shuffled ->
                                                                viewModel.playPlaylist(list, shuffled)
                                                                bridge.isPlayerExpanded = true
                                                            },
                                                            onPlayTrack = viewModel::playTrack,
                                                            onLikeTrack = viewModel::toggleLike,
                                                            onDownloadTrack = viewModel::toggleOfflineDownload,
                                                            onOpenTrackActions = { bridge.activeTrackActionSheet = it }
                                                        )
                                                    }

                                                    composable<SettingsRoute>(
                                                        enterTransition = {
                                                            slideInHorizontally(tween(dur)) { it / 2 } + fadeIn(tween(dur))
                                                        },
                                                        exitTransition = {
                                                            slideOutHorizontally(tween(dur)) { it / 2 } + fadeOut(tween(dur))
                                                        },
                                                        popEnterTransition = {
                                                            slideInHorizontally(tween(dur)) { -it / 3 } + fadeIn(tween(dur))
                                                        },
                                                        popExitTransition = {
                                                            slideOutHorizontally(tween(dur)) { it / 2 } + fadeOut(tween(dur))
                                                        }
                                                    ) {
                                                        SettingsScreen(
                                                            settings = bridge.settingsState,
                                                            eqState = bridge.eqState,
                                                            authState = bridge.authState,
                                                            isSyncing = bridge.isSyncingSpotify,
                                                            isScanningFolders = bridge.isScanningFolders,
                                                            offlineStorageBytes = bridge.offlineStorageBytes,
                                                            playbackSpeed = bridge.playbackState.playbackSpeed,
                                                            onBack = { navController.popBackStack() },
                                                            onToggleEqEnabled = viewModel::toggleEqEnabled,
                                                            onSelectEqPreset = viewModel::selectEqPreset,
                                                            onEqBandChange = viewModel::setEqBandLevel,
                                                            onBassBoostChange = viewModel::setBassBoost,
                                                            onToggleLoudness = viewModel::setLoudnessEnabled,
                                                            onLoudnessGainChange = viewModel::setLoudnessGain,
                                                            onToggleVirtualizer = viewModel::setVirtualizerEnabled,
                                                            onVirtualizerStrengthChange = viewModel::setVirtualizerStrength,
                                                            onSelectAudioQuality = viewModel::setAudioQuality,
                                                            onSelectCrossfadeSec = viewModel::setCrossfadeSec,
                                                            onSelectPlaybackSpeed = viewModel::setPlaybackSpeed,
                                                            onCoverSizeChange = viewModel::setPlayerCoverSizeDp,
                                                            onToggleBlurEnabled = viewModel::setBlurEnabled,
                                                            onBlurRadiusChange = viewModel::setBlurRadiusDp,
                                                            onSelectAnimationsLevel = viewModel::setAnimationsLevel,
                                                            onSelectTheme = viewModel::setDarkThemePref,
                                                            onToggleDynamicColor = viewModel::setDynamicColorPref,
                                                            onSelectLanguage = viewModel::setLanguagePref,
                                                            onToggleOfflineOnly = viewModel::setOfflineOnlyMode,
                                                            onClearCache = viewModel::clearDownloadedCache,
                                                            onToggleAutoScan = viewModel::setAutoScanEnabled,
                                                            onAddWatchedFolder = { folderPickerLauncher.launch(null) },
                                                            onRescanFolders = { viewModel.rescanWatchedFolders(showMessageIfZero = true) },
                                                            onRemoveWatchedFolder = viewModel::removeWatchedFolder,
                                                            onToggleHideShortTracks = viewModel::setHideShortTracksEnabled,
                                                            onSelectMinTrackDurationSec = viewModel::setMinTrackDurationSec,
                                                            onToggleHideBundledDemoTracks = viewModel::setHideBundledDemoTracks,
                                                            onPurgeBundledDemoTracks = viewModel::purgeBundledDemoTracks,
                                                            onToggleMiniPlayerGestures = viewModel::setMiniPlayerGesturesEnabled,
                                                            onToggleHaptics = viewModel::setHapticsEnabled,
                                                            onToggleMiniLuminousGlow = viewModel::setMiniPlayerLuminousGlow,
                                                            onToggleAdaptivePalette = viewModel::setAdaptivePaletteEnabled,
                                                            onSelectSkipStepSec = viewModel::setSkipStepSec,
                                                            onToggleSkipSilence = viewModel::setSkipSilenceEnabled,
                                                            onSelectAudioPitch = viewModel::setAudioPitch,
                                                            onToggleDrivingMode = viewModel::setDrivingModeEnabled,
                                                            onToggleAutoPlayBt = viewModel::setAutoPlayOnBluetooth,
                                                            onStereoBalanceChange = viewModel::setStereoBalance,
                                                            onToggleMonoAudio = viewModel::setMonoAudioEnabled,
                                                            onToggleNormalizeVolume = viewModel::setNormalizeVolumeEnabled,
                                                            onExportBackup = { backupExportLauncher.launch("volna_backup.json") },
                                                            onImportBackup = { backupImportLauncher.launch(arrayOf("application/json", "*/*")) },
                                                            onConnectSpotify = viewModel::startSpotifyLogin,
                                                            onSyncSpotify = viewModel::syncSpotifyLibrary,
                                                            onDisconnectSpotify = viewModel::disconnectSpotify
                                                        )
                                                    }
                                                }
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
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            AnimatedVisibility(
                                                visible = bridge.hasMiniPlayer,
                                                enter = slideInVertically(
                                                    initialOffsetY = { it },
                                                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
                                                ) + fadeIn(tween(200)),
                                                exit = slideOutVertically(
                                                    targetOffsetY = { it },
                                                    animationSpec = tween(160)
                                                ) + fadeOut(tween(150))
                                            ) {
                                                ExpressiveMiniPlayer(
                                                    playbackState = bridge.playbackState,
                                                    gesturesEnabled = bridge.settingsState.miniPlayerGesturesEnabled,
                                                    animationsLevel = bridge.settingsState.animationsLevel,
                                                    luminousGlow = bridge.settingsState.miniPlayerLuminousGlow,
                                                    hasLiveBackdropBlur = bridge.hasLiveBackdropBlur,
                                                    adaptivePaletteEnabled = bridge.settingsState.adaptivePaletteEnabled,
                                                    onPillBoundsInWindow = { l, t, r, b ->
                                                        bridge.miniLeft = l
                                                        bridge.miniTop = t
                                                        bridge.miniRight = r
                                                        bridge.miniBottom = b
                                                    },
                                                    onExpand = { bridge.isPlayerExpanded = true },
                                                    onDismissMiniPlayer = viewModel::dismissMiniPlayer,
                                                    onTogglePlayPause = viewModel::togglePlayPause,
                                                    onSkipNext = viewModel::skipNext,
                                                    onSkipPrevious = viewModel::skipPrevious,
                                                    modifier = Modifier
                                                        .then(
                                                            if (!bridge.hasBottomNav) Modifier.navigationBarsPadding()
                                                            else Modifier
                                                        )
                                                        .padding(bottom = 10.dp)
                                                )
                                            }

                                            AnimatedVisibility(
                                                visible = bridge.hasBottomNav,
                                                enter = slideInVertically(tween(220)) { it } + fadeIn(tween(200)),
                                                exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(150))
                                            ) {
                                                val navShape = remember { RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp) }
                                                Surface(
                                                    shape = navShape,
                                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                                    tonalElevation = 0.dp,
                                                    border = BorderStroke(
                                                        width = 0.8.dp,
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f)
                                                    ),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    NavigationBar(
                                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                        tonalElevation = 0.dp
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
                                                                label = { Text(item.label) },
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
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = bottomOverlayPadding + 8.dp)
                    )
                }
            }
        }

        FullScreenPlayerOverlay(
            visible = bridge.isPlayerExpanded,
            playbackState = playbackState,
            coverSizeDp = settingsState.playerCoverSizeDp,
            blurEnabled = settingsState.blurEnabled,
            blurRadiusDp = settingsState.blurRadiusDp,
            animationsLevel = settingsState.animationsLevel,
            adaptivePaletteEnabled = settingsState.adaptivePaletteEnabled,
            skipStepSec = settingsState.skipStepSec,
            bluetoothInfo = bluetoothInfo,
            audioMeter = audioMeter,
            onBluetoothChipClick = { handleBluetoothChipClick() },
            onSeekBySeconds = viewModel::seekBySeconds,
            onToggleDrivingMode = {
                viewModel.setDrivingModeEnabled(!playbackState.drivingModeEnabled)
            },
            onOpenBookmarks = { bridge.showBookmarksSheet = true },
            onCollapse = { bridge.isPlayerExpanded = false },
            onTogglePlayPause = viewModel::togglePlayPause,
            onStopPlayback = viewModel::stopPlayback,
            onSeekTo = viewModel::seekTo,
            onSkipNext = viewModel::skipNext,
            onSkipPrevious = viewModel::skipPrevious,
            onToggleShuffle = viewModel::toggleShuffle,
            onCycleRepeat = viewModel::cycleRepeatMode,
            onCycleSpeed = viewModel::cyclePlaybackSpeed,
            onToggleAbLoop = viewModel::toggleAbLoopPoint,
            onToggleLike = viewModel::toggleLike,
            onDownloadTrack = viewModel::toggleOfflineDownload,
            onSaveLyrics = viewModel::updateTrackLyrics,
            onOpenQueue = { bridge.showQueueSheet = true },
            onOpenEqualizer = { bridge.showEqualizerSheet = true },
            onOpenSleepTimer = { bridge.showSleepTimerSheet = true },
            onOpenTrackActions = { bridge.activeTrackActionSheet = it }
        )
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

    if (bridge.showEqualizerSheet) {
        EqualizerBottomSheet(
            eqState = eqState,
            onDismiss = { bridge.showEqualizerSheet = false },
            onToggleEnabled = viewModel::toggleEqEnabled,
            onSelectPreset = viewModel::selectEqPreset,
            onBandChange = viewModel::setEqBandLevel,
            onBassBoostChange = viewModel::setBassBoost,
            onToggleLoudness = viewModel::setLoudnessEnabled,
            onLoudnessGainChange = viewModel::setLoudnessGain,
            onToggleVirtualizer = viewModel::setVirtualizerEnabled,
            onVirtualizerStrengthChange = viewModel::setVirtualizerStrength,
            onStereoBalanceChange = viewModel::setStereoBalance,
            onToggleMonoAudio = viewModel::setMonoAudioEnabled,
            onToggleNormalizeVolume = viewModel::setNormalizeVolumeEnabled,
            onToggleSkipSilence = viewModel::setSkipSilenceEnabled,
            onAudioPitchChange = viewModel::setAudioPitch
        )
    }

    if (bridge.showSleepTimerSheet) {
        SleepTimerBottomSheet(
            remainingSec = playbackState.sleepTimerRemainingSec,
            onDismiss = { bridge.showSleepTimerSheet = false },
            onSelectMinutes = viewModel::setSleepTimer
        )
    }

    if (bridge.showQueueSheet) {
        QueueBottomSheet(
            playbackState = playbackState,
            onDismiss = { bridge.showQueueSheet = false },
            onSelectIndex = viewModel::jumpToQueueIndex,
            onMoveItem = viewModel::moveQueueItem,
            onRemoveIndex = viewModel::removeFromQueue,
            onShuffleUpcoming = viewModel::shuffleUpcomingQueue,
            onClearUpcoming = viewModel::clearQueueExceptCurrent,
            onSaveAsPlaylist = viewModel::saveQueueAsPlaylist
        )
    }

    if (bridge.showInsightsSheet) {
        ListeningInsightsSheet(
            allTracks = allTracks,
            totalListeningMs = settingsState.totalListeningMs,
            wrappedYear = wrappedSummary.year,
            onOpenWrapped = { bridge.showWrappedSheet = true },
            onDismiss = { bridge.showInsightsSheet = false }
        )
    }

    if (bridge.showWrappedSheet) {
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
        BookmarksBottomSheet(
            track = currentTrack,
            bookmarks = bookmarks,
            positionMs = playbackState.positionMs,
            onDismiss = { bridge.showBookmarksSheet = false },
            onAddBookmark = { label -> viewModel.addBookmarkForCurrentTrack(label) },
            onSeekToBookmark = { pos -> viewModel.seekTo(pos) },
            onDeleteBookmark = viewModel::removeBookmark
        )
    }

    if (bridge.showAccountSheet) {
        AccountMenuSheet(
            authState = authState,
            isSyncing = isSyncingSpotify,
            offlineOnlyMode = settingsState.offlineOnlyMode,
            totalTracksCount = allTracks.size,
            likedCount = likedTracks.size,
            offlineCount = downloadedTracks.size,
            totalListeningMs = settingsState.totalListeningMs,
            totalPlays = totalPlays,
            topFormat = topFormat,
            onDismiss = { bridge.showAccountSheet = false },
            onOpenSettings = { openSettingsScreen() },
            onOpenEqualizer = { bridge.showEqualizerSheet = true },
            onOpenInsights = { bridge.showInsightsSheet = true },
            wrappedYear = wrappedSummary.year,
            onOpenWrapped = { bridge.showWrappedSheet = true },
            onToggleOfflineOnly = viewModel::setOfflineOnlyMode,
            onConnectSpotify = viewModel::startSpotifyLogin,
            onSyncSpotify = viewModel::syncSpotifyLibrary,
            onDisconnectSpotify = viewModel::disconnectSpotify,
            onImportFiles = { audioPickerLauncher.launch(supportedAudioMimes) },
            onImportFolder = { folderPickerLauncher.launch(null) }
        )
    }
}
