package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PlaybackProgress
import com.example.data.model.PlaybackUiState
import com.example.player.AudioMeterSnapshot
import com.example.player.LrcParser
import com.example.ui.components.CompactPlayingBars
import com.example.ui.components.PlayPauseMorphIcon
import com.example.ui.components.TrackArtwork
import com.example.ui.components.WavyProgressSeekBar
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.formatDuration
import com.example.ui.i18n.rememberAppStrings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun SyncedLyricsView(
    playbackState: PlaybackUiState,
    accentColor: Color,
    animationsLevel: String,
    defaultImmersive: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onEditLyrics: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    progressFlow: StateFlow<PlaybackProgress> = remember {
        MutableStateFlow(PlaybackProgress(playbackState.positionMs, playbackState.durationMs))
    },
    fontScale: Float = 1.0f,
    centerAligned: Boolean = false,
    visualizerEnabled: Boolean = false,
    visualizerStyle: String = "wave",
    audioMeter: AudioMeterSnapshot = AudioMeterSnapshot(),
    audioMeterFlow: StateFlow<AudioMeterSnapshot>? = null,
    isSearchingOnline: Boolean = false,
    onFindOnlineLyrics: (manual: Boolean) -> Unit = {}
) {
    val strings = rememberAppStrings()
    val track = playbackState.currentTrack ?: return
    val parsed = remember(track.lyrics) { LrcParser.parse(track.lyrics) }
    var useSyncedMode by remember(track.id, parsed.isSynced) { mutableStateOf(parsed.isSynced) }
    var immersiveActive by remember(track.id, defaultImmersive) { mutableStateOf(defaultImmersive) }
    var chromeVisible by remember(track.id, immersiveActive) { mutableStateOf(true) }

    LaunchedEffect(track.id, parsed.lines.isEmpty()) {
        if (parsed.lines.isEmpty()) {
            onFindOnlineLyrics(false)
        }
    }

    val activeLineIdx by produceState(initialValue = -1, parsed, useSyncedMode, progressFlow) {
        if (!useSyncedMode || !parsed.isSynced) {
            value = -1
        } else {
            value = parsed.findActiveLineIndex(progressFlow.value.positionMs)
            progressFlow.collect { prog ->
                val next = parsed.findActiveLineIndex(prog.positionMs)
                if (next != value) {
                    value = next
                }
            }
        }
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(activeLineIdx, useSyncedMode) {
        if (useSyncedMode && activeLineIdx >= 0 && activeLineIdx < parsed.lines.size && !listState.isScrollInProgress) {
            val targetIndex = (activeLineIdx - 2).coerceAtLeast(0)
            listState.animateScrollToItem(targetIndex)
        }
    }
    val userScrolledAway by remember(activeLineIdx, useSyncedMode) {
        derivedStateOf {
            if (!useSyncedMode || activeLineIdx < 0) false
            else kotlin.math.abs(listState.firstVisibleItemIndex - (activeLineIdx - 2).coerceAtLeast(0)) >= 3
        }
    }

    val showChrome = !immersiveActive || chromeVisible

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (immersiveActive) {
                    chromeVisible = !chromeVisible
                }
            }
            .testTag("synced_lyrics_view")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: Floating Pixel track pill + Edit / Immersive / Close actions
            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(tween(180)) + slideInVertically { -it / 2 },
                exit = fadeOut(tween(180)) + slideOutVertically { -it / 2 }
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    // Row 1: Spacious full-width Track Pill + dedicated 48.dp Close button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val trackPillInt = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onClose,
                            interactionSource = trackPillInt,
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(0.9.dp, accentColor.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .weight(1f)
                                .expressivePressBounce(trackPillInt, pressedScale = 1.03f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 7.dp, end = 14.dp, top = 6.dp, bottom = 6.dp)
                            ) {
                                TrackArtwork(
                                    artworkResName = track.artworkResName,
                                    artworkUrl = track.artworkUrl,
                                    contentDescription = track.title,
                                    shape = RoundedCornerShape(16.dp),
                                    maxDecodeSizePx = 180,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = track.artist,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (playbackState.isPlaying) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    CompactPlayingBars(
                                        isPlaying = true,
                                        color = accentColor
                                    )
                                }
                            }
                        }

                        val closeInt = remember { MutableInteractionSource() }
                        FilledTonalIconButton(
                            onClick = onClose,
                            interactionSource = closeInt,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .expressivePressBounce(closeInt, pressedScale = 1.09f)
                                .minimumInteractiveComponentSize()
                                .testTag("lyrics_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.closeBtn,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Row 2: [ Synced | Static ] switcher + action cluster
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (parsed.lines.isNotEmpty()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(
                                    0.8.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Row(
                                    modifier = Modifier.padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    LyricsModePillChip(
                                        label = strings.lyricsModeSynced,
                                        selected = useSyncedMode && parsed.isSynced,
                                        enabled = parsed.isSynced,
                                        onClick = { if (parsed.isSynced) useSyncedMode = true }
                                    )
                                    LyricsModePillChip(
                                        label = strings.lyricsModeStatic,
                                        selected = !useSyncedMode || !parsed.isSynced,
                                        enabled = true,
                                        onClick = { useSyncedMode = false }
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                0.8.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                FilledTonalIconButton(
                                    onClick = { onFindOnlineLyrics(true) },
                                    enabled = !isSearchingOnline,
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("lyrics_find_online_icon_button")
                                ) {
                                    if (isSearchingOnline) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Search,
                                            contentDescription = strings.lyricsFindOnlineBtn,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                FilledTonalIconButton(
                                    onClick = onEditLyrics,
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = strings.lyricsEditBtn,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        immersiveActive = !immersiveActive
                                        chromeVisible = true
                                    },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = if (immersiveActive) MaterialTheme.colorScheme.primaryContainer
                                        else Color.Transparent,
                                        contentColor = if (immersiveActive) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (immersiveActive) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                        contentDescription = strings.lyricsImmersiveTitle,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Main lyrics scroll body
            if (parsed.lines.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onEditLyrics)
                        .padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isSearchingOnline) {
                            CircularProgressIndicator(
                                color = accentColor,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = strings.lyricsSearchingOnline,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Album,
                                contentDescription = null,
                                tint = accentColor.copy(alpha = 0.8f),
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = strings.lyricsUnavailable,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledTonalButton(
                                    onClick = { onFindOnlineLyrics(true) },
                                    shape = CircleShape,
                                    modifier = Modifier.testTag("lyrics_find_online_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.lyricsFindOnlineBtn)
                                }
                                FilledTonalIconButton(
                                    onClick = onEditLyrics,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = strings.lyricsEditBtn,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val safeScale = fontScale.coerceIn(0.82f, 1.25f)
                val alignMode = if (centerAligned) TextAlign.Center else TextAlign.Start
                val baseHeadline = MaterialTheme.typography.headlineSmall
                val baseTitle = MaterialTheme.typography.titleLarge
                val activeLineStyle = remember(safeScale, baseHeadline) {
                    baseHeadline.copy(
                        fontSize = (baseHeadline.fontSize.value * safeScale).sp,
                        lineHeight = (baseHeadline.lineHeight.value * safeScale).sp
                    )
                }
                val inactiveLineStyle = remember(safeScale, baseTitle) {
                    baseTitle.copy(
                        fontSize = (baseTitle.fontSize.value * safeScale).sp,
                        lineHeight = (baseTitle.lineHeight.value * safeScale).sp
                    )
                }
                val lineClipShape = remember { RoundedCornerShape(14.dp) }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(vertical = 36.dp, horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(
                            items = parsed.lines,
                            key = { idx, line -> "${idx}_${line.timestampMs}" },
                            contentType = { _, _ -> "lyric_line" }
                        ) { idx, line ->
                            val isCurrent = useSyncedMode && idx == activeLineIdx
                            val isNear = useSyncedMode && activeLineIdx >= 0 && kotlin.math.abs(idx - activeLineIdx) == 1
                            val isPast = useSyncedMode && activeLineIdx >= 0 && idx < activeLineIdx
                            val targetScale = when {
                                isCurrent -> 1.06f
                                isNear -> 0.99f
                                useSyncedMode -> 0.95f
                                else -> 1f
                            }
                            val animatedScale by animateFloatAsState(
                                targetValue = if (animationsLevel == "minimal") 1f else targetScale,
                                animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
                                label = "lrcLineScale"
                            )
                            val targetAlpha = when {
                                !useSyncedMode -> 1f
                                isCurrent -> 1f
                                isNear -> 0.74f
                                isPast -> 0.42f
                                else -> 0.58f
                            }
                            val animatedAlpha by animateFloatAsState(
                                targetValue = targetAlpha,
                                animationSpec = tween(280),
                                label = "lrcLineAlpha"
                            )
                            val animatedColor by animateColorAsState(
                                targetValue = when {
                                    !useSyncedMode -> MaterialTheme.colorScheme.onBackground
                                    isCurrent -> accentColor
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = tween(280),
                                label = "lrcLineColor"
                            )

                            Column(
                                horizontalAlignment = if (centerAligned) Alignment.CenterHorizontally else Alignment.Start,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(lineClipShape)
                                    .clickable(enabled = line.hasTimestamp) {
                                        onSeekTo(line.timestampMs)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .graphicsLayer {
                                        transformOrigin = TransformOrigin(if (centerAligned) 0.5f else 0f, 0.5f)
                                        scaleX = animatedScale
                                        scaleY = animatedScale
                                        alpha = animatedAlpha
                                    }
                            ) {
                                if (isCurrent && line.hasTimestamp) {
                                    Text(
                                        text = formatDuration(line.timestampMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accentColor.copy(alpha = 0.88f),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = line.text,
                                    style = if (isCurrent) activeLineStyle else inactiveLineStyle,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    color = animatedColor,
                                    textAlign = alignMode,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = userScrolledAway && activeLineIdx >= 0,
                        enter = fadeIn(tween(180)) + slideInVertically { it / 2 },
                        exit = fadeOut(tween(150)) + slideOutVertically { it / 2 },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    ) {
                        Surface(
                            onClick = {
                                val target = (activeLineIdx - 2).coerceAtLeast(0)
                                coroutineScope.launch { listState.animateScrollToItem(target) }
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.96f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = strings.lyricsJumpToActiveBtn,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Bottom transport controls
            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(tween(180)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(180)) + slideOutVertically { it / 2 }
            ) {
                var lyricsSeekStickSignal by remember { mutableIntStateOf(0) }
                val lyricsPlayWidth by animateDpAsState(
                    targetValue = if (playbackState.isPlaying) 96.dp else 82.dp,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
                    label = "lyricsPlayWidth"
                )
                val lyricsPlayCorner by animateDpAsState(
                    targetValue = if (playbackState.isPlaying) 18.dp else 28.dp,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                    label = "lyricsPlayCorner"
                )
                val lyricsTransportGap by animateDpAsState(
                    targetValue = if (playbackState.isPlaying) 12.dp else 18.dp,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                    label = "lyricsTransportGap"
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    LyricsSeekSection(
                        progressFlow = progressFlow,
                        isPlaying = playbackState.isPlaying,
                        fallbackDurationMs = playbackState.durationMs,
                        animationsLevel = animationsLevel,
                        accentColor = accentColor,
                        visualizerEnabled = visualizerEnabled,
                        visualizerStyle = visualizerStyle,
                        audioMeter = audioMeter,
                        audioMeterFlow = audioMeterFlow,
                        stickMorphSignal = lyricsSeekStickSignal,
                        onSeekTo = onSeekTo
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(lyricsTransportGap, Alignment.CenterHorizontally),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val prevInt = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                lyricsSeekStickSignal++
                                onSkipPrevious()
                            },
                            interactionSource = prevInt,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(50.dp)
                                .expressivePressBounce(prevInt, 1.07f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.SkipPrevious, contentDescription = strings.prevTrackCd)
                            }
                        }
                        val playInt = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onTogglePlayPause,
                            interactionSource = playInt,
                            shape = RoundedCornerShape(lyricsPlayCorner),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .size(width = lyricsPlayWidth, height = 56.dp)
                                .expressivePressBounce(playInt, 1.06f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                PlayPauseMorphIcon(
                                    isPlaying = playbackState.isPlaying,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    size = 30.dp,
                                    contentDescription = if (playbackState.isPlaying) strings.pauseCd else strings.playCd
                                )
                            }
                        }
                        val nextInt = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                lyricsSeekStickSignal++
                                onSkipNext()
                            },
                            interactionSource = nextInt,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(50.dp)
                                .expressivePressBounce(nextInt, 1.07f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.SkipNext, contentDescription = strings.nextTrackCd)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun LyricsModePillChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(180),
        label = "lyricsModeBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "lyricsModeFg"
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = bg,
        contentColor = fg,
        modifier = Modifier.alpha(if (enabled) 1f else 0.42f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun LyricsSeekSection(
    progressFlow: StateFlow<PlaybackProgress>,
    isPlaying: Boolean,
    fallbackDurationMs: Long,
    animationsLevel: String,
    accentColor: Color,
    visualizerEnabled: Boolean = false,
    visualizerStyle: String = "wave",
    audioMeter: AudioMeterSnapshot = AudioMeterSnapshot(),
    audioMeterFlow: StateFlow<AudioMeterSnapshot>? = null,
    stickMorphSignal: Int = 0,
    onSeekTo: (Long) -> Unit
) {
    val prog by progressFlow.collectAsStateWithLifecycle()
    val liveMeter = if (visualizerEnabled && audioMeterFlow != null) {
        audioMeterFlow.collectAsStateWithLifecycle().value
    } else {
        audioMeter
    }
    val durationMs = prog.durationMs.takeIf { it > 0L } ?: fallbackDurationMs.coerceAtLeast(1L)
    val progress = (prog.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    WavyProgressSeekBar(
        progress = progress,
        isPlaying = isPlaying,
        animationsLevel = animationsLevel,
        totalDurationMs = durationMs,
        visualizerEnabled = visualizerEnabled,
        visualizerStyle = visualizerStyle,
        audioMeter = liveMeter,
        activeColor = accentColor,
        secondaryColor = MaterialTheme.colorScheme.tertiary,
        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f),
        stickMorphSignal = stickMorphSignal,
        onSeekFraction = { frac -> onSeekTo((frac * durationMs).toLong()) }
    )
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = formatDuration(prog.positionMs),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = formatDuration(durationMs),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
