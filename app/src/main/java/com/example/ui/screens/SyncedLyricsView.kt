package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlaybackUiState
import com.example.player.LrcParser
import com.example.ui.components.CompactPlayingBars
import com.example.ui.components.TrackArtwork
import com.example.ui.components.WavyProgressSeekBar
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.formatDuration
import com.example.ui.i18n.rememberAppStrings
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
    fontScale: Float = 1.0f,
    centerAligned: Boolean = false
) {
    val strings = rememberAppStrings()
    val track = playbackState.currentTrack ?: return
    val parsed = remember(track.lyrics) { LrcParser.parse(track.lyrics) }
    var useSyncedMode by remember(track.id, parsed.isSynced) { mutableStateOf(parsed.isSynced) }
    var immersiveActive by remember(track.id, defaultImmersive) { mutableStateOf(defaultImmersive) }
    var chromeVisible by remember(track.id, immersiveActive) { mutableStateOf(true) }

    val activeLineIdx = remember(parsed, playbackState.positionMs, useSyncedMode) {
        if (useSyncedMode && parsed.isSynced) {
            parsed.findActiveLineIndex(playbackState.positionMs)
        } else -1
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

    val durationMs = playbackState.durationMs.coerceAtLeast(1L)
    val progress = (playbackState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Floating top-left Pixel Player track pill
                        Surface(
                            onClick = onClose,
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(end = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp)
                            ) {
                                TrackArtwork(
                                    artworkResName = track.artworkResName,
                                    artworkUrl = track.artworkUrl,
                                    contentDescription = track.title,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f, fill = false)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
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
                                    Spacer(modifier = Modifier.width(8.dp))
                                    CompactPlayingBars(
                                        isPlaying = true,
                                        color = accentColor
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalIconButton(
                                onClick = onEditLyrics,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = strings.lyricsEditBtn,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            FilledTonalIconButton(
                                onClick = {
                                    immersiveActive = !immersiveActive
                                    chromeVisible = true
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = if (immersiveActive) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                    contentDescription = strings.lyricsImmersiveTitle,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            FilledTonalIconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("lyrics_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = strings.closeBtn,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Pixel Player mode switcher: [ Синхронизированный | Статический ]
                    if (parsed.lines.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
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
                    }
                }
            } else {
                val safeScale = fontScale.coerceIn(0.82f, 1.25f)
                val alignMode = if (centerAligned) TextAlign.Center else TextAlign.Start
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
                        itemsIndexed(parsed.lines) { idx, line ->
                            val isCurrent = useSyncedMode && idx == activeLineIdx
                            val isPast = useSyncedMode && activeLineIdx >= 0 && idx < activeLineIdx
                            val targetScale = when {
                                isCurrent -> 1.05f
                                useSyncedMode -> 0.96f
                                else -> 1f
                            }
                            val animatedScale by animateFloatAsState(
                                targetValue = if (animationsLevel == "minimal") 1f else targetScale,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                                label = "lrcLineScale"
                            )
                            val animatedColor by animateColorAsState(
                                targetValue = when {
                                    !useSyncedMode -> MaterialTheme.colorScheme.onBackground
                                    isCurrent -> accentColor
                                    isPast -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.48f)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.76f)
                                },
                                animationSpec = tween(220),
                                label = "lrcLineColor"
                            )

                            Column(
                                horizontalAlignment = if (centerAligned) Alignment.CenterHorizontally else Alignment.Start,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = line.hasTimestamp) {
                                        onSeekTo(line.timestampMs)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .graphicsLayer {
                                        scaleX = animatedScale
                                        scaleY = animatedScale
                                    }
                            ) {
                                if (isCurrent && line.hasTimestamp) {
                                    Text(
                                        text = formatDuration(line.timestampMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accentColor.copy(alpha = 0.85f),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = line.text,
                                    style = (if (isCurrent) {
                                        MaterialTheme.typography.headlineSmall
                                    } else {
                                        MaterialTheme.typography.titleLarge
                                    }).let { base ->
                                        base.copy(
                                            fontSize = (base.fontSize.value * safeScale).sp,
                                            lineHeight = (base.lineHeight.value * safeScale).sp
                                        )
                                    },
                                    fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    WavyProgressSeekBar(
                        progress = progress,
                        isPlaying = playbackState.isPlaying,
                        animationsLevel = animationsLevel,
                        activeColor = accentColor,
                        onSeekFraction = { frac -> onSeekTo((frac * durationMs).toLong()) }
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = formatDuration(playbackState.positionMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatDuration(durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val prevInt = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onSkipPrevious,
                            interactionSource = prevInt,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(48.dp)
                                .expressivePressBounce(prevInt, 1.07f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.SkipPrevious, contentDescription = strings.prevTrackCd)
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        val playInt = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onTogglePlayPause,
                            interactionSource = playInt,
                            shape = RoundedCornerShape(if (playbackState.isPlaying) 18.dp else 28.dp),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .size(width = 88.dp, height = 56.dp)
                                .expressivePressBounce(playInt, 1.06f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (playbackState.isPlaying) strings.pauseCd else strings.playCd,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        val nextInt = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onSkipNext,
                            interactionSource = nextInt,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(48.dp)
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
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}
