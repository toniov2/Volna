package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BluetoothAudio
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoSizeSelectLarge
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RoundedCorner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SpatialAudioOff
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.graphics.shapes.RoundedPolygon
import com.example.BuildConfig
import com.example.data.StorageBreakdown
import com.example.data.local.VolnaSettingsState
import com.example.data.model.SpotifyAuthState
import com.example.player.AudioCapabilitiesReport
import com.example.player.AudioMeterSnapshot
import com.example.ui.components.AnimatedMorphingShapeRibbon
import com.example.ui.components.ExpressiveLivingBackdropShapes
import com.example.ui.components.ExpressiveShapeIconButton
import com.example.ui.components.LiveAnimatedWaveBadge
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.TrackArtwork
import com.example.ui.components.VolnaConfirmDialog
import com.example.ui.components.WavyProgressSeekBar
import com.example.ui.components.expressivePressBounce
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.PolygonShape
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Immutable
data class MusicSettingsActions(
    val onToggleAutoScan: (Boolean) -> Unit,
    val onAddWatchedFolder: () -> Unit,
    val onScanDeviceAudio: () -> Unit,
    val onRescanFolders: () -> Unit,
    val onRescanAllLrc: () -> Unit,
    val onRebuildDb: () -> Unit,
    val onRemoveWatchedFolder: (String) -> Unit,
    val onAddExcludedHint: (String) -> Unit,
    val onRemoveExcludedHint: (String) -> Unit,
    val onToggleHideShortTracks: (Boolean) -> Unit,
    val onSelectMinTrackDurationSec: (Int) -> Unit,
    val onSelectMinTracksPerAlbum: (Int) -> Unit,
    val onSelectCoverCacheLimitMb: (Int) -> Unit,
    val onToggleAutoScanLrc: (Boolean) -> Unit,
    val onToggleHideBundledDemoTracks: (Boolean) -> Unit,
    val onPurgeBundledDemoTracks: () -> Unit
)

@Immutable
data class AppearanceSettingsActions(
    val onSelectTheme: (String) -> Unit,
    val onToggleDynamicColor: (Boolean) -> Unit,
    val onSelectAccentPalette: (String) -> Unit,
    val onSelectLanguage: (String) -> Unit,
    val onCoverSizeChange: (Float) -> Unit,
    val onToggleBlurEnabled: (Boolean) -> Unit,
    val onBlurRadiusChange: (Float) -> Unit,
    val onGlassOpacityChange: (Float) -> Unit,
    val onSelectWidgetBgPreset: (String) -> Unit,
    val onWidgetOpacityChange: (Float) -> Unit,
    val onSelectAnimationsLevel: (String) -> Unit,
    val onSelectNavTransitionStyle: (String) -> Unit,
    val onSelectPlayerArtworkStyle: (String) -> Unit,
    val onSelectLyricsFontSizeScale: (Float) -> Unit,
    val onToggleLyricsCentered: (Boolean) -> Unit,
    val onToggleShowMiniPlayerProgress: (Boolean) -> Unit,
    val onToggleMiniLuminousGlow: (Boolean) -> Unit,
    val onToggleAdaptivePalette: (Boolean) -> Unit,
    val onToggleFrostedPlayerBackdrop: (Boolean) -> Unit,
    val onToggleSmoothCorners: (Boolean) -> Unit,
    val onToggleShowScrollbar: (Boolean) -> Unit,
    val onToggleShowPlayerFileInfo: (Boolean) -> Unit,
    val onSelectCollageTemplate: (String) -> Unit,
    val onToggleAutoSwitchCollage: (Boolean) -> Unit,
    val onSelectNavBarStyle: (String) -> Unit,
    val onToggleNavBarCompact: (Boolean) -> Unit,
    val onNavBarCornerRadiusChange: (Float) -> Unit,
    val onToggleImmersiveLyricsMode: (Boolean) -> Unit,
    val onSelectDefaultStartTab: (String) -> Unit,
    val onToggleLibraryGridFolders: (Boolean) -> Unit,
    val onTogglePlaylistCoverZoomOnPause: (Boolean) -> Unit = {},
    val onTogglePlayerVisualizer: (Boolean) -> Unit = {},
    val onSelectPlayerVisualizerStyle: (String) -> Unit = {},
    val onToggleMotionBlur: (Boolean) -> Unit = {}
)

@Immutable
data class PlaybackSettingsActions(
    val onSelectAudioQuality: (String) -> Unit,
    val onSelectCrossfadeSec: (Int) -> Unit,
    val onSelectCrossfadeCurve: (String) -> Unit,
    val onToggleSleepTimerFadeOut: (Boolean) -> Unit,
    val onSelectSkipStepSec: (Int) -> Unit,
    val onSelectDefaultPlaybackSpeed: (Float) -> Unit,
    val onToggleKeepPlayingOnTaskRemove: (Boolean) -> Unit,
    val onTogglePersistShuffle: (Boolean) -> Unit,
    val onToggleShowQueueHistory: (Boolean) -> Unit,
    val onToggleOfflineOnly: (Boolean) -> Unit,
    val onToggleSkipSilence: (Boolean) -> Unit,
    val onToggleNormalizeVolume: (Boolean) -> Unit,
    val onToggleResumeOnHeadphonesReconnect: (Boolean) -> Unit
)

@Immutable
data class BehaviorSettingsActions(
    val onToggleMiniPlayerGestures: (Boolean) -> Unit,
    val onToggleBackGestureFolders: (Boolean) -> Unit,
    val onToggleTapBgDismissPlayer: (Boolean) -> Unit,
    val onToggleHaptics: (Boolean) -> Unit,
    val onToggleAutoPlayBt: (Boolean) -> Unit,
    val onToggleDrivingMode: (Boolean) -> Unit,
    val onToggleKeepScreenOn: (Boolean) -> Unit,
    val onToggleShakeToSkip: (Boolean) -> Unit,
    val onToggleSwipeCoverToSkip: (Boolean) -> Unit
)

@Immutable
data class SystemSettingsActions(
    val onOpenEqualizerSheet: () -> Unit,
    val onResetDsp: () -> Unit,
    val onRefreshCapabilities: () -> Unit,
    val onClearCache: () -> Unit,
    val onClearCoverCache: () -> Unit = {},
    val onClearSearchHistory: () -> Unit,
    val onExportBackup: () -> Unit,
    val onImportBackup: () -> Unit,
    val onConnectSpotify: () -> Unit,
    val onSyncSpotify: () -> Unit,
    val onDisconnectSpotify: () -> Unit,
    val onSaveCustomSpotifyClientId: (String) -> Unit = {},
    val onSaveAndConnectSpotify: (String) -> Unit = {},
    val onOpenWelcomeScreen: () -> Unit = {}
)

@Immutable
data class SettingsActions(
    val music: MusicSettingsActions,
    val appearance: AppearanceSettingsActions,
    val playback: PlaybackSettingsActions,
    val behavior: BehaviorSettingsActions,
    val system: SystemSettingsActions
)

private enum class SettingsCategory(val id: String) {
    MUSIC("music"),
    PLAYBACK("playback"),
    APPEARANCE("appearance"),
    BEHAVIOR("behavior"),
    EQUALIZER("equalizer"),
    CAPABILITIES("capabilities"),
    STORAGE("storage"),
    ACCOUNTS("accounts"),
    ABOUT("about")
}

private data class SettingsCategoryMeta(
    val category: SettingsCategory,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val polygon: RoundedPolygon,
    val badgeColor: Color,
    val iconTint: Color,
    val testTag: String
)

@Composable
fun SettingsScreen(
    settings: VolnaSettingsState,
    authState: SpotifyAuthState,
    isSyncing: Boolean,
    isScanningFolders: Boolean,
    offlineStorageBytes: Long,
    audioCapabilities: AudioCapabilitiesReport,
    actions: SettingsActions,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    storageBreakdown: StorageBreakdown = StorageBreakdown()
) {
    val strings = rememberAppStrings()
    val bottomOverlayPadding = LocalBottomOverlayPadding.current
    val navBarInsetBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val safeBottomOverlayPadding = bottomOverlayPadding + navBarInsetBottom
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current

    fun hapticTick() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    val effectiveTotalBytes = storageBreakdown.totalBytes.takeIf { it > 0L } ?: offlineStorageBytes
    val storageMb = remember(effectiveTotalBytes, strings.isEnglish) {
        formatSettingsBytes(effectiveTotalBytes, strings.isEnglish)
    }

    val categories = remember(strings, authState, storageMb, audioCapabilities.outputDevices.size) {
        listOf(
            SettingsCategoryMeta(
                category = SettingsCategory.MUSIC,
                title = strings.settingsCatMusicTitle,
                subtitle = strings.settingsCatMusicSub,
                icon = Icons.Filled.LibraryMusic,
                polygon = ExpressivePolygons.Cookie8,
                badgeColor = Color(0xFF3B82F6),
                iconTint = Color.White,
                testTag = "settings_cat_music"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.PLAYBACK,
                title = strings.settingsCatPlaybackTitle,
                subtitle = strings.settingsCatPlaybackSub,
                icon = Icons.Filled.MusicNote,
                polygon = ExpressivePolygons.Clover4,
                badgeColor = Color(0xFFEC4899),
                iconTint = Color.White,
                testTag = "settings_cat_playback"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.APPEARANCE,
                title = strings.settingsCatAppearanceTitle,
                subtitle = strings.settingsCatAppearanceSub,
                icon = Icons.Filled.Palette,
                polygon = ExpressivePolygons.SoftBurst10,
                badgeColor = Color(0xFF8B5CF6),
                iconTint = Color.White,
                testTag = "settings_cat_appearance"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.BEHAVIOR,
                title = strings.settingsCatBehaviorTitle,
                subtitle = strings.settingsCatBehaviorSub,
                icon = Icons.Filled.TouchApp,
                polygon = ExpressivePolygons.RoundedHexagon,
                badgeColor = Color(0xFF14B8A6),
                iconTint = Color.White,
                testTag = "settings_cat_behavior"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.EQUALIZER,
                title = strings.settingsCatEqTitle,
                subtitle = strings.settingsCatEqSub,
                icon = Icons.Filled.GraphicEq,
                polygon = ExpressivePolygons.Squircle,
                badgeColor = Color(0xFFF97316),
                iconTint = Color.White,
                testTag = "settings_cat_eq"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.CAPABILITIES,
                title = strings.settingsCatCapabilitiesTitle,
                subtitle = strings.settingsCatCapabilitiesSub,
                icon = Icons.Filled.Memory,
                polygon = ExpressivePolygons.GemDiamond,
                badgeColor = Color(0xFF6366F1),
                iconTint = Color.White,
                testTag = "settings_cat_capabilities"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.STORAGE,
                title = strings.settingsCatStorageTitle,
                subtitle = "${strings.settingsCatStorageSub} • $storageMb",
                icon = Icons.Filled.Storage,
                polygon = ExpressivePolygons.SoftCircle,
                badgeColor = Color(0xFF06B6D4),
                iconTint = Color.White,
                testTag = "settings_cat_storage"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.ACCOUNTS,
                title = strings.settingsCatAccountsTitle,
                subtitle = if (authState.isConnected) {
                    authState.userDisplayName ?: strings.spotifyConnectedBadge
                } else {
                    strings.settingsCatAccountsSub
                },
                icon = Icons.Filled.Person,
                polygon = ExpressivePolygons.Cookie8,
                badgeColor = Color(0xFF10B981),
                iconTint = Color.White,
                testTag = "settings_cat_accounts"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.ABOUT,
                title = strings.settingsCatAboutTitle,
                subtitle = strings.settingsCatAboutSub,
                icon = Icons.Filled.Info,
                polygon = ExpressivePolygons.Squircle,
                badgeColor = Color(0xFF64748B),
                iconTint = Color.White,
                testTag = "settings_cat_about"
            )
        )
    }

    var selectedCategoryId by rememberSaveable { mutableStateOf(SettingsCategory.MUSIC.id) }
    var compactOpenedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }

    val settingsReveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(28L)
        settingsReveal.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 270f)
        )
    }
    fun Modifier.settingsStagger(step: Int): Modifier = this.graphicsLayer {
        val start = (step * 0.05f).coerceAtMost(0.45f)
        val p = ((settingsReveal.value - start) / (1f - start)).coerceIn(0f, 1f)
        alpha = p
        translationY = (1f - p) * 24.dp.toPx()
        val sc = 0.95f + 0.05f * p
        scaleX = sc
        scaleY = sc
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isTwoPane = maxWidth >= 720.dp

        BackHandler {
            if (!isTwoPane && compactOpenedCategoryId != null) {
                compactOpenedCategoryId = null
            } else {
                onBack()
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            val activeCompactMeta = if (!isTwoPane && compactOpenedCategoryId != null) {
                categories.find { it.category.id == compactOpenedCategoryId }
            } else null

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .settingsStagger(0)
            ) {
                ExpressiveShapeIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.closeBtn,
                    restPolygon = ExpressivePolygons.SoftCircle,
                    activePolygon = ExpressivePolygons.Squircle,
                    onClick = {
                        if (!isTwoPane && compactOpenedCategoryId != null) {
                            compactOpenedCategoryId = null
                        } else {
                            onBack()
                        }
                    },
                    size = 46.dp,
                    modifier = Modifier.testTag("settings_back_button")
                )
                Spacer(modifier = Modifier.width(10.dp))
                AnimatedContent(
                    targetState = activeCompactMeta?.title ?: strings.settingsTitle,
                    transitionSpec = {
                        (slideInHorizontally(tween(220)) { it / 6 } + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(150)) { -it / 6 } + fadeOut(tween(140)))
                    },
                    label = "settingsHeaderTitle"
                ) { headerTitle ->
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isTwoPane) {
                val activeCat = categories.find { it.category.id == selectedCategoryId } ?: categories.first()
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = safeBottomOverlayPadding + 20.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .width(300.dp)
                            .fillMaxHeight()
                    ) {
                        itemsIndexed(categories, key = { _, it -> it.category.id }) { idx, meta ->
                            SettingsCategoryListRow(
                                meta = meta,
                                selected = meta.category.id == activeCat.category.id,
                                showChevron = false,
                                shape = pixelGroupShape(idx, categories.size),
                                modifier = Modifier.settingsStagger(idx + 1),
                                onClick = {
                                    hapticTick()
                                    selectedCategoryId = meta.category.id
                                }
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(bottom = safeBottomOverlayPadding + 14.dp)
                    ) {
                        AnimatedContent(
                            targetState = activeCat.category,
                            transitionSpec = {
                                (fadeIn(tween(200)) + scaleIn(
                                    initialScale = 0.97f,
                                    animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow)
                                )) togetherWith (fadeOut(tween(130)) + scaleOut(targetScale = 0.98f))
                            },
                            label = "settingsMasterDetailPane"
                        ) { category ->
                            SettingsDetailPane(
                                category = category,
                                meta = categories.first { it.category == category },
                                settings = settings,
                                authState = authState,
                                isSyncing = isSyncing,
                                isScanningFolders = isScanningFolders,
                                storageMb = storageMb,
                                storageBreakdown = storageBreakdown,
                                audioCapabilities = audioCapabilities,
                                actions = actions,
                                strings = strings,
                                bottomPadding = 24.dp
                            )
                        }
                    }
                }
            } else {
                val pixelEase = remember { androidx.compose.animation.core.CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f) }
                AnimatedContent(
                    targetState = compactOpenedCategoryId,
                    transitionSpec = {
                        if (targetState != null) {
                            (slideInHorizontally(spring(dampingRatio = 0.80f, stiffness = 285f)) { (it * 0.58f).toInt() } +
                                fadeIn(tween(220)) +
                                scaleIn(
                                    initialScale = 0.90f,
                                    animationSpec = spring(dampingRatio = 0.74f, stiffness = 285f)
                                )) togetherWith
                                (slideOutHorizontally(tween(240, easing = pixelEase)) { -(it * 0.22f).toInt() } +
                                    fadeOut(tween(180)) +
                                    scaleOut(
                                        targetScale = 0.94f,
                                        animationSpec = tween(240, easing = pixelEase)
                                    ))
                        } else {
                            (slideInHorizontally(spring(dampingRatio = 0.82f, stiffness = 290f)) { -(it * 0.25f).toInt() } +
                                fadeIn(tween(220)) +
                                scaleIn(
                                    initialScale = 0.93f,
                                    animationSpec = spring(dampingRatio = 0.76f, stiffness = 290f)
                                )) togetherWith
                                (slideOutHorizontally(tween(240, easing = pixelEase)) { (it * 0.58f).toInt() } +
                                    fadeOut(tween(180)) +
                                    scaleOut(
                                        targetScale = 0.91f,
                                        animationSpec = tween(240, easing = pixelEase)
                                    ))
                        }
                    },
                    label = "compactSettingsNav",
                    modifier = Modifier.fillMaxSize()
                ) { openedId ->
                    if (openedId == null) {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = safeBottomOverlayPadding + 20.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(categories, key = { _, it -> it.category.id }) { idx, meta ->
                                SettingsCategoryListRow(
                                    meta = meta,
                                    selected = false,
                                    showChevron = true,
                                    shape = pixelGroupShape(idx, categories.size),
                                    modifier = Modifier.settingsStagger(idx + 1),
                                    onClick = {
                                        hapticTick()
                                        compactOpenedCategoryId = meta.category.id
                                    }
                                )
                            }
                        }
                    } else {
                        val activeCat = categories.find { it.category.id == openedId } ?: categories.first()
                        SettingsDetailPane(
                            category = activeCat.category,
                            meta = activeCat,
                            settings = settings,
                            authState = authState,
                            isSyncing = isSyncing,
                            isScanningFolders = isScanningFolders,
                            storageMb = storageMb,
                            storageBreakdown = storageBreakdown,
                            audioCapabilities = audioCapabilities,
                            actions = actions,
                            strings = strings,
                            bottomPadding = safeBottomOverlayPadding + 28.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryListRow(
    meta: SettingsCategoryMeta,
    selected: Boolean,
    showChevron: Boolean,
    shape: Shape = RoundedCornerShape(20.dp),
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val badgeMorph = remember { androidx.graphics.shapes.Morph(ExpressivePolygons.SoftCircle, ExpressivePolygons.Cookie8) }
    val badgeBuffer = remember { com.example.ui.theme.MorphPathBuffer() }
    val badgeProgress by animateFloatAsState(
        targetValue = when {
            isPressed -> 1f
            selected -> 0.72f
            else -> 0f
        },
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow),
        label = "settingsCatMorph_${meta.category.id}"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .fillMaxWidth()
            .expressivePressBounce(interactionSource, pressedScale = 1.02f)
            .minimumInteractiveComponentSize()
            .testTag(meta.testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .drawBehind {
                        val path = badgeBuffer.build(
                            morph = badgeMorph,
                            progress = badgeProgress,
                            width = size.width,
                            height = size.height
                        )
                        drawPath(path = path, color = meta.badgeColor)
                    }
            ) {
                Icon(
                    imageVector = meta.icon,
                    contentDescription = null,
                    tint = meta.iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meta.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = meta.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showChevron) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private sealed interface SettingsPendingConfirm {
    data class RemoveFolder(val uri: String, val displayName: String) : SettingsPendingConfirm
    data object PurgeDemoTracks : SettingsPendingConfirm
    data object ResetDsp : SettingsPendingConfirm
    data object ClearCache : SettingsPendingConfirm
    data object ClearCoverCache : SettingsPendingConfirm
    data object ClearHistory : SettingsPendingConfirm
}

@Composable
private fun SettingsDetailPane(
    category: SettingsCategory,
    meta: SettingsCategoryMeta,
    settings: VolnaSettingsState,
    authState: SpotifyAuthState,
    isSyncing: Boolean,
    isScanningFolders: Boolean,
    storageMb: String,
    storageBreakdown: StorageBreakdown,
    audioCapabilities: AudioCapabilitiesReport,
    actions: SettingsActions,
    strings: AppStrings,
    bottomPadding: androidx.compose.ui.unit.Dp
) {
    var pendingConfirm by remember { mutableStateOf<SettingsPendingConfirm?>(null) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(3.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
        modifier = Modifier.fillMaxSize()
    ) {
        item(key = "detail_header", contentType = "settings_detail_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 7.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(meta.badgeColor)
                ) {
                    Icon(meta.icon, contentDescription = null, tint = meta.iconTint, modifier = Modifier.size(19.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = meta.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = meta.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        when (category) {
            SettingsCategory.MUSIC -> musicSettingsItems(
                settings = settings,
                isScanningFolders = isScanningFolders,
                actions = actions.music,
                strings = strings,
                onRequestRemoveFolder = { uri, label ->
                    pendingConfirm = SettingsPendingConfirm.RemoveFolder(uri, label)
                },
                onRequestPurgeDemo = { pendingConfirm = SettingsPendingConfirm.PurgeDemoTracks }
            )
            SettingsCategory.APPEARANCE -> appearanceSettingsItems(
                settings = settings,
                actions = actions.appearance,
                strings = strings
            )
            SettingsCategory.PLAYBACK -> playbackSettingsItems(
                settings = settings,
                actions = actions.playback,
                strings = strings
            )
            SettingsCategory.BEHAVIOR -> behaviorSettingsItems(
                settings = settings,
                actions = actions.behavior,
                strings = strings
            )
            SettingsCategory.CAPABILITIES -> capabilitiesSettingsItems(
                report = audioCapabilities,
                onRefresh = actions.system.onRefreshCapabilities,
                strings = strings
            )
            SettingsCategory.EQUALIZER -> equalizerSettingsItems(
                onOpenEqualizerSheet = actions.system.onOpenEqualizerSheet,
                onRequestResetDsp = { pendingConfirm = SettingsPendingConfirm.ResetDsp },
                strings = strings
            )
            SettingsCategory.STORAGE -> storageSettingsItems(
                storageMb = storageMb,
                storageBreakdown = storageBreakdown,
                actions = actions.system,
                strings = strings,
                onRequestClearCache = { pendingConfirm = SettingsPendingConfirm.ClearCache },
                onRequestClearCoverCache = { pendingConfirm = SettingsPendingConfirm.ClearCoverCache },
                onRequestClearHistory = { pendingConfirm = SettingsPendingConfirm.ClearHistory }
            )
            SettingsCategory.ACCOUNTS -> accountsSettingsItems(
                settings = settings,
                authState = authState,
                isSyncing = isSyncing,
                actions = actions.system,
                strings = strings
            )
            SettingsCategory.ABOUT -> aboutSettingsItems(strings = strings)
        }
    }

    when (val confirm = pendingConfirm) {
        is SettingsPendingConfirm.RemoveFolder -> {
            VolnaConfirmDialog(
                title = strings.removeFolderConfirmTitle,
                message = "${confirm.displayName}\n\n${strings.removeFolderConfirmMsg}",
                confirmLabel = strings.confirmRemoveBtn,
                cancelLabel = strings.cancelBtn,
                isDestructive = true,
                onConfirm = {
                    actions.music.onRemoveWatchedFolder(confirm.uri)
                    pendingConfirm = null
                },
                onDismiss = { pendingConfirm = null }
            )
        }
        SettingsPendingConfirm.PurgeDemoTracks -> {
            VolnaConfirmDialog(
                title = strings.purgeDemoConfirmTitle,
                message = strings.purgeDemoConfirmMsg,
                confirmLabel = strings.confirmDeleteBtn,
                cancelLabel = strings.cancelBtn,
                isDestructive = true,
                onConfirm = {
                    actions.music.onPurgeBundledDemoTracks()
                    pendingConfirm = null
                },
                onDismiss = { pendingConfirm = null }
            )
        }
        SettingsPendingConfirm.ResetDsp -> {
            VolnaConfirmDialog(
                title = strings.resetDspConfirmTitle,
                message = strings.resetDspConfirmMsg,
                confirmLabel = strings.confirmResetBtn,
                cancelLabel = strings.cancelBtn,
                isDestructive = false,
                icon = Icons.Filled.Refresh,
                onConfirm = {
                    actions.system.onResetDsp()
                    pendingConfirm = null
                },
                onDismiss = { pendingConfirm = null }
            )
        }
        SettingsPendingConfirm.ClearCache -> {
            VolnaConfirmDialog(
                title = strings.clearCacheConfirmTitle,
                message = strings.clearCacheConfirmMsg,
                confirmLabel = strings.confirmClearBtn,
                cancelLabel = strings.cancelBtn,
                isDestructive = true,
                onConfirm = {
                    actions.system.onClearCache()
                    pendingConfirm = null
                },
                onDismiss = { pendingConfirm = null }
            )
        }
        SettingsPendingConfirm.ClearCoverCache -> {
            VolnaConfirmDialog(
                title = strings.storageClearCoversConfirmTitle,
                message = strings.storageClearCoversConfirmMsg,
                confirmLabel = strings.confirmClearBtn,
                cancelLabel = strings.cancelBtn,
                isDestructive = true,
                onConfirm = {
                    actions.system.onClearCoverCache()
                    pendingConfirm = null
                },
                onDismiss = { pendingConfirm = null }
            )
        }
        SettingsPendingConfirm.ClearHistory -> {
            VolnaConfirmDialog(
                title = strings.clearHistoryConfirmTitle,
                message = strings.clearHistoryConfirmMsg,
                confirmLabel = strings.confirmClearBtn,
                cancelLabel = strings.cancelBtn,
                isDestructive = true,
                onConfirm = {
                    actions.system.onClearSearchHistory()
                    pendingConfirm = null
                },
                onDismiss = { pendingConfirm = null }
            )
        }
        null -> Unit
    }
}

private fun LazyListScope.musicSettingsItems(
    settings: VolnaSettingsState,
    isScanningFolders: Boolean,
    actions: MusicSettingsActions,
    strings: AppStrings,
    onRequestRemoveFolder: (String, String) -> Unit,
    onRequestPurgeDemo: () -> Unit
) {
    val secUnit = if (strings.isEnglish) "s" else "с"
    val durationOptions = listOf(5 to "5 $secUnit", 15 to "15 $secUnit", 30 to "30 $secUnit", 60 to "60 $secUnit")
    val albumMinOptions = listOf(1 to "1+", 2 to "2+", 3 to "3+", 5 to "5+")

    item(key = "sec_scanning") { PixelSectionHeader(strings.settingsSecScanning) }
    item(key = "auto_scan") {
        PixelSwitchRow(
            icon = Icons.Filled.Autorenew,
            title = strings.settingsAutoScanTitle,
            subtitle = strings.settingsAutoScanSub,
            checked = settings.autoScanEnabled,
            onCheckedChange = actions.onToggleAutoScan,
            shape = pixelGroupShape(0, 3),
            testTag = "settings_autoscan_switch"
        )
    }
    item(key = "auto_scan_lrc") {
        PixelSwitchRow(
            icon = Icons.Filled.Lyrics,
            title = strings.settingsAutoScanLrcTitle,
            subtitle = strings.settingsAutoScanLrcSub,
            checked = settings.autoScanLrcEnabled,
            onCheckedChange = actions.onToggleAutoScanLrc,
            shape = pixelGroupShape(1, 3),
            testTag = "settings_autoscan_lrc_switch"
        )
    }
    item(key = "watched_folders") {
        PixelGroupCard(shape = pixelGroupShape(2, 3)) {
            if (settings.watchedFolderUris.isEmpty()) {
                Text(
                    text = strings.settingsWatchedFoldersEmpty,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                settings.watchedFolderUris.forEach { folderUri ->
                    val displayPath = remember(folderUri) { formatFolderDisplayName(folderUri) }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                        ) {
                            Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(displayPath, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onRequestRemoveFolder(folderUri, displayPath) }) {
                                Icon(Icons.Filled.Close, contentDescription = strings.deleteTrackMenu, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilledTonalButton(
                    onClick = actions.onAddWatchedFolder,
                    modifier = Modifier.weight(1f).testTag("settings_add_folder_button")
                ) {
                    Icon(Icons.Filled.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.settingsAddFolderBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = actions.onRescanFolders,
                    enabled = !isScanningFolders && settings.watchedFolderUris.isNotEmpty(),
                    modifier = Modifier.weight(1f).testTag("settings_rescan_button")
                ) {
                    if (isScanningFolders) {
                        CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                    } else {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isScanningFolders) strings.settingsScanningNow else strings.settingsScanNowBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilledTonalButton(
                    onClick = actions.onRescanAllLrc,
                    enabled = !isScanningFolders,
                    modifier = Modifier.weight(1f).testTag("settings_rescan_lrc_button")
                ) {
                    Text(strings.settingsRescanAllBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = actions.onRebuildDb,
                    enabled = !isScanningFolders,
                    modifier = Modifier.weight(1f).testTag("settings_rebuild_db_button")
                ) {
                    Text(strings.settingsRebuildDbBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Button(
                onClick = actions.onScanDeviceAudio,
                enabled = !isScanningFolders,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier.fillMaxWidth().testTag("settings_scan_device_button")
            ) {
                Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.settingsScanDeviceBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }

    item(key = "sec_excluded") { PixelSectionHeader(strings.settingsExcludedFoldersTitle) }
    item(key = "excluded_folders") {
        ExcludedFoldersCard(
            settings = settings,
            actions = actions,
            strings = strings
        )
    }

    item(key = "sec_filters") { PixelSectionHeader(strings.settingsSecFilters) }
    val filterItemsCount = if (settings.hideShortTracksEnabled) 6 else 5
    var rowIdx = 0
    item(key = "hide_short") {
        val shape = pixelGroupShape(0, filterItemsCount)
        PixelSwitchRow(
            icon = Icons.Filled.Timer,
            title = strings.settingsHideShortTitle,
            subtitle = strings.settingsHideShortSub,
            checked = settings.hideShortTracksEnabled,
            onCheckedChange = actions.onToggleHideShortTracks,
            shape = shape,
            testTag = "settings_hide_short_switch"
        )
    }
    rowIdx++
    if (settings.hideShortTracksEnabled) {
        val durIdx = rowIdx++
        item(key = "min_duration") {
            PixelChoicePickerRow(
                icon = Icons.Filled.Timer,
                title = strings.settingsMinDurationLabel,
                selected = settings.minTrackDurationSec,
                options = durationOptions,
                onSelect = actions.onSelectMinTrackDurationSec,
                shape = pixelGroupShape(durIdx, filterItemsCount)
            )
        }
    }
    val albumIdx = rowIdx++
    item(key = "min_tracks_album") {
        PixelChoicePickerRow(
            icon = Icons.Filled.Album,
            title = strings.settingsMinTracksAlbumTitle,
            subtitle = strings.settingsMinTracksAlbumSub,
            selected = settings.minTracksPerAlbum,
            options = albumMinOptions,
            onSelect = actions.onSelectMinTracksPerAlbum,
            shape = pixelGroupShape(albumIdx, filterItemsCount)
        )
    }
    val cacheIdx = rowIdx++
    item(key = "cover_cache_limit") {
        PixelSliderRow(
            icon = Icons.Filled.Image,
            title = strings.settingsCoverCacheLimitTitle,
            subtitle = strings.settingsCoverCacheLimitSub,
            valueLabel = "${settings.coverCacheLimitMb} MB",
            value = settings.coverCacheLimitMb.toFloat(),
            onValueChange = { actions.onSelectCoverCacheLimitMb(it.roundToInt()) },
            valueRange = 25f..300f,
            steps = 10,
            shape = pixelGroupShape(cacheIdx, filterItemsCount),
            testTag = "settings_cover_cache_slider"
        )
    }
    val hideDemoIdx = rowIdx++
    item(key = "hide_demo") {
        PixelSwitchRow(
            icon = Icons.Filled.VisibilityOff,
            title = strings.settingsHideDemoTitle,
            subtitle = strings.settingsHideDemoSub,
            checked = settings.hideBundledDemoTracks,
            onCheckedChange = actions.onToggleHideBundledDemoTracks,
            shape = pixelGroupShape(hideDemoIdx, filterItemsCount),
            testTag = "settings_hide_demo_switch"
        )
    }
    val purgeIdx = rowIdx
    item(key = "purge_demo") {
        PixelGroupCard(shape = pixelGroupShape(purgeIdx, filterItemsCount)) {
            OutlinedButton(
                onClick = onRequestPurgeDemo,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().testTag("settings_purge_demo_button")
            ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.settingsPurgeDemoBtn)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExcludedFoldersCard(
    settings: VolnaSettingsState,
    actions: MusicSettingsActions,
    strings: AppStrings
) {
    var newHintText by remember { mutableStateOf("") }
    var addSpinTick by remember { mutableIntStateOf(0) }
    val addIconRotation = remember { Animatable(0f) }
    LaunchedEffect(addSpinTick) {
        if (addSpinTick > 0) {
            addIconRotation.snapTo(0f)
            addIconRotation.animateTo(
                targetValue = 180f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)
            )
            addIconRotation.snapTo(0f)
        }
    }

    PixelGroupCard(shape = RoundedCornerShape(20.dp)) {
        Text(
            text = strings.settingsExcludedFoldersSub,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = newHintText,
                onValueChange = { newHintText = it },
                placeholder = { Text(strings.settingsAddHintPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )
            FilledTonalButton(
                onClick = {
                    val clean = newHintText.trim()
                    if (clean.isNotBlank()) {
                        addSpinTick++
                        actions.onAddExcludedHint(clean)
                        newHintText = ""
                    }
                },
                enabled = newHintText.isNotBlank(),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = strings.createBtn,
                    modifier = Modifier.graphicsLayer { rotationZ = addIconRotation.value }
                )
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            settings.excludedFolderHints.forEach { hint ->
                InputChip(
                    selected = true,
                    onClick = { actions.onRemoveExcludedHint(hint) },
                    label = { Text(hint) },
                    trailingIcon = { Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
            listOf("Ringtones", "Notifications", "Alarms", "WhatsApp Audio").forEach { preset ->
                if (preset !in settings.excludedFolderHints) {
                    FilterChip(
                        selected = false,
                        onClick = {
                            addSpinTick++
                            actions.onAddExcludedHint(preset)
                        },
                        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(preset) }
                    )
                }
            }
        }
    }
}

private fun LazyListScope.appearanceSettingsItems(
    settings: VolnaSettingsState,
    actions: AppearanceSettingsActions,
    strings: AppStrings
) {
    val themeOptions = listOf("system" to strings.themeSystem, "dark" to strings.themeDark, "light" to strings.themeLight)
    val langOptions = listOf("ru" to strings.langRussian, "en" to strings.langEnglish, "system" to strings.langSystem)
    val animOptions = listOf("expressive" to strings.settingsAnimExpressive, "standard" to strings.settingsAnimStandard, "minimal" to strings.settingsAnimMinimal)
    val navTransitionOptions = listOf("slide" to strings.navTransitionSlide, "scale" to strings.navTransitionScale, "fade" to strings.navTransitionFade)
    val paletteOptions = listOf(
        "dynamic" to strings.paletteDynamic,
        "ocean" to strings.paletteOcean,
        "emerald" to strings.paletteEmerald,
        "sunset" to strings.paletteSunset,
        "violet" to strings.paletteViolet
    )
    val widgetBgOptions = listOf(
        "match_app" to strings.widgetMatchApp,
        "obsidian" to strings.widgetObsidian,
        "ocean" to strings.widgetOcean,
        "emerald" to strings.widgetEmerald,
        "frost" to strings.widgetFrost
    )
    val artworkStyleOptions = listOf(
        "rounded" to strings.coverStyleRounded,
        "vinyl" to strings.coverStyleVinyl,
        "circle" to strings.coverStyleCircle,
        "squircle" to strings.coverStyleSquircle
    )
    val lyricsFontOptions = listOf(
        0.88f to strings.settingsLyricsFontSmall,
        1.0f to strings.settingsLyricsFontNormal,
        1.18f to strings.settingsLyricsFontLarge
    )
    val collageOptions = listOf(
        "cosmic_swirl" to strings.collageCosmicSwirl,
        "vinyl_stack" to strings.collageVinylStack,
        "wave_mosaic" to strings.collageWaveMosaic,
        "bento_grid" to strings.collageBentoGrid
    )
    val navStyleOptions = listOf("pill" to strings.settingsNavBarStylePill, "default" to strings.settingsNavBarStyleDefault)
    val startTabOptions = listOf("home" to strings.navHome, "search" to strings.navSearch, "library" to strings.navLibrary)

    item(key = "sec_theme") { PixelSectionHeader(strings.settingsSecTheme) }
    item(key = "theme_picker") {
        PixelChoicePickerRow(
            icon = Icons.Filled.DarkMode,
            title = strings.settingsThemeTitle,
            selected = settings.darkThemePref,
            options = themeOptions,
            onSelect = actions.onSelectTheme,
            shape = pixelGroupShape(0, 4)
        )
    }
    item(key = "dynamic_color") {
        PixelSwitchRow(
            icon = Icons.Filled.ColorLens,
            title = strings.settingsDynamicColorTitle,
            subtitle = strings.settingsDynamicColorSub,
            checked = settings.dynamicColorPref,
            onCheckedChange = actions.onToggleDynamicColor,
            shape = pixelGroupShape(1, 4)
        )
    }
    item(key = "accent_palette") {
        PixelGroupCard(shape = pixelGroupShape(2, 4)) {
            SettingsOptionTitleRow(
                icon = Icons.Filled.Palette,
                title = strings.settingsAccentPaletteTitle,
                subtitle = strings.settingsAccentPaletteSub
            )
            AccentPaletteSwatchStrip(
                options = paletteOptions,
                selected = settings.accentPalettePreset,
                onSelect = actions.onSelectAccentPalette
            )
        }
    }
    item(key = "language_picker") {
        PixelChoicePickerRow(
            icon = Icons.Filled.Translate,
            title = strings.settingsLanguageTitle,
            selected = settings.languagePref,
            options = langOptions,
            onSelect = actions.onSelectLanguage,
            shape = pixelGroupShape(3, 4)
        )
    }

    item(key = "sec_nav_layout") { PixelSectionHeader(strings.settingsSecNavigation) }
    item(key = "nav_preview") {
        PixelGroupCard(shape = pixelGroupShape(0, 10)) {
            NavBarMiniPreview(
                style = settings.navBarStyle,
                compact = settings.navBarCompact,
                cornerRadiusDp = settings.navBarCornerRadiusDp,
                blurEnabled = settings.blurEnabled,
                glassOpacity = settings.glassOpacity,
                strings = strings
            )
        }
    }
    item(key = "nav_bar_style") {
        PixelChoicePickerRow(
            icon = Icons.Filled.RoundedCorner,
            title = strings.settingsNavBarStyleTitle,
            selected = settings.navBarStyle,
            options = navStyleOptions,
            onSelect = actions.onSelectNavBarStyle,
            shape = pixelGroupShape(1, 10)
        )
    }
    item(key = "nav_bar_compact") {
        PixelSwitchRow(
            icon = Icons.Filled.Compress,
            title = strings.settingsNavBarCompactTitle,
            subtitle = strings.settingsNavBarCompactSub,
            checked = settings.navBarCompact,
            onCheckedChange = actions.onToggleNavBarCompact,
            shape = pixelGroupShape(2, 10)
        )
    }
    item(key = "nav_bar_radius") {
        PixelSliderRow(
            icon = Icons.Filled.RoundedCorner,
            title = strings.settingsNavBarRadiusTitle,
            valueLabel = "${settings.navBarCornerRadiusDp.roundToInt()} dp",
            value = settings.navBarCornerRadiusDp,
            onValueChange = actions.onNavBarCornerRadiusChange,
            valueRange = 12f..34f,
            shape = pixelGroupShape(3, 10)
        )
    }
    item(key = "nav_transition") {
        PixelChoicePickerRow(
            icon = Icons.Filled.SwapHoriz,
            title = strings.settingsNavTransitionTitle,
            subtitle = strings.settingsNavTransitionSub,
            selected = settings.navTransitionStyle,
            options = navTransitionOptions,
            onSelect = actions.onSelectNavTransitionStyle,
            shape = pixelGroupShape(4, 10)
        )
    }
    item(key = "motion_blur_enabled") {
        PixelSwitchRow(
            icon = Icons.Filled.BlurOn,
            title = strings.settingsMotionBlurTitle,
            subtitle = strings.settingsMotionBlurSub,
            checked = settings.motionBlurEnabled,
            onCheckedChange = actions.onToggleMotionBlur,
            shape = pixelGroupShape(5, 10),
            testTag = "settings_motion_blur_switch"
        )
    }
    item(key = "animations_level") {
        PixelChoicePickerRow(
            icon = Icons.Filled.Animation,
            title = strings.settingsAnimationsTitle,
            selected = settings.animationsLevel,
            options = animOptions,
            onSelect = actions.onSelectAnimationsLevel,
            shape = pixelGroupShape(6, 10)
        )
    }
    item(key = "default_start_tab") {
        PixelChoicePickerRow(
            icon = Icons.Filled.Home,
            title = strings.settingsDefaultStartTabTitle,
            selected = settings.defaultStartTab,
            options = startTabOptions,
            onSelect = actions.onSelectDefaultStartTab,
            shape = pixelGroupShape(7, 10)
        )
    }
    item(key = "library_grid_folders") {
        PixelSwitchRow(
            icon = Icons.Filled.GridView,
            title = strings.settingsLibraryGridFoldersTitle,
            subtitle = strings.settingsLibraryGridFoldersSub,
            checked = settings.libraryGridFolders,
            onCheckedChange = actions.onToggleLibraryGridFolders,
            shape = pixelGroupShape(8, 10)
        )
    }
    item(key = "show_scrollbar") {
        PixelSwitchRow(
            icon = Icons.Filled.SwapVert,
            title = strings.settingsShowScrollbarTitle,
            subtitle = strings.settingsShowScrollbarSub,
            checked = settings.showScrollbar,
            onCheckedChange = actions.onToggleShowScrollbar,
            shape = pixelGroupShape(9, 10)
        )
    }

    item(key = "sec_collage") { PixelSectionHeader(strings.settingsSecCollage) }
    item(key = "collage_template") {
        PixelGroupCard(shape = pixelGroupShape(0, 6)) {
            SettingsOptionTitleRow(
                icon = Icons.Filled.Dashboard,
                title = strings.settingsCollageTemplateTitle,
                subtitle = strings.settingsCollageTemplateSub
            )
            CollageTemplateMiniStrip(
                options = collageOptions,
                selected = settings.collageTemplate,
                onSelect = actions.onSelectCollageTemplate
            )
        }
    }
    item(key = "auto_switch_collage") {
        PixelSwitchRow(
            icon = Icons.Filled.AutoAwesome,
            title = strings.settingsAutoSwitchCollageTitle,
            subtitle = strings.settingsAutoSwitchCollageSub,
            checked = settings.autoSwitchCollage,
            onCheckedChange = actions.onToggleAutoSwitchCollage,
            shape = pixelGroupShape(1, 6)
        )
    }
    item(key = "player_artwork_style") {
        PixelChoicePickerRow(
            icon = Icons.Filled.Album,
            title = strings.settingsCoverStyleTitle,
            subtitle = strings.settingsCoverStyleSub,
            selected = settings.playerArtworkStyle,
            options = artworkStyleOptions,
            onSelect = actions.onSelectPlayerArtworkStyle,
            shape = pixelGroupShape(2, 6)
        )
    }
    item(key = "player_cover_size") {
        PixelGroupCard(shape = pixelGroupShape(3, 6)) {
            FrostedPlayerMiniPreview(settings = settings, strings = strings)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.PhotoSizeSelectLarge, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.settingsCoverSizeTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("${strings.settingsCoverSizeSub} (${settings.playerCoverSizeDp.roundToInt()} dp)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.width(10.dp))
                TrackArtwork(
                    artworkResName = "img_cover_midnight_1796959185385",
                    artworkUrl = null,
                    contentDescription = strings.settingsCoverSizeTitle,
                    shape = when (settings.playerArtworkStyle) {
                        "vinyl", "circle" -> CircleShape
                        "squircle" -> RoundedCornerShape(26.dp)
                        else -> RoundedCornerShape(if (settings.smoothCornersEnabled) 20.dp else 10.dp)
                    },
                    maxDecodeSizePx = 220,
                    modifier = Modifier
                        .size((settings.playerCoverSizeDp * 0.27f).dp)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            if (settings.playerArtworkStyle == "vinyl" || settings.playerArtworkStyle == "circle") CircleShape else RoundedCornerShape(16.dp)
                        )
                )
            }
            Slider(
                value = settings.playerCoverSizeDp,
                onValueChange = actions.onCoverSizeChange,
                valueRange = 220f..390f,
                modifier = Modifier.testTag("settings_cover_size_slider")
            )
        }
    }
    item(key = "smooth_corners") {
        PixelSwitchRow(
            icon = Icons.Filled.RoundedCorner,
            title = strings.settingsSmoothCornersTitle,
            subtitle = strings.settingsSmoothCornersSub,
            checked = settings.smoothCornersEnabled,
            onCheckedChange = actions.onToggleSmoothCorners,
            shape = pixelGroupShape(4, 6)
        )
    }
    item(key = "playlist_cover_zoom") {
        PixelSwitchRow(
            icon = Icons.Filled.PlayCircle,
            title = strings.settingsPlaylistCoverZoomTitle,
            subtitle = strings.settingsPlaylistCoverZoomSub,
            checked = settings.playlistCoverZoomOnPause,
            onCheckedChange = actions.onTogglePlaylistCoverZoomOnPause,
            shape = pixelGroupShape(5, 6),
            testTag = "settings_playlist_cover_zoom_switch"
        )
    }

    item(key = "sec_glass_lyrics") { PixelSectionHeader(strings.settingsSecGlassLyrics) }
    val closestScale = lyricsFontOptions.minByOrNull { kotlin.math.abs(it.first - settings.lyricsFontSizeScale) }?.first ?: 1.0f
    val vizStyleOptions = listOf(
        "wave" to strings.vizStyleWave,
        "bars" to strings.vizStyleBars,
        "aurora" to strings.vizStyleAurora
    )
    val glassTotalCount = 11 + (if (settings.blurEnabled) 2 else 0) + (if (settings.playerVisualizerEnabled) 1 else 0)
    var gIdx = 0
    val blurIdx = gIdx++
    item(key = "blur_enabled") {
        PixelSwitchRow(
            icon = Icons.Filled.BlurOn,
            title = strings.settingsBlurEnabledTitle,
            subtitle = strings.settingsBlurEnabledSub,
            checked = settings.blurEnabled,
            onCheckedChange = actions.onToggleBlurEnabled,
            shape = pixelGroupShape(blurIdx, glassTotalCount),
            testTag = "settings_blur_switch"
        )
    }
    if (settings.blurEnabled) {
        val blurRadiusIdx = gIdx++
        item(key = "blur_radius") {
            PixelSliderRow(
                icon = Icons.Filled.BlurOn,
                title = strings.settingsBlurIntensity,
                valueLabel = "${settings.blurRadiusDp.roundToInt()} dp",
                value = settings.blurRadiusDp,
                onValueChange = actions.onBlurRadiusChange,
                valueRange = 8f..48f,
                shape = pixelGroupShape(blurRadiusIdx, glassTotalCount),
                testTag = "settings_blur_slider"
            )
        }
        val glassOpacityIdx = gIdx++
        item(key = "glass_opacity") {
            PixelSliderRow(
                icon = Icons.Filled.Layers,
                title = strings.settingsGlassOpacityTitle,
                subtitle = strings.settingsGlassOpacitySub,
                valueLabel = "${(settings.glassOpacity * 100f).roundToInt()}%",
                value = settings.glassOpacity,
                onValueChange = actions.onGlassOpacityChange,
                valueRange = 0.45f..0.95f,
                shape = pixelGroupShape(glassOpacityIdx, glassTotalCount),
                testTag = "settings_glass_opacity_slider"
            )
        }
    }
    val vizEnableIdx = gIdx++
    item(key = "player_visualizer_enabled") {
        PixelSwitchRow(
            icon = Icons.Filled.Waves,
            title = strings.settingsVisualizerTitle,
            subtitle = strings.settingsVisualizerSub,
            checked = settings.playerVisualizerEnabled,
            onCheckedChange = actions.onTogglePlayerVisualizer,
            shape = pixelGroupShape(vizEnableIdx, glassTotalCount),
            testTag = "settings_visualizer_switch"
        )
    }
    if (settings.playerVisualizerEnabled) {
        val vizStyleIdx = gIdx++
        item(key = "player_visualizer_style") {
            PixelGroupCard(shape = pixelGroupShape(vizStyleIdx, glassTotalCount)) {
                SettingsOptionTitleRow(
                    icon = Icons.Filled.GraphicEq,
                    title = strings.settingsVisualizerStyleTitle
                )
                val previewMeter = remember {
                    AudioMeterSnapshot(
                        bassEnergy = 0.68f,
                        midEnergy = 0.54f,
                        peakEnergy = 0.78f,
                        bars = listOf(0.45f, 0.72f, 0.88f, 0.62f, 0.54f, 0.82f, 0.68f, 0.48f, 0.76f, 0.58f, 0.44f, 0.62f)
                    )
                }
                WavyProgressSeekBar(
                    progress = 0.62f,
                    isPlaying = true,
                    animationsLevel = settings.animationsLevel,
                    visualizerEnabled = true,
                    visualizerStyle = settings.playerVisualizerStyle,
                    audioMeter = previewMeter,
                    activeColor = MaterialTheme.colorScheme.primary,
                    secondaryColor = MaterialTheme.colorScheme.tertiary,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f),
                    onSeekFraction = {},
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    vizStyleOptions.forEach { (key, label) ->
                        val selected = settings.playerVisualizerStyle == key
                        FilterChip(
                            selected = selected,
                            onClick = { actions.onSelectPlayerVisualizerStyle(key) },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_viz_style_$key")
                        )
                    }
                }
            }
        }
    }
    val miniProgIdx = gIdx++
    item(key = "mini_progress") {
        PixelSwitchRow(
            icon = Icons.Filled.LinearScale,
            title = strings.settingsMiniProgressTitle,
            subtitle = strings.settingsMiniProgressSub,
            checked = settings.showMiniPlayerProgress,
            onCheckedChange = actions.onToggleShowMiniPlayerProgress,
            shape = pixelGroupShape(miniProgIdx, glassTotalCount),
            testTag = "settings_mini_progress_switch"
        )
    }
    val miniGlowIdx = gIdx++
    item(key = "mini_glow") {
        PixelSwitchRow(
            icon = Icons.Filled.AutoAwesome,
            title = strings.miniLuminousGlowTitle,
            subtitle = strings.miniLuminousGlowSub,
            checked = settings.miniPlayerLuminousGlow,
            onCheckedChange = actions.onToggleMiniLuminousGlow,
            shape = pixelGroupShape(miniGlowIdx, glassTotalCount),
            testTag = "settings_mini_glow_switch"
        )
    }
    val adaptivePaletteIdx = gIdx++
    item(key = "adaptive_palette") {
        PixelSwitchRow(
            icon = Icons.Filled.ColorLens,
            title = strings.adaptivePaletteTitle,
            subtitle = strings.adaptivePaletteSub,
            checked = settings.adaptivePaletteEnabled,
            onCheckedChange = actions.onToggleAdaptivePalette,
            shape = pixelGroupShape(adaptivePaletteIdx, glassTotalCount),
            testTag = "settings_adaptive_palette_switch"
        )
    }
    val frostedIdx = gIdx++
    item(key = "frosted_player") {
        PixelSwitchRow(
            icon = Icons.Filled.Layers,
            title = strings.settingsFrostedPlayerTitle,
            subtitle = strings.settingsFrostedPlayerSub,
            checked = settings.frostedPlayerBackdrop,
            onCheckedChange = actions.onToggleFrostedPlayerBackdrop,
            shape = pixelGroupShape(frostedIdx, glassTotalCount),
            testTag = "settings_frosted_player_switch"
        )
    }
    val fileInfoIdx = gIdx++
    item(key = "player_file_info") {
        PixelSwitchRow(
            icon = Icons.Filled.HighQuality,
            title = strings.settingsPlayerFileInfoTitle,
            subtitle = strings.settingsPlayerFileInfoSub,
            checked = settings.showPlayerFileInfo,
            onCheckedChange = actions.onToggleShowPlayerFileInfo,
            shape = pixelGroupShape(fileInfoIdx, glassTotalCount)
        )
    }
    val lyricsFontIdx = gIdx++
    item(key = "lyrics_font_size") {
        PixelChoicePickerRow(
            icon = Icons.Filled.FormatSize,
            title = strings.settingsLyricsFontTitle,
            selected = closestScale,
            options = lyricsFontOptions,
            onSelect = actions.onSelectLyricsFontSizeScale,
            shape = pixelGroupShape(lyricsFontIdx, glassTotalCount)
        )
    }
    val lyricsPreviewIdx = gIdx++
    item(key = "lyrics_preview") {
        PixelGroupCard(shape = pixelGroupShape(lyricsPreviewIdx, glassTotalCount)) {
            LyricsFontMiniPreview(
                fontScale = closestScale,
                centered = settings.lyricsCentered,
                strings = strings
            )
        }
    }
    val lyricsCenterIdx = gIdx++
    item(key = "lyrics_centered") {
        PixelSwitchRow(
            icon = Icons.Filled.FormatAlignCenter,
            title = strings.settingsLyricsCenteredTitle,
            subtitle = strings.settingsLyricsCenteredSub,
            checked = settings.lyricsCentered,
            onCheckedChange = actions.onToggleLyricsCentered,
            shape = pixelGroupShape(lyricsCenterIdx, glassTotalCount)
        )
    }
    val immersiveIdx = gIdx
    item(key = "lyrics_immersive") {
        PixelSwitchRow(
            icon = Icons.Filled.Lyrics,
            title = strings.lyricsImmersiveTitle,
            subtitle = strings.lyricsImmersiveSub,
            checked = settings.immersiveLyricsMode,
            onCheckedChange = actions.onToggleImmersiveLyricsMode,
            shape = pixelGroupShape(immersiveIdx, glassTotalCount)
        )
    }

    item(key = "sec_widget") { PixelSectionHeader(strings.settingsWidgetAppearanceTitle) }
    item(key = "widget_preview") {
        PixelGroupCard(shape = pixelGroupShape(0, 3)) {
            Text(
                text = strings.settingsWidgetAppearanceSub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            WidgetMiniPreviewCard(
                bgPreset = settings.widgetBgPreset,
                opacity = settings.widgetOpacity,
                accentPreset = settings.accentPalettePreset,
                strings = strings
            )
        }
    }
    item(key = "widget_bg") {
        PixelChoicePickerRow(
            icon = Icons.Filled.Widgets,
            title = strings.settingsWidgetAppearanceTitle,
            selected = settings.widgetBgPreset,
            options = widgetBgOptions,
            onSelect = actions.onSelectWidgetBgPreset,
            shape = pixelGroupShape(1, 3)
        )
    }
    item(key = "widget_opacity") {
        PixelSliderRow(
            icon = Icons.Filled.Layers,
            title = strings.settingsWidgetOpacityLabel,
            valueLabel = "${(settings.widgetOpacity * 100f).roundToInt()}%",
            value = settings.widgetOpacity,
            onValueChange = actions.onWidgetOpacityChange,
            valueRange = 0.60f..1.0f,
            shape = pixelGroupShape(2, 3),
            testTag = "settings_widget_opacity_slider"
        )
    }
}

@Composable
private fun AccentPaletteSwatchStrip(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        options.forEach { (key, label) ->
            val swatchPair = when (key) {
                "ocean" -> Color(0xFF00B4D8) to Color(0xFF03045E)
                "emerald" -> Color(0xFF10B981) to Color(0xFF064E3B)
                "sunset" -> Color(0xFFF97316) to Color(0xFF7C2D12)
                "violet" -> Color(0xFFA855F7) to Color(0xFF3B0764)
                else -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.tertiary
            }
            val isSelected = selected == key
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelect(key) }
                    .padding(vertical = 4.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(swatchPair.first, swatchPair.second)))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            shape = CircleShape
                        )
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NavBarMiniPreview(
    style: String,
    compact: Boolean,
    cornerRadiusDp: Float,
    blurEnabled: Boolean,
    glassOpacity: Float,
    strings: AppStrings
) {
    val barRadius = cornerRadiusDp.coerceIn(12f, 34f).dp
    val barHeight = if (compact) 36.dp else 44.dp
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f)
                        )
                    )
                )
                .padding(horizontal = if (style == "pill") 18.dp else 0.dp, vertical = 10.dp)
        ) {
            val containerAlpha = if (blurEnabled) (0.84f + (glassOpacity - 0.45f) * 0.24f).coerceIn(0.84f, 0.96f) else 0.96f
            Surface(
                shape = if (style == "pill") RoundedCornerShape(barRadius) else RoundedCornerShape(topStart = barRadius, topEnd = barRadius),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = containerAlpha),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize()
                ) {
                    listOf(strings.navHome, strings.navSearch, strings.navLibrary).forEachIndexed { idx, label ->
                        val active = idx == 0
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CollageTemplateMiniStrip(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        options.forEach { (key, label) ->
            val isSelected = selected == key
            Surface(
                onClick = { onSelect(key) },
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                ),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .padding(5.dp)
                    ) {
                        when (key) {
                            "vinyl_stack" -> {
                                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(22.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)))
                                    Box(Modifier.size(26.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                                }
                            }
                            "wave_mosaic" -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxSize()) {
                                    Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.primary))
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f).fillMaxHeight()) {
                                        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.secondary))
                                        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.tertiary))
                                    }
                                }
                            }
                            "bento_grid" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxSize()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1.2f).fillMaxWidth()) {
                                        Box(Modifier.weight(1.4f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.primary))
                                        Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.secondary))
                                    }
                                    Box(Modifier.weight(0.8f).fillMaxWidth().clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.85f)))
                                }
                            }
                            else -> {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)))
                                    Box(Modifier.size(16.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary))
                                }
                            }
                        }
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FrostedPlayerMiniPreview(
    settings: VolnaSettingsState,
    strings: AppStrings
) {
    val artShape = when (settings.playerArtworkStyle) {
        "vinyl", "circle" -> CircleShape
        "squircle" -> RoundedCornerShape(16.dp)
        else -> RoundedCornerShape(if (settings.smoothCornersEnabled) 12.dp else 6.dp)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
    ) {
        if (settings.frostedPlayerBackdrop) {
            TrackArtwork(
                artworkResName = "img_cover_midnight_1796959185385",
                artworkUrl = null,
                contentDescription = strings.settingsFrostedPlayerTitle,
                shape = RoundedCornerShape(20.dp),
                maxDecodeSizePx = 72,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (settings.blurEnabled) Modifier.blur(16.dp) else Modifier.alpha(0.35f))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0A141E).copy(alpha = 0.56f),
                                Color(0xFF0A141E).copy(alpha = 0.72f)
                            )
                        )
                    )
            )
        }
        val contentColor = if (settings.frostedPlayerBackdrop) Color.White else MaterialTheme.colorScheme.onSurface
        val accentColor = if (settings.adaptivePaletteEnabled) Color(0xFF66D7C5) else MaterialTheme.colorScheme.primary
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            TrackArtwork(
                artworkResName = "img_cover_midnight_1796959185385",
                artworkUrl = null,
                contentDescription = strings.settingsCoverStyleTitle,
                shape = artShape,
                maxDecodeSizePx = 180,
                modifier = Modifier.size(58.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Полярный дрифт",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(contentColor.copy(alpha = 0.22f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.58f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(accentColor)
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = accentColor,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color(0xFF08201C),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetMiniPreviewCard(
    bgPreset: String,
    opacity: Float,
    accentPreset: String,
    strings: AppStrings
) {
    val isDarkBg = when (bgPreset) {
        "frost" -> false
        "obsidian", "ocean", "emerald" -> true
        else -> MaterialTheme.colorScheme.surface.let {
            (it.red * 0.299f + it.green * 0.587f + it.blue * 0.114f) < 0.5f
        }
    }
    val cardColor = when (bgPreset) {
        "obsidian" -> Color(0xFF14181E)
        "ocean" -> Color(0xFF0E2130)
        "emerald" -> Color(0xFF0E241B)
        "frost" -> Color(0xFFF3F5F8)
        else -> when (accentPreset) {
            "ocean" -> Color(0xFF0E2130)
            "emerald" -> Color(0xFF0E241B)
            "sunset" -> Color(0xFF281912)
            "violet" -> Color(0xFF1E172E)
            else -> if (isDarkBg) Color(0xFF14181E) else Color(0xFFF3F5F8)
        }
    }.copy(alpha = opacity.coerceIn(0.60f, 1.0f))
    val titleColor = if (isDarkBg || bgPreset != "frost" && bgPreset != "match_app") Color(0xFFF2F6FA) else Color(0xFF141B22)
    val subColor = titleColor.copy(alpha = 0.72f)
    val pillAccent = when (accentPreset) {
        "ocean" -> Color(0xFF38BDF8)
        "emerald" -> Color(0xFF34D399)
        "sunset" -> Color(0xFFFB923C)
        "violet" -> Color(0xFFC084FC)
        else -> Color(0xFF66D7C5)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.40f)
                    )
                )
            )
            .padding(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = cardColor,
            border = BorderStroke(0.8.dp, titleColor.copy(alpha = 0.14f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(10.dp)
            ) {
                TrackArtwork(
                    artworkResName = "img_cover_midnight_1796959185385",
                    artworkUrl = null,
                    contentDescription = strings.settingsWidgetAppearanceTitle,
                    shape = RoundedCornerShape(14.dp),
                    maxDecodeSizePx = 180,
                    modifier = Modifier.size(44.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("Волна Hi-Res", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = titleColor, maxLines = 1)
                    Text(strings.sectionQuickMixes, style = MaterialTheme.typography.labelSmall, color = subColor, maxLines = 1)
                }
                Icon(Icons.Filled.SkipPrevious, contentDescription = null, tint = titleColor.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                Surface(shape = CircleShape, color = pillAccent, modifier = Modifier.size(32.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color(0xFF0A1F1B), modifier = Modifier.size(18.dp))
                    }
                }
                Icon(Icons.Filled.SkipNext, contentDescription = null, tint = titleColor.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun LyricsFontMiniPreview(
    fontScale: Float,
    centered: Boolean,
    strings: AppStrings
) {
    val lineStyle = MaterialTheme.typography.titleSmall.copy(
        fontSize = MaterialTheme.typography.titleSmall.fontSize * fontScale
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = if (strings.isEnglish) "Glowing tide under the midnight sky" else "Сияющая волна под полуночным небом",
                style = lineStyle,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (strings.isEnglish) "Every frequency feels crystal clear" else "Каждая частота звучит чисто и глубоко",
                style = lineStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

private fun LazyListScope.playbackSettingsItems(
    settings: VolnaSettingsState,
    actions: PlaybackSettingsActions,
    strings: AppStrings
) {
    val secUnit = if (strings.isEnglish) "s" else "с"
    val qualityOptions = listOf("auto" to strings.qualityAuto, "normal" to strings.qualityNormal, "high" to strings.qualityHigh, "lossless" to strings.qualityLossless)
    val crossfadeOptions = listOf(0 to strings.crossfadeOff, 2 to "2 $secUnit", 4 to "4 $secUnit", 6 to "6 $secUnit", 8 to "8 $secUnit")
    val crossfadeCurveOptions = listOf(
        "s_curve" to strings.crossfadeCurveSCurve,
        "linear" to strings.crossfadeCurveLinear,
        "log" to strings.crossfadeCurveLog
    )
    val skipStepOptions = listOf(5 to "5 $secUnit", 10 to "10 $secUnit", 15 to "15 $secUnit", 30 to "30 $secUnit")
    val speedOptions = listOf(0.75f to "0.75x", 1.0f to "1.0x", 1.25f to "1.25x", 1.5f to "1.5x", 2.0f to "2.0x")
    val closestSpeed = speedOptions.minByOrNull { kotlin.math.abs(it.first - settings.defaultPlaybackSpeed) }?.first ?: 1.0f

    item(key = "sec_pb_audio") { PixelSectionHeader(strings.settingsSecPlaybackAudio) }
    item(key = "audio_quality") {
        PixelChoicePickerRow(
            icon = Icons.Filled.HighQuality,
            title = strings.settingsAudioQuality,
            selected = settings.audioQuality,
            options = qualityOptions,
            onSelect = actions.onSelectAudioQuality,
            shape = pixelGroupShape(0, 5)
        )
    }
    item(key = "crossfade_sec") {
        PixelChoicePickerRow(
            icon = Icons.Filled.GraphicEq,
            title = strings.settingsCrossfadeTitle,
            subtitle = strings.settingsCrossfadeSub,
            selected = settings.crossfadeSec,
            options = crossfadeOptions,
            onSelect = actions.onSelectCrossfadeSec,
            shape = pixelGroupShape(1, 5)
        )
    }
    item(key = "crossfade_curve") {
        PixelChoicePickerRow(
            icon = Icons.Filled.Waves,
            title = strings.settingsCrossfadeCurveTitle,
            selected = settings.crossfadeCurve,
            options = crossfadeCurveOptions,
            onSelect = actions.onSelectCrossfadeCurve,
            shape = pixelGroupShape(2, 5)
        )
    }
    item(key = "skip_step") {
        PixelChoicePickerRow(
            icon = Icons.Filled.FastForward,
            title = strings.skipStepTitle,
            selected = settings.skipStepSec,
            options = skipStepOptions,
            onSelect = actions.onSelectSkipStepSec,
            shape = pixelGroupShape(3, 5)
        )
    }
    item(key = "default_speed") {
        PixelChoicePickerRow(
            icon = Icons.Filled.Speed,
            title = strings.settingsDefaultSpeedTitle,
            selected = closestSpeed,
            options = speedOptions,
            onSelect = actions.onSelectDefaultPlaybackSpeed,
            shape = pixelGroupShape(4, 5)
        )
    }

    item(key = "sec_pb_queue") { PixelSectionHeader(strings.settingsSecPlaybackQueue) }
    item(key = "persist_shuffle") {
        PixelSwitchRow(
            icon = Icons.Filled.Shuffle,
            title = strings.settingsPersistShuffleTitle,
            subtitle = strings.settingsPersistShuffleSub,
            checked = settings.persistShuffleEnabled,
            onCheckedChange = actions.onTogglePersistShuffle,
            shape = pixelGroupShape(0, 6)
        )
    }
    item(key = "queue_history") {
        PixelSwitchRow(
            icon = Icons.Filled.History,
            title = strings.settingsQueueHistoryTitle,
            subtitle = strings.settingsQueueHistorySub,
            checked = settings.showQueueHistory,
            onCheckedChange = actions.onToggleShowQueueHistory,
            shape = pixelGroupShape(1, 6)
        )
    }
    item(key = "sleep_fade_out") {
        PixelSwitchRow(
            icon = Icons.Filled.Bedtime,
            title = strings.sleepTimerFadeOutTitle,
            subtitle = strings.sleepTimerFadeOutSub,
            checked = settings.sleepTimerFadeOut,
            onCheckedChange = actions.onToggleSleepTimerFadeOut,
            shape = pixelGroupShape(2, 6)
        )
    }
    item(key = "keep_playing_task") {
        PixelSwitchRow(
            icon = Icons.Filled.PlayCircle,
            title = strings.settingsKeepPlayingTaskTitle,
            subtitle = strings.settingsKeepPlayingTaskSub,
            checked = settings.keepPlayingOnTaskRemove,
            onCheckedChange = actions.onToggleKeepPlayingOnTaskRemove,
            shape = pixelGroupShape(3, 6),
            testTag = "settings_keep_playing_task_switch"
        )
    }
    item(key = "resume_bt_reconnect") {
        PixelSwitchRow(
            icon = Icons.Filled.Headphones,
            title = strings.settingsResumeBtReconnectTitle,
            subtitle = strings.settingsResumeBtReconnectSub,
            checked = settings.resumeOnHeadphonesReconnect,
            onCheckedChange = actions.onToggleResumeOnHeadphonesReconnect,
            shape = pixelGroupShape(4, 6)
        )
    }
    item(key = "battery_opt") {
        val context = LocalContext.current
        PixelGroupCard(shape = pixelGroupShape(5, 6)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.BatteryChargingFull, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(strings.settingsBatteryOptTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(strings.settingsBatteryOptSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = {
                        val launched = runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }.isSuccess
                        if (!launched) {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                )
                            }
                        }
                    }
                ) {
                    Text(strings.settingsBatteryOptBtn)
                }
            }
        }
    }

    item(key = "sec_pb_dsp") { PixelSectionHeader(strings.settingsSecPlaybackDsp) }
    item(key = "skip_silence") {
        PixelSwitchRow(
            icon = Icons.Filled.GraphicEq,
            title = strings.skipSilenceTitle,
            subtitle = strings.skipSilenceSub,
            checked = settings.skipSilenceEnabled,
            onCheckedChange = actions.onToggleSkipSilence,
            shape = pixelGroupShape(0, 3),
            testTag = "settings_skip_silence_switch"
        )
    }
    item(key = "normalize_volume") {
        PixelSwitchRow(
            icon = Icons.Filled.Equalizer,
            title = strings.normalizeVolumeTitle,
            subtitle = strings.normalizeVolumeSub,
            checked = settings.normalizeVolumeEnabled,
            onCheckedChange = actions.onToggleNormalizeVolume,
            shape = pixelGroupShape(1, 3),
            testTag = "settings_normalize_switch"
        )
    }
    item(key = "offline_only") {
        PixelSwitchRow(
            icon = Icons.Filled.CloudOff,
            title = strings.settingsOfflineOnlyTitle,
            subtitle = strings.settingsOfflineOnlySub,
            checked = settings.offlineOnlyMode,
            onCheckedChange = actions.onToggleOfflineOnly,
            shape = pixelGroupShape(2, 3),
            testTag = "settings_offline_only_switch"
        )
    }
}

private fun LazyListScope.behaviorSettingsItems(
    settings: VolnaSettingsState,
    actions: BehaviorSettingsActions,
    strings: AppStrings
) {
    item(key = "sec_behavior") { PixelSectionHeader(strings.settingsSecBehaviorControls) }
    item(key = "mini_gestures") {
        PixelSwitchRow(
            icon = Icons.Filled.TouchApp,
            title = strings.settingsMiniGesturesTitle,
            subtitle = strings.settingsMiniGesturesSub,
            checked = settings.miniPlayerGesturesEnabled,
            onCheckedChange = actions.onToggleMiniPlayerGestures,
            shape = pixelGroupShape(0, 9),
            testTag = "settings_mini_gestures_switch"
        )
    }
    item(key = "swipe_cover_skip") {
        PixelSwitchRow(
            icon = Icons.Filled.Swipe,
            title = strings.settingsSwipeCoverSkipTitle,
            subtitle = strings.settingsSwipeCoverSkipSub,
            checked = settings.swipeCoverToSkipEnabled,
            onCheckedChange = actions.onToggleSwipeCoverToSkip,
            shape = pixelGroupShape(1, 9),
            testTag = "settings_swipe_cover_skip_switch"
        )
    }
    item(key = "shake_skip") {
        PixelSwitchRow(
            icon = Icons.Filled.Vibration,
            title = strings.settingsShakeToSkipTitle,
            subtitle = strings.settingsShakeToSkipSub,
            checked = settings.shakeToSkipEnabled,
            onCheckedChange = actions.onToggleShakeToSkip,
            shape = pixelGroupShape(2, 9),
            testTag = "settings_shake_skip_switch"
        )
    }
    item(key = "keep_screen_on") {
        PixelSwitchRow(
            icon = Icons.Filled.LightMode,
            title = strings.settingsKeepScreenOnTitle,
            subtitle = strings.settingsKeepScreenOnSub,
            checked = settings.keepScreenOnInPlayer,
            onCheckedChange = actions.onToggleKeepScreenOn,
            shape = pixelGroupShape(3, 9),
            testTag = "settings_keep_screen_on_switch"
        )
    }
    item(key = "back_gesture_folders") {
        PixelSwitchRow(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            title = strings.settingsBackGestureFoldersTitle,
            subtitle = strings.settingsBackGestureFoldersSub,
            checked = settings.backGestureNavigatesFolders,
            onCheckedChange = actions.onToggleBackGestureFolders,
            shape = pixelGroupShape(4, 9)
        )
    }
    item(key = "tap_bg_dismiss") {
        PixelSwitchRow(
            icon = Icons.Filled.TouchApp,
            title = strings.settingsTapBgDismissTitle,
            subtitle = strings.settingsTapBgDismissSub,
            checked = settings.tapBackgroundDismissesPlayer,
            onCheckedChange = actions.onToggleTapBgDismissPlayer,
            shape = pixelGroupShape(5, 9)
        )
    }
    item(key = "haptics") {
        PixelSwitchRow(
            icon = Icons.Filled.Vibration,
            title = strings.settingsHapticsTitle,
            subtitle = strings.settingsHapticsSub,
            checked = settings.hapticsEnabled,
            onCheckedChange = actions.onToggleHaptics,
            shape = pixelGroupShape(6, 9),
            testTag = "settings_haptics_switch"
        )
    }
    item(key = "bt_autoplay") {
        PixelSwitchRow(
            icon = Icons.Filled.BluetoothAudio,
            title = strings.autoPlayBtTitle,
            subtitle = strings.autoPlayBtSub,
            checked = settings.autoPlayOnBluetooth,
            onCheckedChange = actions.onToggleAutoPlayBt,
            shape = pixelGroupShape(7, 9),
            testTag = "settings_bt_autoplay_switch"
        )
    }
    item(key = "driving_mode") {
        PixelSwitchRow(
            icon = Icons.Filled.DirectionsCar,
            title = strings.drivingModeTitle,
            subtitle = strings.drivingModeSub,
            checked = settings.drivingModeEnabled,
            onCheckedChange = actions.onToggleDrivingMode,
            shape = pixelGroupShape(8, 9),
            testTag = "settings_driving_mode_switch"
        )
    }
}

private fun LazyListScope.capabilitiesSettingsItems(
    report: AudioCapabilitiesReport,
    onRefresh: () -> Unit,
    strings: AppStrings
) {
    item(key = "capabilities_hero") {
        CapabilitiesHeroCard(report = report, onRefresh = onRefresh, strings = strings)
    }

    if (report.outputDevices.isNotEmpty()) {
        item(key = "sec_outputs") { PixelSectionHeader(strings.settingsCapabilitiesOutputs) }
        itemsIndexed(
            items = report.outputDevices,
            key = { idx, dev -> "out_${idx}_${dev.name}" },
            contentType = { _, _ -> "capability_output" }
        ) { idx, dev ->
            PixelGroupCard(shape = pixelGroupShape(idx, report.outputDevices.size)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f))
                    ) {
                        Icon(
                            imageVector = if (dev.isWireless) Icons.Filled.BluetoothAudio else Icons.Filled.Speaker,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dev.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val ratesText = if (dev.sampleRatesHz.isEmpty()) "Auto" else dev.sampleRatesHz.joinToString(", ") { "${it / 1000f}kHz".replace(".0kHz", "kHz") }
                        Text("${dev.typeLabel} • $ratesText", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (dev.isHighResCapable) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Text("Hi-Res", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
                        }
                    }
                }
            }
        }
    }

    if (report.decoders.isNotEmpty()) {
        item(key = "sec_codecs") { PixelSectionHeader(strings.settingsCapabilitiesCodecs) }
        itemsIndexed(
            items = report.decoders,
            key = { idx, codec -> "dec_${idx}_${codec.codecName}" },
            contentType = { _, _ -> "capability_codec" }
        ) { idx, codec ->
            PixelGroupCard(shape = pixelGroupShape(idx, report.decoders.size)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(codec.formatLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(codec.codecName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = if (codec.isHardwareAccelerated) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Text(
                            text = if (codec.isHardwareAccelerated) strings.settingsCapabilitiesHardware else strings.settingsCapabilitiesSoftware,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (codec.isHardwareAccelerated) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CapabilitiesHeroCard(
    report: AudioCapabilitiesReport,
    onRefresh: () -> Unit,
    strings: AppStrings
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Memory,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = report.androidVersionLabel.ifBlank { "Android Audio HAL" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${strings.settingsCapabilitiesSpatial}: " + when {
                                report.spatializerEnabled -> "Active"
                                report.spatializerSupported -> "Supported"
                                else -> "Standard"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                FilledTonalButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("settings_capabilities_refresh")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.settingsCapabilitiesRefreshBtn)
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${strings.capabilitiesDacLabel}: ${report.maxReportedSampleRateHz} Hz",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (report.lowLatencySupported) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Text(
                        text = "${strings.capabilitiesLowLatencyLabel}: ${if (report.lowLatencySupported) "Fast Path" else "Std"}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (report.lowLatencySupported) MaterialTheme.colorScheme.onTertiaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

private fun LazyListScope.equalizerSettingsItems(
    onOpenEqualizerSheet: () -> Unit,
    onRequestResetDsp: () -> Unit,
    strings: AppStrings
) {
    item(key = "sec_eq") { PixelSectionHeader(strings.settingsEqualizerTitle) }
    item(key = "open_eq") {
        val openEqInteraction = remember { MutableInteractionSource() }
        PixelGroupCard(shape = pixelGroupShape(0, 2)) {
            Text(strings.menuEqualizerSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(
                onClick = onOpenEqualizerSheet,
                interactionSource = openEqInteraction,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .expressivePressBounce(openEqInteraction, pressedScale = 1.04f)
                    .testTag("settings_open_eq_button")
            ) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.menuEqualizer, fontWeight = FontWeight.SemiBold)
            }
        }
    }
    item(key = "reset_dsp") {
        val resetDspInteraction = remember { MutableInteractionSource() }
        PixelGroupCard(shape = pixelGroupShape(1, 2)) {
            Text(strings.settingsResetDspSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(
                onClick = onRequestResetDsp,
                interactionSource = resetDspInteraction,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .expressivePressBounce(resetDspInteraction, pressedScale = 1.04f)
                    .testTag("settings_reset_dsp_button")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.settingsResetDspBtn)
            }
        }
    }
}

private fun LazyListScope.storageSettingsItems(
    storageMb: String,
    storageBreakdown: StorageBreakdown,
    actions: SystemSettingsActions,
    strings: AppStrings,
    onRequestClearCache: () -> Unit,
    onRequestClearCoverCache: () -> Unit,
    onRequestClearHistory: () -> Unit
) {
    item(key = "storage_hero") {
        val totalBytes = storageBreakdown.totalBytes.coerceAtLeast(1L).toFloat()
        val offlineFrac = (storageBreakdown.offlineAudioBytes / totalBytes).coerceIn(0f, 1f)
        val bundledFrac = (storageBreakdown.bundledAudioBytes / totalBytes).coerceIn(0f, 1f)
        val coverFrac = (storageBreakdown.coverCacheBytes / totalBytes).coerceIn(0f, 1f)
        val dbFrac = (storageBreakdown.databaseBytes / totalBytes).coerceIn(0f, 1f)

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(PolygonShape(ExpressivePolygons.Cookie8))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storage,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.storageTotalUsedLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = storageMb,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = "${storageBreakdown.offlineFileCount} ${strings.storageTracksCountLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // 4-Segment Proportional Storage Bar
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                ) {
                    if (offlineFrac > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(offlineFrac)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    if (bundledFrac > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(bundledFrac)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                    }
                    if (coverFrac > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(coverFrac)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.tertiary)
                        )
                    }
                    if (dbFrac > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(dbFrac)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outline)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StorageLegendRow(
                        color = MaterialTheme.colorScheme.primary,
                        label = strings.storageOfflineAudioLabel,
                        sizeText = formatSettingsBytes(storageBreakdown.offlineAudioBytes, strings.isEnglish)
                    )
                    StorageLegendRow(
                        color = MaterialTheme.colorScheme.secondary,
                        label = strings.storageBundledAudioLabel,
                        sizeText = formatSettingsBytes(storageBreakdown.bundledAudioBytes, strings.isEnglish)
                    )
                    StorageLegendRow(
                        color = MaterialTheme.colorScheme.tertiary,
                        label = strings.storageCoverCacheLabel,
                        sizeText = formatSettingsBytes(storageBreakdown.coverCacheBytes, strings.isEnglish)
                    )
                    StorageLegendRow(
                        color = MaterialTheme.colorScheme.outline,
                        label = strings.storageDatabaseLabel,
                        sizeText = formatSettingsBytes(storageBreakdown.databaseBytes, strings.isEnglish)
                    )
                }

                Text(
                    text = strings.settingsStorageSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FilledTonalButton(
                        onClick = onRequestClearCoverCache,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_clear_covers_button")
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.storageClearCoversBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onRequestClearCache,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_clear_offline_button")
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.clearCacheBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }

    item(key = "sec_backup") { PixelSectionHeader(strings.backupSectionTitle) }
    item(key = "clear_history") {
        PixelGroupCard(shape = pixelGroupShape(0, 2)) {
            SettingsOptionTitleRow(icon = Icons.Filled.History, title = strings.settingsClearHistoryTitle, subtitle = strings.settingsClearHistorySub)
            OutlinedButton(
                onClick = onRequestClearHistory,
                modifier = Modifier.fillMaxWidth().testTag("settings_clear_history_button")
            ) {
                Text(strings.settingsClearHistoryBtn)
            }
        }
    }
    item(key = "backup_export_import") {
        PixelGroupCard(shape = pixelGroupShape(1, 2)) {
            SettingsOptionTitleRow(icon = Icons.Filled.Upload, title = strings.backupSectionTitle, subtitle = strings.backupSub)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                FilledTonalButton(
                    onClick = actions.onExportBackup,
                    modifier = Modifier.weight(1f).testTag("settings_export_backup_button")
                ) {
                    Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.backupExportBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = actions.onImportBackup,
                    modifier = Modifier.weight(1f).testTag("settings_import_backup_button")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.backupImportBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun StorageLegendRow(
    color: Color,
    label: String,
    sizeText: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = sizeText,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatSettingsBytes(bytes: Long, isEnglish: Boolean): String {
    val kbUnit = if (isEnglish) "KB" else "КБ"
    val mbUnit = if (isEnglish) "MB" else "МБ"
    val gbUnit = if (isEnglish) "GB" else "ГБ"
    return when {
        bytes >= 1024L * 1024L * 1024L -> "%.2f %s".format(bytes / (1024f * 1024f * 1024f), gbUnit)
        bytes >= 1024L * 1024L -> "%.1f %s".format(bytes / (1024f * 1024f), mbUnit)
        bytes >= 1024L -> "%.0f %s".format(bytes / 1024f, kbUnit)
        else -> "0.0 $mbUnit"
    }
}

private fun LazyListScope.accountsSettingsItems(
    settings: VolnaSettingsState,
    authState: SpotifyAuthState,
    isSyncing: Boolean,
    actions: SystemSettingsActions,
    strings: AppStrings
) {
    item(key = "sec_spotify") { PixelSectionHeader(strings.settingsSpotifySection) }
    item(key = "spotify_account_card") {
        SpotifyAccountGroupCard(
            settings = settings,
            authState = authState,
            isSyncing = isSyncing,
            actions = actions,
            strings = strings
        )
    }
    item(key = "open_welcome_card") {
        PixelGroupCard(shape = pixelGroupShape(1, 2)) {
            SettingsOptionTitleRow(
                icon = Icons.Filled.AutoAwesome,
                title = strings.settingsOpenWelcomeBtn,
                subtitle = strings.settingsOpenWelcomeSub
            )
            FilledTonalButton(
                onClick = actions.onOpenWelcomeScreen,
                modifier = Modifier.fillMaxWidth().testTag("settings_open_welcome_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.settingsOpenWelcomeBtn)
            }
        }
    }
}

@Composable
private fun SpotifyAccountGroupCard(
    settings: VolnaSettingsState,
    authState: SpotifyAuthState,
    isSyncing: Boolean,
    actions: SystemSettingsActions,
    strings: AppStrings
) {
    var clientIdInput by remember(settings.customSpotifyClientId) {
        mutableStateOf(settings.customSpotifyClientId)
    }
    var showClientIdRequiredHint by remember { mutableStateOf(false) }

    PixelGroupCard(shape = pixelGroupShape(0, 2)) {
        if (authState.isConnected) {
            Text(
                text = "${authState.userDisplayName ?: "Spotify"} (${authState.userEmail ?: "OAuth PKCE"})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = actions.onSyncSpotify, enabled = !isSyncing, modifier = Modifier.weight(1f)) {
                    Text(if (isSyncing) strings.menuSpotifySyncing else strings.syncNowBtn)
                }
                OutlinedButton(onClick = actions.onDisconnectSpotify, modifier = Modifier.weight(1f)) {
                    Text(strings.disconnectBtn)
                }
            }
        } else {
            Text(
                text = if (authState.isClientIdConfigured) strings.spotifyPkceInfo else strings.spotifyNoClientIdInfo,
                style = MaterialTheme.typography.bodySmall,
                color = if (showClientIdRequiredHint && !authState.isClientIdConfigured) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Button(
                onClick = {
                    val typedId = clientIdInput.trim()
                    when {
                        authState.isClientIdConfigured -> actions.onConnectSpotify()
                        typedId.isNotBlank() -> actions.onSaveAndConnectSpotify(typedId)
                        else -> showClientIdRequiredHint = true
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("settings_spotify_login_button")
            ) {
                Text(strings.connectSpotifyBtn)
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

        SettingsOptionTitleRow(
            icon = Icons.Filled.Key,
            title = strings.settingsCustomClientIdTitle,
            subtitle = strings.settingsCustomClientIdSub
        )
        OutlinedTextField(
            value = clientIdInput,
            onValueChange = {
                clientIdInput = it
                if (it.isNotBlank()) showClientIdRequiredHint = false
            },
            label = { Text(strings.onboardingClientIdLabel) },
            placeholder = { Text(strings.onboardingClientIdHint) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("settings_custom_client_id_input")
        )
        Text(
            text = strings.onboardingRedirectHint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            FilledTonalButton(
                onClick = { actions.onSaveCustomSpotifyClientId(clientIdInput) },
                enabled = clientIdInput.trim() != settings.customSpotifyClientId,
                modifier = Modifier.weight(1f).testTag("settings_save_client_id_button")
            ) {
                Text(strings.onboardingSaveIdBtn)
            }
            if (settings.customSpotifyClientId.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        clientIdInput = ""
                        actions.onSaveCustomSpotifyClientId("")
                    },
                    modifier = Modifier.weight(1f).testTag("settings_clear_client_id_button")
                ) {
                    Text(strings.onboardingClearIdBtn)
                }
            }
        }
    }
}

private fun LazyListScope.aboutSettingsItems(strings: AppStrings) {
    item(key = "about_hero") {
        AboutHeroInteractiveCard(strings = strings)
    }

    item(key = "about_shapes_showcase") {
        AboutInteractiveShapesCard(strings = strings)
    }

    item(key = "sec_engine") { PixelSectionHeader(strings.aboutEngineTitle) }
    item(key = "about_engine_card") { AboutEngineCard(strings = strings) }
}

@Composable
private fun AboutHeroInteractiveCard(strings: AppStrings) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val morphCycle = remember {
        listOf(
            ExpressivePolygons.Cookie8,
            ExpressivePolygons.SoftWave8,
            ExpressivePolygons.Lotus10,
            ExpressivePolygons.Clover4,
            ExpressivePolygons.RippleBurst,
            ExpressivePolygons.SunnyBurst
        )
    }
    var morphIdx by remember { mutableIntStateOf(0) }
    val emblemShape = remember(morphIdx) {
        PolygonShape(morphCycle[morphIdx % morphCycle.size], rotationDegrees = 10f)
    }
    val spinAnim = remember { Animatable(0f) }
    LaunchedEffect(morphIdx) {
        if (morphIdx > 0) {
            spinAnim.animateTo(
                targetValue = spinAnim.value + 45f,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium)
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            ExpressiveLivingBackdropShapes(
                isAnimated = true,
                modifier = Modifier.matchParentSize()
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(62.dp)
                            .graphicsLayer { rotationZ = spinAnim.value }
                            .clip(emblemShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                morphIdx = (morphIdx + 1) % morphCycle.size
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Waves,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${strings.appName} v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    LiveAnimatedWaveBadge(badgeSize = 14.dp, isAnimated = true)
                                    Text(
                                        text = strings.versionBetaBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.settingsAboutTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = strings.settingsAboutSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutInteractiveShapesCard(strings: AppStrings) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val interactivePolygons = remember {
        listOf(
            ExpressivePolygons.SoftWave8,
            ExpressivePolygons.Lotus10,
            ExpressivePolygons.Cookie8,
            ExpressivePolygons.Clover4,
            ExpressivePolygons.SunnyBurst,
            ExpressivePolygons.RippleBurst,
            ExpressivePolygons.RibbonOval,
            ExpressivePolygons.SoftOctagon
        )
    }
    var activeTile by remember { mutableIntStateOf(0) }

    PixelGroupCard(shape = RoundedCornerShape(22.dp)) {
        SettingsOptionTitleRow(
            icon = Icons.Filled.AutoAwesome,
            title = strings.aboutInteractiveShapesHint
        )
        AnimatedMorphingShapeRibbon(
            isAnimated = true,
            itemSize = 28.dp,
            interactive = true
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            interactivePolygons.forEachIndexed { idx, polygon ->
                val isSelected = idx == activeTile
                val shape = remember(polygon) { PolygonShape(polygon, rotationDegrees = idx * 8f) }
                val tileScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.15f else 1f,
                    animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow),
                    label = "aboutShapeTileScale_$idx"
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = tileScale
                            scaleY = tileScale
                        }
                        .clip(shape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                        .clickable {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeTile = idx
                        }
                ) {
                    LiveAnimatedWaveBadge(
                        badgeSize = 20.dp,
                        isAnimated = isSelected,
                        waveColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                        secondaryWaveColor = if (isSelected) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.tertiary,
                        containerColor = Color.Transparent
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutEngineCard(strings: AppStrings) {
    val supportedFormats = remember { listOf("FLAC", "WAV", "ALAC", "OPUS", "OGG", "MP3", "AAC") }
    PixelGroupCard(shape = RoundedCornerShape(20.dp)) {
        Text(
            text = strings.aboutArchitectureTitle,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "${strings.versionEngineLabel} • v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
        Text(
            text = strings.aboutFormatsTitle,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            supportedFormats.forEach { fmt ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Text(
                        text = fmt,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

private fun pixelGroupShape(index: Int, count: Int): RoundedCornerShape {
    if (count <= 1) return RoundedCornerShape(20.dp)
    return when (index) {
        0 -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
        count - 1 -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
        else -> RoundedCornerShape(6.dp)
    }
}

@Composable
private fun PixelSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 6.dp, top = 14.dp, bottom = 5.dp)
    )
}

@Composable
private fun PixelGroupCard(
    shape: Shape,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = shape,
        color = containerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            content = content
        )
    }
}

@Composable
private fun PixelSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        thumbContent = {
            Icon(
                imageVector = if (checked) Icons.Filled.Check else Icons.Filled.Close,
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize)
            )
        },
        modifier = modifier
    )
}

@Composable
private fun PixelSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shape: Shape = RoundedCornerShape(20.dp),
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val rowInteraction = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onCheckedChange(!checked)
        },
        interactionSource = rowInteraction,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .expressivePressBounce(rowInteraction, pressedScale = 1.015f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            PixelSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
            )
        }
    }
}

@Composable
private fun PixelSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    shape: Shape,
    icon: ImageVector? = null,
    subtitle: String? = null,
    steps: Int = 0,
    testTag: String? = null
) {
    PixelGroupCard(shape = shape) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    if (!subtitle.isNullOrBlank()) {
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            ) {
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> PixelChoicePickerRow(
    title: String,
    selected: T,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    shape: Shape,
    icon: ImageVector? = null,
    subtitle: String? = null
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    var showSheet by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second ?: ""
    val rowInteraction = remember { MutableInteractionSource() }

    Surface(
        onClick = { showSheet = true },
        interactionSource = rowInteraction,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .expressivePressBounce(rowInteraction, pressedScale = 1.015f)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    if (!subtitle.isNullOrBlank()) {
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (selectedLabel.isNotBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = selectedLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                )
                options.forEachIndexed { idx, (value, label) ->
                    val isSelected = value == selected
                    Surface(
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(value)
                            showSheet = false
                        },
                        shape = pixelGroupShape(idx, options.size),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                            RadioButton(
                                selected = isSelected,
                                onClick = null
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsOptionTitleRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun formatFolderDisplayName(rawUri: String): String {
    val parsed = runCatching { rawUri.toUri() }.getOrNull()
    val seg = parsed?.lastPathSegment?.let { Uri.decode(it) }
    if (!seg.isNullOrBlank()) {
        return seg.substringAfterLast(':').ifBlank { seg }
    }
    return Uri.decode(rawUri).substringAfterLast('/').ifBlank { rawUri }
}
