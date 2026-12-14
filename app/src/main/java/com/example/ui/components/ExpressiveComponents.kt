package com.example.ui.components

import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BluetoothAudio
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DownloadStatus
import com.example.data.model.SpotifyAuthState
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.player.BluetoothAudioDeviceInfo
import com.example.player.VolnaStereoDspProcessor
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.MorphPolygonShape
import com.example.ui.theme.PolygonShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

enum class NavTabKind {
    HOME,
    SEARCH,
    LIBRARY
}

fun resolveDrawableRes(resName: String?): Int = when (resName) {
    "img_cover_midnight_1796959185385" -> R.drawable.img_cover_midnight_1796959185385
    "img_cover_lofi_1796959185725" -> R.drawable.img_cover_lofi_1796959185725
    "img_cover_synth_1796959185538" -> R.drawable.img_cover_synth_1796959185538
    "img_cover_acoustic_1796959186189" -> R.drawable.img_cover_acoustic_1796959186189
    else -> R.drawable.img_cover_midnight_1796959185385
}

fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}

@Composable
fun Modifier.expressivePressBounce(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 1.045f
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow),
        label = "pressBounce"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Custom animated Bottom Navigation icons for Home, Search, and Library.
 * Each tab runs a distinct spring animation when selected!
 */
@Composable
fun AnimatedBottomNavIcon(
    kind: NavTabKind,
    selected: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    animationsLevel: String = "expressive",
    tapTick: Int = 0
) {
    val bounceAnim = remember { Animatable(0f) }
    var wasSelected by remember { mutableStateOf(selected) }
    var lastTapTick by remember { mutableIntStateOf(tapTick) }
    val fillProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow),
        label = "navFill"
    )

    LaunchedEffect(selected, tapTick) {
        val shouldAnimate = (tapTick != lastTapTick) || (selected && !wasSelected)
        wasSelected = selected
        lastTapTick = tapTick
        if (shouldAnimate && animationsLevel != "minimal") {
            bounceAnim.snapTo(0f)
            bounceAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.40f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        } else {
            bounceAnim.snapTo(if (selected) 1f else 0f)
        }
    }

    val pulse = bounceAnim.value

    Canvas(modifier = modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val strokeW = 2.dp.toPx()

        when (kind) {
            NavTabKind.HOME -> {
                // Roof lifts & house bounces joyfully on every tap
                val hopY = -sin(pulse * PI).toFloat() * 3.6.dp.toPx()
                val roofFlare = 1f + sin(pulse * PI).toFloat() * 0.18f
                val houseScale = 1f + sin(pulse * PI).toFloat() * 0.16f

                scale(scaleX = houseScale, scaleY = houseScale, pivot = center) {
                    translate(top = hopY) {
                        val housePath = Path().apply {
                            moveTo(w * 0.5f, h * 0.14f)
                            lineTo(w * 0.88f, h * 0.46f)
                            lineTo(w * 0.80f, h * 0.46f)
                            lineTo(w * 0.80f, h * 0.86f)
                            lineTo(w * 0.20f, h * 0.86f)
                            lineTo(w * 0.20f, h * 0.46f)
                            lineTo(w * 0.12f, h * 0.46f)
                            close()
                        }
                        if (fillProgress > 0.08f) {
                            drawPath(
                                path = housePath,
                                color = tint.copy(alpha = 0.22f * fillProgress)
                            )
                        }
                        drawPath(
                            path = housePath,
                            color = tint,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )

                        // Animated roof accent line
                        scale(scaleX = roofFlare, scaleY = 1f, pivot = Offset(w * 0.5f, h * 0.3f)) {
                            val roofPath = Path().apply {
                                moveTo(w * 0.10f, h * 0.45f)
                                lineTo(w * 0.50f, h * 0.13f)
                                lineTo(w * 0.90f, h * 0.45f)
                            }
                            drawPath(
                                path = roofPath,
                                color = tint,
                                style = Stroke(width = strokeW * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }

                        // Warm arched doorway fills on selection
                        val doorW = w * 0.24f
                        val doorH = h * (0.28f + 0.04f * fillProgress)
                        drawRoundRect(
                            color = tint.copy(alpha = 0.35f + 0.65f * fillProgress),
                            topLeft = Offset(w * 0.5f - doorW / 2f, h * 0.86f - doorH),
                            size = Size(doorW, doorH),
                            cornerRadius = CornerRadius(doorW / 2f, doorW / 2f)
                        )
                    }
                }
            }

            NavTabKind.SEARCH -> {
                // Magnifying glass zooms & swings playfully + lens glint flash
                val swingDeg = -sin(pulse * PI).toFloat() * 28f
                val zoomScale = 1f + sin(pulse * PI).toFloat() * 0.22f
                val lensCenter = Offset(w * 0.44f, h * 0.44f)
                val lensRadius = w * 0.27f

                scale(scaleX = zoomScale, scaleY = zoomScale, pivot = center) {
                    rotate(degrees = swingDeg, pivot = center) {
                        if (fillProgress > 0.08f) {
                            drawCircle(
                                color = tint.copy(alpha = 0.20f * fillProgress),
                                radius = lensRadius,
                                center = lensCenter
                            )
                        }
                        drawCircle(
                            color = tint,
                            radius = lensRadius,
                            center = lensCenter,
                            style = Stroke(width = strokeW * 1.1f)
                        )
                        // Handle
                        drawLine(
                            color = tint,
                            start = Offset(w * 0.64f, h * 0.64f),
                            end = Offset(w * 0.86f, h * 0.86f),
                            strokeWidth = strokeW * 1.35f,
                            cap = StrokeCap.Round
                        )
                        // Inner sparkle / glint dot when selected
                        if (fillProgress > 0.15f) {
                            val glintR = (1.6f + sin(pulse * PI).toFloat() * 1.4f).dp.toPx()
                            drawCircle(
                                color = tint.copy(alpha = fillProgress),
                                radius = glintR,
                                center = Offset(w * 0.38f, h * 0.38f)
                            )
                        }
                    }
                }
            }

            NavTabKind.LIBRARY -> {
                // Stacked music spines fan/tilt & eighth note hops on selection
                val tiltDeg = sin(pulse * PI).toFloat() * 18f
                val noteHopY = -sin(pulse * PI).toFloat() * 4.dp.toPx()
                val noteScale = 1f + sin(pulse * PI).toFloat() * 0.20f

                scale(scaleX = noteScale, scaleY = noteScale, pivot = center) {
                    // Left standing spine
                    drawRoundRect(
                        color = tint.copy(alpha = if (selected) 1f else 0.78f),
                        topLeft = Offset(w * 0.16f, h * 0.22f),
                        size = Size(w * 0.14f, h * 0.60f),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        style = if (selected) Stroke(width = strokeW * 0.4f) else Stroke(width = strokeW * 0.8f)
                    )
                    if (fillProgress > 0.1f) {
                        drawRoundRect(
                            color = tint.copy(alpha = fillProgress),
                            topLeft = Offset(w * 0.16f, h * 0.22f),
                            size = Size(w * 0.14f, h * 0.60f),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }

                    // Middle spine
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(w * 0.38f, h * 0.16f),
                        size = Size(w * 0.14f, h * 0.66f),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        style = Stroke(width = strokeW * 0.9f)
                    )

                    // Right leaning shelf/book that swings dynamically on tap
                    rotate(degrees = -12f - tiltDeg, pivot = Offset(w * 0.68f, h * 0.80f)) {
                        drawRoundRect(
                            color = tint,
                            topLeft = Offset(w * 0.62f, h * 0.22f),
                            size = Size(w * 0.15f, h * 0.58f),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                            style = if (selected) Stroke(width = strokeW * 0.4f) else Stroke(width = strokeW * 0.9f)
                        )
                        if (fillProgress > 0.1f) {
                            drawRoundRect(
                                color = tint.copy(alpha = 0.85f * fillProgress),
                                topLeft = Offset(w * 0.62f, h * 0.22f),
                                size = Size(w * 0.15f, h * 0.58f),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                        }
                    }

                    // Bouncing music accent dot
                    translate(top = noteHopY) {
                        drawCircle(
                            color = tint,
                            radius = (2.2f + 0.8f * fillProgress).dp.toPx(),
                            center = Offset(w * 0.45f, h * 0.38f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrackArtwork(
    artworkResName: String?,
    artworkUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (!artworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = painterResource(resolveDrawableRes(artworkResName)),
                placeholder = painterResource(resolveDrawableRes(artworkResName))
            )
        } else {
            Image(
                painter = painterResource(resolveDrawableRes(artworkResName)),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Full-bleed blurred album artwork backdrop with configurable toggle & radius.
 */
@Composable
fun BlurredArtworkBackdrop(
    artworkResName: String?,
    artworkUrl: String?,
    modifier: Modifier = Modifier,
    blurEnabled: Boolean = false,
    blurRadiusDp: Float = 24f,
    scrimAlphaTop: Float = 0.72f,
    scrimAlphaBottom: Float = 0.96f,
    surfaceTopTint: Color = MaterialTheme.colorScheme.primaryContainer,
    accentTint: Color = MaterialTheme.colorScheme.tertiaryContainer,
    frostedMode: Boolean = true
) {
    val bgTint = MaterialTheme.colorScheme.background
    val canHardwareBlur = frostedMode && blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Crossfade(
        targetState = artworkResName to artworkUrl,
        animationSpec = tween(420),
        label = "backdropCrossfade",
        modifier = modifier
    ) { (targetResName, targetArtUrl) ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (canHardwareBlur) {
                val safeRadius = blurRadiusDp.coerceIn(10f, 40f)
                TrackArtwork(
                    artworkResName = targetResName,
                    artworkUrl = targetArtUrl,
                    contentDescription = "",
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(safeRadius.dp)
                )
            }

            val topStop = when {
                canHardwareBlur -> surfaceTopTint.copy(alpha = 0.44f)
                frostedMode -> surfaceTopTint.copy(alpha = 0.56f)
                else -> surfaceTopTint.copy(alpha = 0.22f)
            }
            val midStop = when {
                canHardwareBlur -> bgTint.copy(alpha = (scrimAlphaTop * 0.72f).coerceIn(0.32f, 0.78f))
                frostedMode -> accentTint.copy(alpha = 0.28f)
                else -> bgTint.copy(alpha = 0.74f)
            }
            val lowStop = bgTint.copy(alpha = if (frostedMode) scrimAlphaBottom.coerceAtMost(0.92f) else 0.96f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(topStop, midStop, lowStop, bgTint)
                        )
                    )
            )
        }
    }
}

/**
 * Spotify-style top-right Account Avatar Button replacing the old cloud icon.
 */
@Composable
fun AccountAvatarButton(
    authState: SpotifyAuthState,
    offlineOnlyMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = rememberAppStrings()
    val interactionSource = remember { MutableInteractionSource() }
    val statusColor by animateColorAsState(
        targetValue = when {
            offlineOnlyMode -> MaterialTheme.colorScheme.outline
            authState.isConnected -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.tertiary
        },
        animationSpec = tween(260),
        label = "avatarStatusColor"
    )

    Box(
        modifier = modifier
            .expressivePressBounce(interactionSource, pressedScale = 1.07f)
            .size(48.dp)
            .minimumInteractiveComponentSize()
    ) {
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier
                .size(42.dp)
                .align(Alignment.Center)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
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
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = strings.accountMenuTitle,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .size(12.dp)
                .align(Alignment.BottomEnd)
                .padding(1.dp)
                .clip(CircleShape)
                .background(statusColor)
                .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
        )
    }
}

/**
 * Android 17 / Material 3 Expressive morphing Play/Pause button.
 * Note: Upright orientation always (zero tilt/rotation on pause per user request).
 */
@Composable
fun ExpressivePlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    iconSize: Dp = 40.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val strings = rememberAppStrings()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val morph = remember {
        Morph(ExpressivePolygons.SoftCircle, ExpressivePolygons.Squircle)
    }

    val morphProgress by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.64f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "playPauseMorph"
    )

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 1.07f else if (isPlaying) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium),
        label = "playPauseScale"
    )

    val shape = remember(morphProgress) {
        MorphPolygonShape(morph, morphProgress)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            containerColor.copy(alpha = if (isPlaying) 0.32f else 0.18f),
                            Color.Transparent
                        )
                    ),
                    radius = this.size.maxDimension * 0.72f
                )
            }
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
    ) {
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = shape,
            color = containerColor,
            contentColor = contentColor,
            modifier = Modifier
                .fillMaxSize()
                .minimumInteractiveComponentSize()
        ) {
            Box(contentAlignment = Alignment.Center) {
                Crossfade(
                    targetState = isPlaying,
                    animationSpec = tween(160),
                    label = "playPauseIconCrossfade"
                ) { playing ->
                    Icon(
                        imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playing) strings.pauseCd else strings.playCd,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}

@Composable
fun ExpressiveShapeIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    checked: Boolean = false,
    restPolygon: RoundedPolygon = ExpressivePolygons.SoftCircle,
    activePolygon: RoundedPolygon = ExpressivePolygons.Squircle,
    size: Dp = 52.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    activeContainerColor: Color = MaterialTheme.colorScheme.tertiaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    activeContentColor: Color = MaterialTheme.colorScheme.onTertiaryContainer
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val morph = remember(restPolygon, activePolygon) { Morph(restPolygon, activePolygon) }

    val progress by animateFloatAsState(
        targetValue = if (checked || isPressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "shapeIconMorph"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 1.07f else if (checked) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMedium),
        label = "shapeIconScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (checked) activeContainerColor else containerColor,
        animationSpec = tween(220),
        label = "shapeIconBg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (checked) activeContentColor else contentColor,
        animationSpec = tween(220),
        label = "shapeIconFg"
    )

    val shape = remember(morph, progress) { MorphPolygonShape(morph, progress) }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = bgColor,
        contentColor = fgColor,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .minimumInteractiveComponentSize()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun ExpressiveShapedButton(
    label: String,
    icon: ImageVector,
    polygon: RoundedPolygon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMedium),
        label = "shapedBtnScale"
    )
    val tilt by animateFloatAsState(
        targetValue = if (isPressed) -5f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "shapedBtnTilt"
    )
    val shape = remember(polygon) { PolygonShape(polygon) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationZ = tilt
        }
    ) {
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = shape,
            color = containerColor,
            contentColor = contentColor,
            modifier = Modifier
                .size(58.dp)
                .minimumInteractiveComponentSize()
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun <T> ExpressiveFilterGroup(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 2.dp)
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = contentPadding
    ) {
        itemsIndexed(options, key = { idx, item -> "${idx}_${item.first}" }) { index, (value, title) ->
            val isSelected = value == selected
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            val cornerRadius by animateDpAsState(
                targetValue = if (isSelected) 22.dp else if (isPressed) 18.dp else 14.dp,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                label = "filterRadius"
            )
            val horizontalPadding by animateDpAsState(
                targetValue = if (isSelected) 18.dp else 15.dp,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                label = "filterPadding"
            )
            val buttonScale by animateFloatAsState(
                targetValue = if (isPressed) 1.045f else 1f,
                animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium),
                label = "filterScale"
            )
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh,
                animationSpec = tween(200),
                label = "filterBg"
            )
            val fgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(200),
                label = "filterFg"
            )

            Surface(
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelect(value)
                },
                interactionSource = interactionSource,
                shape = RoundedCornerShape(cornerRadius),
                color = bgColor,
                contentColor = fgColor,
                border = if (isSelected) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
                } else null,
                modifier = Modifier
                    .height(42.dp)
                    .graphicsLayer {
                        scaleX = buttonScale
                        scaleY = buttonScale
                    }
                    .minimumInteractiveComponentSize()
                    .testTag("filter_${index}_${title}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = fgColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun WavyProgressSeekBar(
    progress: Float,
    isPlaying: Boolean,
    onSeekFraction: (Float) -> Unit,
    modifier: Modifier = Modifier,
    animationsLevel: String = "expressive",
    totalDurationMs: Long = 0L,
    abLoopStartFraction: Float? = null,
    abLoopEndFraction: Float? = null,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    loopColor: Color = MaterialTheme.colorScheme.tertiary
) {
    val density = LocalDensity.current
    val padPx = remember(density) { with(density) { 10.dp.toPx() } }
    var widthPx by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(progress.coerceIn(0f, 1f)) }
    val interpolatedProgressState = remember { mutableFloatStateOf(progress.coerceIn(0f, 1f)) }
    val latestProgress by rememberUpdatedState(progress.coerceIn(0f, 1f))
    val latestDragFraction by rememberUpdatedState(dragFraction)

    LaunchedEffect(isPlaying, isDragging, totalDurationMs) {
        if (isDragging) {
            snapshotFlow { latestDragFraction }.collect { frac ->
                interpolatedProgressState.floatValue = frac
            }
            return@LaunchedEffect
        }
        if (!isPlaying || totalDurationMs <= 0L) {
            snapshotFlow { latestProgress }.collect { clamped ->
                interpolatedProgressState.floatValue = clamped
            }
            return@LaunchedEffect
        }

        var lastSyncedProgress = latestProgress
        val startDelta = abs(lastSyncedProgress - interpolatedProgressState.floatValue)
        if (startDelta > 0.035f) {
            interpolatedProgressState.floatValue = lastSyncedProgress
        }
        var prevFrameMs = withFrameMillis { it }
        val fractionPerMs = 1f / totalDurationMs.toFloat()
        while (true) {
            withFrameMillis { frameMs ->
                val dtMs = (frameMs - prevFrameMs).coerceIn(0L, 120L)
                prevFrameMs = frameMs

                val incoming = latestProgress
                var current = interpolatedProgressState.floatValue
                if (abs(incoming - lastSyncedProgress) > 0.0002f) {
                    val delta = abs(incoming - current)
                    current = if (delta > 0.035f) {
                        incoming
                    } else {
                        current + (incoming - current) * 0.45f
                    }
                    lastSyncedProgress = incoming
                }
                interpolatedProgressState.floatValue = (current + dtMs * fractionPerMs).coerceIn(0f, 1f)
            }
        }
    }

    val animateWave = isPlaying && !isDragging && animationsLevel != "minimal"

    val amplitudeState = animateFloatAsState(
        targetValue = if (animateWave) (if (animationsLevel == "expressive") 1.0f else 0.72f) else 0f,
        animationSpec = spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessMediumLow),
        label = "waveAmp"
    )

    val waveInfinite = rememberInfiniteTransition(label = "wavySeek")
    val waveInfinitePhaseState = waveInfinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(920, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val thumbRadiusState = animateDpAsState(
        targetValue = if (isDragging) 10.5.dp else 7.dp,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "thumbRadius"
    )
    val reusablePath = remember { Path() }

    fun mapXToFraction(xPx: Float): Float {
        val usable = (widthPx - padPx * 2f).coerceAtLeast(1f)
        return ((xPx - padPx) / usable).coerceIn(0f, 1f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(padPx) {
                detectTapGestures { offset ->
                    val frac = mapXToFraction(offset.x)
                    interpolatedProgressState.floatValue = frac
                    onSeekFraction(frac)
                }
            }
            .pointerInput(padPx) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        val frac = mapXToFraction(offset.x)
                        dragFraction = frac
                        interpolatedProgressState.floatValue = frac
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val frac = mapXToFraction(change.position.x)
                        dragFraction = frac
                        interpolatedProgressState.floatValue = frac
                    },
                    onDragEnd = {
                        val finalFrac = dragFraction
                        interpolatedProgressState.floatValue = finalFrac
                        onSeekFraction(finalFrac)
                        isDragging = false
                    },
                    onDragCancel = {
                        isDragging = false
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val displayProgress = (if (isDragging) dragFraction else interpolatedProgressState.floatValue).coerceIn(0f, 1f)
            val amplitude = amplitudeState.value
            val wavePhase = if (animateWave || amplitude > 0.01f) waveInfinitePhaseState.value else 0f
            val thumbRadius = thumbRadiusState.value

            val cy = size.height / 2f
            val pad = padPx
            val usableW = (size.width - pad * 2f).coerceAtLeast(1f)
            val activeEndX = pad + usableW * displayProgress

            drawLine(
                color = trackColor,
                start = Offset(activeEndX, cy),
                end = Offset(size.width - pad, cy),
                strokeWidth = if (isDragging) 5.dp.toPx() else 4.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Draw A-B loop highlight range & markers if set
            if (abLoopStartFraction != null) {
                val ax = pad + usableW * abLoopStartFraction.coerceIn(0f, 1f)
                if (abLoopEndFraction != null) {
                    val bx = pad + usableW * abLoopEndFraction.coerceIn(0f, 1f)
                    drawLine(
                        color = loopColor.copy(alpha = 0.45f),
                        start = Offset(ax, cy),
                        end = Offset(bx, cy),
                        strokeWidth = 9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = loopColor,
                        radius = 4.5.dp.toPx(),
                        center = Offset(bx, cy)
                    )
                }
                drawCircle(
                    color = loopColor,
                    radius = 4.5.dp.toPx(),
                    center = Offset(ax, cy)
                )
            }

            if (activeEndX > pad + 1f) {
                val activeStroke = if (isDragging) 5.5.dp.toPx() else 4.5.dp.toPx()
                if (amplitude <= 0.01f) {
                    drawLine(
                        color = activeColor,
                        start = Offset(pad, cy),
                        end = Offset(activeEndX, cy),
                        strokeWidth = activeStroke,
                        cap = StrokeCap.Round
                    )
                } else {
                    reusablePath.reset()
                    val ampPx = 3.8.dp.toPx() * amplitude
                    val waveLenPx = 26.dp.toPx()
                    val step = 2.dp.toPx()
                    var x = pad
                    reusablePath.moveTo(x, cy + ampPx * sin((x / waveLenPx) * 2f * PI.toFloat() - wavePhase))
                    while (x < activeEndX) {
                        x = (x + step).coerceAtMost(activeEndX)
                        val y = cy + ampPx * sin((x / waveLenPx) * 2f * PI.toFloat() - wavePhase)
                        reusablePath.lineTo(x, y)
                    }
                    drawPath(
                        path = reusablePath,
                        color = activeColor,
                        style = Stroke(width = activeStroke, cap = StrokeCap.Round)
                    )
                }
            }

            if (isDragging) {
                drawCircle(
                    color = activeColor.copy(alpha = 0.22f),
                    radius = thumbRadius.toPx() * 1.45f,
                    center = Offset(activeEndX, cy)
                )
            }
            val thumbH = thumbRadius.toPx() * 2.35f
            val thumbW = if (isDragging) 6.dp.toPx() else 5.dp.toPx()
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(activeEndX - thumbW / 2f, cy - thumbH / 2f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbW / 2f, thumbW / 2f)
            )
        }

        if (isDragging && totalDurationMs > 0L) {
            val usableW = (widthPx - padPx * 2f).coerceAtLeast(1f)
            val thumbCenterX = padPx + usableW * dragFraction.coerceIn(0f, 1f)
            val halfPillPx = with(density) { 28.dp.toPx() }
            val clampedX = (thumbCenterX - halfPillPx).coerceIn(0f, (widthPx - halfPillPx * 2f).coerceAtLeast(0f))
            val liftYPx = with(density) { (-28).dp.roundToPx() }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .widthIn(min = 56.dp)
                    .offset { IntOffset(clampedX.roundToInt(), liftYPx) }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = formatDuration((dragFraction.coerceIn(0f, 1f) * totalDurationMs).toLong()),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun LiveAudioVisualizer(
    isPlaying: Boolean,
    barColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    barCount: Int = 28,
    meterBars: List<Float> = emptyList()
) {
    val activityScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.16f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow),
        label = "visualizerActivity"
    )
    val vizInfinite = rememberInfiniteTransition(label = "visualizer")
    val vizAnimated by vizInfinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1280, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "visualizerPhase"
    )
    val phase = if (isPlaying || activityScale > 0.18f) vizAnimated else 0f

    val hasLiveEnergy = isPlaying && meterBars.isNotEmpty() && meterBars.any { it > 0.08f }

    Canvas(modifier = modifier) {
        val totalWidth = size.width
        val maxH = size.height
        val slotWidth = totalWidth / barCount
        val barWidth = (slotWidth * 0.54f).coerceAtLeast(3.dp.toPx())

        for (i in 0 until barCount) {
            val wave1 = sin(phase + i * 0.52f)
            val wave2 = kotlin.math.cos(phase * 1.4f - i * 0.36f)
            val synthNorm = ((wave1 + wave2) * 0.25f + 0.5f).coerceIn(0.15f, 1f)
            val liveNorm = if (hasLiveEnergy) {
                val mirrorIdx = ((i * meterBars.size) / barCount).coerceIn(0, meterBars.lastIndex)
                (meterBars[mirrorIdx] * 0.72f + synthNorm * 0.35f).coerceIn(0.15f, 1f)
            } else synthNorm
            val barHeight = (maxH * liveNorm * activityScale).coerceAtLeast(4.dp.toPx())
            val left = i * slotWidth + (slotWidth - barWidth) / 2f
            val top = (maxH - barHeight) / 2f
            val color = if (i % 3 == 0) secondaryColor else barColor
            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun CompactPlayingBars(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    meterBars: List<Float> = emptyList()
) {
    val miniBarsInfinite = rememberInfiniteTransition(label = "miniBars")
    val miniBarsPhase by miniBarsInfinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "miniBarsPhase"
    )
    val t = if (isPlaying) miniBarsPhase else 0f

    Canvas(modifier = modifier.size(16.dp)) {
        val barW = size.width / 5f
        for (i in 0 until 3) {
            val meterBoost = meterBars.getOrNull(i * 3)?.takeIf { it > 0.08f }
            val frac = if (isPlaying) {
                if (meterBoost != null) {
                    (0.32f + 0.68f * meterBoost).coerceIn(0.25f, 1f)
                } else {
                    (0.45f + 0.55f * kotlin.math.abs(sin(t + i * 0.9f))).coerceIn(0.25f, 1f)
                }
            } else 0.35f
            val h = size.height * frac
            val x = i * barW * 1.6f
            drawRoundRect(
                color = color,
                topLeft = Offset(x, size.height - h),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

/**
 * Spotify-style Bluetooth Audio Output & TWS Battery pill (supports Redmi Buds L/R/Case & standard HFP battery).
 */
@Composable
fun BluetoothBatteryChip(
    btInfo: BluetoothAudioDeviceInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    if (!btInfo.isConnected) return
    val strings = rememberAppStrings()
    val interactionSource = remember { MutableInteractionSource() }

    val batteryText = buildString {
        if (!btInfo.isWired) {
            val l = btInfo.leftBattery
            val r = btInfo.rightBattery
            val c = btInfo.caseBattery
            when {
                l != null && r != null -> {
                    append("${strings.btBatteryLeftShort} $l% ${strings.btBatteryRightShort} $r%")
                    if (c != null) append(" • $c%")
                }
                btInfo.batteryPercent != null -> append("${btInfo.batteryPercent}%")
                btInfo.needsPermissionForBattery -> append(strings.btGrantPermissionHint)
            }
        }
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.88f),
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = modifier
            .expressivePressBounce(interactionSource, pressedScale = 1.05f)
            .testTag("bluetooth_battery_chip")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 5.dp
            )
        ) {
            Icon(
                imageVector = if (btInfo.isWired) Icons.Filled.Headphones else Icons.Filled.BluetoothAudio,
                contentDescription = btInfo.deviceName,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(if (compact) 13.dp else 15.dp)
            )
            Text(
                text = btInfo.deviceName,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (batteryText.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Filled.BatteryChargingFull,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(if (compact) 12.dp else 14.dp)
                )
                Text(
                    text = batteryText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SparklingLikeButton(
    isLiked: Boolean,
    onClick: () -> Unit,
    inactiveTint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp
) {
    val strings = rememberAppStrings()
    var heartPop by remember { mutableStateOf(false) }
    val ringBurst = remember { Animatable(0f) }
    LaunchedEffect(isLiked) {
        if (isLiked) {
            heartPop = true
            ringBurst.snapTo(0f)
            ringBurst.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
            delay(60)
            heartPop = false
        } else {
            ringBurst.snapTo(0f)
        }
    }
    val heartScale by animateFloatAsState(
        targetValue = if (heartPop) 1.38f else 1f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
        label = "heartPopScale"
    )
    val ringColor = MaterialTheme.colorScheme.tertiary

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        if (ringBurst.value in 0.01f..0.99f) {
            Canvas(modifier = Modifier.size(38.dp)) {
                drawCircle(
                    color = ringColor.copy(alpha = (1f - ringBurst.value) * 0.65f),
                    radius = size.minDimension * 0.5f * (0.4f + 0.6f * ringBurst.value),
                    style = Stroke(width = 2.dp.toPx())
                )
                val dotCount = 6
                val r = size.minDimension * 0.48f * (0.5f + 0.5f * ringBurst.value)
                for (i in 0 until dotCount) {
                    val angle = (i * 2f * PI / dotCount).toFloat()
                    val dx = center.x + kotlin.math.cos(angle) * r
                    val dy = center.y + sin(angle) * r
                    drawCircle(
                        color = ringColor.copy(alpha = (1f - ringBurst.value) * 0.9f),
                        radius = 2.dp.toPx(),
                        center = Offset(dx, dy)
                    )
                }
            }
        }
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .graphicsLayer {
                    scaleX = heartScale
                    scaleY = heartScale
                }
        ) {
            Icon(
                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = strings.likeCd,
                tint = if (isLiked) MaterialTheme.colorScheme.tertiary else inactiveTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TrackListRow(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onLikeClick: () -> Unit,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenActions: (() -> Unit)? = null,
    onAddToPlaylistClick: (() -> Unit)? = null,
    onAddToQueueNextClick: (() -> Unit)? = null,
    onTrackInfoClick: (() -> Unit)? = null,
    extraMenuActionLabel: String? = null,
    onExtraMenuAction: (() -> Unit)? = null,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: (() -> Unit)? = null
) {
    val strings = rememberAppStrings()
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    var menuExpanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    val rowBg by animateColorAsState(
        targetValue = when {
            selectionMode && isSelected -> MaterialTheme.colorScheme.tertiaryContainer
            isCurrent -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
        },
        animationSpec = tween(220),
        label = "trackRowBg"
    )
    val titleColor = when {
        selectionMode && isSelected -> MaterialTheme.colorScheme.onTertiaryContainer
        isCurrent -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val subColor = when {
        selectionMode && isSelected -> MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.78f)
        isCurrent -> MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val artworkShape = remember { RoundedCornerShape(14.dp) }

    Surface(
        color = rowBg,
        contentColor = titleColor,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .expressivePressBounce(interactionSource, pressedScale = 1.02f)
            .clip(RoundedCornerShape(22.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = {
                    if (selectionMode && onToggleSelect != null) {
                        onToggleSelect()
                    } else {
                        onPlayClick()
                    }
                },
                onLongClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (onToggleSelect != null && !selectionMode) {
                        onToggleSelect()
                    } else if (onOpenActions != null) {
                        onOpenActions()
                    }
                }
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 8.dp, top = 9.dp, bottom = 9.dp)
        ) {
            if (selectionMode) {
                Icon(
                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else subColor,
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(22.dp)
                )
            }
            Box(contentAlignment = Alignment.Center) {
                TrackArtwork(
                    artworkResName = track.artworkResName,
                    artworkUrl = track.artworkUrl,
                    contentDescription = track.title,
                    shape = artworkShape,
                    modifier = Modifier.size(52.dp)
                )
                if (isCurrent) {
                    val meterSnapshot by VolnaStereoDspProcessor.meter.collectAsStateWithLifecycle()
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(artworkShape)
                            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.44f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CompactPlayingBars(
                            isPlaying = isPlaying,
                            color = MaterialTheme.colorScheme.primary,
                            meterBars = if (isPlaying) meterSnapshot.bars else emptyList()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    SourceBadge(track = track)
                    FormatBadge(format = track.audioFormat)
                    Text(
                        text = "${track.artist} • ${formatDuration(track.durationMs)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (track.downloadStatus == DownloadStatus.DOWNLOADING) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(40.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { track.downloadProgress.coerceIn(0.1f, 1f) },
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            } else if (track.downloadStatus != DownloadStatus.DOWNLOADED && !track.streamUri.isNullOrBlank()) {
                IconButton(
                    onClick = onDownloadClick,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = strings.downloadCd,
                        tint = subColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            SparklingLikeButton(
                isLiked = track.isLiked,
                onClick = onLikeClick,
                inactiveTint = subColor
            )

            if (onOpenActions != null) {
                Surface(
                    onClick = onOpenActions,
                    shape = CircleShape,
                    color = if (isCurrent) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(38.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("track_more_${track.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = strings.trackActionsCd,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            } else if (onAddToPlaylistClick != null || onAddToQueueNextClick != null || onTrackInfoClick != null || onExtraMenuAction != null) {
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = strings.trackActionsCd,
                            tint = subColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        if (onAddToQueueNextClick != null) {
                            DropdownMenuItem(
                                text = { Text(strings.playNextMenu) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onAddToQueueNextClick()
                                }
                            )
                        }
                        if (onAddToPlaylistClick != null) {
                            DropdownMenuItem(
                                text = { Text(strings.addToPlaylistMenu) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onAddToPlaylistClick()
                                }
                            )
                        }
                        if (onTrackInfoClick != null) {
                            DropdownMenuItem(
                                text = { Text(strings.trackInfoMenu) },
                                leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onTrackInfoClick()
                                }
                            )
                        }
                        if (extraMenuActionLabel != null && onExtraMenuAction != null) {
                            DropdownMenuItem(
                                text = { Text(extraMenuActionLabel) },
                                onClick = {
                                    menuExpanded = false
                                    onExtraMenuAction()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SourceBadge(track: Track) {
    val strings = rememberAppStrings()
    val (label, bg, fg) = when (track.sourceType) {
        TrackSource.BUNDLED -> Triple(
            strings.badgeOffline,
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
        TrackSource.LOCAL_FILE -> Triple(
            strings.badgeFile,
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer
        )
        TrackSource.SPOTIFY -> Triple(
            if (track.isPlayableOffline) strings.badgeSpotifyOffline else "Spotify",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun FormatBadge(format: String) {
    if (format.isBlank()) return
    val isLossless = format.equals("FLAC", ignoreCase = true) ||
        format.equals("ALAC", ignoreCase = true) ||
        format.equals("WAV", ignoreCase = true)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (isLossless) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.surfaceContainerHighest
            )
            .padding(horizontal = 5.dp, vertical = 1.dp)
    ) {
        Text(
            text = format.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = if (isLossless) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
