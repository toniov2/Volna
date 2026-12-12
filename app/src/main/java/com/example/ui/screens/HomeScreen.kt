package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.model.LibraryFilter
import com.example.data.model.PlaybackUiState
import com.example.data.model.Playlist
import com.example.data.model.SmartMixType
import com.example.data.model.SpotifyAuthState
import com.example.data.model.Track
import com.example.data.model.VolnaWrappedSummary
import com.example.player.BluetoothAudioDeviceInfo
import com.example.ui.components.AccountAvatarButton
import com.example.ui.components.BluetoothBatteryChip
import com.example.ui.components.ExpressiveFilterGroup
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.TrackArtwork
import com.example.ui.components.TrackListRow
import com.example.ui.components.expressivePressBounce
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.PolygonShape
import java.util.Calendar

@Composable
fun HomeScreen(
    tracks: List<Track>,
    downloadedTracks: List<Track>,
    likedTracks: List<Track>,
    recentTracks: List<Track>,
    mostPlayedTracks: List<Track>,
    playlists: List<Playlist>,
    selectedFilter: LibraryFilter,
    playbackState: PlaybackUiState,
    authState: SpotifyAuthState,
    offlineOnlyMode: Boolean,
    onSelectFilter: (LibraryFilter) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    onOpenLikedCollection: () -> Unit,
    onShuffleAll: () -> Unit,
    onPlayOfflineCollection: () -> Unit,
    onLikeTrack: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onOpenTrackActions: (Track) -> Unit,
    onImportAudioClick: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccountMenu: () -> Unit,
    modifier: Modifier = Modifier,
    blurEnabled: Boolean = false,
    bluetoothInfo: BluetoothAudioDeviceInfo = BluetoothAudioDeviceInfo(),
    onBluetoothChipClick: () -> Unit = {},
    onOpenSmartMix: (SmartMixType) -> Unit = {},
    onOpenInsights: () -> Unit = {},
    wrappedSummary: VolnaWrappedSummary = VolnaWrappedSummary(),
    onOpenWrapped: () -> Unit = {}
) {
    val strings = rememberAppStrings()
    val bottomOverlayPadding = LocalBottomOverlayPadding.current
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current

    fun hapticTap() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    val greetingText = remember(strings) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> strings.greetingMorning
            in 12..17 -> strings.greetingDay
            in 18..22 -> strings.greetingEvening
            else -> strings.greetingNight
        }
    }

    val losslessTracks = remember(tracks, downloadedTracks, likedTracks, recentTracks) {
        (tracks + downloadedTracks + likedTracks + recentTracks)
            .distinctBy { it.id }
            .filter {
                it.audioFormat.uppercase() in setOf("FLAC", "WAV", "OPUS", "ALAC") ||
                    it.sampleRateHz >= 48000
            }
    }

    val filterOptions = remember(strings) {
        listOf(
            LibraryFilter.ALL to strings.filterAll,
            LibraryFilter.OFFLINE to strings.filterOffline,
            LibraryFilter.LOCAL to strings.filterLocal,
            LibraryFilter.SPOTIFY to strings.filterSpotify
        )
    }

    val collageTracks = remember(tracks, recentTracks, mostPlayedTracks) {
        (mostPlayedTracks + recentTracks + tracks).distinctBy { it.id }.take(5)
    }
    val roundedCoverShape = remember { RoundedCornerShape(16.dp) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = bottomOverlayPadding + 16.dp)
    ) {
        // 1. Pixel Player-style Top Bar: Status Pill on Left + Action Circles & Account Avatar on Right
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 6.dp)
            ) {
                Surface(
                    onClick = {
                        hapticTap()
                        onOpenAccountMenu()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Waves,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                offlineOnlyMode -> strings.statusOfflineActive
                                authState.isConnected -> "${strings.statusSpotifyConnectedPrefix}${authState.userDisplayName ?: "OK"}"
                                else -> strings.appName
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TopActionCircleButton(
                        icon = Icons.Filled.FolderOpen,
                        contentDescription = strings.actionFiles,
                        onClick = {
                            hapticTap()
                            onImportAudioClick()
                        },
                        modifier = Modifier.testTag("quick_import_button")
                    )
                    TopActionCircleButton(
                        icon = Icons.Filled.GraphicEq,
                        contentDescription = strings.actionEqualizerShort,
                        onClick = {
                            hapticTap()
                            onOpenEqualizer()
                        },
                        modifier = Modifier.testTag("quick_eq_button")
                    )
                    TopActionCircleButton(
                        icon = Icons.Filled.BarChart,
                        contentDescription = strings.statsInsightsTitle,
                        onClick = {
                            hapticTap()
                            onOpenInsights()
                        },
                        modifier = Modifier.testTag("home_insights_button")
                    )
                    TopActionCircleButton(
                        icon = Icons.Filled.Settings,
                        contentDescription = strings.settingsTitle,
                        onClick = {
                            hapticTap()
                            onOpenSettings()
                        },
                        modifier = Modifier.testTag("home_settings_button")
                    )
                    AccountAvatarButton(
                        authState = authState,
                        offlineOnlyMode = offlineOnlyMode,
                        onClick = {
                            hapticTap()
                            onOpenAccountMenu()
                        },
                        modifier = Modifier.testTag("home_account_button")
                    )
                }
            }
        }

        if (bluetoothInfo.isConnected) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                ) {
                    BluetoothBatteryChip(
                        btInfo = bluetoothInfo,
                        onClick = {
                            hapticTap()
                            onBluetoothChipClick()
                        }
                    )
                }
            }
        }

        // 2. Editorial Hero Mix Header + Shuffle Circle Button
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.heroMixTitle,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 42.sp,
                            lineHeight = 46.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$greetingText • ${strings.heroMixSubtitle}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val shuffleInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        hapticTap()
                        onShuffleAll()
                    },
                    interactionSource = shuffleInteraction,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .size(64.dp)
                        .expressivePressBounce(shuffleInteraction, pressedScale = 0.88f)
                        .minimumInteractiveComponentSize()
                        .testTag("quick_shuffle_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Shuffle,
                            contentDescription = strings.actionMix,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

        // 2b. Year-End Volna Wrapped Hero Card (visible in December or once activity exists)
        if (wrappedSummary.isDecemberSeason || wrappedSummary.hasActivity) {
            item {
                val wrappedInteraction = remember { MutableInteractionSource() }
                val wrappedTimeLabel = remember(wrappedSummary.totalListeningMs, strings.isEnglish) {
                    val totalMins = (wrappedSummary.totalListeningMs / 60_000L).toInt()
                    val hrs = totalMins / 60
                    val mins = totalMins % 60
                    if (hrs > 0) {
                        if (strings.isEnglish) "${hrs}h ${mins}m" else "${hrs}ч ${mins}м"
                    } else {
                        "$totalMins ${strings.minUnitShort}"
                    }
                }
                Surface(
                    onClick = {
                        hapticTap()
                        onOpenWrapped()
                    },
                    interactionSource = wrappedInteraction,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .expressivePressBounce(wrappedInteraction, pressedScale = 0.975f)
                        .testTag("home_wrapped_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.88f)
                                    )
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Surface(
                            shape = remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 14f) },
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.wrappedBannerTitle} ${wrappedSummary.year}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (wrappedSummary.hasActivity) {
                                    "$wrappedTimeLabel • ${wrappedSummary.topArtist?.artist ?: strings.wrappedBannerSubtitle}"
                                } else {
                                    strings.wrappedBannerSubtitle
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text(
                                text = strings.wrappedOpenBtn,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2b. Year-End Volna Wrapped Hero Card (visible in December or once activity exists)
        if (wrappedSummary.isDecemberSeason || wrappedSummary.hasActivity) {
            item {
                val wrappedInteraction = remember { MutableInteractionSource() }
                val wrappedTimeLabel = remember(wrappedSummary.totalListeningMs, strings.isEnglish) {
                    val totalMins = (wrappedSummary.totalListeningMs / 60_000L).toInt()
                    val hrs = totalMins / 60
                    val mins = totalMins % 60
                    if (hrs > 0) {
                        if (strings.isEnglish) "${hrs}h ${mins}m" else "${hrs}ч ${mins}м"
                    } else {
                        "$totalMins ${strings.minUnitShort}"
                    }
                }
                Surface(
                    onClick = {
                        hapticTap()
                        onOpenWrapped()
                    },
                    interactionSource = wrappedInteraction,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .expressivePressBounce(wrappedInteraction, pressedScale = 0.975f)
                        .testTag("home_wrapped_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.88f)
                                    )
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Surface(
                            shape = remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 14f) },
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.wrappedBannerTitle} ${wrappedSummary.year}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (wrappedSummary.hasActivity) {
                                    "$wrappedTimeLabel • ${wrappedSummary.topArtist?.artist ?: strings.wrappedBannerSubtitle}"
                                } else {
                                    strings.wrappedBannerSubtitle
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text(
                                text = strings.wrappedOpenBtn,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Pixel-style Organic 5-Cover Collage
        if (collageTracks.isNotEmpty()) {
            item {
                HeroArtworkCollage(
                    tracks = collageTracks,
                    onTrackClick = { track ->
                        hapticTap()
                        onPlayTrack(track, collageTracks)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // 4. Neighbor-Bouncing Expressive Filter Chips
        item {
            ExpressiveFilterGroup(
                options = filterOptions,
                selected = selectedFilter,
                onSelect = onSelectFilter,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        // 5. DAILY MIX Banner + Top Featured Track Cards (matching Pixel Player)
        item {
            val dailyMixBannerInteraction = remember { MutableInteractionSource() }
            Surface(
                onClick = {
                    hapticTap()
                    if (tracks.isNotEmpty()) {
                        onPlayTrack(tracks.first(), tracks)
                    } else {
                        onPlayOfflineCollection()
                    }
                },
                interactionSource = dailyMixBannerInteraction,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 6.dp)
                    .expressivePressBounce(dailyMixBannerInteraction, pressedScale = 0.98f)
                    .testTag("daily_mix_banner")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.dailyMixTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = strings.dailyMixSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                            )
                        }

                        // Stacked mini covers on the right
                        val previewCovers = remember(tracks) { tracks.take(3) }
                        if (previewCovers.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                                previewCovers.forEachIndexed { idx, t ->
                                    TrackArtwork(
                                        artworkResName = t.artworkResName,
                                        artworkUrl = t.artworkUrl,
                                        contentDescription = t.title,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .size(38.dp)
                                            .zIndex((3 - idx).toFloat())
                                            .border(
                                                1.5.dp,
                                                MaterialTheme.colorScheme.surface,
                                                RoundedCornerShape(10.dp)
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Featured Daily Mix Track Rows (or Empty State)
        if (tracks.isEmpty()) {
            item {
                AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = strings.emptyCategoryTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.emptyCategorySubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            val dailyMixTracks = tracks.take(5)
            items(dailyMixTracks, key = { "daily_${it.id}" }) { track ->
                val isCurrent = playbackState.currentTrack?.id == track.id
                TrackListRow(
                    track = track,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && playbackState.isPlaying,
                    onPlayClick = { onPlayTrack(track, tracks) },
                    onLikeClick = { onLikeTrack(track) },
                    onDownloadClick = { onDownloadTrack(track) },
                    onOpenActions = { onOpenTrackActions(track) },
                    modifier = Modifier.animateItem()
                )
            }
        }

        // 6. Quick 2-column Mixes Grid
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = strings.sectionQuickMixes,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                val firstPl = playlists.firstOrNull()
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val likedInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onOpenLikedCollection,
                        interactionSource = likedInteraction,
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .height(62.dp)
                            .expressivePressBounce(likedInteraction)
                            .minimumInteractiveComponentSize()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.tertiary
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.padding(end = 8.dp)) {
                                Text(
                                    text = strings.likedTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${likedTracks.size} ${strings.tracksCountSuffix}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    if (firstPl != null) {
                        QuickMixPlaylistTile(
                            playlist = firstPl,
                            onClick = { onOpenPlaylist(firstPl) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                val secondRow = playlists.drop(1).take(2)
                if (secondRow.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        secondRow.forEach { pl ->
                            QuickMixPlaylistTile(
                                playlist = pl,
                                onClick = { onOpenPlaylist(pl) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (secondRow.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }

                if (mostPlayedTracks.isNotEmpty() || losslessTracks.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (mostPlayedTracks.isNotEmpty()) {
                            SmartMixTile(
                                title = strings.smartMixTopPlayed,
                                subtitle = "${mostPlayedTracks.size} ${strings.tracksCountSuffix}",
                                icon = Icons.Filled.LocalFireDepartment,
                                gradientStart = MaterialTheme.colorScheme.tertiary,
                                gradientEnd = MaterialTheme.colorScheme.primary,
                                onClick = { onPlayTrack(mostPlayedTracks.first(), mostPlayedTracks) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("smart_mix_top_played")
                            )
                        }
                        if (losslessTracks.isNotEmpty()) {
                            SmartMixTile(
                                title = strings.smartMixLossless,
                                subtitle = "${losslessTracks.size} ${strings.tracksCountSuffix}",
                                icon = Icons.Filled.HighQuality,
                                gradientStart = MaterialTheme.colorScheme.secondary,
                                gradientEnd = MaterialTheme.colorScheme.tertiary,
                                onClick = { onOpenSmartMix(SmartMixType.HIRES_LOSSLESS) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("smart_mix_lossless")
                            )
                        }
                        if (mostPlayedTracks.isEmpty() || losslessTracks.isEmpty()) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { onOpenSmartMix(SmartMixType.RECENTLY_ADDED) },
                            label = { Text(strings.smartMixRecentAdded) },
                            leadingIcon = { Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { onOpenSmartMix(SmartMixType.FORGOTTEN_GEMS) },
                            label = { Text(strings.smartMixForgottenGems) },
                            leadingIcon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { onOpenSmartMix(SmartMixType.NIGHT_CHILL) },
                            label = { Text(strings.smartMixNightChill) },
                            leadingIcon = { Icon(Icons.Filled.NightsStay, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }
            }
        }

        // 7. Most Played Carousel
        if (mostPlayedTracks.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.sectionMostPlayed,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(mostPlayedTracks, key = { "most_${it.id}" }) { track ->
                        val cardInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onPlayTrack(track, mostPlayedTracks) },
                            interactionSource = cardInteraction,
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f)
                            ),
                            modifier = Modifier
                                .width(136.dp)
                                .animateItem()
                                .expressivePressBounce(cardInteraction, pressedScale = 0.94f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Box {
                                    TrackArtwork(
                                        artworkResName = track.artworkResName,
                                        artworkUrl = track.artworkUrl,
                                        contentDescription = track.title,
                                        shape = roundedCoverShape,
                                        modifier = Modifier.size(120.dp)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                    ) {
                                        Text(
                                            text = "${track.playCount}×",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${track.playCount} ${strings.playsCountSuffix}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8. Recently Played Carousel
        if (recentTracks.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.sectionRecent,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentTracks, key = { "recent_${it.id}" }) { track ->
                        val cardInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onPlayTrack(track, recentTracks) },
                            interactionSource = cardInteraction,
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .width(126.dp)
                                .animateItem()
                                .expressivePressBounce(cardInteraction, pressedScale = 0.94f)
                        ) {
                            Column(modifier = Modifier.padding(6.dp)) {
                                TrackArtwork(
                                    artworkResName = track.artworkResName,
                                    artworkUrl = track.artworkUrl,
                                    contentDescription = track.title,
                                    shape = roundedCoverShape,
                                    modifier = Modifier.size(114.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 9. Featured Playlists
        if (playlists.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.sectionPlaylistsForYou,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(playlists, key = { it.id }) { playlist ->
                        val cardInteraction = remember { MutableInteractionSource() }
                        Card(
                            onClick = { onOpenPlaylist(playlist) },
                            interactionSource = cardInteraction,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .width(164.dp)
                                .animateItem()
                                .expressivePressBounce(cardInteraction, pressedScale = 0.95f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Box {
                                    TrackArtwork(
                                        artworkResName = playlist.artworkResName,
                                        artworkUrl = playlist.artworkUrl,
                                        contentDescription = playlist.name,
                                        shape = roundedCoverShape,
                                        modifier = Modifier.size(144.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = playlist.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = playlist.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 10. Remaining All / Filtered Tracks List
        if (tracks.size > 5) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = when (selectedFilter) {
                            LibraryFilter.ALL -> strings.sectionAllMusic
                            LibraryFilter.OFFLINE -> strings.sectionDownloaded
                            LibraryFilter.LOCAL -> strings.sectionLocalFiles
                            LibraryFilter.SPOTIFY -> strings.sectionSpotifyCatalog
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${tracks.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            items(tracks.drop(5), key = { it.id }) { track ->
                val isCurrent = playbackState.currentTrack?.id == track.id
                TrackListRow(
                    track = track,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && playbackState.isPlaying,
                    onPlayClick = { onPlayTrack(track, tracks) },
                    onLikeClick = { onLikeTrack(track) },
                    onDownloadClick = { onDownloadTrack(track) },
                    onOpenActions = { onOpenTrackActions(track) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
private fun TopActionCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .size(40.dp)
            .expressivePressBounce(interactionSource, pressedScale = 0.88f)
            .minimumInteractiveComponentSize()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun HeroArtworkCollage(
    tracks: List<Track>,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    val squircleShape = remember { PolygonShape(ExpressivePolygons.Squircle) }
    val softRoundedSquare = remember { RoundedCornerShape(22.dp) }
    val pillCapsuleShape = remember { RoundedCornerShape(64.dp) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(236.dp)
    ) {
        // 1. Center Hero Pill/Stadium Artwork
        tracks.getOrNull(0)?.let { t0 ->
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = { onTrackClick(t0) },
                interactionSource = interaction,
                shape = pillCapsuleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
                    .width(126.dp)
                    .height(176.dp)
                    .rotate(26f)
                    .expressivePressBounce(interaction, pressedScale = 0.93f)
            ) {
                TrackArtwork(
                    artworkResName = t0.artworkResName,
                    artworkUrl = t0.artworkUrl,
                    contentDescription = t0.title,
                    shape = pillCapsuleShape,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // 2. Top-Left Soft Circle
        tracks.getOrNull(1)?.let { t1 ->
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = { onTrackClick(t1) },
                interactionSource = interaction,
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 12.dp, y = 18.dp)
                    .size(54.dp)
                    .expressivePressBounce(interaction, pressedScale = 0.90f)
            ) {
                TrackArtwork(
                    artworkResName = t1.artworkResName,
                    artworkUrl = t1.artworkUrl,
                    contentDescription = t1.title,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // 3. Middle-Right Accent Circle
        tracks.getOrNull(2)?.let { t2 ->
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = { onTrackClick(t2) },
                interactionSource = interaction,
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-10).dp, y = 52.dp)
                    .size(60.dp)
                    .expressivePressBounce(interaction, pressedScale = 0.90f)
            ) {
                TrackArtwork(
                    artworkResName = t2.artworkResName,
                    artworkUrl = t2.artworkUrl,
                    contentDescription = t2.title,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // 4. Bottom-Left Tilted Rounded Square
        tracks.getOrNull(3)?.let { t3 ->
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = { onTrackClick(t3) },
                interactionSource = interaction,
                shape = softRoundedSquare,
                color = Color.Transparent,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 16.dp, y = (-12).dp)
                    .size(96.dp)
                    .rotate(-12f)
                    .expressivePressBounce(interaction, pressedScale = 0.92f)
            ) {
                TrackArtwork(
                    artworkResName = t3.artworkResName,
                    artworkUrl = t3.artworkUrl,
                    contentDescription = t3.title,
                    shape = softRoundedSquare,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // 5. Bottom-Right Organic Squircle
        tracks.getOrNull(4)?.let { t4 ->
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = { onTrackClick(t4) },
                interactionSource = interaction,
                shape = squircleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-16).dp, y = (-8).dp)
                    .size(90.dp)
                    .expressivePressBounce(interaction, pressedScale = 0.92f)
            ) {
                TrackArtwork(
                    artworkResName = t4.artworkResName,
                    artworkUrl = t4.artworkUrl,
                    contentDescription = t4.title,
                    shape = squircleShape,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun QuickMixPlaylistTile(
    playlist: Playlist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = rememberAppStrings()
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .height(62.dp)
            .expressivePressBounce(interactionSource)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            TrackArtwork(
                artworkResName = playlist.artworkResName,
                artworkUrl = playlist.artworkUrl,
                contentDescription = playlist.name,
                shape = RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp),
                modifier = Modifier.size(62.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.padding(end = 8.dp)) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${playlist.trackCount} ${strings.tracksCountSuffix}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SmartMixTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientStart: Color,
    gradientEnd: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)),
        modifier = modifier
            .height(62.dp)
            .expressivePressBounce(interactionSource)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .background(Brush.linearGradient(listOf(gradientStart, gradientEnd))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.padding(end = 8.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
