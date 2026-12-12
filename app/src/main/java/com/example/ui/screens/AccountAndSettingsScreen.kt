package com.example.ui.screens

import android.net.Uri
import androidx.core.net.toUri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BluetoothAudio
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoSizeSelectLarge
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SpatialAudioOff
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.VolnaSettingsState
import com.example.data.model.SpotifyAuthState
import com.example.player.AudioEffectsState
import com.example.player.EqPreset
import com.example.ui.components.ExpressiveFilterGroup
import com.example.ui.components.ExpressiveShapeIconButton
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.TrackArtwork
import com.example.ui.components.expressivePressBounce
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountMenuSheet(
    authState: SpotifyAuthState,
    isSyncing: Boolean,
    offlineOnlyMode: Boolean,
    totalTracksCount: Int,
    likedCount: Int,
    offlineCount: Int,
    totalListeningMs: Long = 0L,
    totalPlays: Int = 0,
    topFormat: String = "FLAC",
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenInsights: () -> Unit = {},
    wrappedYear: Int = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
    onOpenWrapped: () -> Unit = {},
    onToggleOfflineOnly: (Boolean) -> Unit,
    onConnectSpotify: () -> Unit,
    onSyncSpotify: () -> Unit,
    onDisconnectSpotify: () -> Unit,
    onImportFiles: () -> Unit,
    onImportFolder: () -> Unit
) {
    val strings = rememberAppStrings()
    val formattedTime = remember(totalListeningMs, strings.isEnglish) {
        val totalMinutes = (totalListeningMs / 60_000L).toInt()
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        if (hours > 0) {
            if (strings.isEnglish) "${hours}h ${mins}m" else "${hours}ч ${mins}м"
        } else {
            "$totalMinutes ${strings.minUnitShort}"
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            // Profile Header Card (Spotify-style)
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        )
                                    )
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                        ) {
                            if (!authState.userAvatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = authState.userAvatarUrl,
                                    contentDescription = strings.accountMenuTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                val initial = authState.userDisplayName?.firstOrNull()?.uppercaseChar()
                                if (initial != null) {
                                    Text(
                                        text = initial.toString(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = strings.accountMenuTitle,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = authState.userDisplayName ?: strings.localAccountName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = authState.userEmail ?: strings.localAccountSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = CircleShape,
                                color = if (authState.isConnected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                }
                            ) {
                                Text(
                                    text = if (authState.isConnected) strings.spotifyConnectedBadge
                                    else if (offlineOnlyMode) strings.filterOffline
                                    else strings.filterLocal,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (authState.isConnected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AccountStatItem(label = strings.accountStatsTracks, value = totalTracksCount.toString())
                        AccountStatItem(label = strings.accountStatsLiked, value = likedCount.toString())
                        AccountStatItem(label = strings.accountStatsOffline, value = offlineCount.toString())
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AccountStatItem(label = strings.accountStatsPlays, value = totalPlays.toString())
                        AccountStatItem(label = strings.accountStatsTime, value = formattedTime)
                        AccountStatItem(label = strings.accountStatsFormat, value = topFormat)
                    }
                }
            }

            // Primary Navigation Menu Items (Spotify-style)
            AccountMenuRow(
                icon = Icons.Filled.Settings,
                title = strings.menuSettings,
                subtitle = strings.menuSettingsSub,
                iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                onClick = {
                    onDismiss()
                    onOpenSettings()
                },
                modifier = Modifier.testTag("account_menu_settings_row")
            )

            AccountMenuRow(
                icon = Icons.Filled.GraphicEq,
                title = strings.menuEqualizer,
                subtitle = strings.menuEqualizerSub,
                iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                onClick = {
                    onDismiss()
                    onOpenEqualizer()
                },
                modifier = Modifier.testTag("account_menu_eq_row")
            )

            AccountMenuRow(
                icon = Icons.Filled.AutoAwesome,
                title = "${strings.wrappedBannerTitle} $wrappedYear",
                subtitle = strings.wrappedBannerSubtitle,
                iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.primary,
                onClick = {
                    onDismiss()
                    onOpenWrapped()
                },
                modifier = Modifier.testTag("account_menu_wrapped_row")
            )

            AccountMenuRow(
                icon = Icons.Filled.AutoAwesome,
                title = "${strings.wrappedBannerTitle} $wrappedYear",
                subtitle = strings.wrappedBannerSubtitle,
                iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.primary,
                onClick = {
                    onDismiss()
                    onOpenWrapped()
                },
                modifier = Modifier.testTag("account_menu_wrapped_row")
            )

            AccountMenuRow(
                icon = Icons.Filled.BarChart,
                title = strings.statsInsightsTitle,
                subtitle = strings.statsOverviewSub,
                iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                onClick = {
                    onDismiss()
                    onOpenInsights()
                },
                modifier = Modifier.testTag("account_menu_insights_row")
            )

            // Offline-Only Switch inside Account Menu
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.menuOfflineMode,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.menuOfflineModeSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Switch(
                        checked = offlineOnlyMode,
                        onCheckedChange = onToggleOfflineOnly,
                        modifier = Modifier.testTag("account_menu_offline_switch")
                    )
                }
            }

            // Spotify Actions
            if (authState.isConnected) {
                AccountMenuRow(
                    icon = Icons.Filled.CloudSync,
                    title = if (isSyncing) strings.menuSpotifySyncing else strings.menuSpotifySync,
                    subtitle = authState.userEmail ?: "OAuth 2.0 PKCE",
                    iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.primary,
                    onClick = onSyncSpotify
                )
                OutlinedButton(
                    onClick = onDisconnectSpotify,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.menuSpotifyDisconnect)
                }
            } else {
                AccountMenuRow(
                    icon = Icons.Filled.CloudDone,
                    title = strings.menuSpotifyConnect,
                    subtitle = if (authState.isClientIdConfigured) "OAuth 2.0 PKCE" else "Secrets: SPOTIFY_CLIENT_ID",
                    iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.primary,
                    onClick = {
                        if (authState.isClientIdConfigured) {
                            onConnectSpotify()
                        } else {
                            onDismiss()
                            onOpenSettings()
                        }
                    }
                )
            }

            // Quick Local Library Imports
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = {
                        onDismiss()
                        onImportFiles()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.actionFiles, maxLines = 1)
                }
                FilledTonalButton(
                    onClick = {
                        onDismiss()
                        onImportFolder()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.actionFolder, maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun AccountStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconContainerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .fillMaxWidth()
            .expressivePressBounce(interactionSource, pressedScale = 0.97f)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconContainerColor)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SettingsScreen(
    settings: VolnaSettingsState,
    eqState: AudioEffectsState,
    authState: SpotifyAuthState,
    isSyncing: Boolean,
    isScanningFolders: Boolean,
    offlineStorageBytes: Long,
    playbackSpeed: Float,
    onBack: () -> Unit,
    onToggleEqEnabled: (Boolean) -> Unit,
    onSelectEqPreset: (EqPreset) -> Unit,
    onEqBandChange: (Int, Int) -> Unit,
    onBassBoostChange: (Int) -> Unit,
    onToggleLoudness: (Boolean) -> Unit,
    onLoudnessGainChange: (Int) -> Unit,
    onToggleVirtualizer: (Boolean) -> Unit,
    onVirtualizerStrengthChange: (Int) -> Unit,
    onSelectAudioQuality: (String) -> Unit,
    onSelectCrossfadeSec: (Int) -> Unit,
    onSelectPlaybackSpeed: (Float) -> Unit,
    onCoverSizeChange: (Float) -> Unit,
    onToggleBlurEnabled: (Boolean) -> Unit,
    onBlurRadiusChange: (Float) -> Unit,
    onSelectAnimationsLevel: (String) -> Unit,
    onSelectTheme: (String) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleOfflineOnly: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onToggleAutoScan: (Boolean) -> Unit,
    onAddWatchedFolder: () -> Unit,
    onRescanFolders: () -> Unit,
    onRemoveWatchedFolder: (String) -> Unit,
    onToggleHideShortTracks: (Boolean) -> Unit,
    onSelectMinTrackDurationSec: (Int) -> Unit,
    onToggleHideBundledDemoTracks: (Boolean) -> Unit,
    onPurgeBundledDemoTracks: () -> Unit,
    onToggleMiniPlayerGestures: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onConnectSpotify: () -> Unit,
    onSyncSpotify: () -> Unit,
    onDisconnectSpotify: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleMiniLuminousGlow: (Boolean) -> Unit = {},
    onToggleAdaptivePalette: (Boolean) -> Unit = {},
    onSelectSkipStepSec: (Int) -> Unit = {},
    onToggleSkipSilence: (Boolean) -> Unit = {},
    onSelectAudioPitch: (Float) -> Unit = {},
    onToggleDrivingMode: (Boolean) -> Unit = {},
    onToggleAutoPlayBt: (Boolean) -> Unit = {},
    onStereoBalanceChange: (Float) -> Unit = {},
    onToggleMonoAudio: (Boolean) -> Unit = {},
    onToggleNormalizeVolume: (Boolean) -> Unit = {},
    onExportBackup: () -> Unit = {},
    onImportBackup: () -> Unit = {}
) {
    val strings = rememberAppStrings()
    val bottomOverlayPadding = LocalBottomOverlayPadding.current
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    BackHandler { onBack() }

    fun hapticTick() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    // Track which Pixel-style accordion category is currently expanded
    var expandedCategory by rememberSaveable { mutableStateOf<String?>("music") }
    fun toggleCategory(id: String) {
        hapticTick()
        expandedCategory = if (expandedCategory == id) null else id
    }

    val dbUnit = if (strings.isEnglish) "dB" else "дБ"
    val secUnit = if (strings.isEnglish) "s" else "с"
    val storageMb = remember(offlineStorageBytes, strings.isEnglish) {
        val unit = if (strings.isEnglish) "MB" else "МБ"
        "%.1f %s".format(offlineStorageBytes / (1024f * 1024f), unit)
    }

    val durationOptions = remember(secUnit) {
        listOf(
            5 to "5 $secUnit",
            15 to "15 $secUnit",
            30 to "30 $secUnit",
            60 to "60 $secUnit"
        )
    }
    val qualityOptions = remember(strings) {
        listOf(
            "auto" to strings.qualityAuto,
            "normal" to strings.qualityNormal,
            "high" to strings.qualityHigh,
            "lossless" to strings.qualityLossless
        )
    }
    val crossfadeOptions = remember(strings, secUnit) {
        listOf(
            0 to strings.crossfadeOff,
            2 to "2 $secUnit",
            4 to "4 $secUnit",
            6 to "6 $secUnit",
            8 to "8 $secUnit"
        )
    }
    val speedOptions = remember {
        listOf(
            0.85f to "0.85x",
            1.0f to "1.0x",
            1.25f to "1.25x",
            1.5f to "1.5x"
        )
    }
    val skipStepOptions = remember(secUnit) {
        listOf(
            5 to "5 $secUnit",
            10 to "10 $secUnit",
            15 to "15 $secUnit",
            30 to "30 $secUnit"
        )
    }
    val pitchOptions = remember {
        listOf(
            0.85f to "0.85x",
            1.0f to "1.0x",
            1.15f to "1.15x"
        )
    }
    val animOptions = remember(strings) {
        listOf(
            "expressive" to strings.settingsAnimExpressive,
            "standard" to strings.settingsAnimStandard,
            "minimal" to strings.settingsAnimMinimal
        )
    }
    val themeOptions = remember(strings) {
        listOf(
            "system" to strings.themeSystem,
            "dark" to strings.themeDark,
            "light" to strings.themeLight
        )
    }
    val langOptions = remember(strings) {
        listOf(
            "ru" to strings.langRussian,
            "en" to strings.langEnglish,
            "system" to strings.langSystem
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Top Header Bar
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
                onClick = onBack,
                size = 48.dp,
                modifier = Modifier.testTag("settings_back_button")
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = bottomOverlayPadding + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. MUSIC MANAGEMENT (Auto-Scan, Watched Folders, Short Audio Filter, Demo Tracks)
            item(key = "cat_music") {
                SettingsCategoryCard(
                    title = strings.settingsCatMusicTitle,
                    subtitle = strings.settingsCatMusicSub,
                    icon = Icons.Filled.LibraryMusic,
                    badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    badgeIconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    expanded = expandedCategory == "music",
                    onToggleExpand = { toggleCategory("music") },
                    testTag = "settings_cat_music"
                ) {
                    SettingsSwitchRow(
                        title = strings.settingsAutoScanTitle,
                        subtitle = strings.settingsAutoScanSub,
                        checked = settings.autoScanEnabled,
                        onCheckedChange = onToggleAutoScan,
                        testTag = "settings_autoscan_switch"
                    )

                    // Watched folders list + Add / Rescan actions
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (settings.watchedFolderUris.isEmpty()) {
                            Text(
                                text = strings.settingsWatchedFoldersEmpty,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            settings.watchedFolderUris.forEach { folderUri ->
                                val displayPath = remember(folderUri) {
                                    formatFolderDisplayName(folderUri)
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FolderOpen,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = displayPath,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { onRemoveWatchedFolder(folderUri) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = strings.deleteTrackMenu,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilledTonalButton(
                                onClick = onAddWatchedFolder,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_add_folder_button")
                            ) {
                                Icon(Icons.Filled.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.settingsAddFolderBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Button(
                                onClick = onRescanFolders,
                                enabled = !isScanningFolders && settings.watchedFolderUris.isNotEmpty(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_rescan_button")
                            ) {
                                if (isScanningFolders) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isScanningFolders) strings.settingsScanningNow else strings.settingsScanNowBtn,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    // Short Audio Clips Filter (2-15s SFX / chimes)
                    SettingsSwitchRow(
                        title = strings.settingsHideShortTitle,
                        subtitle = strings.settingsHideShortSub,
                        checked = settings.hideShortTracksEnabled,
                        onCheckedChange = onToggleHideShortTracks,
                        testTag = "settings_hide_short_switch"
                    )

                    AnimatedVisibility(visible = settings.hideShortTracksEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.settingsMinDurationLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ExpressiveFilterGroup(
                                options = durationOptions,
                                selected = settings.minTrackDurationSec,
                                onSelect = onSelectMinTrackDurationSec,
                                contentPadding = PaddingValues(horizontal = 0.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    // Built-in Demo Tracks Toggle + Purge
                    SettingsSwitchRow(
                        title = strings.settingsHideDemoTitle,
                        subtitle = strings.settingsHideDemoSub,
                        checked = settings.hideBundledDemoTracks,
                        onCheckedChange = onToggleHideBundledDemoTracks,
                        testTag = "settings_hide_demo_switch"
                    )

                    OutlinedButton(
                        onClick = onPurgeBundledDemoTracks,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_purge_demo_button")
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.settingsPurgeDemoBtn)
                    }
                }
            }

            // 2. APPEARANCE (Theme, Material You, Cover Size, Soft Blur, Animations, Language)
            item(key = "cat_appearance") {
                val previewSizeDp by animateDpAsState(
                    targetValue = (settings.playerCoverSizeDp * 0.38f).dp,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
                    label = "coverPreviewDp"
                )
                SettingsCategoryCard(
                    title = strings.settingsCatAppearanceTitle,
                    subtitle = strings.settingsCatAppearanceSub,
                    icon = Icons.Filled.Palette,
                    badgeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    badgeIconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    expanded = expandedCategory == "appearance",
                    onToggleExpand = { toggleCategory("appearance") },
                    testTag = "settings_cat_appearance"
                ) {
                    // Theme
                    Text(
                        text = strings.settingsThemeTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ExpressiveFilterGroup(
                        options = themeOptions,
                        selected = settings.darkThemePref,
                        onSelect = onSelectTheme,
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    )

                    SettingsSwitchRow(
                        title = strings.settingsDynamicColorTitle,
                        subtitle = strings.settingsDynamicColorSub,
                        checked = settings.dynamicColorPref,
                        onCheckedChange = onToggleDynamicColor
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    // Cover Size Slider + Live Preview
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.PhotoSizeSelectLarge,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.settingsCoverSizeTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${strings.settingsCoverSizeSub} (${settings.playerCoverSizeDp.roundToInt()} dp)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(104.dp)
                        ) {
                            TrackArtwork(
                                artworkResName = "img_cover_midnight_1796959185385",
                                artworkUrl = null,
                                contentDescription = strings.settingsCoverSizeTitle,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .size(previewSizeDp)
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                        RoundedCornerShape(16.dp)
                                    )
                            )
                        }
                    }

                    Slider(
                        value = settings.playerCoverSizeDp,
                        onValueChange = onCoverSizeChange,
                        valueRange = 180f..320f,
                        modifier = Modifier.testTag("settings_cover_size_slider")
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            196f to strings.settingsCoverCompact,
                            264f to strings.settingsCoverMedium,
                            304f to strings.settingsCoverLarge
                        ).forEach { (presetDp, label) ->
                            FilterChip(
                                selected = kotlin.math.abs(settings.playerCoverSizeDp - presetDp) < 10f,
                                onClick = { onCoverSizeChange(presetDp) },
                                label = { Text(label) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    // Soft Blur in Full Player
                    SettingsSwitchRow(
                        icon = Icons.Filled.BlurOn,
                        title = strings.settingsBlurEnabledTitle,
                        subtitle = strings.settingsBlurEnabledSub,
                        checked = settings.blurEnabled,
                        onCheckedChange = onToggleBlurEnabled,
                        testTag = "settings_blur_switch"
                    )

                    AnimatedVisibility(visible = settings.blurEnabled) {
                        Column {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = strings.settingsBlurIntensity, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "${settings.blurRadiusDp.roundToInt()} dp",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = settings.blurRadiusDp,
                                onValueChange = onBlurRadiusChange,
                                valueRange = 8f..48f,
                                modifier = Modifier.testTag("settings_blur_slider")
                            )
                        }
                    }

                    SettingsSwitchRow(
                        title = strings.miniLuminousGlowTitle,
                        subtitle = strings.miniLuminousGlowSub,
                        checked = settings.miniPlayerLuminousGlow,
                        onCheckedChange = onToggleMiniLuminousGlow,
                        testTag = "settings_mini_glow_switch"
                    )

                    SettingsSwitchRow(
                        title = strings.adaptivePaletteTitle,
                        subtitle = strings.adaptivePaletteSub,
                        checked = settings.adaptivePaletteEnabled,
                        onCheckedChange = onToggleAdaptivePalette,
                        testTag = "settings_adaptive_palette_switch"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    // Animations Level
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Animation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.settingsAnimationsTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    ExpressiveFilterGroup(
                        options = animOptions,
                        selected = settings.animationsLevel,
                        onSelect = onSelectAnimationsLevel,
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    // Language
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.settingsLanguageTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    ExpressiveFilterGroup(
                        options = langOptions,
                        selected = settings.languagePref,
                        onSelect = onSelectLanguage,
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    )
                }
            }

            // 3. PLAYBACK (Audio Quality, Crossfade, Speed, Offline-Only)
            item(key = "cat_playback") {
                SettingsCategoryCard(
                    title = strings.settingsCatPlaybackTitle,
                    subtitle = strings.settingsCatPlaybackSub,
                    icon = Icons.Filled.MusicNote,
                    badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    badgeIconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    expanded = expandedCategory == "playback",
                    onToggleExpand = { toggleCategory("playback") },
                    testTag = "settings_cat_playback"
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.HighQuality,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.settingsAudioQuality,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    ExpressiveFilterGroup(
                        options = qualityOptions,
                        selected = settings.audioQuality,
                        onSelect = onSelectAudioQuality,
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.SwapHoriz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.settingsCrossfadeTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.settingsCrossfadeSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ExpressiveFilterGroup(
                        options = crossfadeOptions,
                        selected = settings.crossfadeSec,
                        onSelect = onSelectCrossfadeSec,
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Speed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.settingsDefaultSpeed,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    ExpressiveFilterGroup(
                        options = speedOptions,
                        selected = playbackSpeed,
                        onSelect = onSelectPlaybackSpeed,
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.FastForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.skipStepTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    ExpressiveFilterGroup(
                        options = skipStepOptions,
                        selected = settings.skipStepSec,
                        onSelect = onSelectSkipStepSec,
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.audioPitchTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    ExpressiveFilterGroup(
                        options = pitchOptions,
                        selected = settings.audioPitch,
                        onSelect = onSelectAudioPitch,
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    )

                    SettingsSwitchRow(
                        title = strings.skipSilenceTitle,
                        subtitle = strings.skipSilenceSub,
                        checked = settings.skipSilenceEnabled,
                        onCheckedChange = onToggleSkipSilence,
                        testTag = "settings_skip_silence_switch"
                    )

                    SettingsSwitchRow(
                        icon = Icons.Filled.DirectionsCar,
                        title = strings.drivingModeTitle,
                        subtitle = strings.drivingModeSub,
                        checked = settings.drivingModeEnabled,
                        onCheckedChange = onToggleDrivingMode,
                        testTag = "settings_driving_mode_switch"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    SettingsSwitchRow(
                        icon = Icons.Filled.CloudOff,
                        title = strings.settingsOfflineOnlyTitle,
                        subtitle = strings.settingsOfflineOnlySub,
                        checked = settings.offlineOnlyMode,
                        onCheckedChange = onToggleOfflineOnly,
                        testTag = "settings_offline_only_switch"
                    )
                }
            }

            // 4. BEHAVIOR (Mini-player Gestures & Haptic Feedback)
            item(key = "cat_behavior") {
                SettingsCategoryCard(
                    title = strings.settingsCatBehaviorTitle,
                    subtitle = strings.settingsCatBehaviorSub,
                    icon = Icons.Filled.TouchApp,
                    badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    badgeIconTint = MaterialTheme.colorScheme.primary,
                    expanded = expandedCategory == "behavior",
                    onToggleExpand = { toggleCategory("behavior") },
                    testTag = "settings_cat_behavior"
                ) {
                    SettingsSwitchRow(
                        title = strings.settingsMiniGesturesTitle,
                        subtitle = strings.settingsMiniGesturesSub,
                        checked = settings.miniPlayerGesturesEnabled,
                        onCheckedChange = onToggleMiniPlayerGestures,
                        testTag = "settings_mini_gestures_switch"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    SettingsSwitchRow(
                        title = strings.settingsHapticsTitle,
                        subtitle = strings.settingsHapticsSub,
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                        testTag = "settings_haptics_switch"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    SettingsSwitchRow(
                        icon = Icons.Filled.BluetoothAudio,
                        title = strings.autoPlayBtTitle,
                        subtitle = strings.autoPlayBtSub,
                        checked = settings.autoPlayOnBluetooth,
                        onCheckedChange = onToggleAutoPlayBt,
                        testTag = "settings_bt_autoplay_switch"
                    )
                }
            }

            // 5. EQUALIZER & DSP (5-Band EQ, Bass Boost, Loudness, 3D Spatial)
            item(key = "cat_eq") {
                SettingsCategoryCard(
                    title = strings.settingsCatEqTitle,
                    subtitle = strings.settingsCatEqSub,
                    icon = Icons.Filled.GraphicEq,
                    badgeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    badgeIconTint = MaterialTheme.colorScheme.tertiary,
                    expanded = expandedCategory == "eq",
                    onToggleExpand = { toggleCategory("eq") },
                    testTag = "settings_cat_eq"
                ) {
                    SettingsSwitchRow(
                        icon = Icons.Filled.GraphicEq,
                        title = strings.settingsEqualizerTitle,
                        subtitle = strings.settingsEqualizerSub,
                        checked = eqState.isEnabled,
                        onCheckedChange = onToggleEqEnabled,
                        testTag = "settings_eq_switch"
                    )

                    AnimatedVisibility(visible = eqState.isEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(EqPreset.entries) { preset ->
                                    FilterChip(
                                        selected = eqState.selectedPreset == preset,
                                        onClick = { onSelectEqPreset(preset) },
                                        label = { Text(strings.eqPresetName(preset)) }
                                    )
                                }
                            }
                            eqState.bandLevelsMillibels.forEachIndexed { idx, level ->
                                val label = eqState.bandFreqLabels.getOrElse(idx) { "${idx + 1}" }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.width(64.dp)
                                    )
                                    Slider(
                                        value = level.toFloat(),
                                        onValueChange = { onEqBandChange(idx, it.toInt()) },
                                        valueRange = eqState.minMillibels.toFloat()..eqState.maxMillibels.toFloat(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "%+.1f %s".format(level / 100f, dbUnit),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.width(62.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    Column {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.settingsBassBoost,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${eqState.bassBoostStrength / 10}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = eqState.bassBoostStrength.toFloat(),
                            onValueChange = { onBassBoostChange(it.toInt()) },
                            valueRange = 0f..1000f,
                            modifier = Modifier.testTag("settings_bass_slider")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    SettingsSwitchRow(
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        title = strings.settingsLoudnessTitle,
                        subtitle = strings.settingsLoudnessSub,
                        checked = eqState.loudnessEnabled,
                        onCheckedChange = onToggleLoudness,
                        testTag = "settings_loudness_switch"
                    )

                    AnimatedVisibility(visible = eqState.loudnessEnabled) {
                        Column {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (strings.isEnglish) "Boost Gain" else "Прирост громкости",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "+%.1f %s".format(eqState.loudnessGainMb / 100f, dbUnit),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = eqState.loudnessGainMb.toFloat(),
                                onValueChange = { onLoudnessGainChange(it.toInt()) },
                                valueRange = 0f..1500f,
                                modifier = Modifier.testTag("settings_loudness_slider")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    SettingsSwitchRow(
                        icon = Icons.Filled.SpatialAudioOff,
                        title = strings.settingsSpatialTitle,
                        subtitle = strings.settingsSpatialSub,
                        checked = eqState.virtualizerEnabled,
                        onCheckedChange = onToggleVirtualizer,
                        testTag = "settings_virtualizer_switch"
                    )

                    AnimatedVisibility(visible = eqState.virtualizerEnabled) {
                        Column {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = strings.settingsSpatialStrength, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "${eqState.virtualizerStrength / 10}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = eqState.virtualizerStrength.toFloat(),
                                onValueChange = { onVirtualizerStrengthChange(it.toInt()) },
                                valueRange = 0f..1000f,
                                modifier = Modifier.testTag("settings_virtualizer_slider")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    // Left / Right Channel Balance Slider + Center Reset
                    Column {
                        val pct = (eqState.stereoBalance * 100).roundToInt()
                        val balLabel = when {
                            pct < -3 -> "${strings.stereoLeftChannel} ${-pct}%"
                            pct > 3 -> "${strings.stereoRightChannel} +$pct%"
                            else -> strings.stereoCenterChannel
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Balance,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.stereoBalanceTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = balLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (abs(eqState.stereoBalance) > 0.03f) {
                                    TextButton(onClick = { onStereoBalanceChange(0f) }) {
                                        Text(strings.stereoCenterChannel, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        Text(
                            text = strings.stereoBalanceSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = eqState.stereoBalance,
                            onValueChange = onStereoBalanceChange,
                            valueRange = -1f..1f,
                            modifier = Modifier.testTag("settings_stereo_balance_slider")
                        )
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.stereoLeftChannel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(strings.stereoCenterChannel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(strings.stereoRightChannel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    SettingsSwitchRow(
                        icon = Icons.Filled.Hearing,
                        title = strings.monoAudioTitle,
                        subtitle = strings.monoAudioSub,
                        checked = eqState.monoAudioEnabled,
                        onCheckedChange = onToggleMonoAudio,
                        testTag = "settings_mono_switch"
                    )

                    SettingsSwitchRow(
                        title = strings.normalizeVolumeTitle,
                        subtitle = strings.normalizeVolumeSub,
                        checked = eqState.normalizeVolumeEnabled,
                        onCheckedChange = onToggleNormalizeVolume,
                        testTag = "settings_normalize_switch"
                    )
                }
            }

            // 6. STORAGE & CACHE
            item(key = "cat_storage") {
                SettingsCategoryCard(
                    title = strings.settingsCatStorageTitle,
                    subtitle = "${strings.settingsCatStorageSub} • $storageMb",
                    icon = Icons.Filled.Storage,
                    badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    badgeIconTint = MaterialTheme.colorScheme.secondary,
                    expanded = expandedCategory == "storage",
                    onToggleExpand = { toggleCategory("storage") },
                    testTag = "settings_cat_storage"
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.settingsStorageTitle}: $storageMb",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.settingsStorageSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        FilledTonalButton(onClick = onClearCache) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.clearCacheBtn)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.backupSectionTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.backupSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilledTonalButton(
                                onClick = onExportBackup,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_export_backup_button")
                            ) {
                                Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.backupExportBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onImportBackup,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_import_backup_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.backupImportBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // 7. ACCOUNTS (Spotify OAuth PKCE)
            item(key = "cat_accounts") {
                SettingsCategoryCard(
                    title = strings.settingsCatAccountsTitle,
                    subtitle = if (authState.isConnected) {
                        authState.userDisplayName ?: strings.spotifyConnectedBadge
                    } else {
                        strings.settingsCatAccountsSub
                    },
                    icon = Icons.Filled.Person,
                    badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    badgeIconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    expanded = expandedCategory == "accounts",
                    onToggleExpand = { toggleCategory("accounts") },
                    testTag = "settings_cat_accounts"
                ) {
                    if (authState.isConnected) {
                        Text(
                            text = "${authState.userDisplayName ?: "Spotify"} (${authState.userEmail ?: "OAuth PKCE"})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onSyncSpotify,
                                enabled = !isSyncing,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isSyncing) strings.menuSpotifySyncing else strings.syncNowBtn)
                            }
                            OutlinedButton(
                                onClick = onDisconnectSpotify,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.disconnectBtn)
                            }
                        }
                    } else if (authState.isClientIdConfigured) {
                        Text(
                            text = strings.spotifyPkceInfo,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onConnectSpotify,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_spotify_login_button")
                        ) {
                            Text(strings.connectSpotifyBtn)
                        }
                    } else {
                        Text(
                            text = strings.spotifyNoClientIdInfo,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 8. ABOUT
            item(key = "cat_about") {
                SettingsCategoryCard(
                    title = strings.settingsCatAboutTitle,
                    subtitle = strings.settingsCatAboutSub,
                    icon = Icons.Filled.Info,
                    badgeContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    badgeIconTint = MaterialTheme.colorScheme.onSurface,
                    expanded = expandedCategory == "about",
                    onToggleExpand = { toggleCategory("about") },
                    testTag = "settings_cat_about"
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Waves,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.settingsAboutTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.settingsAboutSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeContainerColor: Color,
    badgeIconTint: Color,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    testTag: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "settingsChevronRotation"
    )
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (expanded) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.14f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .animateContentSize(spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow))
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(badgeContainerColor)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeIconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    content()
                }
            }
        }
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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

private fun formatFolderDisplayName(rawUri: String): String {
    val parsed = runCatching { rawUri.toUri() }.getOrNull()
    val seg = parsed?.lastPathSegment?.let { Uri.decode(it) }
    if (!seg.isNullOrBlank()) {
        return seg.substringAfterLast(':').ifBlank { seg }
    }
    return Uri.decode(rawUri).substringAfterLast('/').ifBlank { rawUri }
}
