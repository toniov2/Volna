package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.graphics.shapes.Morph
import com.example.data.model.LibraryFilter
import com.example.data.model.PlaybackUiState
import com.example.data.model.Playlist
import com.example.data.model.SmartMixType
import com.example.data.model.SpotifyAuthState
import com.example.data.model.Track
import com.example.player.BluetoothAudioDeviceInfo
import com.example.ui.components.AccountAvatarButton
import com.example.ui.components.AnimatedMorphingShapeRibbon
import com.example.ui.components.BluetoothBatteryChip
import com.example.ui.components.CompactPlayingBars
import com.example.ui.components.ExpressiveFilterGroup
import com.example.ui.components.FormatBadge
import com.example.ui.components.LiveAnimatedWaveBadge
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.SourceStatusIcon
import com.example.ui.components.SparklingLikeButton
import com.example.ui.components.TrackArtwork
import com.example.ui.components.TrackListRow
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.formatDuration
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.MorphPathBuffer
import com.example.ui.theme.PolygonShape
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    onOpenVersionDialog: () -> Unit = {},
    onAddToQueueNext: (Track) -> Unit = {},
    collageTemplate: String = "cosmic_swirl",
    autoSwitchCollage: Boolean = false,
    smoothCornersEnabled: Boolean = true,
    animationsLevel: String = "expressive",
    isAmbientActive: Boolean = true,
    customDisplayName: String = "",
    customAvatarUri: String? = null
) {
    val strings = rememberAppStrings()
    val bottomOverlayPadding = LocalBottomOverlayPadding.current
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val ambientAnimations = animationsLevel != "minimal" && isAmbientActive

    val hapticTap = remember(haptics, hapticsEnabled) {
        { if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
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

    val effectiveCollageTemplate = remember(collageTemplate, autoSwitchCollage) {
        if (!autoSwitchCollage) {
            collageTemplate
        } else {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            when (hour) {
                in 5..11 -> "wave_mosaic"
                in 12..17 -> "bento_grid"
                in 18..21 -> "cosmic_swirl"
                else -> "vinyl_stack"
            }
        }
    }

    val allowedTrackIds = remember(tracks) {
        tracks.asSequence().map { it.id }.toHashSet()
    }

    val filteredMostPlayed = remember(mostPlayedTracks, allowedTrackIds, selectedFilter) {
        if (selectedFilter == LibraryFilter.ALL) mostPlayedTracks
        else mostPlayedTracks.filter { it.id in allowedTrackIds }
    }

    val filteredRecent = remember(recentTracks, allowedTrackIds, selectedFilter) {
        if (selectedFilter == LibraryFilter.ALL) recentTracks
        else recentTracks.filter { it.id in allowedTrackIds }
    }

    val filteredPlaylists = remember(playlists, selectedFilter) {
        when (selectedFilter) {
            LibraryFilter.ALL, LibraryFilter.OFFLINE -> playlists
            LibraryFilter.LOCAL -> playlists.filter { !it.isSpotifySynced }
            LibraryFilter.SPOTIFY -> playlists.filter { it.isSpotifySynced }
        }
    }

    val losslessTracks = remember(tracks, downloadedTracks, likedTracks, recentTracks, selectedFilter) {
        val base = if (selectedFilter == LibraryFilter.ALL) {
            (tracks + downloadedTracks + likedTracks + recentTracks).distinctBy { it.id }
        } else {
            tracks
        }
        base.filter {
            it.audioFormat.uppercase() in setOf("FLAC", "WAV", "OPUS", "ALAC") ||
                it.sampleRateHz >= 48000
        }
    }

    val collageTracks = remember(tracks, filteredRecent, filteredMostPlayed, selectedFilter) {
        if (selectedFilter == LibraryFilter.ALL) {
            (filteredMostPlayed + filteredRecent + tracks).distinctBy { it.id }.take(5)
        } else {
            tracks.take(5)
        }
    }
    val cardCornerDp = if (smoothCornersEnabled) 18.dp else 11.dp
    val roundedCoverShape = remember(cardCornerDp) { RoundedCornerShape(cardCornerDp) }
    val mostPlayedCardShape = remember { RoundedCornerShape(18.dp) }
    val recentCardShape = remember { RoundedCornerShape(18.dp) }
    val playlistCardShape = remember { RoundedCornerShape(22.dp) }
    val playCountBadgeShape = remember { RoundedCornerShape(10.dp) }
    val cookie8BadgeShape = remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 10f) }
    val dailyMixTracks = remember(tracks) { tracks.take(5) }
    val remainingTracks = remember(tracks) { if (tracks.size > 5) tracks.drop(5) else emptyList() }
    val homeFilterOptions = remember(strings) {
        listOf(
            LibraryFilter.ALL to strings.filterAll,
            LibraryFilter.OFFLINE to strings.filterOffline,
            LibraryFilter.LOCAL to strings.filterLocal,
            LibraryFilter.SPOTIFY to strings.filterSpotify
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val gridColumns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 540.dp -> 2
            else -> 1
        }
        val mixesPerRow = if (gridColumns >= 4) 4 else 2
        val gridTrackShape = remember(cardCornerDp) { RoundedCornerShape(cardCornerDp) }
        val chunkedRemaining = remember(remainingTracks, gridColumns) {
            if (gridColumns > 1) remainingTracks.chunked(gridColumns) else emptyList()
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomOverlayPadding + 16.dp)
        ) {
        // 1. Pixel Player-style Top Bar: Status Pill on Left + Action Circles & Account Avatar on Right
        item(key = "home_top_bar", contentType = "top_bar") {
            val versionBadgeInteraction = remember { MutableInteractionSource() }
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
                        onOpenVersionDialog()
                    },
                    interactionSource = versionBadgeInteraction,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .expressivePressBounce(versionBadgeInteraction, pressedScale = 1.045f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_version_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp)
                    ) {
                        LiveAnimatedWaveBadge(
                            isAnimated = ambientAnimations,
                            waveColor = MaterialTheme.colorScheme.primary,
                            secondaryWaveColor = MaterialTheme.colorScheme.tertiary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                offlineOnlyMode -> strings.statusOfflineActive
                                authState.isConnected -> "${strings.statusSpotifyConnectedPrefix}${authState.userDisplayName ?: "OK"}"
                                else -> strings.appBetaBadge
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    AccountAvatarButton(
                        authState = authState,
                        offlineOnlyMode = offlineOnlyMode,
                        customDisplayName = customDisplayName,
                        customAvatarUri = customAvatarUri,
                        animationsLevel = animationsLevel,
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
            item(key = "home_bluetooth_chip", contentType = "bluetooth_chip") {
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
        item(key = "home_hero_header", contentType = "hero_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = strings.heroMixTitle,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 36.sp,
                            lineHeight = 40.sp,
                            letterSpacing = (-0.5).sp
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
                    Spacer(modifier = Modifier.height(10.dp))
                    AnimatedMorphingShapeRibbon(
                        isAnimated = ambientAnimations,
                        interactive = true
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
                        .expressivePressBounce(shuffleInteraction, pressedScale = 1.07f)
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

        // 3. Pixel-style Responsive Artwork Collage (4 selectable templates)
        if (collageTracks.isNotEmpty()) {
            item(key = "home_hero_collage", contentType = "hero_collage") {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HeroArtworkCollage(
                        tracks = collageTracks,
                        template = effectiveCollageTemplate,
                        smoothCorners = smoothCornersEnabled,
                        animationsLevel = if (isAmbientActive) animationsLevel else "minimal",
                        onTrackClick = { track ->
                            hapticTap()
                            onPlayTrack(track, collageTracks)
                        },
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 4. Quick Source Filter Chips (All / Offline / Local / Spotify)
        item(key = "home_filters", contentType = "filter_group") {
            ExpressiveFilterGroup(
                options = homeFilterOptions,
                selected = selectedFilter,
                onSelect = onSelectFilter,
                modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
            )
        }

        // 5. Pixel Player Unified DAILY MIX Card
        if (tracks.isEmpty()) {
            item(key = "home_empty_state", contentType = "empty_state") {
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
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    if (selectedFilter == LibraryFilter.SPOTIFY) onOpenAccountMenu()
                                    else onImportAudioClick()
                                }
                            ) {
                                Text(
                                    text = if (selectedFilter == LibraryFilter.SPOTIFY) {
                                        strings.connectSpotifyBtn
                                    } else {
                                        strings.actionFiles
                                    }
                                )
                            }
                            if (selectedFilter != LibraryFilter.ALL) {
                                OutlinedButton(
                                    onClick = { onSelectFilter(LibraryFilter.ALL) },
                                    shape = CircleShape,
                                    modifier = Modifier.testTag("home_reset_filter_button")
                                ) {
                                    Text(strings.filterResetBtn)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item(key = "home_daily_mix", contentType = "daily_mix") {
                val dailyMixBannerInteraction = remember { MutableInteractionSource() }
                val rowArtShape = remember(cardCornerDp) { RoundedCornerShape(10.dp) }
                val cs = MaterialTheme.colorScheme
                val bannerBrush = remember(cs.primaryContainer, cs.tertiaryContainer) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            cs.primaryContainer.copy(alpha = 0.92f),
                            cs.tertiaryContainer.copy(alpha = 0.72f)
                        )
                    )
                }
                val emblemMorph = remember { Morph(ExpressivePolygons.Cookie8, ExpressivePolygons.Cookie8) }
                val emblemBuffer = remember { MorphPathBuffer() }
                val emblemColor = cs.primary
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = cs.surfaceContainerLow,
                    border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Top Gradient Header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bannerBrush)
                                .expressivePressBounce(dailyMixBannerInteraction, pressedScale = 1.012f)
                                .clickable(
                                    interactionSource = dailyMixBannerInteraction,
                                    indication = null,
                                    onClick = {
                                        hapticTap()
                                        onPlayTrack(tracks.first(), tracks)
                                    }
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("daily_mix_banner")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val liveEmblemRotState = if (ambientAnimations && playbackState.isPlaying) {
                                    val inf = rememberInfiniteTransition(label = "dailyMixBadgeSpin")
                                    inf.animateFloat(
                                        initialValue = 0f,
                                        targetValue = 360f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(16000, easing = LinearEasing),
                                            repeatMode = RepeatMode.Restart
                                        ),
                                        label = "dailyMixSpinDeg"
                                    )
                                } else null
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .drawBehind {
                                                val p = emblemBuffer.build(
                                                    morph = emblemMorph,
                                                    progress = 0f,
                                                    width = size.width,
                                                    height = size.height,
                                                    rotationDegrees = 10f + (liveEmblemRotState?.value ?: 0f)
                                                )
                                                drawPath(path = p, color = emblemColor)
                                            }
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = cs.onPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    val subtitleText = if (selectedFilter == LibraryFilter.ALL) {
                                        "${strings.dailyMixSubtitle} • ${tracks.size} ${strings.tracksCountSuffix}"
                                    } else {
                                        "${tracks.size} ${strings.tracksCountSuffix}"
                                    }
                                    Text(
                                        text = strings.dailyMixTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = subtitleText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                val previewCovers = remember(tracks) { tracks.take(3) }
                                val miniCoverShape = remember { RoundedCornerShape(10.dp) }
                                if (previewCovers.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy((-12).dp)) {
                                        previewCovers.forEachIndexed { idx, t ->
                                            val tilt = when (idx) {
                                                0 -> -7f
                                                1 -> 3f
                                                else -> 10f
                                            }
                                            TrackArtwork(
                                                artworkResName = t.artworkResName,
                                                artworkUrl = t.artworkUrl,
                                                contentDescription = t.title,
                                                shape = miniCoverShape,
                                                maxDecodeSizePx = 180,
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .zIndex((3 - idx).toFloat())
                                                    .rotate(tilt)
                                                    .border(
                                                        1.5.dp,
                                                        MaterialTheme.colorScheme.surface,
                                                        miniCoverShape
                                                    )
                                            )
                                        }
                                    }
                                }

                                val mixShuffleInteraction = remember { MutableInteractionSource() }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .expressivePressBounce(mixShuffleInteraction, pressedScale = 1.07f)
                                        .clickable(
                                            interactionSource = mixShuffleInteraction,
                                            indication = androidx.compose.material3.ripple(bounded = false, radius = 24.dp),
                                            onClick = {
                                                hapticTap()
                                                val shuffled = tracks.shuffled()
                                                if (shuffled.isNotEmpty()) {
                                                    onPlayTrack(shuffled.first(), shuffled)
                                                } else {
                                                    onShuffleAll()
                                                }
                                            }
                                        )
                                        .testTag("daily_mix_shuffle_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Shuffle,
                                            contentDescription = strings.dailyMixShuffleCd,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Flush Track Rows Inside Unified Daily Mix Card
                        dailyMixTracks.forEachIndexed { idx, track ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.20f),
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                )
                            }
                            val isCurrent = playbackState.currentTrack?.id == track.id
                            val isPlayingNow = isCurrent && playbackState.isPlaying
                            val rowBg = if (isCurrent) {
                                lerp(
                                    MaterialTheme.colorScheme.surfaceContainerLow,
                                    MaterialTheme.colorScheme.primaryContainer,
                                    0.40f
                                )
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(rowBg)
                                    .clickable {
                                        hapticTap()
                                        onPlayTrack(track, tracks)
                                    }
                                    .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    TrackArtwork(
                                        artworkResName = track.artworkResName,
                                        artworkUrl = track.artworkUrl,
                                        contentDescription = track.title,
                                        shape = rowArtShape,
                                        maxDecodeSizePx = 160,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    if (isPlayingNow) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(rowArtShape)
                                                .background(Color.Black.copy(alpha = 0.56f))
                                        ) {
                                            CompactPlayingBars(
                                                isPlaying = true,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        SourceStatusIcon(track = track)
                                        if (track.audioFormat.isNotBlank()) {
                                            FormatBadge(format = track.audioFormat)
                                        }
                                        Text(
                                            text = "${track.artist} • ${formatDuration(track.durationMs)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                SparklingLikeButton(
                                    isLiked = track.isLiked,
                                    onClick = { onLikeTrack(track) },
                                    inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("home_daily_like_${track.id}")
                                )

                                IconButton(
                                    onClick = { onOpenTrackActions(track) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = strings.trackActionsCd,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Unified Card Footer Action
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    hapticTap()
                                    onPlayTrack(tracks.first(), tracks)
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = if (strings.isEnglish) {
                                    "Play full ${strings.dailyMixTitle} (${tracks.size})"
                                } else {
                                    "Слушать весь ${strings.dailyMixTitle} (${tracks.size})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. Quick 2-column Mixes Grid
        item(key = "home_quick_mixes_header", contentType = "section_header") {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = strings.sectionQuickMixes,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        item(key = "home_quick_mixes_grid", contentType = "quick_mixes_grid") {
            val cs = MaterialTheme.colorScheme
            val likedBrush = remember(cs.primary, cs.tertiary) {
                Brush.linearGradient(listOf(cs.primary, cs.tertiary))
            }
            val topMixPlaylists = remember(filteredPlaylists) { filteredPlaylists.take(3) }
            val hasTopPlayed = filteredMostPlayed.isNotEmpty()
            val hasLossless = losslessTracks.isNotEmpty()
            val totalTileCount = 1 + topMixPlaylists.size + (if (hasTopPlayed) 1 else 0) + (if (hasLossless) 1 else 0)
            val rowCount = (totalTileCount + mixesPerRow - 1) / mixesPerRow

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                @Composable
                fun renderQuickMixTileAt(tileIdx: Int, tileMod: Modifier) {
                    val playlistEnd = 1 + topMixPlaylists.size
                    when {
                        tileIdx == 0 -> {
                            val likedInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = onOpenLikedCollection,
                                interactionSource = likedInteraction,
                                shape = RoundedCornerShape(18.dp),
                                color = cs.primaryContainer.copy(alpha = 0.85f),
                                contentColor = cs.onPrimaryContainer,
                                modifier = tileMod
                                    .height(64.dp)
                                    .expressivePressBounce(likedInteraction, pressedScale = 1.04f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(cookie8BadgeShape)
                                            .background(likedBrush),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Favorite,
                                            contentDescription = null,
                                            tint = cs.onPrimary,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.padding(end = 8.dp)) {
                                        Text(
                                            text = strings.likedTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = cs.onPrimaryContainer,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "${likedTracks.size} ${strings.tracksCountSuffix}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cs.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }
                        tileIdx in 1 until playlistEnd -> {
                            val pl = topMixPlaylists[tileIdx - 1]
                            QuickMixPlaylistTile(
                                playlist = pl,
                                onClick = { onOpenPlaylist(pl) },
                                modifier = tileMod
                            )
                        }
                        tileIdx == playlistEnd && hasTopPlayed -> {
                            SmartMixTile(
                                title = strings.smartMixTopPlayed,
                                subtitle = "${filteredMostPlayed.size} ${strings.tracksCountSuffix}",
                                icon = Icons.Filled.LocalFireDepartment,
                                gradientStart = cs.tertiary,
                                gradientEnd = cs.primary,
                                onClick = { onPlayTrack(filteredMostPlayed.first(), filteredMostPlayed) },
                                modifier = tileMod.testTag("smart_mix_top_played")
                            )
                        }
                        hasLossless -> {
                            SmartMixTile(
                                title = strings.smartMixLossless,
                                subtitle = "${losslessTracks.size} ${strings.tracksCountSuffix}",
                                icon = Icons.Filled.HighQuality,
                                gradientStart = cs.secondary,
                                gradientEnd = cs.tertiary,
                                onClick = { onOpenSmartMix(SmartMixType.HIRES_LOSSLESS) },
                                modifier = tileMod.testTag("smart_mix_lossless")
                            )
                        }
                    }
                }

                for (r in 0 until rowCount) {
                    val startIdx = r * mixesPerRow
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (c in 0 until mixesPerRow) {
                            val idx = startIdx + c
                            if (idx < totalTileCount) {
                                renderQuickMixTileAt(idx, Modifier.weight(1f))
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(key = "smart_chip_recent") {
                        val chipInt = remember { MutableInteractionSource() }
                        FilterChip(
                            selected = false,
                            onClick = { onOpenSmartMix(SmartMixType.RECENTLY_ADDED) },
                            interactionSource = chipInt,
                            label = { Text(strings.smartMixRecentAdded) },
                            leadingIcon = { Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.expressivePressBounce(chipInt, pressedScale = 1.05f)
                        )
                    }
                    item(key = "smart_chip_forgotten") {
                        val chipInt = remember { MutableInteractionSource() }
                        FilterChip(
                            selected = false,
                            onClick = { onOpenSmartMix(SmartMixType.FORGOTTEN_GEMS) },
                            interactionSource = chipInt,
                            label = { Text(strings.smartMixForgottenGems) },
                            leadingIcon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.expressivePressBounce(chipInt, pressedScale = 1.05f)
                        )
                    }
                    item(key = "smart_chip_night") {
                        val chipInt = remember { MutableInteractionSource() }
                        FilterChip(
                            selected = false,
                            onClick = { onOpenSmartMix(SmartMixType.NIGHT_CHILL) },
                            interactionSource = chipInt,
                            label = { Text(strings.smartMixNightChill) },
                            leadingIcon = { Icon(Icons.Filled.NightsStay, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.expressivePressBounce(chipInt, pressedScale = 1.05f)
                        )
                    }
                }
            }
        }

        // 7. Most Played Carousel
        if (filteredMostPlayed.isNotEmpty()) {
            item(key = "home_most_played_header", contentType = "section_header") {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.sectionMostPlayed,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item(key = "home_most_played_carousel", contentType = "most_played_carousel") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredMostPlayed,
                        key = { "most_${it.id}" },
                        contentType = { "most_played_card" }
                    ) { track ->
                        val cardInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onPlayTrack(track, filteredMostPlayed) },
                            interactionSource = cardInteraction,
                            shape = mostPlayedCardShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f)
                            ),
                            modifier = Modifier
                                .width(136.dp)
                                .expressivePressBounce(cardInteraction, pressedScale = 1.04f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Box {
                                    TrackArtwork(
                                        artworkResName = track.artworkResName,
                                        artworkUrl = track.artworkUrl,
                                        contentDescription = track.title,
                                        shape = roundedCoverShape,
                                        maxDecodeSizePx = 360,
                                        modifier = Modifier.size(120.dp)
                                    )
                                    Surface(
                                        shape = playCountBadgeShape,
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
        if (filteredRecent.isNotEmpty()) {
            item(key = "home_recent_header", contentType = "section_header") {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.sectionRecent,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item(key = "home_recent_carousel", contentType = "recent_carousel") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredRecent,
                        key = { "recent_${it.id}" },
                        contentType = { "recent_card" }
                    ) { track ->
                        val cardInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onPlayTrack(track, filteredRecent) },
                            interactionSource = cardInteraction,
                            shape = recentCardShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .width(126.dp)
                                .expressivePressBounce(cardInteraction, pressedScale = 1.04f)
                        ) {
                            Column(modifier = Modifier.padding(6.dp)) {
                                TrackArtwork(
                                    artworkResName = track.artworkResName,
                                    artworkUrl = track.artworkUrl,
                                    contentDescription = track.title,
                                    shape = roundedCoverShape,
                                    maxDecodeSizePx = 360,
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
        if (filteredPlaylists.isNotEmpty()) {
            item(key = "home_playlists_header", contentType = "section_header") {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.sectionPlaylistsForYou,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item(key = "home_playlists_carousel", contentType = "playlists_carousel") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = filteredPlaylists,
                        key = { it.id },
                        contentType = { "playlist_card" }
                    ) { playlist ->
                        val cardInteraction = remember { MutableInteractionSource() }
                        Card(
                            onClick = { onOpenPlaylist(playlist) },
                            interactionSource = cardInteraction,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = playlistCardShape,
                            modifier = Modifier
                                .width(164.dp)
                                .expressivePressBounce(cardInteraction, pressedScale = 1.035f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Box {
                                    TrackArtwork(
                                        artworkResName = playlist.artworkResName,
                                        artworkUrl = playlist.artworkUrl,
                                        contentDescription = playlist.name,
                                        shape = roundedCoverShape,
                                        maxDecodeSizePx = 360,
                                        modifier = Modifier.size(144.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .size(38.dp)
                                            .clip(cookie8BadgeShape)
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
        if (remainingTracks.isNotEmpty()) {
            item(key = "home_remaining_header", contentType = "section_header") {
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
            if (gridColumns == 1) {
                itemsIndexed(
                    items = remainingTracks,
                    key = { _, it -> it.id },
                    contentType = { _, _ -> "track_row" }
                ) { idx, track ->
                    val isCurrent = playbackState.currentTrack?.id == track.id
                    TrackListRow(
                        track = track,
                        isCurrent = isCurrent,
                        isPlaying = isCurrent && playbackState.isPlaying,
                        shape = com.example.ui.components.pixelGroupShape(idx, remainingTracks.size),
                        onPlayClick = { onPlayTrack(track, tracks) },
                        onLikeClick = { onLikeTrack(track) },
                        onDownloadClick = { onDownloadTrack(track) },
                        onOpenActions = { onOpenTrackActions(track) },
                        onAddToQueueNextClick = { onAddToQueueNext(track) }
                    )
                }
            } else {
                items(
                    items = chunkedRemaining,
                    key = { row -> row.joinToString("_") { it.id } },
                    contentType = { "track_grid_row" }
                ) { rowTracks ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        rowTracks.forEach { track ->
                            val isCurrent = playbackState.currentTrack?.id == track.id
                            TrackListRow(
                                track = track,
                                isCurrent = isCurrent,
                                isPlaying = isCurrent && playbackState.isPlaying,
                                shape = gridTrackShape,
                                outerPadding = PaddingValues(0.dp),
                                onPlayClick = { onPlayTrack(track, tracks) },
                                onLikeClick = { onLikeTrack(track) },
                                onDownloadClick = { onDownloadTrack(track) },
                                onOpenActions = { onOpenTrackActions(track) },
                                onAddToQueueNextClick = { onAddToQueueNext(track) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(gridColumns - rowTracks.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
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
    val isPressed by interactionSource.collectIsPressedAsState()
    val morph = remember { Morph(ExpressivePolygons.SoftCircle, ExpressivePolygons.Squircle) }
    val pathBuffer = remember { MorphPathBuffer() }
    val morphProgressState = animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.40f, stiffness = Spring.StiffnessMediumLow),
        label = "topActionMorph"
    )
    val bgColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .expressivePressBounce(interactionSource, pressedScale = 1.10f)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false, radius = 24.dp),
                onClick = onClick
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .drawBehind {
                    val path = pathBuffer.build(
                        morph = morph,
                        progress = morphProgressState.value,
                        width = size.width,
                        height = size.height
                    )
                    drawPath(path = path, color = bgColor)
                }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun HeroArtworkCollage(
    tracks: List<Track>,
    template: String,
    smoothCorners: Boolean,
    animationsLevel: String = "expressive",
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    val squircleShape = remember { PolygonShape(ExpressivePolygons.Squircle) }
    val cardCorner = if (smoothCorners) 22.dp else 12.dp
    val softRoundedSquare = remember(cardCorner) { RoundedCornerShape(cardCorner) }
    val pillCapsuleShape = remember { RoundedCornerShape(64.dp) }
    val floatPhaseState = if (animationsLevel != "minimal") {
        val inf = rememberInfiniteTransition(label = "heroCollageFloat")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(6200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "heroFloatPhase"
        )
    } else null

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        val boxWidth = maxWidth.coerceAtMost(440.dp)
        Box(
            modifier = Modifier
                .width(boxWidth)
                .height(236.dp)
        ) {
            fun tileFloatMod(seed: Int): Modifier = if (floatPhaseState == null) {
                Modifier
            } else {
                Modifier.graphicsLayer {
                    val p = floatPhaseState.value
                    val shift = sin(p + seed * 1.15f)
                    val sway = cos(p + seed * 0.9f)
                    translationY = shift * 3.8f
                    val breath = 1f + sway * 0.018f
                    scaleX = breath
                    scaleY = breath
                }
            }
            when (template) {
                "vinyl_stack" -> {
                    tracks.getOrNull(1)?.let { t1 ->
                        CollageTile(
                            track = t1,
                            shape = softRoundedSquare,
                            onClick = { onTrackClick(t1) },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .offset(x = 12.dp)
                                .then(tileFloatMod(1))
                                .size(134.dp)
                                .rotate(-14f)
                        )
                    }
                    tracks.getOrNull(2)?.let { t2 ->
                        CollageTile(
                            track = t2,
                            shape = softRoundedSquare,
                            onClick = { onTrackClick(t2) },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .offset(x = (-12).dp)
                                .size(134.dp)
                                .rotate(14f)
                        )
                    }
                    tracks.getOrNull(3)?.let { t3 ->
                        CollageTile(
                            track = t3,
                            shape = CircleShape,
                            onClick = { onTrackClick(t3) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-42).dp, y = 10.dp)
                                .size(58.dp)
                        )
                    }
                    tracks.getOrNull(4)?.let { t4 ->
                        CollageTile(
                            track = t4,
                            shape = CircleShape,
                            onClick = { onTrackClick(t4) },
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = 42.dp, y = (-10).dp)
                                .size(58.dp)
                        )
                    }
                    tracks.getOrNull(0)?.let { t0 ->
                        CollageTile(
                            track = t0,
                            shape = CircleShape,
                            onClick = { onTrackClick(t0) },
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(180.dp)
                                .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        )
                    }
                }

                "wave_mosaic" -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .fillMaxWidth()
                        ) {
                            tracks.getOrNull(0)?.let { t0 ->
                                CollageTile(
                                    track = t0,
                                    shape = RoundedCornerShape(topStart = cardCorner + 6.dp, topEnd = cardCorner, bottomStart = 12.dp, bottomEnd = cardCorner),
                                    onClick = { onTrackClick(t0) },
                                    modifier = Modifier
                                        .weight(1.45f)
                                        .fillMaxHeight()
                                )
                            }
                            tracks.getOrNull(1)?.let { t1 ->
                                CollageTile(
                                    track = t1,
                                    shape = RoundedCornerShape(cardCorner),
                                    onClick = { onTrackClick(t1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxWidth()
                        ) {
                            listOfNotNull(tracks.getOrNull(2), tracks.getOrNull(3), tracks.getOrNull(4)).forEach { itemTrack ->
                                CollageTile(
                                    track = itemTrack,
                                    shape = softRoundedSquare,
                                    onClick = { onTrackClick(itemTrack) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                }

                "bento_grid" -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        tracks.getOrNull(0)?.let { t0 ->
                            CollageTile(
                                track = t0,
                                shape = RoundedCornerShape(cardCorner + 4.dp),
                                onClick = { onTrackClick(t0) },
                                modifier = Modifier
                                    .weight(1.15f)
                                    .fillMaxHeight()
                            )
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                tracks.getOrNull(1)?.let { t1 ->
                                    CollageTile(
                                        track = t1,
                                        shape = softRoundedSquare,
                                        onClick = { onTrackClick(t1) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                                tracks.getOrNull(2)?.let { t2 ->
                                    CollageTile(
                                        track = t2,
                                        shape = CircleShape,
                                        onClick = { onTrackClick(t2) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                tracks.getOrNull(3)?.let { t3 ->
                                    CollageTile(
                                        track = t3,
                                        shape = squircleShape,
                                        onClick = { onTrackClick(t3) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                                tracks.getOrNull(4)?.let { t4 ->
                                    CollageTile(
                                        track = t4,
                                        shape = softRoundedSquare,
                                        onClick = { onTrackClick(t4) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    tracks.getOrNull(0)?.let { t0 ->
                        CollageTile(
                            track = t0,
                            shape = pillCapsuleShape,
                            onClick = { onTrackClick(t0) },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 6.dp)
                                .then(tileFloatMod(0))
                                .width(126.dp)
                                .height(176.dp)
                                .rotate(26f)
                        )
                    }
                    tracks.getOrNull(1)?.let { t1 ->
                        CollageTile(
                            track = t1,
                            shape = CircleShape,
                            onClick = { onTrackClick(t1) },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(x = 12.dp, y = 18.dp)
                                .then(tileFloatMod(1))
                                .size(54.dp)
                        )
                    }
                    tracks.getOrNull(2)?.let { t2 ->
                        CollageTile(
                            track = t2,
                            shape = CircleShape,
                            onClick = { onTrackClick(t2) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-10).dp, y = 52.dp)
                                .then(tileFloatMod(2))
                                .size(60.dp)
                        )
                    }
                    tracks.getOrNull(3)?.let { t3 ->
                        CollageTile(
                            track = t3,
                            shape = softRoundedSquare,
                            onClick = { onTrackClick(t3) },
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = 16.dp, y = (-12).dp)
                                .then(tileFloatMod(3))
                                .size(96.dp)
                                .rotate(-12f)
                        )
                    }
                    tracks.getOrNull(4)?.let { t4 ->
                        CollageTile(
                            track = t4,
                            shape = squircleShape,
                            onClick = { onTrackClick(t4) },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = (-16).dp, y = (-8).dp)
                                .then(tileFloatMod(4))
                                .size(90.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollageTile(
    track: Track,
    shape: androidx.compose.ui.graphics.Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = shape,
        color = Color.Transparent,
        modifier = modifier.expressivePressBounce(interaction, pressedScale = 1.045f)
    ) {
        TrackArtwork(
            artworkResName = track.artworkResName,
            artworkUrl = track.artworkUrl,
            contentDescription = track.title,
            shape = shape,
            maxDecodeSizePx = 360,
            modifier = Modifier.fillMaxSize()
        )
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
    val squircleShape = remember { PolygonShape(ExpressivePolygons.Squircle) }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .height(64.dp)
            .expressivePressBounce(interactionSource, pressedScale = 1.04f)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
        ) {
            TrackArtwork(
                artworkResName = playlist.artworkResName,
                artworkUrl = playlist.artworkUrl,
                contentDescription = playlist.name,
                shape = squircleShape,
                maxDecodeSizePx = 180,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.padding(end = 6.dp)) {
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
    val cloverShape = remember { PolygonShape(ExpressivePolygons.Clover4, rotationDegrees = 14f) }
    val tileBrush = remember(gradientStart, gradientEnd) {
        Brush.linearGradient(listOf(gradientStart, gradientEnd))
    }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)),
        modifier = modifier
            .height(64.dp)
            .expressivePressBounce(interactionSource, pressedScale = 1.04f)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(cloverShape)
                    .background(tileBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.padding(end = 6.dp)) {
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
