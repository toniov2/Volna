package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.VolnaWrappedSummary
import com.example.ui.components.TrackArtwork
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.pixelGroupShape
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.PolygonShape
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

private const val WRAPPED_SLIDE_COUNT = 6
private const val WRAPPED_SLIDE_DURATION_MS = 6500

@Composable
fun WrappedStoryDialog(
    summary: VolnaWrappedSummary,
    onDismiss: () -> Unit,
    onPlayTrackById: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = rememberAppStrings()
    var currentSlide by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    val slideProgress = remember { Animatable(0f) }

    var lastSlide by remember { mutableIntStateOf(currentSlide) }

    LaunchedEffect(currentSlide, isPaused) {
        if (lastSlide != currentSlide) {
            lastSlide = currentSlide
            slideProgress.snapTo(0f)
        }
        if (isPaused) return@LaunchedEffect
        val remaining = (1f - slideProgress.value).coerceIn(0f, 1f)
        val duration = (WRAPPED_SLIDE_DURATION_MS * remaining).roundToInt().coerceAtLeast(150)
        slideProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = duration, easing = LinearEasing)
        )
        if (slideProgress.value >= 0.999f) {
            if (currentSlide < WRAPPED_SLIDE_COUNT - 1) {
                currentSlide += 1
            } else {
                isPaused = true
            }
        }
    }

    fun goToSlide(index: Int) {
        currentSlide = index.coerceIn(0, WRAPPED_SLIDE_COUNT - 1)
    }

    val targetTopColor = when (currentSlide) {
        0 -> Color(0xFF0A2438)
        1 -> Color(0xFF2B1242)
        2 -> Color(0xFF122748)
        3 -> Color(0xFF0E352D)
        4 -> Color(0xFF331D15)
        else -> Color(0xFF231947)
    }
    val targetMidColor = when (currentSlide) {
        0 -> Color(0xFF0E504B)
        1 -> Color(0xFF561B4A)
        2 -> Color(0xFF195163)
        3 -> Color(0xFF1E5C42)
        4 -> Color(0xFF593320)
        else -> Color(0xFF0D4258)
    }
    val targetAccent = when (currentSlide) {
        0 -> Color(0xFF5CE5BE)
        1 -> Color(0xFFF39AF8)
        2 -> Color(0xFF7CD4FF)
        3 -> Color(0xFF72F2A5)
        4 -> Color(0xFFFFB673)
        else -> Color(0xFFA6B8FF)
    }

    val topBg by animateColorAsState(targetTopColor, tween(420), label = "wrappedTopBg")
    val midBg by animateColorAsState(targetMidColor, tween(420), label = "wrappedMidBg")
    val accentColor by animateColorAsState(targetAccent, tween(360), label = "wrappedAccent")
    val gradientColors = remember(topBg, midBg) { listOf(topBg, midBg, Color(0xFF0D1017)) }

    val auraPulse = rememberInfiniteTransition(label = "wrappedAuraPulse")
    val auraShift by auraPulse.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(3800, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraScale"
    )

    val dialogReveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        dialogReveal.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.84f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val pixelEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = dialogReveal.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 120f
                    val s = 0.94f + 0.06f * p
                    scaleX = s
                    scaleY = s
                }
                .background(Brush.verticalGradient(gradientColors))
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("wrapped_story_dialog")
        ) {
            val containerWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            var swipeDelta by remember { mutableFloatStateOf(0f) }

            // Subtle ambient reactive aura rings behind story slides
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.42f)
                val baseR = minOf(size.width, size.height) * 0.36f * auraShift
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.20f),
                            accentColor.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseR * 1.35f
                    ),
                    radius = baseR * 1.35f,
                    center = center
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.10f),
                    radius = baseR * 0.95f,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = baseR * 1.28f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Tap left third = prev, tap right two-thirds = next, hold = pause, swipe = switch slides
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentSlide) {
                        detectTapGestures(
                            onPress = {
                                isPaused = true
                                tryAwaitRelease()
                                isPaused = false
                            },
                            onTap = { offset ->
                                if (offset.x < containerWidthPx * 0.34f) {
                                    if (currentSlide > 0) goToSlide(currentSlide - 1)
                                } else {
                                    if (currentSlide < WRAPPED_SLIDE_COUNT - 1) {
                                        goToSlide(currentSlide + 1)
                                    } else {
                                        onDismiss()
                                    }
                                }
                            }
                        )
                    }
                    .pointerInput(currentSlide) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                swipeDelta = 0f
                                isPaused = true
                            },
                            onDragCancel = {
                                swipeDelta = 0f
                                isPaused = false
                            },
                            onDragEnd = {
                                isPaused = false
                                when {
                                    swipeDelta < -85f -> {
                                        if (currentSlide < WRAPPED_SLIDE_COUNT - 1) goToSlide(currentSlide + 1)
                                    }
                                    swipeDelta > 85f -> {
                                        if (currentSlide > 0) goToSlide(currentSlide - 1)
                                    }
                                }
                                swipeDelta = 0f
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                swipeDelta += dragAmount
                            }
                        )
                    }
            )

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                // Top Story Progress Bars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(WRAPPED_SLIDE_COUNT) { idx ->
                        val frac = when {
                            idx < currentSlide -> 1f
                            idx == currentSlide -> slideProgress.value
                            else -> 0f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.24f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(frac.coerceIn(0f, 1f))
                                    .clip(CircleShape)
                                    .background(accentColor)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Header Badge + Pause & Close Buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${strings.wrappedBannerTitle} ${summary.year}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { isPaused = !isPaused },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("wrapped_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                contentDescription = if (isPaused) strings.playCd else strings.pauseCd,
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("wrapped_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.closeBtn,
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Animated Story Slide Body
                AnimatedContent(
                    targetState = currentSlide,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        (slideInHorizontally(tween(300, easing = pixelEase)) { if (forward) it / 4 else -it / 4 } +
                            fadeIn(tween(260)) +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(280, easing = pixelEase))) togetherWith
                            (slideOutHorizontally(tween(220, easing = pixelEase)) { if (forward) -it / 4 else it / 4 } +
                                fadeOut(tween(180)))
                    },
                    label = "wrappedSlide",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { slideIdx ->
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        when (slideIdx) {
                            0 -> WrappedOverviewSlide(summary = summary, accent = accentColor)
                            1 -> WrappedTopArtistSlide(summary = summary, accent = accentColor)
                            2 -> WrappedTopTracksSlide(
                                summary = summary,
                                accent = accentColor,
                                onPlayTrackById = { id ->
                                    onPlayTrackById(id)
                                    onDismiss()
                                }
                            )
                            3 -> WrappedSoundDnaSlide(summary = summary, accent = accentColor)
                            4 -> WrappedListeningRhythmSlide(summary = summary, accent = accentColor)
                            else -> WrappedPersonaShareSlide(
                                summary = summary,
                                accent = accentColor,
                                onShare = {
                                    val hoursText = formatWrappedDuration(summary.totalListeningMs, strings.isEnglish)
                                    val shareBody = buildString {
                                        append("${strings.wrappedBannerTitle} ${summary.year}\n")
                                        append("• ${strings.wrappedHoursListened}: $hoursText\n")
                                        summary.topArtist?.let {
                                            append("• ${strings.wrappedTopArtistLabel}: ${it.artist}\n")
                                        }
                                        summary.topTracks.firstOrNull()?.let {
                                            append("• #1: ${it.title} — ${it.artist}\n")
                                        }
                                        append("• ${strings.statsLosslessShare}: ${summary.losslessPercent}% (${summary.topFormat})")
                                    }
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareBody)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(sendIntent, strings.wrappedShareBtn)
                                    )
                                }
                            )
                        }
                    }
                }

                // Bottom Footer Slide Navigation Pills
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    Text(
                        text = "${currentSlide + 1} / $WRAPPED_SLIDE_COUNT",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (currentSlide > 0) {
                            Surface(
                                onClick = { goToSlide(currentSlide - 1) },
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f),
                                contentColor = Color.White,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "←",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                if (currentSlide < WRAPPED_SLIDE_COUNT - 1) {
                                    goToSlide(currentSlide + 1)
                                } else {
                                    onDismiss()
                                }
                            },
                            shape = CircleShape,
                            color = accentColor,
                            contentColor = Color(0xFF0A141A),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("wrapped_next_button")
                        ) {
                            Text(
                                text = if (currentSlide < WRAPPED_SLIDE_COUNT - 1) "→" else strings.closeBtn,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WrappedOverviewSlide(summary: VolnaWrappedSummary, accent: Color) {
    val strings = rememberAppStrings()
    val heroScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessLow),
        label = "wrappedHeroScale"
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = heroScale
                scaleY = heroScale
            }
    ) {
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
        ) {
            Text(
                text = if (strings.isEnglish) "YOUR SOUND YEAR" else "ТВОЙ ГОД В ЗВУКЕ",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
        Text(
            text = "${summary.year}",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 62.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = accent
        )
        if (!summary.hasActivity) {
            Text(
                text = strings.wrappedEmptyHint,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White.copy(alpha = 0.88f)
            )
        } else {
            Text(
                text = formatWrappedDuration(summary.totalListeningMs, strings.isEnglish),
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = strings.wrappedHoursListened,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.78f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                WrappedMetricCard(
                    value = summary.totalPlays.toString(),
                    label = strings.accountStatsPlays,
                    accent = accent,
                    shape = RoundedCornerShape(topStart = 22.dp, bottomStart = 22.dp, topEnd = 8.dp, bottomEnd = 8.dp),
                    modifier = Modifier.weight(1f)
                )
                WrappedMetricCard(
                    value = summary.uniqueTracksCount.toString(),
                    label = strings.wrappedTracksDiscovered,
                    accent = accent,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                )
                WrappedMetricCard(
                    value = "${summary.losslessPercent}%",
                    label = summary.topFormat,
                    accent = accent,
                    shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 22.dp, bottomEnd = 22.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WrappedTopArtistSlide(summary: VolnaWrappedSummary, accent: Color) {
    val strings = rememberAppStrings()
    val artist = summary.topArtist
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = 0.16f)
        ) {
            Text(
                text = strings.wrappedTopArtistLabel,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        if (artist == null) {
            Text(
                text = strings.wrappedEmptyHint,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White.copy(alpha = 0.86f),
                textAlign = TextAlign.Center
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    shape = remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 24f) },
                    color = accent.copy(alpha = 0.22f),
                    modifier = Modifier.size(214.dp)
                ) {}
                TrackArtwork(
                    artworkResName = artist.artworkResName,
                    artworkUrl = artist.artworkUrl,
                    contentDescription = artist.artist,
                    shape = remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 12f) },
                    modifier = Modifier.size(192.dp)
                )
            }
            Text(
                text = artist.artist,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "${formatWrappedDuration(artist.totalMs, strings.isEnglish)} • ${artist.playCount} ${strings.playsCountSuffix}",
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun WrappedTopTracksSlide(
    summary: VolnaWrappedSummary,
    accent: Color,
    onPlayTrackById: (String) -> Unit
) {
    val strings = rememberAppStrings()
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = strings.wrappedTopTracksLabel,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = if (strings.isEnglish) "Tap any track to play it right away" else "Нажми на трек, чтобы включить его",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.68f)
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (summary.topTracks.isEmpty()) {
            Text(
                text = strings.wrappedEmptyHint,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f)
            )
        } else {
            val count = summary.topTracks.size
            summary.topTracks.forEachIndexed { idx, item ->
                Surface(
                    onClick = { onPlayTrackById(item.trackId) },
                    shape = pixelGroupShape(idx, count),
                    color = Color.White.copy(alpha = if (idx == 0) 0.18f else 0.10f),
                    border = if (idx == 0) BorderStroke(1.dp, accent.copy(alpha = 0.6f)) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                    ) {
                        Text(
                            text = "#${idx + 1}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (idx == 0) accent else Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.width(34.dp)
                        )
                        TrackArtwork(
                            artworkResName = item.artworkResName,
                            artworkUrl = item.artworkUrl,
                            contentDescription = item.title,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.artist} • ${item.audioFormat.uppercase()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = if (idx == 0) 0.25f else 0.14f)
                        ) {
                            Text(
                                text = "${item.playCount}×",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = accent,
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
private fun WrappedSoundDnaSlide(summary: VolnaWrappedSummary, accent: Color) {
    val strings = rememberAppStrings()
    val gaugeAnim by animateFloatAsState(
        targetValue = (summary.losslessPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(900, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        label = "wrappedLosslessGauge"
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = strings.wrappedSoundDnaLabel,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        // Audiophile Circular Gauge Card + Format Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(86.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 8.dp.toPx()
                        val pad = stroke / 2f
                        val sz = Size(size.width - stroke, size.height - stroke)
                        drawArc(
                            color = Color.White.copy(alpha = 0.14f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = sz,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = 360f * gaugeAnim,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = sz,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "${summary.losslessPercent}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.statsLosslessShare,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${strings.accountStatsFormat}: ${summary.topFormat}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent
                    )
                    Text(
                        text = if (strings.isEnglish) "High-resolution acoustic clarity"
                        else "Высокое разрешение и чистая сцена",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }
        }

        if (summary.topGenres.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.10f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    summary.topGenres.forEach { genre ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = genre.genre,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${genre.sharePercent}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (genre.sharePercent / 100f).coerceIn(0.08f, 1f) },
                                color = accent,
                                trackColor = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WrappedListeningRhythmSlide(summary: VolnaWrappedSummary, accent: Color) {
    val strings = rememberAppStrings()
    val peakHour = summary.peakHour.coerceIn(0, 23)
    val timeMoodTitle = remember(peakHour, strings.isEnglish) {
        when (peakHour) {
            in 5..11 -> if (strings.isEnglish) "Morning Energy" else "Утренний импульс"
            in 12..17 -> if (strings.isEnglish) "Daytime Flow" else "Дневной поток"
            in 18..22 -> if (strings.isEnglish) "Evening Vibe" else "Вечерняя волна"
            else -> if (strings.isEnglish) "Midnight Sessions" else "Ночные сессии"
        }
    }
    val hourlyCurve = remember(peakHour, summary.totalPlays) {
        List(24) { h ->
            val rawDist = abs(h - peakHour)
            val wrapDist = minOf(rawDist, 24 - rawDist).toFloat()
            val gauss = exp(-(wrapDist * wrapDist) / 14f)
            val secondary = if (summary.totalPlays > 5) 0.25f * exp(-((h - 14f) * (h - 14f)) / 24f) else 0f
            (0.14f + gauss * 0.82f + secondary).coerceIn(0.12f, 1f)
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = strings.wrappedPeakTimeLabel,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = timeMoodTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent
                        )
                        Text(
                            text = "${strings.wrappedMonthName(summary.peakMonth)} • %02d:00".format(peakHour),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.20f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.padding(10.dp).size(22.dp)
                        )
                    }
                }

                // 24-Hour Wave Rhythm Bars
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                ) {
                    val count = hourlyCurve.size
                    val barW = (size.width / (count * 1.45f)).coerceAtLeast(3.dp.toPx())
                    val gap = (size.width - barW * count) / (count - 1).coerceAtLeast(1)
                    hourlyCurve.forEachIndexed { h, amp ->
                        val isPeak = h == peakHour || abs(h - peakHour) == 1
                        val hPx = size.height * amp
                        val x = h * (barW + gap)
                        drawRoundRect(
                            color = if (h == peakHour) accent else if (isPeak) accent.copy(alpha = 0.72f)
                            else Color.White.copy(alpha = 0.28f),
                            topLeft = Offset(x, size.height - hPx),
                            size = Size(barW, hPx),
                            cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("00:00", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    Text("06:00", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    Text("12:00", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    Text("18:00", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    Text("23:00", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
private fun WrappedPersonaShareSlide(
    summary: VolnaWrappedSummary,
    accent: Color,
    onShare: () -> Unit
) {
    val strings = rememberAppStrings()
    val (personaTitle, personaDesc, personaIcon) = when (summary.listeningPersonaKey) {
        "night_owl" -> Triple(strings.wrappedPersonaNightOwl, strings.wrappedPersonaNightOwlDesc, Icons.Filled.NightsStay)
        "audiophile" -> Triple(strings.wrappedPersonaAudiophile, strings.wrappedPersonaAudiophileDesc, Icons.Filled.HighQuality)
        "morning_wave" -> Triple(strings.wrappedPersonaMorningWave, strings.wrappedPersonaMorningWaveDesc, Icons.Filled.WbSunny)
        else -> Triple(strings.wrappedPersonaMeloman, strings.wrappedPersonaMelomanDesc, Icons.Filled.Headphones)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = strings.wrappedPersonaTitle,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.Bold
        )

        Surface(
            shape = remember { PolygonShape(ExpressivePolygons.Clover4, rotationDegrees = 18f) },
            color = accent.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            modifier = Modifier.size(116.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = personaIcon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(50.dp)
                )
            }
        }

        Text(
            text = personaTitle,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Text(
            text = personaDesc,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.82f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        // Compact Recap Summary Strip before Share
        if (summary.hasActivity) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                WrappedMetricCard(
                    value = formatWrappedDuration(summary.totalListeningMs, strings.isEnglish),
                    label = strings.accountStatsTime,
                    accent = accent,
                    shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                    modifier = Modifier.weight(1f)
                )
                WrappedMetricCard(
                    value = summary.topArtist?.artist ?: summary.topFormat,
                    label = strings.wrappedTopArtistLabel,
                    accent = accent,
                    shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Button(
            onClick = onShare,
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = Color(0xFF0A141A)
            ),
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("wrapped_share_button")
        ) {
            Icon(Icons.Filled.Share, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = strings.wrappedShareBtn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WrappedMetricCard(
    value: String,
    label: String,
    accent: Color,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(22.dp),
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = Color.White.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.80f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun FloatingWrappedBottomPill(
    summary: VolnaWrappedSummary,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = rememberAppStrings()
    val pillInteraction = remember { MutableInteractionSource() }
    val timeLabel = remember(summary.totalListeningMs, strings.isEnglish) {
        formatWrappedDuration(summary.totalListeningMs, strings.isEnglish)
    }

    Surface(
        onClick = onOpen,
        interactionSource = pillInteraction,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        tonalElevation = 8.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
        ),
        modifier = modifier
            .widthIn(max = 520.dp)
            .expressivePressBounce(pillInteraction, pressedScale = 1.035f)
            .testTag("floating_wrapped_pill")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.96f),
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.92f)
                        )
                    )
                )
                .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
        ) {
            Surface(
                shape = remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 14f) },
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${strings.wrappedPillTitle} • ${summary.year}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (summary.hasActivity) {
                        "$timeLabel • ${summary.topArtist?.artist ?: strings.wrappedBannerSubtitle}"
                    } else {
                        strings.wrappedBannerSubtitle
                    },
                    style = MaterialTheme.typography.labelSmall,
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
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(40.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("floating_wrapped_dismiss")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = strings.wrappedDismissCd,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun formatWrappedDuration(ms: Long, isEnglish: Boolean): String {
    val totalMinutes = (ms / 60_000L).toInt().coerceAtLeast(0)
    val hours = totalMinutes / 60
    val mins = totalMinutes % 60
    return if (hours > 0) {
        if (isEnglish) "${hours}h ${mins}m" else "${hours} ч ${mins} мин"
    } else {
        if (isEnglish) "$totalMinutes min" else "$totalMinutes мин"
    }
}
