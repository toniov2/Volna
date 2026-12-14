package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
    onOpenVersionDialog: () -> Unit = {},
    collageTemplate: String = "cosmic_swirl",
    autoSwitchCollage: Boolean = false,
    smoothCornersEnabled: Boolean = true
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

    val filterOptions = remember(strings) {
        listOf(
            LibraryFilter.ALL to strings.filterAll,
            LibraryFilter.OFFLINE to strings.filterOffline,
            LibraryFilter.LOCAL to strings.filterLocal,
            LibraryFilter.SPOTIFY to strings.filterSpotify
        )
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
                        onOpenVersionDialog()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_version_badge")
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

        // 3. Neighbor-Bouncing Expressive Filter Chips (placed prominently above collage)
        item {
            ExpressiveFilterGroup(
                options = filterOptions,
                selected = selectedFilter,
                onSelect = onSelectFilter,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        // 4. Pixel-style Responsive Artwork Collage (4 selectable templates)
        if (collageTracks.isNotEmpty()) {
            item {
                HeroArtworkCollage(
                    tracks = collageTracks,
                    template = effectiveCollageTemplate,
                    smoothCorners = smoothCornersEnabled,
                    onTrackClick = { track ->
                        hapticTap()
                        onPlayTrack(track, collageTracks)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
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
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp)
                    .expressivePressBounce(dailyMixBannerInteraction, pressedScale = 1.025f)
                    .testTag("daily_mix_banner")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.88f)
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 10f) },
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            val subtitleText = if (selectedFilter == LibraryFilter.ALL && tracks.isNotEmpty()) {
                                "${strings.dailyMixSubtitle} • ${tracks.size} ${strings.tracksCountSuffix}"
                            } else if (selectedFilter == LibraryFilter.ALL) {
                                strings.dailyMixSubtitle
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

                        // Stacked tilted mini covers on the right
                        val previewCovers = remember(tracks) { tracks.take(3) }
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
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .size(38.dp)
                                            .zIndex((3 - idx).toFloat())
                                            .rotate(tilt)
                                            .border(
                                                1.5.dp,
                                                MaterialTheme.colorScheme.surface,
                                                RoundedCornerShape(10.dp)
                                            )
                                    )
                                }
                            }
                        }

                        val mixShuffleInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                hapticTap()
                                val shuffled = tracks.shuffled()
                                if (shuffled.isNotEmpty()) {
                                    onPlayTrack(shuffled.first(), shuffled)
                                } else {
                                    onShuffleAll()
                                }
                            },
                            interactionSource = mixShuffleInteraction,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .size(38.dp)
                                .expressivePressBounce(mixShuffleInteraction, pressedScale = 1.07f)
                                .minimumInteractiveComponentSize()
                                .testTag("daily_mix_shuffle_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Shuffle,
                                    contentDescription = strings.dailyMixShuffleCd,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Daily Mix Track Rows (or Empty State)
        if (tracks.isEmpty()) {
            item {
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
                    onOpenActions = { onOpenTrackActions(track) }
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
                val firstPl = filteredPlaylists.firstOrNull()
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
                                    .clip(remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 10f) })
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
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(21.dp)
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

                val secondRow = filteredPlaylists.drop(1).take(2)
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

                if (filteredMostPlayed.isNotEmpty() || losslessTracks.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (filteredMostPlayed.isNotEmpty()) {
                            SmartMixTile(
                                title = strings.smartMixTopPlayed,
                                subtitle = "${filteredMostPlayed.size} ${strings.tracksCountSuffix}",
                                icon = Icons.Filled.LocalFireDepartment,
                                gradientStart = MaterialTheme.colorScheme.tertiary,
                                gradientEnd = MaterialTheme.colorScheme.primary,
                                onClick = { onPlayTrack(filteredMostPlayed.first(), filteredMostPlayed) },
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
                        if (filteredMostPlayed.isEmpty() || losslessTracks.isEmpty()) {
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
        if (filteredMostPlayed.isNotEmpty()) {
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
                    items(filteredMostPlayed, key = { "most_${it.id}" }) { track ->
                        val cardInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onPlayTrack(track, filteredMostPlayed) },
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
                                .expressivePressBounce(cardInteraction, pressedScale = 1.04f)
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
        if (filteredRecent.isNotEmpty()) {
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
                    items(filteredRecent, key = { "recent_${it.id}" }) { track ->
                        val cardInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onPlayTrack(track, filteredRecent) },
                            interactionSource = cardInteraction,
                            shape = RoundedCornerShape(18.dp),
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
                    items(filteredPlaylists, key = { it.id }) { playlist ->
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
                                .expressivePressBounce(cardInteraction, pressedScale = 1.035f)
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
                                            .size(38.dp)
                                            .clip(remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 10f) })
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
                    onOpenActions = { onOpenTrackActions(track) }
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
            .expressivePressBounce(interactionSource, pressedScale = 1.07f)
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
    template: String,
    smoothCorners: Boolean,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    val squircleShape = remember { PolygonShape(ExpressivePolygons.Squircle) }
    val cardCorner = if (smoothCorners) 22.dp else 12.dp
    val softRoundedSquare = remember(cardCorner) { RoundedCornerShape(cardCorner) }
    val pillCapsuleShape = remember { RoundedCornerShape(64.dp) }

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
                    .background(Brush.linearGradient(listOf(gradientStart, gradientEnd))),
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
