package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.local.VolnaSettingsState
import com.example.data.model.SpotifyAuthState
import com.example.player.AudioCapabilitiesReport
import com.example.ui.components.ExpressiveShapeIconButton
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.TrackArtwork
import com.example.ui.components.expressivePressBounce
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.PolygonShape
import kotlin.math.roundToInt

@Immutable
data class MusicSettingsActions(
    val onToggleAutoScan: (Boolean) -> Unit,
    val onAddWatchedFolder: () -> Unit,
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
    val onToggleLibraryGridFolders: (Boolean) -> Unit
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
    val onClearSearchHistory: () -> Unit,
    val onExportBackup: () -> Unit,
    val onImportBackup: () -> Unit,
    val onConnectSpotify: () -> Unit,
    val onSyncSpotify: () -> Unit,
    val onDisconnectSpotify: () -> Unit,
    val onSaveCustomSpotifyClientId: (String) -> Unit = {},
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
    modifier: Modifier = Modifier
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

    val storageMb = remember(offlineStorageBytes, strings.isEnglish) {
        val unit = if (strings.isEnglish) "MB" else "МБ"
        "%.1f %s".format(offlineStorageBytes / (1024f * 1024f), unit)
    }

    val categories = remember(strings, authState, storageMb, audioCapabilities.outputDevices.size) {
        listOf(
            SettingsCategoryMeta(
                category = SettingsCategory.MUSIC,
                title = strings.settingsCatMusicTitle,
                subtitle = strings.settingsCatMusicSub,
                icon = Icons.Filled.LibraryMusic,
                polygon = ExpressivePolygons.Cookie8,
                badgeColor = Color(0xFF4A3F7A),
                iconTint = Color(0xFFD9C8FF),
                testTag = "settings_cat_music"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.PLAYBACK,
                title = strings.settingsCatPlaybackTitle,
                subtitle = strings.settingsCatPlaybackSub,
                icon = Icons.Filled.MusicNote,
                polygon = ExpressivePolygons.Clover4,
                badgeColor = Color(0xFF6B3E52),
                iconTint = Color(0xFFFFD6E8),
                testTag = "settings_cat_playback"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.APPEARANCE,
                title = strings.settingsCatAppearanceTitle,
                subtitle = strings.settingsCatAppearanceSub,
                icon = Icons.Filled.Palette,
                polygon = ExpressivePolygons.SoftBurst10,
                badgeColor = Color(0xFF2B526E),
                iconTint = Color(0xFFBCE6FF),
                testTag = "settings_cat_appearance"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.BEHAVIOR,
                title = strings.settingsCatBehaviorTitle,
                subtitle = strings.settingsCatBehaviorSub,
                icon = Icons.Filled.TouchApp,
                polygon = ExpressivePolygons.RoundedHexagon,
                badgeColor = Color(0xFF2E5B4E),
                iconTint = Color(0xFFBDF5E0),
                testTag = "settings_cat_behavior"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.EQUALIZER,
                title = strings.settingsCatEqTitle,
                subtitle = strings.settingsCatEqSub,
                icon = Icons.Filled.GraphicEq,
                polygon = ExpressivePolygons.Squircle,
                badgeColor = Color(0xFF694827),
                iconTint = Color(0xFFFFDFC0),
                testTag = "settings_cat_eq"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.CAPABILITIES,
                title = strings.settingsCatCapabilitiesTitle,
                subtitle = strings.settingsCatCapabilitiesSub,
                icon = Icons.Filled.Memory,
                polygon = ExpressivePolygons.GemDiamond,
                badgeColor = Color(0xFF3E4C78),
                iconTint = Color(0xFFCAD8FF),
                testTag = "settings_cat_capabilities"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.STORAGE,
                title = strings.settingsCatStorageTitle,
                subtitle = "${strings.settingsCatStorageSub} • $storageMb",
                icon = Icons.Filled.Storage,
                polygon = ExpressivePolygons.SoftCircle,
                badgeColor = Color(0xFF285566),
                iconTint = Color(0xFFB4ECFF),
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
                badgeColor = Color(0xFF24573D),
                iconTint = Color(0xFFBAFFD8),
                testTag = "settings_cat_accounts"
            ),
            SettingsCategoryMeta(
                category = SettingsCategory.ABOUT,
                title = strings.settingsCatAboutTitle,
                subtitle = strings.settingsCatAboutSub,
                icon = Icons.Filled.Info,
                polygon = ExpressivePolygons.Squircle,
                badgeColor = Color(0xFF474854),
                iconTint = Color(0xFFE0E2F0),
                testTag = "settings_cat_about"
            )
        )
    }

    var selectedCategoryId by rememberSaveable { mutableStateOf(SettingsCategory.MUSIC.id) }
    var compactOpenedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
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
                    size = 48.dp,
                    modifier = Modifier.testTag("settings_back_button")
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = activeCompactMeta?.title ?: strings.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .width(300.dp)
                            .fillMaxHeight()
                    ) {
                        items(categories, key = { it.category.id }) { meta ->
                            SettingsCategoryListRow(
                                meta = meta,
                                selected = meta.category.id == activeCat.category.id,
                                showChevron = false,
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
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(bottom = safeBottomOverlayPadding + 14.dp)
                    ) {
                        AnimatedContent(
                            targetState = activeCat.category,
                            transitionSpec = {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(140))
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
                                audioCapabilities = audioCapabilities,
                                actions = actions,
                                strings = strings,
                                bottomPadding = 24.dp
                            )
                        }
                    }
                }
            } else {
                AnimatedContent(
                    targetState = compactOpenedCategoryId,
                    transitionSpec = {
                        if (targetState != null) {
                            (slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(180)) { -it / 4 } + fadeOut(tween(150)))
                        } else {
                            (slideInHorizontally(tween(220)) { -it / 3 } + fadeIn(tween(200))) togetherWith
                                (slideOutHorizontally(tween(180)) { it / 3 } + fadeOut(tween(150)))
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
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(categories, key = { it.category.id }) { meta ->
                                SettingsCategoryListRow(
                                    meta = meta,
                                    selected = false,
                                    showChevron = true,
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
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val badgeShape = remember(meta.polygon) { PolygonShape(meta.polygon) }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.14f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .expressivePressBounce(interactionSource, pressedScale = 1.025f)
            .minimumInteractiveComponentSize()
            .testTag(meta.testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(badgeShape)
                    .background(meta.badgeColor)
            ) {
                Icon(
                    imageVector = meta.icon,
                    contentDescription = null,
                    tint = meta.iconTint,
                    modifier = Modifier.size(22.dp)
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
                    maxLines = 2,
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

@Composable
private fun SettingsDetailPane(
    category: SettingsCategory,
    meta: SettingsCategoryMeta,
    settings: VolnaSettingsState,
    authState: SpotifyAuthState,
    isSyncing: Boolean,
    isScanningFolders: Boolean,
    storageMb: String,
    audioCapabilities: AudioCapabilitiesReport,
    actions: SettingsActions,
    strings: AppStrings,
    bottomPadding: androidx.compose.ui.unit.Dp
) {
    val headerShape = remember(meta.polygon) { PolygonShape(meta.polygon) }
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = bottomPadding)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(headerShape)
                    .background(meta.badgeColor)
            ) {
                Icon(meta.icon, contentDescription = null, tint = meta.iconTint, modifier = Modifier.size(20.dp))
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

        when (category) {
            SettingsCategory.MUSIC -> MusicSettingsSection(
                settings = settings,
                isScanningFolders = isScanningFolders,
                actions = actions.music,
                strings = strings
            )
            SettingsCategory.APPEARANCE -> AppearanceSettingsSection(
                settings = settings,
                actions = actions.appearance,
                strings = strings
            )
            SettingsCategory.PLAYBACK -> PlaybackSettingsSection(
                settings = settings,
                actions = actions.playback,
                strings = strings
            )
            SettingsCategory.BEHAVIOR -> BehaviorSettingsSection(
                settings = settings,
                actions = actions.behavior,
                strings = strings
            )
            SettingsCategory.CAPABILITIES -> CapabilitiesSettingsSection(
                report = audioCapabilities,
                onRefresh = actions.system.onRefreshCapabilities,
                strings = strings
            )
            SettingsCategory.EQUALIZER -> EqualizerSettingsSection(
                onOpenEqualizerSheet = actions.system.onOpenEqualizerSheet,
                onResetDsp = actions.system.onResetDsp,
                strings = strings
            )
            SettingsCategory.STORAGE -> StorageSettingsSection(
                storageMb = storageMb,
                actions = actions.system,
                strings = strings
            )
            SettingsCategory.ACCOUNTS -> AccountsSettingsSection(
                settings = settings,
                authState = authState,
                isSyncing = isSyncing,
                actions = actions.system,
                strings = strings
            )
            SettingsCategory.ABOUT -> AboutSettingsSection(strings = strings)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MusicSettingsSection(
    settings: VolnaSettingsState,
    isScanningFolders: Boolean,
    actions: MusicSettingsActions,
    strings: AppStrings
) {
    val secUnit = if (strings.isEnglish) "s" else "с"
    val durationOptions = remember(secUnit) {
        listOf(5 to "5 $secUnit", 15 to "15 $secUnit", 30 to "30 $secUnit", 60 to "60 $secUnit")
    }
    val albumMinOptions = remember { listOf(1 to "1+", 2 to "2+", 3 to "3+", 5 to "5+") }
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

    SettingsSectionCard {
        SettingsCardHeader(icon = Icons.Filled.FolderOpen, title = strings.settingsSecScanning)
        SettingsSwitchRow(
            icon = Icons.Filled.Autorenew,
            title = strings.settingsAutoScanTitle,
            subtitle = strings.settingsAutoScanSub,
            checked = settings.autoScanEnabled,
            onCheckedChange = actions.onToggleAutoScan,
            testTag = "settings_autoscan_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.Lyrics,
            title = strings.settingsAutoScanLrcTitle,
            subtitle = strings.settingsAutoScanLrcSub,
            checked = settings.autoScanLrcEnabled,
            onCheckedChange = actions.onToggleAutoScanLrc,
            testTag = "settings_autoscan_lrc_switch"
        )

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
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                    ) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(displayPath, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        IconButton(onClick = { actions.onRemoveWatchedFolder(folderUri) }) {
                            Icon(Icons.Filled.Close, contentDescription = strings.deleteTrackMenu, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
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

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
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
    }

    SettingsSectionCard {
        SettingsCardHeader(
            icon = Icons.Filled.FolderOff,
            title = strings.settingsExcludedFoldersTitle,
            subtitle = strings.settingsExcludedFoldersSub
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
            val addBtnInteraction = remember { MutableInteractionSource() }
            FilledTonalButton(
                onClick = {
                    val clean = newHintText.trim()
                    if (clean.isNotBlank()) {
                        addSpinTick++
                        actions.onAddExcludedHint(clean)
                        newHintText = ""
                    }
                },
                interactionSource = addBtnInteraction,
                enabled = newHintText.isNotBlank(),
                modifier = Modifier
                    .height(52.dp)
                    .expressivePressBounce(addBtnInteraction, pressedScale = 1.07f)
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
                    val chipInteraction = remember { MutableInteractionSource() }
                    FilterChip(
                        selected = false,
                        interactionSource = chipInteraction,
                        onClick = {
                            addSpinTick++
                            actions.onAddExcludedHint(preset)
                        },
                        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(preset) },
                        modifier = Modifier.expressivePressBounce(chipInteraction, pressedScale = 1.05f)
                    )
                }
            }
        }
    }

    SettingsSectionCard {
        SettingsCardHeader(icon = Icons.Filled.Tune, title = strings.settingsSecFilters)
        SettingsSwitchRow(
            icon = Icons.Filled.Timer,
            title = strings.settingsHideShortTitle,
            subtitle = strings.settingsHideShortSub,
            checked = settings.hideShortTracksEnabled,
            onCheckedChange = actions.onToggleHideShortTracks,
            testTag = "settings_hide_short_switch"
        )
        AnimatedVisibility(visible = settings.hideShortTracksEnabled) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(strings.settingsMinDurationLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SettingsSegmentedOptions(
                    options = durationOptions,
                    selected = settings.minTrackDurationSec,
                    onSelect = actions.onSelectMinTrackDurationSec
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        SettingsOptionTitleRow(
            icon = Icons.Filled.Album,
            title = strings.settingsMinTracksAlbumTitle,
            subtitle = strings.settingsMinTracksAlbumSub
        )
        SettingsSegmentedOptions(
            options = albumMinOptions,
            selected = settings.minTracksPerAlbum,
            onSelect = actions.onSelectMinTracksPerAlbum
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(strings.settingsCoverCacheLimitTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(strings.settingsCoverCacheLimitSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("${settings.coverCacheLimitMb} MB", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = settings.coverCacheLimitMb.toFloat(),
            onValueChange = { actions.onSelectCoverCacheLimitMb(it.roundToInt()) },
            valueRange = 25f..300f,
            steps = 10,
            modifier = Modifier.testTag("settings_cover_cache_slider")
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        SettingsSwitchRow(
            icon = Icons.Filled.VisibilityOff,
            title = strings.settingsHideDemoTitle,
            subtitle = strings.settingsHideDemoSub,
            checked = settings.hideBundledDemoTracks,
            onCheckedChange = actions.onToggleHideBundledDemoTracks,
            testTag = "settings_hide_demo_switch"
        )
        OutlinedButton(
            onClick = actions.onPurgeBundledDemoTracks,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().testTag("settings_purge_demo_button")
        ) {
            Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.settingsPurgeDemoBtn)
        }
    }
}

@Composable
private fun AppearanceSettingsSection(
    settings: VolnaSettingsState,
    actions: AppearanceSettingsActions,
    strings: AppStrings
) {
    val themeOptions = remember(strings) {
        listOf("system" to strings.themeSystem, "dark" to strings.themeDark, "light" to strings.themeLight)
    }
    val langOptions = remember(strings) {
        listOf("ru" to strings.langRussian, "en" to strings.langEnglish, "system" to strings.langSystem)
    }
    val animOptions = remember(strings) {
        listOf("expressive" to strings.settingsAnimExpressive, "standard" to strings.settingsAnimStandard, "minimal" to strings.settingsAnimMinimal)
    }
    val navTransitionOptions = remember(strings) {
        listOf("slide" to strings.navTransitionSlide, "scale" to strings.navTransitionScale, "fade" to strings.navTransitionFade)
    }
    val paletteOptions = remember(strings) {
        listOf(
            "dynamic" to strings.paletteDynamic,
            "ocean" to strings.paletteOcean,
            "emerald" to strings.paletteEmerald,
            "sunset" to strings.paletteSunset,
            "violet" to strings.paletteViolet
        )
    }
    val widgetBgOptions = remember(strings) {
        listOf(
            "match_app" to strings.widgetMatchApp,
            "obsidian" to strings.widgetObsidian,
            "ocean" to strings.widgetOcean,
            "emerald" to strings.widgetEmerald,
            "frost" to strings.widgetFrost
        )
    }
    val artworkStyleOptions = remember(strings) {
        listOf(
            "rounded" to strings.coverStyleRounded,
            "vinyl" to strings.coverStyleVinyl,
            "circle" to strings.coverStyleCircle,
            "squircle" to strings.coverStyleSquircle
        )
    }
    val lyricsFontOptions = remember(strings) {
        listOf(
            0.88f to strings.settingsLyricsFontSmall,
            1.0f to strings.settingsLyricsFontNormal,
            1.18f to strings.settingsLyricsFontLarge
        )
    }
    val collageOptions = remember(strings) {
        listOf(
            "cosmic_swirl" to strings.collageCosmicSwirl,
            "vinyl_stack" to strings.collageVinylStack,
            "wave_mosaic" to strings.collageWaveMosaic,
            "bento_grid" to strings.collageBentoGrid
        )
    }
    val navStyleOptions = remember(strings) {
        listOf("pill" to strings.settingsNavBarStylePill, "default" to strings.settingsNavBarStyleDefault)
    }
    val startTabOptions = remember(strings) {
        listOf("home" to strings.navHome, "search" to strings.navSearch, "library" to strings.navLibrary)
    }

    // Card 1: Theme, Colors & Language
    SettingsSectionCard {
        SettingsCardHeader(icon = Icons.Filled.Palette, title = strings.settingsSecTheme)
        SettingsOptionTitleRow(icon = Icons.Filled.DarkMode, title = strings.settingsThemeTitle)
        SettingsSegmentedOptions(options = themeOptions, selected = settings.darkThemePref, onSelect = actions.onSelectTheme)
        SettingsSwitchRow(
            icon = Icons.Filled.ColorLens,
            title = strings.settingsDynamicColorTitle,
            subtitle = strings.settingsDynamicColorSub,
            checked = settings.dynamicColorPref,
            onCheckedChange = actions.onToggleDynamicColor
        )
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
        SettingsOptionTitleRow(icon = Icons.Filled.Translate, title = strings.settingsLanguageTitle)
        SettingsSegmentedOptions(options = langOptions, selected = settings.languagePref, onSelect = actions.onSelectLanguage)
    }

    // Card 2: Navigation & Interface Layout
    SettingsSectionCard {
        SettingsCardHeader(icon = Icons.Filled.Dashboard, title = strings.settingsSecNavigation)
        SettingsOptionTitleRow(icon = Icons.Filled.RoundedCorner, title = strings.settingsNavBarStyleTitle)
        NavBarMiniPreview(
            style = settings.navBarStyle,
            compact = settings.navBarCompact,
            cornerRadiusDp = settings.navBarCornerRadiusDp,
            blurEnabled = settings.blurEnabled,
            glassOpacity = settings.glassOpacity,
            strings = strings
        )
        SettingsSegmentedOptions(options = navStyleOptions, selected = settings.navBarStyle, onSelect = actions.onSelectNavBarStyle)

        SettingsSwitchRow(
            icon = Icons.Filled.Compress,
            title = strings.settingsNavBarCompactTitle,
            subtitle = strings.settingsNavBarCompactSub,
            checked = settings.navBarCompact,
            onCheckedChange = actions.onToggleNavBarCompact
        )

        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(strings.settingsNavBarRadiusTitle, style = MaterialTheme.typography.labelLarge)
            Text("${settings.navBarCornerRadiusDp.roundToInt()} dp", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = settings.navBarCornerRadiusDp,
            onValueChange = actions.onNavBarCornerRadiusChange,
            valueRange = 12f..34f
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        SettingsOptionTitleRow(
            icon = Icons.Filled.SwapHoriz,
            title = strings.settingsNavTransitionTitle,
            subtitle = strings.settingsNavTransitionSub
        )
        SettingsSegmentedOptions(
            options = navTransitionOptions,
            selected = settings.navTransitionStyle,
            onSelect = actions.onSelectNavTransitionStyle
        )

        SettingsOptionTitleRow(icon = Icons.Filled.Animation, title = strings.settingsAnimationsTitle)
        SettingsSegmentedOptions(options = animOptions, selected = settings.animationsLevel, onSelect = actions.onSelectAnimationsLevel)

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        SettingsOptionTitleRow(icon = Icons.Filled.Home, title = strings.settingsDefaultStartTabTitle)
        SettingsSegmentedOptions(options = startTabOptions, selected = settings.defaultStartTab, onSelect = actions.onSelectDefaultStartTab)

        SettingsSwitchRow(
            icon = Icons.Filled.GridView,
            title = strings.settingsLibraryGridFoldersTitle,
            subtitle = strings.settingsLibraryGridFoldersSub,
            checked = settings.libraryGridFolders,
            onCheckedChange = actions.onToggleLibraryGridFolders
        )
        SettingsSwitchRow(
            icon = Icons.Filled.RoundedCorner,
            title = strings.settingsSmoothCornersTitle,
            subtitle = strings.settingsSmoothCornersSub,
            checked = settings.smoothCornersEnabled,
            onCheckedChange = actions.onToggleSmoothCorners
        )
        SettingsSwitchRow(
            icon = Icons.Filled.SwapVert,
            title = strings.settingsShowScrollbarTitle,
            subtitle = strings.settingsShowScrollbarSub,
            checked = settings.showScrollbar,
            onCheckedChange = actions.onToggleShowScrollbar
        )
    }

    // Card 3: Collage & Player Artwork
    SettingsSectionCard {
        SettingsCardHeader(icon = Icons.Filled.PhotoSizeSelectLarge, title = strings.settingsSecCollage)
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
        SettingsSwitchRow(
            icon = Icons.Filled.AutoAwesome,
            title = strings.settingsAutoSwitchCollageTitle,
            subtitle = strings.settingsAutoSwitchCollageSub,
            checked = settings.autoSwitchCollage,
            onCheckedChange = actions.onToggleAutoSwitchCollage
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        SettingsOptionTitleRow(
            icon = Icons.Filled.Album,
            title = strings.settingsCoverStyleTitle,
            subtitle = strings.settingsCoverStyleSub
        )
        SettingsSegmentedOptions(
            options = artworkStyleOptions,
            selected = settings.playerArtworkStyle,
            onSelect = actions.onSelectPlayerArtworkStyle
        )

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

    // Card 4: Glass Blur, Mini-Player & Lyrics
    SettingsSectionCard {
        SettingsCardHeader(icon = Icons.Filled.BlurOn, title = strings.settingsSecGlassLyrics)
        SettingsSwitchRow(
            icon = Icons.Filled.BlurOn,
            title = strings.settingsBlurEnabledTitle,
            subtitle = strings.settingsBlurEnabledSub,
            checked = settings.blurEnabled,
            onCheckedChange = actions.onToggleBlurEnabled,
            testTag = "settings_blur_switch"
        )
        AnimatedVisibility(visible = settings.blurEnabled) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(strings.settingsBlurIntensity, style = MaterialTheme.typography.labelMedium)
                    Text("${settings.blurRadiusDp.roundToInt()} dp", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = settings.blurRadiusDp,
                    onValueChange = actions.onBlurRadiusChange,
                    valueRange = 8f..48f,
                    modifier = Modifier.testTag("settings_blur_slider")
                )
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.settingsGlassOpacityTitle, style = MaterialTheme.typography.labelMedium)
                        Text(strings.settingsGlassOpacitySub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${(settings.glassOpacity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = settings.glassOpacity,
                    onValueChange = actions.onGlassOpacityChange,
                    valueRange = 0.45f..0.95f,
                    modifier = Modifier.testTag("settings_glass_opacity_slider")
                )
            }
        }
        SettingsSwitchRow(
            icon = Icons.Filled.LinearScale,
            title = strings.settingsMiniProgressTitle,
            subtitle = strings.settingsMiniProgressSub,
            checked = settings.showMiniPlayerProgress,
            onCheckedChange = actions.onToggleShowMiniPlayerProgress,
            testTag = "settings_mini_progress_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.AutoAwesome,
            title = strings.miniLuminousGlowTitle,
            subtitle = strings.miniLuminousGlowSub,
            checked = settings.miniPlayerLuminousGlow,
            onCheckedChange = actions.onToggleMiniLuminousGlow,
            testTag = "settings_mini_glow_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.ColorLens,
            title = strings.adaptivePaletteTitle,
            subtitle = strings.adaptivePaletteSub,
            checked = settings.adaptivePaletteEnabled,
            onCheckedChange = actions.onToggleAdaptivePalette,
            testTag = "settings_adaptive_palette_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.Layers,
            title = strings.settingsFrostedPlayerTitle,
            subtitle = strings.settingsFrostedPlayerSub,
            checked = settings.frostedPlayerBackdrop,
            onCheckedChange = actions.onToggleFrostedPlayerBackdrop,
            testTag = "settings_frosted_player_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.HighQuality,
            title = strings.settingsPlayerFileInfoTitle,
            subtitle = strings.settingsPlayerFileInfoSub,
            checked = settings.showPlayerFileInfo,
            onCheckedChange = actions.onToggleShowPlayerFileInfo
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        SettingsOptionTitleRow(icon = Icons.Filled.FormatSize, title = strings.settingsLyricsFontTitle)
        val closestScale = remember(settings.lyricsFontSizeScale, lyricsFontOptions) {
            lyricsFontOptions.minByOrNull { kotlin.math.abs(it.first - settings.lyricsFontSizeScale) }?.first ?: 1.0f
        }
        SettingsSegmentedOptions(
            options = lyricsFontOptions,
            selected = closestScale,
            onSelect = actions.onSelectLyricsFontSizeScale
        )
        LyricsFontMiniPreview(
            fontScale = closestScale,
            centered = settings.lyricsCentered,
            strings = strings
        )
        SettingsSwitchRow(
            icon = Icons.Filled.FormatAlignCenter,
            title = strings.settingsLyricsCenteredTitle,
            subtitle = strings.settingsLyricsCenteredSub,
            checked = settings.lyricsCentered,
            onCheckedChange = actions.onToggleLyricsCentered
        )
        SettingsSwitchRow(
            icon = Icons.Filled.Lyrics,
            title = strings.lyricsImmersiveTitle,
            subtitle = strings.lyricsImmersiveSub,
            checked = settings.immersiveLyricsMode,
            onCheckedChange = actions.onToggleImmersiveLyricsMode
        )
    }

    // Card 5: Home Screen Widget
    SettingsSectionCard {
        SettingsCardHeader(
            icon = Icons.Filled.Widgets,
            title = strings.settingsWidgetAppearanceTitle,
            subtitle = strings.settingsWidgetAppearanceSub
        )
        WidgetMiniPreviewCard(
            bgPreset = settings.widgetBgPreset,
            opacity = settings.widgetOpacity,
            accentPreset = settings.accentPalettePreset,
            strings = strings
        )
        SettingsSegmentedOptions(
            options = widgetBgOptions,
            selected = settings.widgetBgPreset,
            onSelect = actions.onSelectWidgetBgPreset
        )
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(strings.settingsWidgetOpacityLabel, style = MaterialTheme.typography.labelLarge)
            Text("${(settings.widgetOpacity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = settings.widgetOpacity,
            onValueChange = actions.onWidgetOpacityChange,
            valueRange = 0.60f..1.0f,
            modifier = Modifier.testTag("settings_widget_opacity_slider")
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
            val containerAlpha = if (blurEnabled) glassOpacity.coerceIn(0.45f, 0.90f) else 0.94f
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

@Composable
private fun PlaybackSettingsSection(
    settings: VolnaSettingsState,
    actions: PlaybackSettingsActions,
    strings: AppStrings
) {
    val context = LocalContext.current
    val secUnit = if (strings.isEnglish) "s" else "с"
    val qualityOptions = remember(strings) {
        listOf("auto" to strings.qualityAuto, "normal" to strings.qualityNormal, "high" to strings.qualityHigh, "lossless" to strings.qualityLossless)
    }
    val crossfadeOptions = remember(strings, secUnit) {
        listOf(0 to strings.crossfadeOff, 2 to "2 $secUnit", 4 to "4 $secUnit", 6 to "6 $secUnit", 8 to "8 $secUnit")
    }
    val crossfadeCurveOptions = remember(strings) {
        listOf(
            "s_curve" to strings.crossfadeCurveSCurve,
            "linear" to strings.crossfadeCurveLinear,
            "log" to strings.crossfadeCurveLog
        )
    }
    val skipStepOptions = remember(secUnit) {
        listOf(5 to "5 $secUnit", 10 to "10 $secUnit", 15 to "15 $secUnit", 30 to "30 $secUnit")
    }
    val speedOptions = remember {
        listOf(0.75f to "0.75x", 1.0f to "1.0x", 1.25f to "1.25x", 1.5f to "1.5x", 2.0f to "2.0x")
    }

    // Card 1: Audio Stream & Timing
    SettingsSectionCard {
        SettingsCardHeader(icon = Icons.Filled.HighQuality, title = strings.settingsSecPlaybackAudio)
        SettingsOptionTitleRow(icon = Icons.Filled.HighQuality, title = strings.settingsAudioQuality)
        SettingsSegmentedOptions(options = qualityOptions, selected = settings.audioQuality, onSelect = actions.onSelectAudioQuality)

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        SettingsOptionTitleRow(
            icon = Icons.Filled.GraphicEq,
            title = strings.settingsCrossfadeTitle,
            subtitle = strings.settingsCrossfadeSub
        )
        SettingsSegmentedOptions(options = crossfadeOptions, selected = settings.crossfadeSec, onSelect = actions.onSelectCrossfadeSec)
        Text(strings.settingsCrossfadeCurveTitle, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
        SettingsSegmentedOptions(
            options = crossfadeCurveOptions,
            selected = settings.crossfadeCurve,
            onSelect = actions.onSelectCrossfadeCurve
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        SettingsOptionTitleRow(icon = Icons.Filled.FastForward, title = strings.skipStepTitle)
        SettingsSegmentedOptions(options = skipStepOptions, selected = settings.skipStepSec, onSelect = actions.onSelectSkipStepSec)

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        SettingsOptionTitleRow(icon = Icons.Filled.Speed, title = strings.settingsDefaultSpeedTitle)
        val closestSpeed = remember(settings.defaultPlaybackSpeed, speedOptions) {
            speedOptions.minByOrNull { kotlin.math.abs(it.first - settings.defaultPlaybackSpeed) }?.first ?: 1.0f
        }
        SettingsSegmentedOptions(
            options = speedOptions,
            selected = closestSpeed,
            onSelect = actions.onSelectDefaultPlaybackSpeed
        )
    }

    // Card 2: Queue, Sleep & Background Continuity
    SettingsSectionCard {
        SettingsCardHeader(icon = Icons.AutoMirrored.Filled.QueueMusic, title = strings.settingsSecPlaybackQueue)
        SettingsSwitchRow(
            icon = Icons.Filled.Shuffle,
            title = strings.settingsPersistShuffleTitle,
            subtitle = strings.settingsPersistShuffleSub,
            checked = settings.persistShuffleEnabled,
            onCheckedChange = actions.onTogglePersistShuffle
        )
        SettingsSwitchRow(
            icon = Icons.Filled.History,
            title = strings.settingsQueueHistoryTitle,
            subtitle = strings.settingsQueueHistorySub,
            checked = settings.showQueueHistory,
            onCheckedChange = actions.onToggleShowQueueHistory
        )
        SettingsSwitchRow(
            icon = Icons.Filled.Bedtime,
            title = strings.sleepTimerFadeOutTitle,
            subtitle = strings.sleepTimerFadeOutSub,
            checked = settings.sleepTimerFadeOut,
            onCheckedChange = actions.onToggleSleepTimerFadeOut
        )
        SettingsSwitchRow(
            icon = Icons.Filled.PlayCircle,
            title = strings.settingsKeepPlayingTaskTitle,
            subtitle = strings.settingsKeepPlayingTaskSub,
            checked = settings.keepPlayingOnTaskRemove,
            onCheckedChange = actions.onToggleKeepPlayingOnTaskRemove,
            testTag = "settings_keep_playing_task_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.Headphones,
            title = strings.settingsResumeBtReconnectTitle,
            subtitle = strings.settingsResumeBtReconnectSub,
            checked = settings.resumeOnHeadphonesReconnect,
            onCheckedChange = actions.onToggleResumeOnHeadphonesReconnect
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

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

    // Card 3: Audio Processing & Offline Mode
    SettingsSectionCard {
        SettingsCardHeader(icon = Icons.Filled.Tune, title = strings.settingsSecPlaybackDsp)
        SettingsSwitchRow(
            icon = Icons.Filled.GraphicEq,
            title = strings.skipSilenceTitle,
            subtitle = strings.skipSilenceSub,
            checked = settings.skipSilenceEnabled,
            onCheckedChange = actions.onToggleSkipSilence,
            testTag = "settings_skip_silence_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.Equalizer,
            title = strings.normalizeVolumeTitle,
            subtitle = strings.normalizeVolumeSub,
            checked = settings.normalizeVolumeEnabled,
            onCheckedChange = actions.onToggleNormalizeVolume,
            testTag = "settings_normalize_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.CloudOff,
            title = strings.settingsOfflineOnlyTitle,
            subtitle = strings.settingsOfflineOnlySub,
            checked = settings.offlineOnlyMode,
            onCheckedChange = actions.onToggleOfflineOnly,
            testTag = "settings_offline_only_switch"
        )
    }
}

@Composable
private fun BehaviorSettingsSection(
    settings: VolnaSettingsState,
    actions: BehaviorSettingsActions,
    strings: AppStrings
) {
    SettingsSectionCard {
        SettingsCardHeader(icon = Icons.Filled.TouchApp, title = strings.settingsSecBehaviorControls)
        SettingsSwitchRow(
            icon = Icons.Filled.TouchApp,
            title = strings.settingsMiniGesturesTitle,
            subtitle = strings.settingsMiniGesturesSub,
            checked = settings.miniPlayerGesturesEnabled,
            onCheckedChange = actions.onToggleMiniPlayerGestures,
            testTag = "settings_mini_gestures_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.Swipe,
            title = strings.settingsSwipeCoverSkipTitle,
            subtitle = strings.settingsSwipeCoverSkipSub,
            checked = settings.swipeCoverToSkipEnabled,
            onCheckedChange = actions.onToggleSwipeCoverToSkip,
            testTag = "settings_swipe_cover_skip_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.Vibration,
            title = strings.settingsShakeToSkipTitle,
            subtitle = strings.settingsShakeToSkipSub,
            checked = settings.shakeToSkipEnabled,
            onCheckedChange = actions.onToggleShakeToSkip,
            testTag = "settings_shake_skip_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.LightMode,
            title = strings.settingsKeepScreenOnTitle,
            subtitle = strings.settingsKeepScreenOnSub,
            checked = settings.keepScreenOnInPlayer,
            onCheckedChange = actions.onToggleKeepScreenOn,
            testTag = "settings_keep_screen_on_switch"
        )
        SettingsSwitchRow(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            title = strings.settingsBackGestureFoldersTitle,
            subtitle = strings.settingsBackGestureFoldersSub,
            checked = settings.backGestureNavigatesFolders,
            onCheckedChange = actions.onToggleBackGestureFolders
        )
        SettingsSwitchRow(
            icon = Icons.Filled.TouchApp,
            title = strings.settingsTapBgDismissTitle,
            subtitle = strings.settingsTapBgDismissSub,
            checked = settings.tapBackgroundDismissesPlayer,
            onCheckedChange = actions.onToggleTapBgDismissPlayer
        )
        SettingsSwitchRow(
            icon = Icons.Filled.Vibration,
            title = strings.settingsHapticsTitle,
            subtitle = strings.settingsHapticsSub,
            checked = settings.hapticsEnabled,
            onCheckedChange = actions.onToggleHaptics,
            testTag = "settings_haptics_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.BluetoothAudio,
            title = strings.autoPlayBtTitle,
            subtitle = strings.autoPlayBtSub,
            checked = settings.autoPlayOnBluetooth,
            onCheckedChange = actions.onToggleAutoPlayBt,
            testTag = "settings_bt_autoplay_switch"
        )
        SettingsSwitchRow(
            icon = Icons.Filled.DirectionsCar,
            title = strings.drivingModeTitle,
            subtitle = strings.drivingModeSub,
            checked = settings.drivingModeEnabled,
            onCheckedChange = actions.onToggleDrivingMode,
            testTag = "settings_driving_mode_switch"
        )
    }
}

@Composable
private fun CapabilitiesSettingsSection(
    report: AudioCapabilitiesReport,
    onRefresh: () -> Unit,
    strings: AppStrings
) {
    SettingsSectionCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(report.androidVersionLabel.ifBlank { "Android Audio HAL" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = "Max DAC: ${report.maxReportedSampleRateHz} Hz • Low-Latency: ${if (report.lowLatencySupported) "Yes" else "Std"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(onClick = onRefresh, modifier = Modifier.testTag("settings_capabilities_refresh")) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.settingsCapabilitiesRefreshBtn)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.SpatialAudioOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text(
                text = "${strings.settingsCapabilitiesSpatial}: " + when {
                    report.spatializerEnabled -> "Active"
                    report.spatializerSupported -> "Supported"
                    else -> "Unavailable"
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    SettingsSectionCard {
        Text(strings.settingsCapabilitiesOutputs, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        report.outputDevices.forEach { dev ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Icon(
                        imageVector = if (dev.isWireless) Icons.Filled.BluetoothAudio else Icons.Filled.Speaker,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dev.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val ratesText = if (dev.sampleRatesHz.isEmpty()) "Auto" else dev.sampleRatesHz.joinToString(", ") { "${it / 1000f}kHz".replace(".0kHz", "kHz") }
                        Text("${dev.typeLabel} • $ratesText", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (dev.isHighResCapable) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Text("Hi-Res", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                    }
                }
            }
        }
    }

    SettingsSectionCard {
        Text(strings.settingsCapabilitiesCodecs, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        report.decoders.forEach { codec ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(codec.formatLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(codec.codecName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Surface(
                    shape = CircleShape,
                    color = if (codec.isHardwareAccelerated) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Text(
                        text = if (codec.isHardwareAccelerated) strings.settingsCapabilitiesHardware else strings.settingsCapabilitiesSoftware,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EqualizerSettingsSection(
    onOpenEqualizerSheet: () -> Unit,
    onResetDsp: () -> Unit,
    strings: AppStrings
) {
    SettingsSectionCard {
        Text(strings.settingsEqualizerTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(strings.menuEqualizerSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(
            onClick = onOpenEqualizerSheet,
            modifier = Modifier.fillMaxWidth().testTag("settings_open_eq_button")
        ) {
            Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.menuEqualizer)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        Text(strings.settingsResetDspSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedButton(
            onClick = onResetDsp,
            modifier = Modifier.fillMaxWidth().testTag("settings_reset_dsp_button")
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.settingsResetDspBtn)
        }
    }
}

@Composable
private fun StorageSettingsSection(
    storageMb: String,
    actions: SystemSettingsActions,
    strings: AppStrings
) {
    SettingsSectionCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${strings.settingsStorageTitle}: $storageMb", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(strings.settingsStorageSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(12.dp))
            FilledTonalButton(onClick = actions.onClearCache) {
                Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.clearCacheBtn)
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.settingsClearHistoryTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(strings.settingsClearHistorySub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(12.dp))
            OutlinedButton(
                onClick = actions.onClearSearchHistory,
                modifier = Modifier.testTag("settings_clear_history_button")
            ) {
                Text(strings.settingsClearHistoryBtn)
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        Text(strings.backupSectionTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(strings.backupSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

@Composable
private fun AccountsSettingsSection(
    settings: VolnaSettingsState,
    authState: SpotifyAuthState,
    isSyncing: Boolean,
    actions: SystemSettingsActions,
    strings: AppStrings
) {
    var clientIdInput by remember(settings.customSpotifyClientId) {
        mutableStateOf(settings.customSpotifyClientId)
    }

    SettingsSectionCard {
        SettingsCardHeader(icon = Icons.Filled.Person, title = strings.settingsSpotifySection)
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
        } else if (authState.isClientIdConfigured) {
            Text(strings.spotifyPkceInfo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(
                onClick = actions.onConnectSpotify,
                modifier = Modifier.fillMaxWidth().testTag("settings_spotify_login_button")
            ) {
                Text(strings.connectSpotifyBtn)
            }
        } else {
            Text(strings.spotifyNoClientIdInfo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        SettingsOptionTitleRow(
            icon = Icons.Filled.Key,
            title = strings.settingsCustomClientIdTitle,
            subtitle = strings.settingsCustomClientIdSub
        )
        OutlinedTextField(
            value = clientIdInput,
            onValueChange = { clientIdInput = it },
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

    SettingsSectionCard {
        SettingsCardHeader(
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

@Composable
private fun AboutSettingsSection(strings: AppStrings) {
    val emblemShape = remember { PolygonShape(ExpressivePolygons.Cookie8) }
    SettingsSectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .clip(emblemShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(Icons.Filled.Waves, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(strings.settingsAboutTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(strings.settingsAboutSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SettingsCardHeader(
    icon: ImageVector,
    title: String,
    subtitle: String? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

@Composable
private fun SettingsSectionCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.16f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    testTag: String? = null
) {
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
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> SettingsSegmentedOptions(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val interactionSource = remember { MutableInteractionSource() }
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                animationSpec = tween(180),
                label = "segContainer"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(180),
                label = "segContent"
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                },
                animationSpec = tween(180),
                label = "segBorder"
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = containerColor,
                contentColor = contentColor,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .height(40.dp)
                    .expressivePressBounce(interactionSource, pressedScale = 1.05f)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(value)
                        }
                    )
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 15.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
