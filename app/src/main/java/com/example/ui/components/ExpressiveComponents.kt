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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BluetoothAudio
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OfflinePin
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription as semanticsContentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R
import com.example.data.model.DownloadStatus
import com.example.data.model.SpotifyAuthState
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.player.AudioMeterSnapshot
import com.example.player.BluetoothAudioDeviceInfo
import com.example.player.VolnaStereoDspProcessor
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.MorphPathBuffer
import com.example.ui.theme.MorphPolygonShape
import com.example.ui.theme.PolygonShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val TrackRowShape = RoundedCornerShape(22.dp)
private val TrackArtworkShape = RoundedCornerShape(14.dp)
private val FormatBadgeShape = RoundedCornerShape(6.dp)
private val ZeroRadiusShape = RoundedCornerShape(0.dp)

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

private val FilterSelectedShape = RoundedCornerShape(22.dp)
private val FilterIdleShape = RoundedCornerShape(14.dp)

@Composable
fun Modifier.expressivePressBounce(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 1.06f
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleXState = animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMediumLow),
        label = "pressBounceX"
    )
    val scaleYState = animateFloatAsState(
        targetValue = if (isPressed) (pressedScale * 0.955f) else 1f,
        animationSpec = spring(dampingRatio = 0.36f, stiffness = Spring.StiffnessMediumLow),
        label = "pressBounceY"
    )
    return this.graphicsLayer {
        scaleX = scaleXState.value
        scaleY = scaleYState.value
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
    val fillProgressState = animateFloatAsState(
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

    val housePath = remember { Path() }
    val roofPath = remember { Path() }

    Canvas(modifier = modifier.size(26.dp)) {
        val pulse = bounceAnim.value
        val fillProgress = fillProgressState.value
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
                        housePath.reset()
                        housePath.moveTo(w * 0.5f, h * 0.14f)
                        housePath.lineTo(w * 0.88f, h * 0.46f)
                        housePath.lineTo(w * 0.80f, h * 0.46f)
                        housePath.lineTo(w * 0.80f, h * 0.86f)
                        housePath.lineTo(w * 0.20f, h * 0.86f)
                        housePath.lineTo(w * 0.20f, h * 0.46f)
                        housePath.lineTo(w * 0.12f, h * 0.46f)
                        housePath.close()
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
                            roofPath.reset()
                            roofPath.moveTo(w * 0.10f, h * 0.45f)
                            roofPath.lineTo(w * 0.50f, h * 0.13f)
                            roofPath.lineTo(w * 0.90f, h * 0.45f)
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
    shape: Shape = RoundedCornerShape(16.dp),
    maxDecodeSizePx: Int = 0
) {
    val context = LocalContext.current
    val fallbackResId = remember(artworkResName) { resolveDrawableRes(artworkResName) }
    var remoteFailed by remember(artworkUrl) { mutableStateOf(false) }
    val activeData: Any = if (!artworkUrl.isNullOrBlank() && !remoteFailed) artworkUrl else fallbackResId
    val request = remember(context, activeData, maxDecodeSizePx) {
        val thumbKey = "volna_art_${activeData}_180"
        ImageRequest.Builder(context)
            .data(activeData)
            .precision(Precision.INEXACT)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .allowHardware(true)
            .apply {
                if (maxDecodeSizePx > 0) {
                    size(maxDecodeSizePx)
                    memoryCacheKey("volna_art_${activeData}_$maxDecodeSizePx")
                } else {
                    placeholderMemoryCacheKey(thumbKey)
                }
            }
            .build()
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            onError = {
                if (!artworkUrl.isNullOrBlank() && !remoteFailed) {
                    remoteFailed = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )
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
    val effectiveIntensity = if (frostedMode || blurEnabled) 1f else 0.72f

    Crossfade(
        targetState = surfaceTopTint to accentTint,
        animationSpec = tween(320),
        label = "backdropCrossfade",
        modifier = modifier
    ) { (topTint, accentColor) ->
        val topStop = topTint.copy(alpha = (0.58f * effectiveIntensity).coerceIn(0.24f, 0.72f))
        val upperMidStop = accentColor.copy(alpha = (0.28f * effectiveIntensity).coerceIn(0.12f, 0.42f))
        val lowerMidStop = bgTint.copy(alpha = (scrimAlphaTop.coerceAtLeast(0.76f)).coerceAtMost(0.92f))
        val bottomStop = bgTint.copy(alpha = scrimAlphaBottom.coerceIn(0.92f, 1f))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to topStop,
                        0.32f to upperMidStop,
                        0.66f to lowerMidStop,
                        1.0f to bottomStop
                    )
                )
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                topTint.copy(alpha = 0.30f * effectiveIntensity),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.24f),
                            radius = (maxOf(size.width, size.height) * 0.65f).coerceAtLeast(1f)
                        )
                    )
                }
        )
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
    modifier: Modifier = Modifier,
    customDisplayName: String = "",
    customAvatarUri: String? = null,
    animationsLevel: String = "expressive"
) {
    val strings = rememberAppStrings()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val statusColor by animateColorAsState(
        targetValue = when {
            offlineOnlyMode -> MaterialTheme.colorScheme.outline
            authState.isConnected -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.tertiary
        },
        animationSpec = tween(260),
        label = "avatarStatusColor"
    )
    val haloMorph = remember { Morph(ExpressivePolygons.SoftCircle, ExpressivePolygons.Cookie8) }
    val haloBuffer = remember { MorphPathBuffer() }
    val haloProgressState = animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = if (animationsLevel == "minimal") 0.85f else 0.40f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "avatarHaloMorph"
    )
    val haloRotState = animateFloatAsState(
        targetValue = if (isPressed) 28f else 0f,
        animationSpec = spring(dampingRatio = 0.44f, stiffness = Spring.StiffnessMediumLow),
        label = "avatarHaloRot"
    )
    val containerColor = MaterialTheme.colorScheme.primaryContainer
    val ringColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)

    val effectiveAvatar = customAvatarUri?.takeIf { it.isNotBlank() } ?: authState.userAvatarUrl
    val effectiveName = customDisplayName.ifBlank { authState.userDisplayName.orEmpty() }

    Box(
        modifier = modifier
            .expressivePressBounce(interactionSource, pressedScale = 1.09f)
            .size(48.dp)
            .minimumInteractiveComponentSize()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .align(Alignment.Center)
                .drawBehind {
                    val path = haloBuffer.build(
                        morph = haloMorph,
                        progress = haloProgressState.value,
                        width = size.width,
                        height = size.height,
                        rotationDegrees = haloRotState.value
                    )
                    drawPath(path = path, color = containerColor)
                    drawPath(
                        path = path,
                        color = ringColor,
                        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(bounded = false, radius = 24.dp),
                    onClick = onClick
                )
        ) {
            if (!effectiveAvatar.isNullOrBlank()) {
                AsyncImage(
                    model = effectiveAvatar,
                    contentDescription = strings.accountMenuTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                )
            } else {
                val initial = effectiveName.firstOrNull()?.uppercaseChar()
                if (initial != null) {
                    Text(
                        text = initial.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = strings.accountMenuTitle,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(11.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(statusColor)
                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
            )
        }
    }
}

/**
 * Android 17 / Material 3 Expressive morphing Play/Pause button.
 * Uses Canvas MorphPathBuffer drawing for zero-allocation 120fps morphing.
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
    val pathBuffer = remember { MorphPathBuffer() }

    val morphProgressState = animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.42f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "playPauseMorph"
    )

    val pressScaleXState = animateFloatAsState(
        targetValue = if (isPressed) 1.09f else if (isPlaying) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMediumLow),
        label = "playPauseScaleX"
    )
    val pressScaleYState = animateFloatAsState(
        targetValue = if (isPressed) 1.02f else if (isPlaying) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMediumLow),
        label = "playPauseScaleY"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            containerColor.copy(alpha = if (isPlaying) 0.32f else 0.16f),
                            Color.Transparent
                        )
                    ),
                    radius = this.size.maxDimension * 0.72f
                )
            }
            .graphicsLayer {
                scaleX = pressScaleXState.value
                scaleY = pressScaleYState.value
            }
            .minimumInteractiveComponentSize()
            .drawBehind {
                val path = pathBuffer.build(
                    morph = morph,
                    progress = morphProgressState.value,
                    width = this.size.width,
                    height = this.size.height
                )
                drawPath(path = path, color = containerColor)
            }
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false, radius = size * 0.56f),
                onClick = onClick
            )
    ) {
        Crossfade(
            targetState = isPlaying,
            animationSpec = tween(160),
            label = "playPauseIconCrossfade"
        ) { playing ->
            Icon(
                imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (playing) strings.pauseCd else strings.playCd,
                tint = contentColor,
                modifier = Modifier.size(iconSize)
            )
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
    val pathBuffer = remember { MorphPathBuffer() }

    val progressState = animateFloatAsState(
        targetValue = if (checked || isPressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.40f, stiffness = Spring.StiffnessMediumLow),
        label = "shapeIconMorph"
    )
    val scaleXState = animateFloatAsState(
        targetValue = if (isPressed) 1.11f else if (checked) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMediumLow),
        label = "shapeIconScaleX"
    )
    val scaleYState = animateFloatAsState(
        targetValue = if (isPressed) 1.03f else if (checked) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMediumLow),
        label = "shapeIconScaleY"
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

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scaleXState.value
                scaleY = scaleYState.value
            }
            .minimumInteractiveComponentSize()
            .drawBehind {
                val path = pathBuffer.build(
                    morph = morph,
                    progress = progressState.value,
                    width = this.size.width,
                    height = this.size.height
                )
                drawPath(path = path, color = bgColor)
            }
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false, radius = size * 0.58f),
                onClick = onClick
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = fgColor,
            modifier = Modifier.size(22.dp)
        )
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

            val buttonScaleXState = animateFloatAsState(
                targetValue = if (isPressed) 1.07f else if (isSelected) 1.03f else 1f,
                animationSpec = spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMediumLow),
                label = "filterScaleX"
            )
            val buttonScaleYState = animateFloatAsState(
                targetValue = if (isPressed) 0.96f else if (isSelected) 1.03f else 1f,
                animationSpec = spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMediumLow),
                label = "filterScaleY"
            )
            val pillMorph = remember(index) {
                val targetPoly = when (index % 4) {
                    0 -> ExpressivePolygons.Cookie8
                    1 -> ExpressivePolygons.CapsuleCross
                    2 -> ExpressivePolygons.Bloom12
                    else -> ExpressivePolygons.WaveGear8
                }
                Morph(ExpressivePolygons.SoftCircle, targetPoly)
            }
            val pillDotProgressState = animateFloatAsState(
                targetValue = if (isSelected || isPressed) 1f else 0f,
                animationSpec = spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMediumLow),
                label = "filterDotMorph"
            )
            val pillDotRotState = animateFloatAsState(
                targetValue = if (isSelected) 18f else if (isPressed) 45f else 0f,
                animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow),
                label = "filterDotRot"
            )
            val dotBuffer = remember { MorphPathBuffer() }
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh,
                animationSpec = tween(180),
                label = "filterBg"
            )
            val fgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(180),
                label = "filterFg"
            )
            val dotAccentColor = MaterialTheme.colorScheme.primary
            val borderStroke = if (isSelected) {
                BorderStroke(1.1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.36f))
            } else null

            Surface(
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelect(value)
                },
                interactionSource = interactionSource,
                shape = if (isSelected) FilterSelectedShape else FilterIdleShape,
                color = bgColor,
                contentColor = fgColor,
                border = borderStroke,
                modifier = Modifier
                    .height(42.dp)
                    .graphicsLayer {
                        scaleX = buttonScaleXState.value
                        scaleY = buttonScaleYState.value
                    }
                    .minimumInteractiveComponentSize()
                    .testTag("filter_${index}_${title}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    if (isSelected || isPressed) {
                        Canvas(modifier = Modifier.size(10.dp)) {
                            val p = dotBuffer.build(
                                morph = pillMorph,
                                progress = pillDotProgressState.value,
                                width = size.width,
                                height = size.height,
                                rotationDegrees = pillDotRotState.value
                            )
                            drawPath(path = p, color = dotAccentColor)
                        }
                    }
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
fun PlayPauseMorphIcon(
    isPlaying: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp,
    contentDescription: String? = null
) {
    val morphT by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "playPauseMorph"
    )
    val leftPath = remember { Path() }
    val rightPath = remember { Path() }

    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { semanticsContentDescription = contentDescription }
    } else {
        Modifier
    }

    Canvas(modifier = modifier.then(semanticsModifier).size(size)) {
        val t = morphT.coerceIn(0f, 1f)
        val w = this.size.width
        val h = this.size.height

        fun lx(a: Float, b: Float) = w * (a + (b - a) * t)
        fun ly(a: Float, b: Float) = h * (a + (b - a) * t)

        // Left half of play triangle smoothly splitting into left pause bar
        leftPath.reset()
        leftPath.moveTo(lx(0.22f, 0.22f), ly(0.16f, 0.19f))
        leftPath.lineTo(lx(0.515f, 0.415f), ly(0.335f, 0.19f))
        leftPath.lineTo(lx(0.515f, 0.415f), ly(0.665f, 0.81f))
        leftPath.lineTo(lx(0.22f, 0.22f), ly(0.84f, 0.81f))
        leftPath.close()

        // Right tip of play triangle smoothly expanding into right pause bar
        rightPath.reset()
        rightPath.moveTo(lx(0.495f, 0.585f), ly(0.325f, 0.19f))
        rightPath.lineTo(lx(0.84f, 0.78f), ly(0.50f, 0.19f))
        rightPath.lineTo(lx(0.84f, 0.78f), ly(0.50f, 0.81f))
        rightPath.lineTo(lx(0.495f, 0.585f), ly(0.675f, 0.81f))
        rightPath.close()

        val cornerStroke = Stroke(
            width = 2.0.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        drawPath(path = leftPath, color = tint)
        drawPath(path = leftPath, color = tint, style = cornerStroke)
        drawPath(path = rightPath, color = tint)
        drawPath(path = rightPath, color = tint, style = cornerStroke)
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
    stickMorphSignal: Int = 0,
    visualizerEnabled: Boolean = false,
    visualizerStyle: String = "wave",
    audioMeter: AudioMeterSnapshot = AudioMeterSnapshot(),
    activeColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.tertiary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    loopColor: Color = MaterialTheme.colorScheme.tertiary
) {
    val density = LocalDensity.current
    val padPx = remember(density) { with(density) { 12.dp.toPx() } }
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
    val showIdleCurve = visualizerEnabled && !isDragging && animationsLevel != "minimal"

    val amplitudeState = animateFloatAsState(
        targetValue = when {
            animateWave -> if (animationsLevel == "expressive") 1.0f else 0.76f
            showIdleCurve -> 0.28f
            else -> 0f
        },
        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow),
        label = "waveAmp"
    )
    val smoothBassState = animateFloatAsState(
        targetValue = if (visualizerEnabled && isPlaying) audioMeter.bassEnergy.coerceIn(0.24f, 1f) else 0.18f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow),
        label = "seekSmoothBass"
    )
    val smoothMidState = animateFloatAsState(
        targetValue = if (visualizerEnabled && isPlaying) audioMeter.midEnergy.coerceIn(0.20f, 1f) else 0.18f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "seekSmoothMid"
    )

    val keepWaveRunning by remember(animateWave, showIdleCurve) {
        derivedStateOf { animateWave || showIdleCurve || amplitudeState.value > 0.01f }
    }
    val waveInfinitePhaseState = if (keepWaveRunning) {
        val waveInfinite = rememberInfiniteTransition(label = "wavySeek")
        waveInfinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(if (isPlaying) 2100 else 4200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wavePhase"
        )
    } else null

    val stickActive = isDragging
    val thumbWidthState = animateDpAsState(
        targetValue = if (stickActive) 5.8.dp else 12.dp,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow),
        label = "thumbWidth"
    )
    val thumbHeightState = animateDpAsState(
        targetValue = if (stickActive) 34.dp else 12.dp,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow),
        label = "thumbHeight"
    )
    val thumbGapState = animateDpAsState(
        targetValue = if (stickActive) 11.dp else 9.5.dp,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "thumbGap"
    )
    val reusablePath = remember { Path() }
    val secondaryWavePath = remember { Path() }
    val tertiaryWavePath = remember { Path() }

    fun mapXToFraction(xPx: Float): Float {
        val usable = (widthPx - padPx * 2f).coerceAtLeast(1f)
        return ((xPx - padPx) / usable).coerceIn(0f, 1f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (visualizerEnabled) 60.dp else 50.dp)
            .padding(vertical = 4.dp)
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
                        isDragging = false
                        interpolatedProgressState.floatValue = finalFrac
                        onSeekFraction(finalFrac)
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
            val smoothBass = smoothBassState.value
            val smoothMid = smoothMidState.value
            val wavePhase = waveInfinitePhaseState?.value ?: 0f
            val thumbW = thumbWidthState.value.toPx()
            val thumbH = thumbHeightState.value.toPx()
            val gapHalfPx = thumbGapState.value.toPx()

            val cy = size.height / 2f
            val pad = padPx
            val trackEndX = size.width - pad
            val usableW = (trackEndX - pad).coerceAtLeast(1f)
            val thumbCenterX = pad + usableW * displayProgress
            val meterBars = audioMeter.bars

            val inactiveStartX = (thumbCenterX + gapHalfPx).coerceAtLeast(pad)
            if (inactiveStartX < trackEndX - 1f) {
                if (visualizerEnabled && visualizerStyle == "bars") {
                    val tickSpacing = 8.dp.toPx()
                    var tx = inactiveStartX + 3.dp.toPx()
                    var tickIdx = 0
                    while (tx < trackEndX - 2.dp.toPx()) {
                        val normFrac = ((tx - pad) / usableW).coerceIn(0f, 1f)
                        val pulseH = if (isPlaying) {
                            1.8.dp.toPx() + 2.2.dp.toPx() * abs(sin(wavePhase + tickIdx * 0.5f + normFrac * 4f))
                        } else 1.8.dp.toPx()
                        drawLine(
                            color = trackColor.copy(alpha = 0.58f),
                            start = Offset(tx, cy - pulseH),
                            end = Offset(tx, cy + pulseH),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        tx += tickSpacing
                        tickIdx++
                    }
                } else {
                    drawLine(
                        color = trackColor,
                        start = Offset(inactiveStartX, cy),
                        end = Offset(trackEndX, cy),
                        strokeWidth = if (stickActive) 4.4.dp.toPx() else 3.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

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

            val activeEndX = (thumbCenterX - gapHalfPx).coerceAtMost(trackEndX)
            if (activeEndX > pad + 1f) {
                val activeStroke = if (stickActive) 4.8.dp.toPx() else if (visualizerEnabled) 3.8.dp.toPx() else 4.0.dp.toPx()
                if (amplitude <= 0.01f) {
                    drawLine(
                        color = activeColor.copy(alpha = 0.16f),
                        start = Offset(pad, cy),
                        end = Offset(activeEndX, cy),
                        strokeWidth = activeStroke + 7.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = activeColor.copy(alpha = 0.30f),
                        start = Offset(pad, cy),
                        end = Offset(activeEndX, cy),
                        strokeWidth = activeStroke + 2.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = activeColor,
                        start = Offset(pad, cy),
                        end = Offset(activeEndX, cy),
                        strokeWidth = activeStroke,
                        cap = StrokeCap.Round
                    )
                } else {
                    val activeSpan = (activeEndX - pad).coerceAtLeast(1f)
                    val ampPx = if (visualizerEnabled) {
                        (5.2.dp.toPx() + smoothBass * 6.4.dp.toPx()) * amplitude
                    } else {
                        2.9.dp.toPx() * amplitude
                    }
                    val waveLenPx = if (visualizerEnabled) 30.dp.toPx() else 28.dp.toPx()
                    val step = 2.8.dp.toPx()

                    reusablePath.reset()
                    secondaryWavePath.reset()
                    tertiaryWavePath.reset()

                    var x = pad
                    var started = false
                    while (true) {
                        val cx = x.coerceAtMost(activeEndX)
                        val localFrac = ((cx - pad) / activeSpan).coerceIn(0f, 1f)
                        val taper = if (visualizerEnabled) {
                            sin(localFrac * PI.toFloat()).coerceAtLeast(0.26f)
                        } else {
                            1f
                        }
                        val meterMod = if (visualizerEnabled && meterBars.isNotEmpty()) {
                            val idx = (localFrac * (meterBars.size - 1)).roundToInt().coerceIn(0, meterBars.lastIndex)
                            0.68f + meterBars[idx].coerceIn(0f, 1f) * 0.95f
                        } else {
                            1f
                        }
                        val wave = sin((cx / waveLenPx) * 2f * PI.toFloat() - wavePhase)
                        val ripple = 0.32f * sin((cx / (waveLenPx * 0.52f)) * 2f * PI.toFloat() - wavePhase * 2f)
                        val y1 = cy + ampPx * taper * meterMod * (wave + ripple)

                        val y2 = if (visualizerEnabled) {
                            val secondaryAmp = ampPx * (0.72f + 0.36f * smoothMid) * taper
                            val altPhase = if (visualizerStyle == "aurora") -wavePhase * 1.3f + 1.2f else -wavePhase * 2f + 1.4f
                            cy + secondaryAmp * sin((cx / (waveLenPx * 1.20f)) * 2f * PI.toFloat() + altPhase)
                        } else y1

                        val y3 = if (visualizerEnabled && visualizerStyle == "aurora") {
                            val thirdAmp = ampPx * 0.52f * taper
                            cy + thirdAmp * sin((cx / (waveLenPx * 0.85f)) * 2f * PI.toFloat() + wavePhase * 1.6f + 2.4f)
                        } else y1

                        if (!started) {
                            reusablePath.moveTo(cx, y1)
                            secondaryWavePath.moveTo(cx, y2)
                            tertiaryWavePath.moveTo(cx, y3)
                            started = true
                        } else {
                            reusablePath.lineTo(cx, y1)
                            secondaryWavePath.lineTo(cx, y2)
                            tertiaryWavePath.lineTo(cx, y3)
                        }
                        if (cx >= activeEndX) break
                        x += step
                    }

                    if (visualizerEnabled && visualizerStyle == "bars") {
                        val tickSpacing = 7.dp.toPx()
                        var tx = pad + tickSpacing * 0.5f
                        var tickIdx = 0
                        while (tx < activeEndX - 3.dp.toPx()) {
                            val localFrac = ((tx - pad) / activeSpan).coerceIn(0f, 1f)
                            val taper = sin(localFrac * PI.toFloat()).coerceAtLeast(0.28f)
                            val barEnergy = if (meterBars.isNotEmpty()) {
                                meterBars[(localFrac * (meterBars.size - 1)).roundToInt().coerceIn(0, meterBars.lastIndex)]
                                    .coerceIn(0.24f, 1f)
                            } else {
                                0.50f + 0.42f * sin(wavePhase * 2f + tickIdx * 0.55f)
                            }
                            val halfTickH = (4.dp.toPx() + 14.dp.toPx() * barEnergy * amplitude) * taper
                            val tickColor = if (tickIdx % 3 == 0) secondaryColor else activeColor
                            drawLine(
                                color = tickColor.copy(alpha = 0.72f),
                                start = Offset(tx, cy - halfTickH),
                                end = Offset(tx, cy + halfTickH),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            tx += tickSpacing
                            tickIdx++
                        }
                    }

                    if (visualizerEnabled) {
                        if (visualizerStyle == "aurora") {
                            drawPath(
                                path = tertiaryWavePath,
                                color = secondaryColor.copy(alpha = 0.36f),
                                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                        val trailColor = if (visualizerStyle == "aurora") secondaryColor else secondaryColor.copy(alpha = 0.85f)
                        drawPath(
                            path = secondaryWavePath,
                            color = trailColor.copy(alpha = if (visualizerStyle == "aurora") 0.74f else 0.54f),
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    drawPath(
                        path = reusablePath,
                        color = activeColor.copy(alpha = if (visualizerEnabled) 0.26f else 0.16f),
                        style = Stroke(width = activeStroke + 8.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = reusablePath,
                        color = activeColor.copy(alpha = 0.38f),
                        style = Stroke(width = activeStroke + 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = reusablePath,
                        color = activeColor,
                        style = Stroke(width = activeStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            if (stickActive) {
                val haloPad = 3.5.dp.toPx()
                drawRoundRect(
                    color = activeColor.copy(alpha = 0.24f),
                    topLeft = Offset(thumbCenterX - thumbW / 2f - haloPad, cy - thumbH / 2f - haloPad),
                    size = Size(thumbW + haloPad * 2f, thumbH + haloPad * 2f),
                    cornerRadius = CornerRadius((thumbW + haloPad * 2f) / 2f, (thumbW + haloPad * 2f) / 2f)
                )
            }
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(thumbCenterX - thumbW / 2f, cy - thumbH / 2f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbW / 2f, thumbW / 2f)
            )
        }

        if (isDragging && totalDurationMs > 0L) {
            val usableW = (widthPx - padPx * 2f).coerceAtLeast(1f)
            val thumbCenterX = padPx + usableW * dragFraction.coerceIn(0f, 1f)
            val halfPillPx = with(density) { 28.dp.toPx() }
            val clampedX = (thumbCenterX - halfPillPx).coerceIn(0f, (widthPx - halfPillPx * 2f).coerceAtLeast(0f))
            val liftYPx = with(density) { (-30).dp.roundToPx() }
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
    val activityScaleState = animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.16f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow),
        label = "visualizerActivity"
    )
    val vizAnimatedState = if (isPlaying || activityScaleState.value > 0.18f) {
        val vizInfinite = rememberInfiniteTransition(label = "visualizer")
        vizInfinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(1280, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "visualizerPhase"
        )
    } else null

    val hasLiveEnergy = isPlaying && meterBars.isNotEmpty() && meterBars.any { it > 0.08f }

    Canvas(modifier = modifier) {
        val activityScale = activityScaleState.value
        val phase = vizAnimatedState?.value ?: 0f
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
fun VolnaAudioVisualizer(
    isPlaying: Boolean,
    style: String,
    primaryColor: Color,
    secondaryColor: Color,
    audioMeter: AudioMeterSnapshot,
    modifier: Modifier = Modifier,
    animationsLevel: String = "expressive"
) {
    val activityScaleState = animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.24f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "volnaVizActivity"
    )
    val smoothBassState = animateFloatAsState(
        targetValue = if (isPlaying) audioMeter.bassEnergy.coerceIn(0.12f, 1f) else 0.10f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "volnaVizBass"
    )
    val smoothMidState = animateFloatAsState(
        targetValue = if (isPlaying) audioMeter.midEnergy.coerceIn(0.12f, 1f) else 0.12f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "volnaVizMid"
    )
    val running by remember(isPlaying, animationsLevel) {
        derivedStateOf { (isPlaying || activityScaleState.value > 0.28f) && animationsLevel != "minimal" }
    }
    val phaseState = if (running) {
        val inf = rememberInfiniteTransition(label = "volnaViz")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "volnaVizPhase"
        )
    } else null

    val wavePathA = remember { Path() }
    val wavePathB = remember { Path() }
    val waveFill = remember { Path() }

    Canvas(modifier = modifier) {
        val activityScale = activityScaleState.value
        val smoothBass = smoothBassState.value
        val smoothMid = smoothMidState.value
        val phase = phaseState?.value ?: 0.7f
        val w = size.width
        val h = size.height
        if (w <= 2f || h <= 2f) return@Canvas

        when (style) {
            "bars" -> {
                val bars = audioMeter.bars
                val count = 24
                val slotW = w / count
                val barW = (slotW * 0.56f).coerceAtLeast(3.dp.toPx())
                val centerIndex = (count - 1) / 2f
                for (i in 0 until count) {
                    val distFromCenter = kotlin.math.abs(i - centerIndex) / centerIndex.coerceAtLeast(1f)
                    val meterIdx = if (bars.isNotEmpty()) {
                        ((1f - distFromCenter) * (bars.size - 1)).roundToInt().coerceIn(0, bars.lastIndex)
                    } else 0
                    val meterEnergy = if (bars.isNotEmpty() && bars[meterIdx] > 0.08f) bars[meterIdx] else 0.36f
                    val synth = 0.5f + 0.35f * sin(phase * 2f + i * 0.48f) + 0.15f * kotlin.math.cos(phase - i * 0.3f)
                    val combined = (meterEnergy * 0.64f + synth * 0.36f) * (1f - distFromCenter * 0.25f)
                    val barH = (h * combined.coerceIn(0.16f, 0.96f) * activityScale).coerceAtLeast(5.dp.toPx())
                    val left = i * slotW + (slotW - barW) / 2f
                    val top = (h - barH) / 2f
                    val barColor = if (i % 2 == 0) primaryColor else secondaryColor
                    drawRoundRect(
                        color = barColor.copy(alpha = 0.18f + 0.62f * activityScale),
                        topLeft = Offset(left, top),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }

            "aurora" -> {
                val bands = 3
                val step = (w / 28f).coerceAtLeast(6f)
                for (b in 0 until bands) {
                    val path = if (b % 2 == 0) wavePathA else wavePathB
                    path.reset()
                    val cy = h * (0.36f + b * 0.14f)
                    val amp = h * (0.18f + 0.14f * smoothBass) * activityScale
                    val freq = 1.6f + b * 0.45f
                    val dir = if (b % 2 == 0) 1f else -1f
                    var x = 0f
                    var started = false
                    while (x <= w + step) {
                        val cx = x.coerceAtMost(w)
                        val normX = cx / w
                        val envelope = sin(normX * PI.toFloat()).coerceAtLeast(0.08f)
                        val y = cy + amp * envelope * sin(normX * freq * 2f * PI.toFloat() - phase * dir + b * 1.1f)
                        if (!started) {
                            path.moveTo(cx, y)
                            started = true
                        } else {
                            path.lineTo(cx, y)
                        }
                        if (cx >= w) break
                        x += step
                    }
                    val strokeColor = when (b) {
                        0 -> primaryColor
                        1 -> secondaryColor
                        else -> primaryColor.copy(alpha = 0.65f)
                    }
                    drawPath(
                        path = path,
                        color = strokeColor.copy(alpha = 0.20f * activityScale),
                        style = Stroke(width = (10f - b * 2f).dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = path,
                        color = strokeColor.copy(alpha = 0.72f),
                        style = Stroke(width = (2.4f - b * 0.3f).dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            else -> {
                // Default "wave": dual overlapping ocean waves echoing LiveAnimatedWaveBadge
                val step = (w / 32f).coerceAtLeast(5f)
                val cy = h * 0.56f
                val amp1 = h * (0.24f + 0.18f * smoothBass) * activityScale
                val amp2 = h * (0.18f + 0.14f * smoothMid) * activityScale
                wavePathA.reset()
                wavePathB.reset()
                waveFill.reset()

                var x = 0f
                var started = false
                while (x <= w + step) {
                    val cx = x.coerceAtMost(w)
                    val normX = cx / w
                    val env = sin(normX * PI.toFloat()).coerceAtLeast(0.10f)
                    val y1 = cy + amp1 * env * sin(normX * 2.4f * PI.toFloat() - phase)
                    val y2 = cy + amp2 * env * sin(normX * 1.9f * PI.toFloat() - phase * 2f + 1.3f)
                    if (!started) {
                        wavePathA.moveTo(cx, y1)
                        wavePathB.moveTo(cx, y2)
                        waveFill.moveTo(cx, h)
                        waveFill.lineTo(cx, y1)
                        started = true
                    } else {
                        wavePathA.lineTo(cx, y1)
                        wavePathB.lineTo(cx, y2)
                        waveFill.lineTo(cx, y1)
                    }
                    if (cx >= w) break
                    x += step
                }
                waveFill.lineTo(w, h)
                waveFill.close()

                drawPath(
                    path = waveFill,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.18f * activityScale),
                            Color.Transparent
                        )
                    )
                )
                drawPath(
                    path = wavePathB,
                    color = secondaryColor.copy(alpha = 0.60f),
                    style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = wavePathA,
                    color = primaryColor.copy(alpha = 0.24f * activityScale),
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = wavePathA,
                    color = primaryColor.copy(alpha = 0.90f),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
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
    val liveMeterState = if (isPlaying && meterBars.isEmpty()) {
        VolnaStereoDspProcessor.meter.collectAsStateWithLifecycle()
    } else null

    val miniBarsPhaseState = if (isPlaying) {
        val miniBarsInfinite = rememberInfiniteTransition(label = "miniBars")
        miniBarsInfinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "miniBarsPhase"
        )
    } else null

    Canvas(modifier = modifier.size(16.dp)) {
        val t = miniBarsPhaseState?.value ?: 0f
        val activeBars = if (meterBars.isNotEmpty()) meterBars else (liveMeterState?.value?.bars ?: emptyList())
        val barW = size.width / 5f
        for (i in 0 until 3) {
            val meterBoost = activeBars.getOrNull(i * 3)?.takeIf { it > 0.08f }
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

    val batterySegments = remember(
        btInfo.isWired,
        btInfo.leftBattery,
        btInfo.rightBattery,
        btInfo.caseBattery,
        btInfo.batteryPercent,
        strings
    ) {
        if (btInfo.isWired) {
            emptyList()
        } else {
            val l = btInfo.leftBattery
            val r = btInfo.rightBattery
            val c = btInfo.caseBattery
            when {
                l != null && r != null -> buildList {
                    add("${strings.btBatteryLeftShort} $l%" to l)
                    add("${strings.btBatteryRightShort} $r%" to r)
                    if (c != null) add("C $c%" to c)
                }
                btInfo.batteryPercent != null -> listOf("${btInfo.batteryPercent}%" to btInfo.batteryPercent)
                else -> emptyList()
            }
        }
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.90f),
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        modifier = modifier
            .expressivePressBounce(interactionSource, pressedScale = 1.045f)
            .testTag("bluetooth_battery_chip")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 11.dp,
                vertical = if (compact) 4.dp else 6.dp
            )
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(if (compact) 18.dp else 22.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = if (btInfo.isWired) Icons.Filled.Headphones else Icons.Filled.BluetoothAudio,
                    contentDescription = btInfo.deviceName,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(if (compact) 12.dp else 14.dp)
                )
            }
            Text(
                text = btInfo.deviceName,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = if (compact) 110.dp else 170.dp)
            )
            if (batterySegments.isNotEmpty()) {
                batterySegments.forEach { (label, pct) ->
                    val dotColor = when {
                        pct <= 20 -> MaterialTheme.colorScheme.error
                        pct <= 45 -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Surface(
                        shape = CircleShape,
                        color = dotColor.copy(alpha = 0.14f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(
                                horizontal = if (compact) 5.dp else 6.dp,
                                vertical = 2.dp
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (compact) 4.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = dotColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            } else if (!btInfo.isWired && btInfo.needsPermissionForBattery) {
                Icon(
                    imageVector = Icons.Filled.BatteryChargingFull,
                    contentDescription = strings.btGrantPermissionHint,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(if (compact) 12.dp else 14.dp)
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
    var burstActive by remember { mutableStateOf(false) }
    val heartScale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val ringColor = MaterialTheme.colorScheme.tertiary

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        if (burstActive) {
            val ringBurst = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                ringBurst.snapTo(0f)
                ringBurst.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
                burstActive = false
            }
            Canvas(modifier = Modifier.size(38.dp)) {
                val progress = ringBurst.value
                drawCircle(
                    color = ringColor.copy(alpha = (1f - progress) * 0.65f),
                    radius = size.minDimension * 0.5f * (0.4f + 0.6f * progress),
                    style = Stroke(width = 2.dp.toPx())
                )
                val dotCount = 6
                val r = size.minDimension * 0.48f * (0.5f + 0.5f * progress)
                for (i in 0 until dotCount) {
                    val angle = (i * 2f * PI / dotCount).toFloat()
                    val dx = center.x + kotlin.math.cos(angle) * r
                    val dy = center.y + sin(angle) * r
                    drawCircle(
                        color = ringColor.copy(alpha = (1f - progress) * 0.9f),
                        radius = 2.dp.toPx(),
                        center = Offset(dx, dy)
                    )
                }
            }
        }
        IconButton(
            onClick = {
                if (!isLiked) {
                    burstActive = true
                    scope.launch {
                        heartScale.snapTo(1.32f)
                        heartScale.animateTo(
                            1f,
                            spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)
                        )
                    }
                }
                onClick()
            },
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .graphicsLayer {
                    val s = heartScale.value
                    scaleX = s
                    scaleY = s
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
    shape: Shape = TrackRowShape,
    outerPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 1.5.dp),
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
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var menuExpanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val swipeOffset = remember { Animatable(0f) }
    val maxSwipePx = remember(density) { with(density) { 96.dp.toPx() } }
    val triggerThresholdPx = remember(density) { with(density) { 58.dp.toPx() } }
    var thresholdHapticFired by remember { mutableStateOf(false) }

    val rowBg = when {
        selectionMode && isSelected -> MaterialTheme.colorScheme.tertiaryContainer
        isCurrent -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val titleColor = when {
        selectionMode && isSelected -> MaterialTheme.colorScheme.onTertiaryContainer
        isCurrent -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val subColor = when {
        selectionMode && isSelected -> MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.80f)
        isCurrent -> MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val subtitleText = remember(track.artist, track.durationMs) {
        "${track.artist} • ${formatDuration(track.durationMs)}"
    }

    val swipeModifier = if (!selectionMode) {
        Modifier.pointerInput(track.id, onAddToQueueNextClick, onLikeClick) {
            detectHorizontalDragGestures(
                onDragStart = { thresholdHapticFired = false },
                onHorizontalDrag = { change, dragAmount ->
                    val current = swipeOffset.value
                    val allowRight = onAddToQueueNextClick != null
                    val minBound = -maxSwipePx
                    val maxBound = if (allowRight) maxSwipePx else 0f
                    val next = (current + dragAmount).coerceIn(minBound, maxBound)
                    if (abs(next) > 2f) {
                        change.consume()
                        if (!thresholdHapticFired && abs(next) >= triggerThresholdPx) {
                            thresholdHapticFired = true
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        } else if (thresholdHapticFired && abs(next) < triggerThresholdPx * 0.82f) {
                            thresholdHapticFired = false
                        }
                        scope.launch { swipeOffset.snapTo(next) }
                    }
                },
                onDragEnd = {
                    val settled = swipeOffset.value
                    when {
                        settled >= triggerThresholdPx && onAddToQueueNextClick != null -> onAddToQueueNextClick()
                        settled <= -triggerThresholdPx -> onLikeClick()
                    }
                    scope.launch {
                        swipeOffset.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMedium)
                        )
                    }
                },
                onDragCancel = {
                    scope.launch {
                        swipeOffset.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMedium)
                        )
                    }
                }
            )
        }
    } else Modifier

    val isSwiping by remember { derivedStateOf { abs(swipeOffset.value) > 4f } }
    val isRightSwipe by remember { derivedStateOf { swipeOffset.value > 0f } }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(outerPadding)
    ) {
        if (isSwiping) {
            Box(
                contentAlignment = if (isRightSwipe) Alignment.CenterStart else Alignment.CenterEnd,
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape)
                    .background(
                        if (isRightSwipe) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.tertiaryContainer
                    )
                    .padding(horizontal = 18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.graphicsLayer {
                        val fraction = (abs(swipeOffset.value) / triggerThresholdPx).coerceIn(0f, 1f)
                        val s = 0.80f + 0.25f * fraction
                        scaleX = s
                        scaleY = s
                        alpha = (0.35f + 0.65f * fraction).coerceIn(0f, 1f)
                    }
                ) {
                    if (isRightSwipe) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = strings.swipeQueueNextLabel,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.swipeQueueNextLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    } else {
                        Text(
                            text = strings.swipeFavoriteLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Icon(
                            imageVector = if (track.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = strings.swipeFavoriteLabel,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Surface(
            color = rowBg,
            contentColor = titleColor,
            shape = shape,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = swipeOffset.value }
                .then(swipeModifier)
                .expressivePressBounce(interactionSource, pressedScale = 1.015f)
                .clip(shape)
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
                    .padding(start = 10.dp, end = 6.dp, top = 9.dp, bottom = 9.dp)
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
                        shape = TrackArtworkShape,
                        maxDecodeSizePx = 180,
                        modifier = Modifier.size(52.dp)
                    )
                    if (isCurrent) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(TrackArtworkShape)
                                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.44f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CompactPlayingBars(
                                isPlaying = isPlaying,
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
                        Text(
                            text = subtitleText,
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
                    IconButton(
                        onClick = onOpenActions,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("track_more_${track.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCurrent) MaterialTheme.colorScheme.surface
                                    else MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = strings.trackActionsCd,
                                tint = MaterialTheme.colorScheme.onSurface,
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
}

private data class SourceBadgeSpec(
    val icon: ImageVector,
    val contentDescription: String,
    val backgroundColor: Color,
    val foregroundColor: Color
)

@Composable
private fun sourceBadgeSpec(track: Track): SourceBadgeSpec {
    val strings = rememberAppStrings()
    return when (track.sourceType) {
        TrackSource.BUNDLED -> SourceBadgeSpec(
            icon = Icons.Filled.OfflinePin,
            contentDescription = strings.badgeOffline,
            backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
            foregroundColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
        TrackSource.LOCAL_FILE -> SourceBadgeSpec(
            icon = Icons.Filled.AudioFile,
            contentDescription = strings.badgeFile,
            backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
            foregroundColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
        TrackSource.SPOTIFY -> SourceBadgeSpec(
            icon = if (track.isPlayableOffline) Icons.Filled.CloudDone else Icons.Filled.CloudQueue,
            contentDescription = if (track.isPlayableOffline) strings.badgeSpotifyOffline else "Spotify",
            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
            foregroundColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun SourceStatusIcon(
    track: Track,
    modifier: Modifier = Modifier,
    tint: Color? = null
) {
    val spec = sourceBadgeSpec(track)
    Icon(
        imageVector = spec.icon,
        contentDescription = spec.contentDescription,
        tint = tint ?: spec.foregroundColor,
        modifier = modifier.size(14.dp)
    )
}

@Composable
fun SourceBadge(track: Track) {
    val spec = sourceBadgeSpec(track)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .background(spec.backgroundColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Icon(
            imageVector = spec.icon,
            contentDescription = spec.contentDescription,
            tint = spec.foregroundColor,
            modifier = Modifier.size(13.dp)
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
            .clip(FormatBadgeShape)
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

@Composable
fun LiveAnimatedWaveBadge(
    isAnimated: Boolean = true,
    waveColor: Color = MaterialTheme.colorScheme.primary,
    secondaryWaveColor: Color = MaterialTheme.colorScheme.tertiary,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    modifier: Modifier = Modifier,
    badgeSize: Dp = 26.dp
) {
    val wavePhaseState = if (isAnimated) {
        val infinite = rememberInfiniteTransition(label = "homeLiveWave")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "homeWavePhase"
        )
    } else null

    val morphProgressState = if (isAnimated) {
        val infinite = rememberInfiniteTransition(label = "homeWaveMorph")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "homeBadgeMorph"
        )
    } else null

    val morph = remember {
        Morph(ExpressivePolygons.Flower7, ExpressivePolygons.SoftWave8)
    }
    val pathBuffer = remember { MorphPathBuffer() }
    val wavePath1 = remember { Path() }
    val wavePath2 = remember { Path() }

    Canvas(modifier = modifier.size(badgeSize)) {
        val wavePhase = wavePhaseState?.value ?: 0.8f
        val morphProgress = morphProgressState?.value ?: 0.3f
        val w = size.width
        val h = size.height
        if (w <= 2f || h <= 2f) return@Canvas

        // Draw morphing polygon directly in Canvas (zero per-frame outline/clip allocations)
        val polyPath = pathBuffer.build(
            morph = morph,
            progress = morphProgress,
            width = w,
            height = h
        )
        drawPath(path = polyPath, color = containerColor)

        val pad = (w * 0.17f).coerceAtLeast(3.dp.toPx())
        val startX = pad
        val endX = w - pad
        val innerW = (endX - startX).coerceAtLeast(2f)
        val cy = h * 0.51f
        val step = (innerW / 18f).coerceAtLeast(1.2f)
        val strokeScale = (badgeSize / 26.dp).coerceIn(1f, 2f)

        wavePath1.reset()
        wavePath2.reset()
        var x = startX
        var started = false
        while (true) {
            val cx = x.coerceAtMost(endX)
            val t = ((cx - startX) / innerW).coerceIn(0f, 1f)
            val envelope = sin(t * PI.toFloat()).coerceAtLeast(0.06f)
            val y1 = cy + (h * 0.24f * envelope) * sin(t * 2.0f * PI.toFloat() - wavePhase)
            val y2 = cy + (h * 0.18f * envelope) * sin(t * 2.0f * PI.toFloat() - wavePhase * 2f + 1.35f)
            if (!started) {
                wavePath1.moveTo(cx, y1)
                wavePath2.moveTo(cx, y2)
                started = true
            } else {
                wavePath1.lineTo(cx, y1)
                wavePath2.lineTo(cx, y2)
            }
            if (cx >= endX) break
            x += step
        }
        drawPath(
            path = wavePath2,
            color = secondaryWaveColor.copy(alpha = 0.72f),
            style = Stroke(width = (1.5f * strokeScale).dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = wavePath1,
            color = waveColor,
            style = Stroke(width = (2.0f * strokeScale).dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun AnimatedMorphingShapeRibbon(
    isAnimated: Boolean = true,
    modifier: Modifier = Modifier,
    itemSize: Dp = 25.dp,
    interactive: Boolean = false
) {
    val inf = if (isAnimated) rememberInfiniteTransition(label = "shapeRibbon") else null
    val morphPhaseState = inf?.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shapeRibbonPhase"
    )

    val continuousSpinState = inf?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shapeRibbonSpin"
    )

    var tapBoost by remember { mutableIntStateOf(0) }
    val tapSpinExtraState = animateFloatAsState(
        targetValue = tapBoost * 54f,
        animationSpec = spring(dampingRatio = 0.40f, stiffness = Spring.StiffnessMediumLow),
        label = "ribbonTapSpin"
    )

    val morphPairs = remember {
        listOf(
            Morph(ExpressivePolygons.WaveGear8, ExpressivePolygons.RippleBurst),
            Morph(ExpressivePolygons.Bloom12, ExpressivePolygons.Star8),
            Morph(ExpressivePolygons.CapsuleCross, ExpressivePolygons.SoftWave8),
            Morph(ExpressivePolygons.TeardropStar, ExpressivePolygons.Lotus10),
            Morph(ExpressivePolygons.HexBurst, ExpressivePolygons.Diamond8),
            Morph(ExpressivePolygons.Squiggle14, ExpressivePolygons.RibbonOval),
            Morph(ExpressivePolygons.Bubble6, ExpressivePolygons.ShieldOval),
            Morph(ExpressivePolygons.PillStar, ExpressivePolygons.SunnyBurst)
        )
    }
    val itemBuffers = remember { List(8) { MorphPathBuffer() } }

    val cs = MaterialTheme.colorScheme
    val colors = remember(cs.primaryContainer, cs.tertiaryContainer, cs.secondaryContainer) {
        listOf(
            cs.primaryContainer,
            cs.tertiaryContainer,
            cs.secondaryContainer,
            cs.primaryContainer,
            cs.tertiaryContainer,
            cs.secondaryContainer,
            cs.primaryContainer,
            cs.tertiaryContainer
        )
    }
    val iconColors = remember(cs.primary, cs.tertiary, cs.secondary, cs.onPrimaryContainer, cs.onTertiaryContainer) {
        listOf(
            cs.primary,
            cs.tertiary,
            cs.secondary,
            cs.onPrimaryContainer,
            cs.onTertiaryContainer,
            cs.primary,
            cs.tertiary,
            cs.secondary
        )
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        morphPairs.forEachIndexed { idx, morph ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val pressScaleState = animateFloatAsState(
                targetValue = if (isPressed) 1.24f else 1f,
                animationSpec = spring(dampingRatio = 0.36f, stiffness = Spring.StiffnessMediumLow),
                label = "ribbonItemScale"
            )
            val fillColor = colors[idx]
            val strokeAndDotColor = iconColors[idx]
            val itemBuffer = itemBuffers[idx]

            Canvas(
                modifier = Modifier
                    .then(
                        if (interactive) {
                            Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { tapBoost += 1 }
                                )
                        } else Modifier
                    )
                    .size(itemSize)
                    .graphicsLayer {
                        val morphPhase = morphPhaseState?.value ?: 0.5f
                        val scalePulse = (if (isAnimated) 0.93f + 0.09f * sin(2f * morphPhase + idx * 0.8f) else 1f) * pressScaleState.value
                        scaleX = scalePulse
                        scaleY = scalePulse
                    }
            ) {
                val morphPhase = morphPhaseState?.value ?: 0.5f
                val continuousSpin = continuousSpinState?.value ?: 0f
                val tapSpinExtra = tapSpinExtraState.value
                val p = ((sin(morphPhase + idx * 0.85f + tapBoost * 0.9f) + 1f) * 0.5f).coerceIn(0f, 1f)
                val rot = if (isAnimated) {
                    val baseRot = if (idx % 2 == 0) continuousSpin else -continuousSpin
                    baseRot + tapSpinExtra + idx * 28f + 14f * sin(morphPhase + idx * 0.7f)
                } else {
                    idx * 24f + tapSpinExtra
                }
                val polyPath = itemBuffer.build(
                    morph = morph,
                    progress = p,
                    width = size.width,
                    height = size.height,
                    rotationDegrees = rot
                )
                drawPath(path = polyPath, color = fillColor)
                drawPath(
                    path = polyPath,
                    color = strokeAndDotColor.copy(alpha = 0.28f),
                    style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawCircle(
                    color = strokeAndDotColor,
                    radius = (size.minDimension * 0.14f).coerceAtLeast(2.5.dp.toPx()),
                    center = center
                )
            }
        }
    }
}

@Composable
fun ExpressiveLivingBackdropShapes(
    isAnimated: Boolean = true,
    modifier: Modifier = Modifier,
    accentColor: Color? = null
) {
    val inf = if (isAnimated) rememberInfiniteTransition(label = "livingBackdrop") else null
    val phaseState = inf?.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "livingBackdropPhase"
    )

    val slowSpinState = inf?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(26000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "livingBackdropSpin"
    )

    val morphA = remember { Morph(ExpressivePolygons.WaveGear8, ExpressivePolygons.Bloom12) }
    val morphB = remember { Morph(ExpressivePolygons.CapsuleCross, ExpressivePolygons.TeardropStar) }
    val morphC = remember { Morph(ExpressivePolygons.Squiggle14, ExpressivePolygons.HexBurst) }
    val morphD = remember { Morph(ExpressivePolygons.ShieldOval, ExpressivePolygons.Bubble6) }
    val bufA = remember { MorphPathBuffer() }
    val bufB = remember { MorphPathBuffer() }
    val bufC = remember { MorphPathBuffer() }
    val bufD = remember { MorphPathBuffer() }

    val colorA = (accentColor ?: MaterialTheme.colorScheme.primaryContainer).copy(alpha = if (accentColor != null) 0.16f else 0.24f)
    val colorB = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.22f)
    val colorC = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.20f)
    val colorD = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)

    Canvas(modifier = modifier) {
        val phase = phaseState?.value ?: 0.4f
        val slowSpin = slowSpinState?.value ?: 18f
        val w = size.width
        val h = size.height
        if (w <= 2f || h <= 2f) return@Canvas

        val pA = ((sin(phase) + 1f) * 0.5f).coerceIn(0f, 1f)
        val pB = ((sin(phase + 1.8f) + 1f) * 0.5f).coerceIn(0f, 1f)
        val pC = ((sin(phase + 3.6f) + 1f) * 0.5f).coerceIn(0f, 1f)
        val pD = ((sin(phase + 5.1f) + 1f) * 0.5f).coerceIn(0f, 1f)

        val sizeA = (w * 0.44f).coerceIn(120.dp.toPx(), 220.dp.toPx())
        val pathA = bufA.build(
            morph = morphA,
            progress = pA,
            width = sizeA,
            height = sizeA,
            rotationDegrees = slowSpin * 0.5f,
            topLeft = Offset(
                x = w - sizeA + 34.dp.toPx(),
                y = (-26).dp.toPx() + (8f * sin(phase)).dp.toPx()
            )
        )
        drawPath(path = pathA, color = colorA)

        val sizeB = (w * 0.36f).coerceIn(100.dp.toPx(), 180.dp.toPx())
        val pathB = bufB.build(
            morph = morphB,
            progress = pB,
            width = sizeB,
            height = sizeB,
            rotationDegrees = -slowSpin * 0.5f,
            topLeft = Offset(
                x = (-44).dp.toPx(),
                y = (h - sizeB) * 0.48f + (12f * cos(phase)).dp.toPx()
            )
        )
        drawPath(path = pathB, color = colorB)

        val sizeC = (w * 0.30f).coerceIn(88.dp.toPx(), 160.dp.toPx())
        val pathC = bufC.build(
            morph = morphC,
            progress = pC,
            width = sizeC,
            height = sizeC,
            rotationDegrees = slowSpin,
            topLeft = Offset(
                x = w - sizeC + 24.dp.toPx(),
                y = h - sizeC + 24.dp.toPx() + (6f * sin(2f * phase)).dp.toPx()
            )
        )
        drawPath(path = pathC, color = colorC)

        val sizeD = (w * 0.24f).coerceIn(72.dp.toPx(), 132.dp.toPx())
        val pathD = bufD.build(
            morph = morphD,
            progress = pD,
            width = sizeD,
            height = sizeD,
            rotationDegrees = -slowSpin * 0.7f,
            topLeft = Offset(
                x = (-24).dp.toPx() + (6f * sin(phase)).dp.toPx(),
                y = (-18).dp.toPx()
            )
        )
        drawPath(path = pathD, color = colorD)
    }
}


