package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.PolygonShape
import kotlin.math.roundToInt

private const val WRAPPED_SLIDE_COUNT = 5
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
        val clamped = index.coerceIn(0, WRAPPED_SLIDE_COUNT - 1)
        currentSlide = clamped
    }

    val gradientColors = remember(currentSlide) {
        when (currentSlide) {
            0 -> listOf(Color(0xFF0A2438), Color(0xFF0C4A47), Color(0xFF10131C))
            1 -> listOf(Color(0xFF28133E), Color(0xFF4A1842), Color(0xFF10131C))
            2 -> listOf(Color(0xFF132645), Color(0xFF194B5A), Color(0xFF10131C))
            3 -> listOf(Color(0xFF10332C), Color(0xFF20543B), Color(0xFF10131C))
            else -> listOf(Color(0xFF261C47), Color(0xFF0C3B4E), Color(0xFF10131C))
        }
    }

    val accentColor = remember(currentSlide) {
        when (currentSlide) {
            0 -> Color(0xFF5CE5BE)
            1 -> Color(0xFFF39AF8)
            2 -> Color(0xFF7CD4FF)
            3 -> Color(0xFF72F2A5)
            else -> Color(0xFFA6B8FF)
        }
    }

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
                    translationY = (1f - p) * 140f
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

            // Tap left third = prev, tap right two-thirds = next, hold = pause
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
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

                Spacer(modifier = Modifier.height(18.dp))

                // Animated Story Slide Body
                AnimatedContent(
                    targetState = currentSlide,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        (slideInHorizontally(tween(320)) { if (forward) it / 4 else -it / 4 } +
                            fadeIn(tween(280)) +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(300))) togetherWith
                            (slideOutHorizontally(tween(240)) { if (forward) -it / 4 else it / 4 } +
                                fadeOut(tween(200)))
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
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = heroScale
                scaleY = heroScale
            }
    ) {
        Text(
            text = "${summary.year}",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 64.sp,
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

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                WrappedMetricCard(
                    value = summary.totalPlays.toString(),
                    label = strings.accountStatsPlays,
                    accent = accent,
                    modifier = Modifier.weight(1f)
                )
                WrappedMetricCard(
                    value = summary.uniqueTracksCount.toString(),
                    label = strings.wrappedTracksDiscovered,
                    accent = accent,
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
        Text(
            text = strings.wrappedTopArtistLabel,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.Bold
        )

        if (artist == null) {
            Text(
                text = strings.wrappedEmptyHint,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White.copy(alpha = 0.86f),
                textAlign = TextAlign.Center
            )
        } else {
            TrackArtwork(
                artworkResName = artist.artworkResName,
                artworkUrl = artist.artworkUrl,
                contentDescription = artist.artist,
                shape = remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 12f) },
                modifier = Modifier.size(190.dp)
            )
            Text(
                text = artist.artist,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "${formatWrappedDuration(artist.totalMs, strings.isEnglish)} • ${artist.playCount} ${strings.playsCountSuffix}",
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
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
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = strings.wrappedTopTracksLabel,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(4.dp))

        if (summary.topTracks.isEmpty()) {
            Text(
                text = strings.wrappedEmptyHint,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f)
            )
        } else {
            summary.topTracks.forEachIndexed { idx, item ->
                Surface(
                    onClick = { onPlayTrackById(item.trackId) },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = if (idx == 0) 0.16f else 0.09f),
                    border = if (idx == 0) BorderStroke(1.dp, accent.copy(alpha = 0.55f)) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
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
                            modifier = Modifier.size(46.dp)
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
                        Text(
                            text = "${item.playCount}×",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WrappedSoundDnaSlide(summary: VolnaWrappedSummary, accent: Color) {
    val strings = rememberAppStrings()
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = strings.wrappedSoundDnaLabel,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            WrappedMetricCard(
                value = "${summary.losslessPercent}%",
                label = strings.statsLosslessShare,
                accent = accent,
                modifier = Modifier.weight(1f)
            )
            WrappedMetricCard(
                value = summary.topFormat,
                label = strings.accountStatsFormat,
                accent = accent,
                modifier = Modifier.weight(1f)
            )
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

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White.copy(alpha = 0.10f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = strings.wrappedPeakTimeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                    Text(
                        text = "${strings.wrappedMonthName(summary.peakMonth)} • %02d:00".format(summary.peakHour),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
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
        verticalArrangement = Arrangement.spacedBy(16.dp),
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
            modifier = Modifier.size(124.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = personaIcon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(54.dp)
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

        Spacer(modifier = Modifier.height(8.dp))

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
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 10.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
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
