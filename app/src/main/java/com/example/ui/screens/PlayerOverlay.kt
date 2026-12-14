package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SpatialAudioOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.local.DeviceEqProfile
import com.example.data.local.VolnaSettingsState
import com.example.data.model.PlaybackUiState
import com.example.data.model.RepeatMode as VolnaRepeatMode
import com.example.data.model.Track
import com.example.player.AudioEffectsState
import com.example.player.BluetoothAudioDeviceInfo
import com.example.player.EqPreset
import com.example.ui.components.BluetoothBatteryChip
import com.example.ui.components.BlurredArtworkBackdrop
import com.example.ui.components.FormatBadge
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.SourceBadge
import com.example.ui.components.TrackArtwork
import com.example.ui.components.WavyProgressSeekBar
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.formatDuration
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.rememberArtworkPalette
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Immutable
data class PlayerOverlayActions(
    val onBluetoothChipClick: () -> Unit = {},
    val onCollapse: () -> Unit = {},
    val onTogglePlayPause: () -> Unit = {},
    val onSeekTo: (Long) -> Unit = {},
    val onSkipNext: () -> Unit = {},
    val onSkipPrevious: () -> Unit = {},
    val onToggleShuffle: () -> Unit = {},
    val onCycleRepeat: () -> Unit = {},
    val onCycleSpeed: () -> Unit = {},
    val onToggleLike: (Track) -> Unit = {},
    val onToggleAbLoop: () -> Unit = {},
    val onClearAbLoop: () -> Unit = {},
    val onSaveLyrics: (String, String?) -> Unit = { _, _ -> },
    val onOpenQueue: () -> Unit = {},
    val onOpenEqualizer: () -> Unit = {},
    val onOpenSleepTimer: () -> Unit = {},
    val onOpenTrackActions: (Track) -> Unit = {}
)

@Composable
fun ExpressiveMiniPlayer(
    playbackState: PlaybackUiState,
    onExpand: () -> Unit,
    onDismissMiniPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    modifier: Modifier = Modifier,
    gesturesEnabled: Boolean = true,
    animationsLevel: String = "expressive",
    luminousGlow: Boolean = true,
    hasLiveBackdropBlur: Boolean = false,
    glassOpacity: Float = 0.72f,
    adaptivePaletteEnabled: Boolean = true,
    showProgressBar: Boolean = true,
    onPillBoundsInWindow: ((left: Float, top: Float, right: Float, bottom: Float) -> Unit)? = null
) {
    val strings = rememberAppStrings()
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val hostView = LocalView.current
    val windowLoc = remember { IntArray(2) }
    DisposableEffect(Unit) {
        onDispose { onPillBoundsInWindow?.invoke(0f, 0f, 0f, 0f) }
    }
    val track = playbackState.currentTrack ?: return
    val progress = if (playbackState.durationMs > 0L) {
        (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val palette = rememberArtworkPalette(
        artworkResName = track.artworkResName,
        artworkUrl = track.artworkUrl,
        enabled = adaptivePaletteEnabled,
        fallbackAccent = MaterialTheme.colorScheme.primary,
        fallbackTopTint = MaterialTheme.colorScheme.secondaryContainer,
        fallbackBottomTint = MaterialTheme.colorScheme.surfaceContainerHigh
    )

    val artShape = remember { RoundedCornerShape(12.dp) }
    val pillShape = remember { RoundedCornerShape(22.dp) }
    val interactionSource = remember { MutableInteractionSource() }
    val coroutineScope = rememberCoroutineScope()
    val swipeOffsetX = remember { Animatable(0f) }
    val swipeOffsetY = remember { Animatable(0f) }

    fun hapticTick() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    val surfaceAlpha = when {
        hasLiveBackdropBlur -> glassOpacity.coerceIn(0.45f, 0.92f)
        luminousGlow -> (glassOpacity + 0.14f).coerceIn(0.68f, 0.96f)
        else -> 0.95f
    }
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = surfaceAlpha)
    val borderColor = if (luminousGlow) {
        Color.White.copy(alpha = if (hasLiveBackdropBlur) 0.24f else 0.16f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.20f)
    }

    Surface(
        onClick = onExpand,
        interactionSource = interactionSource,
        shape = pillShape,
        color = containerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = if (hasLiveBackdropBlur) 0.dp else 4.dp,
        border = BorderStroke(width = 0.8.dp, color = borderColor),
        modifier = modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .offset { IntOffset(swipeOffsetX.value.roundToInt(), swipeOffsetY.value.roundToInt()) }
            .onGloballyPositioned { coords ->
                if (coords.isAttached && onPillBoundsInWindow != null) {
                    val b = coords.boundsInRoot()
                    hostView.getLocationInWindow(windowLoc)
                    onPillBoundsInWindow.invoke(
                        windowLoc[0] + b.left,
                        windowLoc[1] + b.top,
                        windowLoc[0] + b.right,
                        windowLoc[1] + b.bottom
                    )
                }
            }
            .pointerInput(track.id, gesturesEnabled) {
                if (!gesturesEnabled) return@pointerInput
                var totalDx = 0f
                var totalDy = 0f
                var lockedAxis = 0
                detectDragGestures(
                    onDragStart = {
                        totalDx = 0f
                        totalDy = 0f
                        lockedAxis = 0
                    },
                    onDragEnd = {
                        when (lockedAxis) {
                            1 -> {
                                if (totalDx < -95f) {
                                    hapticTick()
                                    onSkipNext()
                                } else if (totalDx > 95f) {
                                    hapticTick()
                                    onSkipPrevious()
                                }
                            }
                            2 -> {
                                if (totalDy < -55f) {
                                    hapticTick()
                                    onExpand()
                                } else if (totalDy > 65f) {
                                    hapticTick()
                                    onDismissMiniPlayer()
                                }
                            }
                        }
                        coroutineScope.launch {
                            swipeOffsetX.animateTo(
                                0f,
                                spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)
                            )
                        }
                        coroutineScope.launch {
                            swipeOffsetY.animateTo(
                                0f,
                                spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)
                            )
                        }
                    },
                    onDragCancel = {
                        coroutineScope.launch { swipeOffsetX.animateTo(0f) }
                        coroutineScope.launch { swipeOffsetY.animateTo(0f) }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        totalDx += dragAmount.x
                        totalDy += dragAmount.y
                        if (lockedAxis == 0 && (abs(totalDx) > 14f || abs(totalDy) > 14f)) {
                            lockedAxis = if (abs(totalDx) >= abs(totalDy)) 1 else 2
                        }
                        coroutineScope.launch {
                            if (lockedAxis == 1) {
                                swipeOffsetX.snapTo(totalDx.coerceIn(-160f, 160f))
                            } else if (lockedAxis == 2) {
                                swipeOffsetY.snapTo(totalDy.coerceIn(-90f, 110f))
                            }
                        }
                    }
                )
            }
            .then(
                if (animationsLevel != "minimal") {
                    Modifier.expressivePressBounce(interactionSource, pressedScale = 1.025f)
                } else Modifier
            )
            .testTag("mini_player")
    ) {
        Box {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 7.dp)
            ) {
                AnimatedContent(
                    targetState = track,
                    transitionSpec = {
                        if (animationsLevel == "minimal") {
                            fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                        } else {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.90f)) togetherWith
                                (fadeOut(tween(160)) + scaleOut(targetScale = 0.90f))
                        }
                    },
                    label = "miniArtTransition"
                ) { activeArtTrack ->
                    TrackArtwork(
                        artworkResName = activeArtTrack.artworkResName,
                        artworkUrl = activeArtTrack.artworkUrl,
                        contentDescription = activeArtTrack.title,
                        shape = artShape,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                AnimatedContent(
                    targetState = track,
                    transitionSpec = {
                        if (animationsLevel == "minimal") {
                            fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                        } else {
                            (slideInHorizontally(tween(220)) { it / 5 } + fadeIn(tween(200))) togetherWith
                                (slideOutHorizontally(tween(160)) { -it / 5 } + fadeOut(tween(140)))
                        }
                    },
                    label = "miniMetaTransition",
                    modifier = Modifier.weight(1f)
                ) { activeTrack ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = activeTrack.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeTrack.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MiniCircleTransportButton(
                        icon = Icons.Filled.SkipPrevious,
                        contentDescription = strings.prevTrackCd,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 34.dp,
                        onClick = onSkipPrevious,
                        modifier = Modifier.testTag("mini_player_prev")
                    )

                    MiniCircleTransportButton(
                        icon = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) strings.pauseCd else strings.playCd,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        size = 38.dp,
                        onClick = onTogglePlayPause,
                        modifier = Modifier.testTag("mini_player_play_pause")
                    )

                    MiniCircleTransportButton(
                        icon = Icons.Filled.SkipNext,
                        contentDescription = strings.nextTrackCd,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 34.dp,
                        onClick = onSkipNext,
                        modifier = Modifier.testTag("mini_player_next")
                    )
                }
            }

            if (showProgressBar) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(2.5.dp)
                        .clip(CircleShape),
                    color = palette.vibrantAccent,
                    trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f)
                )
            }
            Spacer(modifier = Modifier.height(if (showProgressBar) 5.dp else 2.dp))
        }
        }
    }
}

@Composable
private fun MiniCircleTransportButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 38.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .size(size)
            .expressivePressBounce(interactionSource, pressedScale = 1.07f)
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
fun FullScreenPlayerOverlay(
    visible: Boolean,
    playbackState: PlaybackUiState,
    settings: VolnaSettingsState,
    bluetoothInfo: BluetoothAudioDeviceInfo,
    actions: PlayerOverlayActions,
    initialShowLyrics: Boolean = false,
    miniLeft: Float = 0f,
    miniTop: Float = 0f,
    miniRight: Float = 0f,
    miniBottom: Float = 0f
) {
    val strings = rememberAppStrings()
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val hostView = LocalView.current
    val rootWinLoc = remember { IntArray(2) }
    var rootWinX by remember { mutableFloatStateOf(0f) }
    var rootWinY by remember { mutableFloatStateOf(0f) }

    var retainedTrack by remember { mutableStateOf(playbackState.currentTrack) }
    if (playbackState.currentTrack != null) {
        retainedTrack = playbackState.currentTrack
    }

    val shouldShow = visible && playbackState.currentTrack != null
    val expandProgress = remember { Animatable(if (shouldShow) 1f else 0f) }
    LaunchedEffect(shouldShow, settings.animationsLevel) {
        if (shouldShow) {
            if (settings.animationsLevel == "minimal") {
                expandProgress.animateTo(1f, tween(150))
            } else {
                expandProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.88f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        } else {
            expandProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = if (settings.animationsLevel == "minimal") 130 else 250,
                    easing = FastOutSlowInEasing
                )
            )
            if (playbackState.currentTrack == null) {
                retainedTrack = null
            }
        }
    }

    BackHandler(enabled = visible) {
        actions.onCollapse()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    hostView.getLocationInWindow(rootWinLoc)
                    val b = coords.boundsInRoot()
                    rootWinX = rootWinLoc[0] + b.left
                    rootWinY = rootWinLoc[1] + b.top
                }
            }
    ) {
        val rootW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val rootH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val track = playbackState.currentTrack ?: retainedTrack
        if ((shouldShow || expandProgress.value > 0.005f) && track != null) {
            var showLyrics by remember(track.id, initialShowLyrics) { mutableStateOf(initialShowLyrics) }
            var showLyricsEditor by remember(track.id) { mutableStateOf(false) }
            val coroutineScope = rememberCoroutineScope()
            val verticalDragY = remember { Animatable(0f) }
            LaunchedEffect(visible) {
                if (visible) verticalDragY.snapTo(0f)
            }
            DisposableEffect(hostView, settings.keepScreenOnInPlayer, shouldShow) {
                if (shouldShow && settings.keepScreenOnInPlayer) {
                    hostView.keepScreenOn = true
                }
                onDispose {
                    hostView.keepScreenOn = false
                }
            }

            val palette = rememberArtworkPalette(
                artworkResName = track.artworkResName,
                artworkUrl = track.artworkUrl,
                enabled = settings.adaptivePaletteEnabled,
                fallbackAccent = MaterialTheme.colorScheme.primary,
                fallbackTopTint = MaterialTheme.colorScheme.primaryContainer,
                fallbackBottomTint = MaterialTheme.colorScheme.background
            )
            val dynamicAccent by animateColorAsState(
                targetValue = if (settings.adaptivePaletteEnabled) palette.vibrantAccent else MaterialTheme.colorScheme.primary,
                animationSpec = tween(320),
                label = "playerDynamicAccent"
            )
            val dynamicSurfaceTint by animateColorAsState(
                targetValue = if (settings.adaptivePaletteEnabled) palette.surfaceTopTint else MaterialTheme.colorScheme.primaryContainer,
                animationSpec = tween(320),
                label = "playerDynamicSurface"
            )
            val onDynamicAccent = remember(dynamicAccent) {
                if (dynamicAccent.luminance() > 0.48f) Color(0xFF101318) else Color.White
            }

            val durationMs = playbackState.durationMs.coerceAtLeast(1L)
            val liveFraction = (playbackState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            val abStartFraction = playbackState.abLoopStartMs?.let { (it.toFloat() / durationMs).coerceIn(0f, 1f) }
            val abEndFraction = playbackState.abLoopEndMs?.let { (it.toFloat() / durationMs).coerceIn(0f, 1f) }

            val p = expandProgress.value.coerceIn(0f, 1f)
            val hasMiniBounds = (miniRight - miniLeft) > 10f && (miniBottom - miniTop) > 10f
            val miniCenterX = ((miniLeft + miniRight) * 0.5f) - rootWinX
            val miniCenterY = ((miniTop + miniBottom) * 0.5f) - rootWinY
            val startTransX = if (hasMiniBounds) (miniCenterX - rootW * 0.5f).coerceIn(-rootW * 0.45f, rootW * 0.45f) else 0f
            val startTransY = if (hasMiniBounds) (miniCenterY - rootH * 0.5f).coerceAtLeast(120f) else rootH * 0.40f
            val startScale = if (hasMiniBounds) 0.88f else 0.92f
            val expandScale = startScale + (1f - startScale) * p

            val dragFrac = (verticalDragY.value / (rootH * 0.55f)).coerceIn(0f, 1f)
            val containerScale = (1f - dragFrac * 0.08f) * expandScale
            val containerCorner = (((1f - p) * 26f) + (dragFrac * 32f)).dp

            val coverCornerDp = if (settings.smoothCornersEnabled) 28.dp else 14.dp
            val isVinylMode = settings.playerArtworkStyle == "vinyl"
            val artworkShape: androidx.compose.ui.graphics.Shape = remember(settings.playerArtworkStyle, coverCornerDp) {
                when (settings.playerArtworkStyle) {
                    "vinyl", "circle" -> CircleShape
                    "squircle" -> com.example.ui.theme.PolygonShape(com.example.ui.theme.ExpressivePolygons.Squircle)
                    else -> RoundedCornerShape(coverCornerDp)
                }
            }
        val vinylAngle = remember { Animatable(0f) }
        LaunchedEffect(isVinylMode, playbackState.isPlaying, settings.animationsLevel) {
            if (isVinylMode && playbackState.isPlaying && settings.animationsLevel != "minimal") {
                while (true) {
                    val start = vinylAngle.value % 360f
                    vinylAngle.snapTo(start)
                    vinylAngle.animateTo(
                        targetValue = start + 360f,
                        animationSpec = tween(durationMillis = 12000, easing = LinearEasing)
                    )
                }
            }
        }
        val coverSwipeX = remember { Animatable(0f) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = (0.64f * p * (1f - dragFrac)).coerceIn(0f, 0.64f)))
                .then(
                    if (settings.tapBackgroundDismissesPlayer && shouldShow) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = actions.onCollapse
                        )
                    } else Modifier
                )
        ) {
            Surface(
                shape = RoundedCornerShape(containerCorner),
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .offset { IntOffset(0, verticalDragY.value.roundToInt().coerceAtLeast(0)) }
                    .graphicsLayer {
                        scaleX = containerScale
                        scaleY = containerScale
                        translationX = startTransX * (1f - p)
                        translationY = startTransY * (1f - p)
                        alpha = (p * 1.15f).coerceIn(0f, 1f)
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .pointerInput(track.id, rootH) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (verticalDragY.value > 140f) {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    actions.onCollapse()
                                } else {
                                    coroutineScope.launch {
                                        verticalDragY.animateTo(
                                            0f,
                                            spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium)
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                coroutineScope.launch { verticalDragY.animateTo(0f) }
                            },
                            onVerticalDrag = { _, dragAmount ->
                                coroutineScope.launch {
                                    val next = (verticalDragY.value + dragAmount).coerceIn(0f, rootH)
                                    verticalDragY.snapTo(next)
                                }
                            }
                        )
                    },
                color = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onBackground
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    BlurredArtworkBackdrop(
                        artworkResName = track.artworkResName,
                        artworkUrl = track.artworkUrl,
                        blurEnabled = settings.blurEnabled && settings.frostedPlayerBackdrop,
                        blurRadiusDp = settings.blurRadiusDp,
                        surfaceTopTint = dynamicSurfaceTint,
                        accentTint = dynamicAccent,
                        frostedMode = settings.frostedPlayerBackdrop,
                        modifier = Modifier.fillMaxSize()
                    )

                    AnimatedContent(
                        targetState = showLyrics,
                        transitionSpec = {
                            if (settings.animationsLevel == "minimal") {
                                fadeIn(tween(140)) togetherWith fadeOut(tween(120))
                            } else {
                                (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f)) togetherWith
                                    (fadeOut(tween(180)) + scaleOut(targetScale = 0.94f))
                            }
                        },
                        label = "fullPlayerOrSyncedLyrics",
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) { lyricsMode ->
                        if (lyricsMode) {
                            SyncedLyricsView(
                                playbackState = playbackState,
                                accentColor = palette.vibrantAccent,
                                animationsLevel = settings.animationsLevel,
                                defaultImmersive = settings.immersiveLyricsMode,
                                fontScale = settings.lyricsFontSizeScale,
                                centerAligned = settings.lyricsCentered,
                                onTogglePlayPause = actions.onTogglePlayPause,
                                onSkipPrevious = actions.onSkipPrevious,
                                onSkipNext = actions.onSkipNext,
                                onSeekTo = actions.onSeekTo,
                                onEditLyrics = { showLyricsEditor = true },
                                onClose = { showLyrics = false }
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                // Top Drag Handle + Pixel Player Header Bar
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(42.dp)
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        PlayerTopCircleButton(
                                            icon = Icons.Filled.KeyboardArrowDown,
                                            contentDescription = strings.collapsePlayerCd,
                                            onClick = actions.onCollapse,
                                            modifier = Modifier.testTag("player_collapse_button")
                                        )

                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = if (playbackState.drivingModeEnabled) strings.drivingModeBadge else strings.nowPlayingHeader,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                SourceBadge(track = track)
                                                FormatBadge(format = track.audioFormat)
                                            }
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            PlayerTopCircleButton(
                                                icon = Icons.Filled.GraphicEq,
                                                contentDescription = strings.toolEqualizer,
                                                onClick = actions.onOpenEqualizer
                                            )
                                            PlayerTopCircleButton(
                                                icon = Icons.AutoMirrored.Filled.QueueMusic,
                                                contentDescription = strings.queueTitle,
                                                onClick = actions.onOpenQueue,
                                                modifier = Modifier.testTag("player_queue_button")
                                            )
                                        }
                                    }

                                    if (bluetoothInfo.isConnected) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        BluetoothBatteryChip(
                                            btInfo = bluetoothInfo,
                                            onClick = actions.onBluetoothChipClick
                                        )
                                    }
                                }

                                BoxWithConstraints(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                ) {
                                    val fitLimit = minOf(maxWidth, maxHeight).coerceAtLeast(210.dp)
                                    val requestedCoverDp = if (playbackState.drivingModeEnabled) {
                                        settings.playerCoverSizeDp.coerceIn(220f, 340f).dp
                                    } else {
                                        settings.playerCoverSizeDp.coerceIn(220f, 380f).dp
                                    }
                                    val stillCoverDp = minOf(requestedCoverDp, fitLimit)

                                    AnimatedContent(
                                        targetState = track,
                                        transitionSpec = {
                                            if (settings.animationsLevel == "minimal") {
                                                fadeIn(tween(140)) togetherWith fadeOut(tween(120))
                                            } else {
                                                (slideInHorizontally(tween(260)) { it / 5 } + fadeIn(tween(240))) togetherWith
                                                    (slideOutHorizontally(tween(180)) { -it / 5 } + fadeOut(tween(160)))
                                            }
                                        },
                                        label = "trackCoverSwitch"
                                    ) { activeTrack ->
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(stillCoverDp)
                                                .offset { IntOffset(coverSwipeX.value.roundToInt(), 0) }
                                                .pointerInput(activeTrack.id) {
                                                    detectTapGestures(
                                                        onDoubleTap = {
                                                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            actions.onTogglePlayPause()
                                                        }
                                                    )
                                                }
                                                .pointerInput(activeTrack.id, settings.swipeCoverToSkipEnabled) {
                                                    if (!settings.swipeCoverToSkipEnabled) return@pointerInput
                                                    detectHorizontalDragGestures(
                                                        onDragEnd = {
                                                            val dx = coverSwipeX.value
                                                            if (dx < -110f) {
                                                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                actions.onSkipNext()
                                                            } else if (dx > 110f) {
                                                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                actions.onSkipPrevious()
                                                            }
                                                            coroutineScope.launch {
                                                                coverSwipeX.animateTo(
                                                                    0f,
                                                                    spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium)
                                                                )
                                                            }
                                                        },
                                                        onDragCancel = {
                                                            coroutineScope.launch { coverSwipeX.animateTo(0f) }
                                                        },
                                                        onHorizontalDrag = { _, dragAmount ->
                                                            coroutineScope.launch {
                                                                coverSwipeX.snapTo((coverSwipeX.value + dragAmount).coerceIn(-220f, 220f))
                                                            }
                                                        }
                                                    )
                                                }
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .graphicsLayer {
                                                        if (isVinylMode) {
                                                            rotationZ = vinylAngle.value
                                                        }
                                                    }
                                            ) {
                                                TrackArtwork(
                                                    artworkResName = activeTrack.artworkResName,
                                                    artworkUrl = activeTrack.artworkUrl,
                                                    contentDescription = activeTrack.title,
                                                    shape = artworkShape,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .border(
                                                            width = if (isVinylMode) 4.dp else 1.dp,
                                                            color = if (isVinylMode) Color.Black.copy(alpha = 0.72f)
                                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                                                            shape = artworkShape
                                                        )
                                                )
                                                if (isVinylMode) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(56.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.Black.copy(alpha = 0.55f))
                                                            .border(1.5.dp, palette.vibrantAccent.copy(alpha = 0.75f), CircleShape)
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .clip(CircleShape)
                                                            .background(MaterialTheme.colorScheme.background)
                                                            .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    AnimatedContent(
                                        targetState = track,
                                        transitionSpec = {
                                            if (settings.animationsLevel == "minimal") {
                                                fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                                            } else {
                                                (slideInVertically(tween(240)) { it / 3 } + fadeIn(tween(220))) togetherWith
                                                    (slideOutVertically(tween(180)) { -it / 3 } + fadeOut(tween(160)))
                                            }
                                        },
                                        label = "playerTrackMeta",
                                        modifier = Modifier.weight(1f)
                                    ) { activeTrack ->
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = activeTrack.title,
                                                style = if (playbackState.drivingModeEnabled) {
                                                    MaterialTheme.typography.headlineMedium
                                                } else {
                                                    MaterialTheme.typography.headlineSmall
                                                },
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${activeTrack.artist} • ${activeTrack.album}",
                                                style = if (playbackState.drivingModeEnabled) {
                                                    MaterialTheme.typography.titleMedium
                                                } else {
                                                    MaterialTheme.typography.bodyMedium
                                                },
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    PlayerTopCircleButton(
                                        icon = if (track.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = strings.likeCd,
                                        checked = track.isLiked,
                                        onClick = { actions.onToggleLike(track) },
                                        modifier = Modifier.testTag("player_like_button")
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    PlayerTopCircleButton(
                                        icon = Icons.Filled.MoreVert,
                                        contentDescription = strings.trackActionsCd,
                                        onClick = { actions.onOpenTrackActions(track) },
                                        modifier = Modifier.testTag("player_more_button")
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                WavyProgressSeekBar(
                                    progress = liveFraction,
                                    isPlaying = playbackState.isPlaying,
                                    animationsLevel = settings.animationsLevel,
                                    totalDurationMs = durationMs,
                                    abLoopStartFraction = abStartFraction,
                                    abLoopEndFraction = abEndFraction,
                                    activeColor = dynamicAccent,
                                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                                    onSeekFraction = { frac -> actions.onSeekTo((frac * durationMs).toLong()) },
                                    modifier = Modifier.testTag("player_seek_slider")
                                )

                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = formatDuration(playbackState.positionMs),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (settings.showPlayerFileInfo) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f)
                                            ) {
                                                Text(
                                                    text = track.formatLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = dynamicAccent,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        val abStart = playbackState.abLoopStartMs
                                        val abEnd = playbackState.abLoopEndMs
                                        val abLabel = when {
                                            abStart == null -> strings.abLoopSetABtn
                                            abEnd == null -> "${strings.abLoopSetBBtn} (${formatDuration(abStart)})"
                                            else -> "${strings.abLoopActiveBtn} ${formatDuration(abStart)}–${formatDuration(abEnd)}"
                                        }
                                        val abActive = abStart != null
                                        Surface(
                                            onClick = actions.onToggleAbLoop,
                                            shape = CircleShape,
                                            color = if (abActive) MaterialTheme.colorScheme.tertiaryContainer
                                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier.testTag("player_ab_loop_button")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = abLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (abActive) MaterialTheme.colorScheme.onTertiaryContainer
                                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (abActive) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(
                                                        imageVector = Icons.Filled.Close,
                                                        contentDescription = strings.abLoopClearCd,
                                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .clickable(onClick = actions.onClearAbLoop)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Text(
                                        text = formatDuration(durationMs),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                val transportHeight = if (playbackState.drivingModeEnabled) 78.dp else 64.dp
                                val secondaryPillContainer = if (settings.adaptivePaletteEnabled) {
                                    lerp(MaterialTheme.colorScheme.secondaryContainer, dynamicSurfaceTint, 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                }
                                val secondaryPillContent = if (settings.adaptivePaletteEnabled) {
                                    if (secondaryPillContainer.luminance() > 0.45f) Color(0xFF141820) else Color(0xFFF3F6FA)
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                                val playPillContainer = if (settings.adaptivePaletteEnabled) {
                                    dynamicAccent
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                }
                                val playPillContent = if (settings.adaptivePaletteEnabled) {
                                    onDynamicAccent
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    PixelTransportPill(
                                        icon = Icons.Filled.SkipPrevious,
                                        contentDescription = strings.prevTrackCd,
                                        containerColor = secondaryPillContainer,
                                        contentColor = secondaryPillContent,
                                        cornerDp = 32f,
                                        height = transportHeight,
                                        onClick = actions.onSkipPrevious,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("player_prev_button")
                                    )

                                    val playCorner by animateDpAsState(
                                        targetValue = if (playbackState.isPlaying) 20.dp else 32.dp,
                                        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                                        label = "playPillCorner"
                                    )
                                    val playInteraction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = actions.onTogglePlayPause,
                                        interactionSource = playInteraction,
                                        shape = RoundedCornerShape(playCorner),
                                        color = playPillContainer,
                                        contentColor = playPillContent,
                                        modifier = Modifier
                                            .weight(1.36f)
                                            .height(transportHeight)
                                            .expressivePressBounce(playInteraction, pressedScale = 1.06f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("player_play_pause_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Crossfade(
                                                targetState = playbackState.isPlaying,
                                                animationSpec = tween(160),
                                                label = "playerPlayPauseCrossfade"
                                            ) { playing ->
                                                Icon(
                                                    imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                    contentDescription = if (playing) strings.pauseCd else strings.playCd,
                                                    modifier = Modifier.size(if (playbackState.drivingModeEnabled) 38.dp else 34.dp)
                                                )
                                            }
                                        }
                                    }

                                    PixelTransportPill(
                                        icon = Icons.Filled.SkipNext,
                                        contentDescription = strings.nextTrackCd,
                                        containerColor = secondaryPillContainer,
                                        contentColor = secondaryPillContent,
                                        cornerDp = 32f,
                                        height = transportHeight,
                                        onClick = actions.onSkipNext,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("player_next_button")
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                val timerSec = playbackState.sleepTimerRemainingSec
                                Surface(
                                    shape = RoundedCornerShape(28.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        DockToggleButton(
                                            icon = Icons.Filled.Shuffle,
                                            contentDescription = strings.shuffleCd,
                                            checked = playbackState.shuffleEnabled,
                                            activeTint = dynamicAccent,
                                            onClick = actions.onToggleShuffle,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("player_shuffle_button")
                                        )
                                        VerticalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f),
                                            modifier = Modifier.padding(vertical = 13.dp)
                                        )
                                        DockToggleButton(
                                            icon = Icons.Filled.Lyrics,
                                            contentDescription = strings.toolLyrics,
                                            checked = showLyrics,
                                            activeTint = dynamicAccent,
                                            onClick = { showLyrics = true },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("player_lyrics_button")
                                        )
                                        VerticalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f),
                                            modifier = Modifier.padding(vertical = 13.dp)
                                        )
                                        DockToggleButton(
                                            icon = if (playbackState.repeatMode == VolnaRepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                                            contentDescription = strings.repeatCd,
                                            checked = playbackState.repeatMode != VolnaRepeatMode.OFF,
                                            activeTint = dynamicAccent,
                                            onClick = actions.onCycleRepeat,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("player_repeat_button")
                                        )
                                        VerticalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f),
                                            modifier = Modifier.padding(vertical = 13.dp)
                                        )
                                        DockToggleButton(
                                            icon = Icons.Filled.Bedtime,
                                            contentDescription = strings.toolTimer,
                                            checked = timerSec != null,
                                            activeTint = dynamicAccent,
                                            onClick = actions.onOpenSleepTimer,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("player_timer_button")
                                        )
                                        VerticalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f),
                                            modifier = Modifier.padding(vertical = 13.dp)
                                        )
                                        val speedInteraction = remember { MutableInteractionSource() }
                                        val speedActive = playbackState.playbackSpeed != 1.0f
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .expressivePressBounce(speedInteraction, pressedScale = 1.06f)
                                                .clickable(
                                                    interactionSource = speedInteraction,
                                                    indication = androidx.compose.material3.ripple(bounded = false),
                                                    onClick = actions.onCycleSpeed
                                                )
                                                .testTag("player_speed_button")
                                        ) {
                                            Text(
                                                text = "${playbackState.playbackSpeed}x",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (speedActive) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (speedActive) dynamicAccent
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }

        if (showLyricsEditor) {
            LyricsEditorDialog(
                initialText = track.lyrics.orEmpty(),
                onDismiss = { showLyricsEditor = false },
                onSave = { updated ->
                    actions.onSaveLyrics(track.id, updated)
                    showLyricsEditor = false
                }
            )
        }
        }
    }
}

/**
 * Spotify-style docked landscape split-screen Now Playing pane for tablets.
 */
@Composable
fun SplitScreenPlayerPane(
    playbackState: PlaybackUiState,
    settings: VolnaSettingsState,
    bluetoothInfo: BluetoothAudioDeviceInfo,
    actions: PlayerOverlayActions,
    onExpandFullscreen: (openLyrics: Boolean) -> Unit,
    onHideSplitPane: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = rememberAppStrings()
    val track = playbackState.currentTrack ?: return
    val palette = rememberArtworkPalette(
        artworkResName = track.artworkResName,
        artworkUrl = track.artworkUrl,
        enabled = settings.adaptivePaletteEnabled,
        fallbackAccent = MaterialTheme.colorScheme.primary,
        fallbackTopTint = MaterialTheme.colorScheme.primaryContainer,
        fallbackBottomTint = MaterialTheme.colorScheme.surfaceContainerLow
    )
    val durationMs = playbackState.durationMs.coerceAtLeast(1L)
    val liveFraction = (playbackState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    val abStartFraction = playbackState.abLoopStartMs?.let { (it.toFloat() / durationMs).coerceIn(0f, 1f) }
    val abEndFraction = playbackState.abLoopEndMs?.let { (it.toFloat() / durationMs).coerceIn(0f, 1f) }
    val artCorner = if (settings.smoothCornersEnabled) 22.dp else 12.dp

    val splitAccent by animateColorAsState(
        targetValue = if (settings.adaptivePaletteEnabled) palette.vibrantAccent else MaterialTheme.colorScheme.primary,
        animationSpec = tween(320),
        label = "splitDynamicAccent"
    )
    val onSplitAccent = remember(splitAccent) {
        if (splitAccent.luminance() > 0.48f) Color(0xFF101318) else Color.White
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxHeight()
            .testTag("split_screen_player_pane")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            BlurredArtworkBackdrop(
                artworkResName = track.artworkResName,
                artworkUrl = track.artworkUrl,
                blurEnabled = settings.blurEnabled && settings.frostedPlayerBackdrop,
                blurRadiusDp = settings.blurRadiusDp,
                surfaceTopTint = palette.surfaceTopTint,
                accentTint = splitAccent,
                frostedMode = settings.frostedPlayerBackdrop,
                modifier = Modifier.fillMaxSize()
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PlayerTopCircleButton(
                        icon = Icons.Filled.Fullscreen,
                        contentDescription = strings.splitPlayerExpandCd,
                        onClick = { onExpandFullscreen(false) },
                        modifier = Modifier.testTag("split_player_expand")
                    )
                    if (bluetoothInfo.isConnected) {
                        BluetoothBatteryChip(
                            btInfo = bluetoothInfo,
                            compact = true,
                            onClick = actions.onBluetoothChipClick
                        )
                    } else {
                        Text(
                            text = strings.nowPlayingHeader,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    PlayerTopCircleButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = strings.splitPlayerDockCd,
                        onClick = onHideSplitPane,
                        modifier = Modifier.testTag("split_player_hide")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                TrackArtwork(
                    artworkResName = track.artworkResName,
                    artworkUrl = track.artworkUrl,
                    contentDescription = track.title,
                    shape = RoundedCornerShape(artCorner),
                    modifier = Modifier
                        .size(234.dp)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            RoundedCornerShape(artCorner)
                        )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { actions.onToggleLike(track) }) {
                        Icon(
                            imageVector = if (track.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = strings.likeCd,
                            tint = if (track.isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { actions.onOpenTrackActions(track) }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = strings.trackActionsCd)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                WavyProgressSeekBar(
                    progress = liveFraction,
                    isPlaying = playbackState.isPlaying,
                    animationsLevel = settings.animationsLevel,
                    totalDurationMs = durationMs,
                    abLoopStartFraction = abStartFraction,
                    abLoopEndFraction = abEndFraction,
                    activeColor = splitAccent,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                    onSeekFraction = { frac -> actions.onSeekTo((frac * durationMs).toLong()) }
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formatDuration(playbackState.positionMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (settings.showPlayerFileInfo) {
                        Text(
                            text = track.formatLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = splitAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = formatDuration(durationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PixelTransportPill(
                        icon = Icons.Filled.SkipPrevious,
                        contentDescription = strings.prevTrackCd,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        cornerDp = 26f,
                        height = 54.dp,
                        onClick = actions.onSkipPrevious,
                        modifier = Modifier.weight(1f)
                    )
                    val playInt = remember { MutableInteractionSource() }
                    Surface(
                        onClick = actions.onTogglePlayPause,
                        interactionSource = playInt,
                        shape = RoundedCornerShape(if (playbackState.isPlaying) 18.dp else 28.dp),
                        color = if (settings.adaptivePaletteEnabled) splitAccent else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (settings.adaptivePaletteEnabled) onSplitAccent else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(54.dp)
                            .expressivePressBounce(playInt, pressedScale = 1.06f)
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
                    PixelTransportPill(
                        icon = Icons.Filled.SkipNext,
                        contentDescription = strings.nextTrackCd,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        cornerDp = 26f,
                        height = 54.dp,
                        onClick = actions.onSkipNext,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                        DockToggleButton(
                            icon = Icons.Filled.Shuffle,
                            contentDescription = strings.shuffleCd,
                            checked = playbackState.shuffleEnabled,
                            onClick = actions.onToggleShuffle,
                            modifier = Modifier.weight(1f)
                        )
                        DockToggleButton(
                            icon = Icons.Filled.Lyrics,
                            contentDescription = strings.toolLyrics,
                            checked = false,
                            onClick = { onExpandFullscreen(true) },
                            modifier = Modifier.weight(1f)
                        )
                        DockToggleButton(
                            icon = if (playbackState.repeatMode == VolnaRepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                            contentDescription = strings.repeatCd,
                            checked = playbackState.repeatMode != VolnaRepeatMode.OFF,
                            onClick = actions.onCycleRepeat,
                            modifier = Modifier.weight(1f)
                        )
                        DockToggleButton(
                            icon = Icons.Filled.GraphicEq,
                            contentDescription = strings.toolEqualizer,
                            checked = false,
                            onClick = actions.onOpenEqualizer,
                            modifier = Modifier.weight(1f)
                        )
                        DockToggleButton(
                            icon = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = strings.queueTitle,
                            checked = false,
                            onClick = actions.onOpenQueue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerTopCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    checked: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = if (checked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (checked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .size(44.dp)
            .expressivePressBounce(interactionSource, pressedScale = 1.07f)
            .minimumInteractiveComponentSize()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun PixelTransportPill(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    cornerDp: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 64.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedCorner by animateDpAsState(
        targetValue = if (isPressed) 20.dp else cornerDp.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "transportCorner"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(animatedCorner),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .height(height)
            .expressivePressBounce(interactionSource, pressedScale = 1.05f)
            .minimumInteractiveComponentSize()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun DockToggleButton(
    icon: ImageVector,
    contentDescription: String,
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeTint: Color = MaterialTheme.colorScheme.primary
) {
    val interactionSource = remember { MutableInteractionSource() }
    val tint by animateColorAsState(
        targetValue = if (checked) activeTint else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200),
        label = "dockTint"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxHeight()
            .expressivePressBounce(interactionSource, pressedScale = 1.06f)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false),
                onClick = onClick
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun LyricsEditorDialog(
    initialText: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val strings = rememberAppStrings()
    var text by remember { mutableStateOf(initialText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.lyricsEditTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.lyricsEditHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    minLines = 5,
                    maxLines = 10,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(text) }) { Text(strings.lyricsSaveBtn) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EqualizerBottomSheet(
    eqState: AudioEffectsState,
    onDismiss: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectPreset: (EqPreset) -> Unit,
    onBandChange: (Int, Int) -> Unit,
    onBassBoostChange: (Int) -> Unit,
    onToggleLoudness: (Boolean) -> Unit,
    onLoudnessGainChange: (Int) -> Unit,
    onToggleVirtualizer: (Boolean) -> Unit,
    onVirtualizerStrengthChange: (Int) -> Unit,
    onStereoBalanceChange: (Float) -> Unit = {},
    onToggleMonoAudio: (Boolean) -> Unit = {},
    onToggleNormalizeVolume: (Boolean) -> Unit = {},
    onToggleSkipSilence: (Boolean) -> Unit = {},
    onAudioPitchChange: (Float) -> Unit = {},
    onResetDsp: () -> Unit = {},
    btDeviceName: String = "",
    savedDeviceProfiles: Map<String, DeviceEqProfile> = emptyMap(),
    onSaveProfileForDevice: (String) -> Unit = {},
    onApplyDeviceProfile: (String) -> Unit = {},
    onDeleteDeviceProfile: (String) -> Unit = {}
) {
    val strings = rememberAppStrings()
    val dbUnit = if (strings.isEnglish) "dB" else "дБ"

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = strings.menuEqualizer, style = MaterialTheme.typography.headlineSmall)
                Switch(checked = eqState.isEnabled, onCheckedChange = onToggleEnabled)
            }

            if (btDeviceName.isNotBlank() || savedDeviceProfiles.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.eqDeviceProfilesTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            if (btDeviceName.isNotBlank()) {
                                FilledTonalButton(
                                    onClick = { onSaveProfileForDevice(btDeviceName) },
                                    modifier = Modifier.testTag("eq_save_device_profile")
                                ) {
                                    Text(
                                        text = "${strings.eqSaveForDeviceBtn}: $btDeviceName",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (savedDeviceProfiles.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                savedDeviceProfiles.values.forEach { profile ->
                                    val isCurrentDevice = profile.deviceName == btDeviceName && btDeviceName.isNotBlank()
                                    InputChip(
                                        selected = isCurrentDevice,
                                        onClick = { onApplyDeviceProfile(profile.deviceName) },
                                        label = {
                                            Text(
                                                text = if (isCurrentDevice) "${profile.deviceName} • ${strings.eqProfileSavedBadge}"
                                                else profile.deviceName,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = strings.eqDeleteProfileCd,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { onDeleteDeviceProfile(profile.deviceName) }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EqPreset.entries) { preset ->
                    FilterChip(
                        selected = eqState.selectedPreset == preset && eqState.isEnabled,
                        onClick = { onSelectPreset(preset) },
                        label = { Text(strings.eqPresetName(preset)) }
                    )
                }
            }

            eqState.bandLevelsMillibels.forEachIndexed { idx, level ->
                val label = eqState.bandFreqLabels.getOrElse(idx) { "${idx + 1}" }
                val dbText = "%+.1f %s".format(level / 100f, dbUnit)
                Column {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = label, style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = dbText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = level.toFloat(),
                        onValueChange = { onBandChange(idx, it.toInt()) },
                        valueRange = eqState.minMillibels.toFloat()..eqState.maxMillibels.toFloat()
                    )
                }
            }

            Column {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = strings.settingsBassBoost, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${eqState.bassBoostStrength / 10}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = eqState.bassBoostStrength.toFloat(),
                    onValueChange = { onBassBoostChange(it.toInt()) },
                    valueRange = 0f..1000f
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(text = strings.settingsLoudnessTitle, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = strings.settingsLoudnessSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(checked = eqState.loudnessEnabled, onCheckedChange = onToggleLoudness)
            }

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
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = eqState.loudnessGainMb.toFloat(),
                        onValueChange = { onLoudnessGainChange(it.toInt()) },
                        valueRange = 0f..1500f
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SpatialAudioOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(text = strings.settingsSpatialTitle, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = strings.settingsSpatialSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(checked = eqState.virtualizerEnabled, onCheckedChange = onToggleVirtualizer)
            }

            AnimatedVisibility(visible = eqState.virtualizerEnabled) {
                Column {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = strings.settingsSpatialStrength, style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "${eqState.virtualizerStrength / 10}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = eqState.virtualizerStrength.toFloat(),
                        onValueChange = { onVirtualizerStrengthChange(it.toInt()) },
                        valueRange = 0f..1000f
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // Stereo L / R Balance Slider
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
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = strings.stereoBalanceTitle, style = MaterialTheme.typography.titleSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = balLabel,
                            style = MaterialTheme.typography.labelMedium,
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
                    modifier = Modifier.testTag("eq_stereo_balance_slider")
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

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Hearing, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(strings.monoAudioTitle, style = MaterialTheme.typography.titleSmall)
                        Text(strings.monoAudioSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Switch(checked = eqState.monoAudioEnabled, onCheckedChange = onToggleMonoAudio)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.normalizeVolumeTitle, style = MaterialTheme.typography.titleSmall)
                    Text(strings.normalizeVolumeSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = eqState.normalizeVolumeEnabled, onCheckedChange = onToggleNormalizeVolume)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.skipSilenceTitle, style = MaterialTheme.typography.titleSmall)
                    Text(strings.skipSilenceSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = eqState.skipSilenceEnabled, onCheckedChange = onToggleSkipSilence)
            }

            Column {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.audioPitchTitle, style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        text = "%.2fx".format(eqState.audioPitch),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = eqState.audioPitch,
                    onValueChange = onAudioPitchChange,
                    valueRange = 0.75f..1.25f
                )
            }

            OutlinedButton(
                onClick = onResetDsp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("eq_reset_dsp_button")
            ) {
                Text(strings.settingsResetDspBtn)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerBottomSheet(
    remainingSec: Int?,
    onDismiss: () -> Unit,
    onSelectMinutes: (Int?) -> Unit,
    fadeOutEnabled: Boolean = true,
    onToggleFadeOut: (Boolean) -> Unit = {}
) {
    val strings = rememberAppStrings()
    val presets = listOf(10, 15, 30, 45, 60)
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(text = strings.sleepTimerTitle, style = MaterialTheme.typography.headlineSmall)
            if (remainingSec != null) {
                Text(
                    text = "${strings.sleepPauseInPrefix} ${formatDuration(remainingSec * 1000L)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = strings.sleepTimerFadeOutTitle, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = strings.sleepTimerFadeOutSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = fadeOutEnabled,
                        onCheckedChange = onToggleFadeOut,
                        modifier = Modifier.testTag("sleep_timer_fadeout_switch")
                    )
                }
            }
            presets.forEach { mins ->
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        onSelectMinutes(mins)
                        onDismiss()
                    },
                    interactionSource = interaction,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressivePressBounce(interaction, pressedScale = 1.035f)
                ) {
                    Text(
                        text = "$mins ${strings.minutesUnit}",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            if (remainingSec != null) {
                OutlinedButton(
                    onClick = {
                        onSelectMinutes(null)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.disableTimer)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun TrackInfoDialog(
    track: Track,
    onDismiss: () -> Unit
) {
    val strings = rememberAppStrings()
    val kbpsUnit = if (strings.isEnglish) "kbps" else "кбит/с"
    val hzUnit = if (strings.isEnglish) "Hz" else "Гц"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(track.title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${strings.trackInfoArtist}: ${track.artist}", style = MaterialTheme.typography.bodyMedium)
                Text("${strings.trackInfoAlbum}: ${track.album}", style = MaterialTheme.typography.bodyMedium)
                Text("${strings.trackInfoFormat}: ${track.audioFormat}", style = MaterialTheme.typography.bodyMedium)
                if (track.bitrateKbps > 0) {
                    Text("${strings.trackInfoBitrate}: ${track.bitrateKbps} $kbpsUnit", style = MaterialTheme.typography.bodyMedium)
                }
                Text("${strings.trackInfoSampleRate}: ${track.sampleRateHz} $hzUnit", style = MaterialTheme.typography.bodyMedium)
                Text("${strings.trackInfoDuration}: ${formatDuration(track.durationMs)}", style = MaterialTheme.typography.bodyMedium)
                Text("${strings.trackInfoPlays}: ${track.playCount}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = if (track.isPlayableOffline) strings.trackInfoStatusOffline else strings.trackInfoStatusOnline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.closeBtn) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueBottomSheet(
    playbackState: PlaybackUiState,
    showQueueHistory: Boolean = false,
    onDismiss: () -> Unit,
    onSelectIndex: (Int) -> Unit,
    onMoveItem: (Int, Int) -> Unit,
    onRemoveIndex: (Int) -> Unit,
    onShuffleUpcoming: () -> Unit,
    onClearUpcoming: () -> Unit,
    onSaveAsPlaylist: (String) -> Unit
) {
    val strings = rememberAppStrings()
    var showSaveDialog by remember { mutableStateOf(false) }

    val displayedItems = remember(playbackState.queue, playbackState.currentQueueIndex, showQueueHistory) {
        val indexed = playbackState.queue.mapIndexed { idx, track -> idx to track }
        if (showQueueHistory || playbackState.currentQueueIndex <= 0) {
            indexed
        } else {
            indexed.drop(playbackState.currentQueueIndex.coerceIn(0, indexed.size))
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "${strings.queueTitle} (${playbackState.queue.size})",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )

            if (playbackState.queue.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    item {
                        FilledTonalButton(onClick = onShuffleUpcoming, enabled = playbackState.queue.size > 2) {
                            Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.queueShuffleBtn)
                        }
                    }
                    item {
                        FilledTonalButton(onClick = { showSaveDialog = true }) {
                            Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.queueSavePlaylistBtn)
                        }
                    }
                    item {
                        OutlinedButton(onClick = onClearUpcoming, enabled = playbackState.queue.size > 1) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.queueClearBtn)
                        }
                    }
                }
            }

            if (displayedItems.isEmpty()) {
                Text(
                    text = strings.queueEmpty,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.height(360.dp)) {
                    items(displayedItems, key = { (idx, t) -> "${idx}_${t.id}" }) { (index, track) ->
                        val isCurrent = index == playbackState.currentQueueIndex
                        val isPlayedHistory = index < playbackState.currentQueueIndex
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    when {
                                        isCurrent -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                        isPlayedHistory -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f)
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                )
                                .clickable { onSelectIndex(index) }
                                .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
                        ) {
                            TrackArtwork(
                                artworkResName = track.artworkResName,
                                artworkUrl = track.artworkUrl,
                                contentDescription = track.title,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(46.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${track.artist} • ${track.audioFormat}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (index > 0) {
                                IconButton(
                                    onClick = { onMoveItem(index, index - 1) },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(Icons.Filled.ArrowUpward, contentDescription = strings.moveUpCd, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (index < playbackState.queue.lastIndex) {
                                IconButton(
                                    onClick = { onMoveItem(index, index + 1) },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(Icons.Filled.ArrowDownward, contentDescription = strings.moveDownCd, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (playbackState.queue.size > 1) {
                                IconButton(
                                    onClick = { onRemoveIndex(index) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = strings.removeFromQueueCd)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var playlistTitle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(strings.newPlaylist, style = MaterialTheme.typography.headlineSmall) },
            text = {
                OutlinedTextField(
                    value = playlistTitle,
                    onValueChange = { playlistTitle = it },
                    label = { Text(strings.playlistNameLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (playlistTitle.isNotBlank()) {
                            onSaveAsPlaylist(playlistTitle)
                            showSaveDialog = false
                        }
                    },
                    enabled = playlistTitle.isNotBlank()
                ) {
                    Text(strings.createBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text(strings.cancelBtn) }
            }
        )
    }
}
