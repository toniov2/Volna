package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import com.example.data.local.PrefsDataStore
import com.example.data.model.SpotifyAuthState
import com.example.ui.components.AnimatedMorphingShapeRibbon
import com.example.ui.components.ExpressiveLivingBackdropShapes
import com.example.ui.components.LiveAnimatedWaveBadge
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.pixelGroupShape
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.MorphPathBuffer
import com.example.ui.theme.PolygonShape
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    localTrackCount: Int,
    customSpotifyClientId: String,
    authState: SpotifyAuthState,
    onImportFolder: () -> Unit,
    onImportFiles: () -> Unit,
    onSaveCustomClientId: (String) -> Unit,
    onConnectSpotify: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    hasAudioPermission: Boolean = false,
    onRequestAudioPermission: () -> Unit = {},
    onScanDeviceAudio: () -> Unit = {}
) {
    val strings = rememberAppStrings()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })

    var clientIdInput by remember(customSpotifyClientId) {
        mutableStateOf(customSpotifyClientId)
    }
    val trimmedInput = clientIdInput.trim()
    val isInputValid = PrefsDataStore.isValidClientId(trimmedInput)
    val canConnectSpotify = authState.isClientIdConfigured || isInputValid

    var showSpotifyGuide by remember { mutableStateOf(false) }
    var copiedRedirectFeedback by remember { mutableStateOf(false) }

    val heroShapes = remember {
        listOf(
            ExpressivePolygons.Cookie8,
            ExpressivePolygons.SoftWave8,
            ExpressivePolygons.Lotus10,
            ExpressivePolygons.Clover4,
            ExpressivePolygons.RippleBurst
        )
    }
    var heroMorphIdx by remember { mutableIntStateOf(0) }
    val heroPrevIdx = (heroMorphIdx - 1 + heroShapes.size) % heroShapes.size
    val heroMorph = remember(heroPrevIdx, heroMorphIdx) {
        Morph(heroShapes[heroPrevIdx], heroShapes[heroMorphIdx])
    }
    val heroBuffer = remember { MorphPathBuffer() }
    val heroMorphAnim = remember { Animatable(1f) }
    val heroPulse = remember { Animatable(1f) }

    LaunchedEffect(copiedRedirectFeedback) {
        if (copiedRedirectFeedback) {
            delay(2200L)
            copiedRedirectFeedback = false
        }
    }

    // Distinct color palette per onboarding page
    val targetAccent = when (pagerState.currentPage) {
        0 -> MaterialTheme.colorScheme.primary
        1 -> MaterialTheme.colorScheme.secondary
        2 -> MaterialTheme.colorScheme.tertiary
        else -> lerp(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary, 0.4f)
    }
    val targetContainer = when (pagerState.currentPage) {
        0 -> MaterialTheme.colorScheme.primaryContainer
        1 -> MaterialTheme.colorScheme.secondaryContainer
        2 -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val targetOnContainer = when (pagerState.currentPage) {
        0 -> MaterialTheme.colorScheme.onPrimaryContainer
        1 -> MaterialTheme.colorScheme.onSecondaryContainer
        2 -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    val pageAccent by animateColorAsState(targetAccent, tween(380), label = "onbAccent")
    val pageContainer by animateColorAsState(targetContainer, tween(380), label = "onbContainer")
    val pageOnContainer by animateColorAsState(targetOnContainer, tween(380), label = "onbOnContainer")

    val pageTag = when (pagerState.currentPage) {
        0 -> strings.onboardingPageWelcomeLabel
        1 -> strings.onboardingPageLocalLabel
        2 -> strings.onboardingPageSpotifyLabel
        else -> strings.onboardingPageReadyLabel
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        lerp(MaterialTheme.colorScheme.surfaceContainerLowest, pageContainer, 0.16f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("onboarding_screen")
    ) {
        ExpressiveLivingBackdropShapes(
            isAnimated = true,
            accentColor = pageAccent,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 580.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(0.8.dp, pageAccent.copy(alpha = 0.28f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        LiveAnimatedWaveBadge(
                            badgeSize = 18.dp,
                            isAnimated = true,
                            waveColor = pageAccent,
                            secondaryWaveColor = MaterialTheme.colorScheme.tertiary,
                            containerColor = pageContainer
                        )
                        Text(
                            text = "${strings.appBetaBadge} • $pageTag",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = pageAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val skipInt = remember { MutableInteractionSource() }
                TextButton(
                    onClick = onComplete,
                    interactionSource = skipInt,
                    modifier = Modifier
                        .expressivePressBounce(skipInt, pressedScale = 1.06f)
                        .minimumInteractiveComponentSize()
                        .testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = strings.onboardingSkipBtn,
                        fontWeight = FontWeight.SemiBold,
                        color = pageAccent
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> {
                        // Page 0: Expressive Welcome Hero
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(104.dp)
                                    .graphicsLayer {
                                        scaleX = heroPulse.value
                                        scaleY = heroPulse.value
                                    }
                                    .drawBehind {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    pageAccent.copy(alpha = 0.25f),
                                                    Color.Transparent
                                                )
                                            ),
                                            radius = size.maxDimension * 0.78f
                                        )
                                        val path = heroBuffer.build(
                                            morph = heroMorph,
                                            progress = heroMorphAnim.value,
                                            width = size.width,
                                            height = size.height,
                                            rotationDegrees = 10f
                                        )
                                        drawPath(path = path, color = pageContainer)
                                    }
                                    .clickable {
                                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        heroMorphIdx = (heroMorphIdx + 1) % heroShapes.size
                                        coroutineScope.launch {
                                            heroMorphAnim.snapTo(0f)
                                            heroMorphAnim.animateTo(
                                                1f,
                                                spring(dampingRatio = 0.44f, stiffness = Spring.StiffnessMediumLow)
                                            )
                                        }
                                        coroutineScope.launch {
                                            heroPulse.snapTo(0.86f)
                                            heroPulse.animateTo(
                                                1f,
                                                spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMediumLow)
                                            )
                                        }
                                    }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Waves,
                                    contentDescription = null,
                                    tint = pageAccent,
                                    modifier = Modifier.size(46.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = strings.onboardingTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = strings.onboardingSubtitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            AnimatedMorphingShapeRibbon(
                                isAnimated = true,
                                itemSize = 28.dp,
                                interactive = true
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                listOf(
                                    Icons.Filled.GraphicEq to strings.menuEqualizer,
                                    Icons.Filled.Waves to strings.settingsVisualizerTitle,
                                    Icons.Filled.FolderOpen to strings.filterLocal
                                ).forEach { (ic, label) ->
                                    Surface(
                                        shape = CircleShape,
                                        color = pageContainer.copy(alpha = 0.72f),
                                        contentColor = pageOnContainer
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        ) {
                                            Icon(ic, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Page 1: Local Music Import
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 12.dp)
                        ) {
                            Surface(
                                shape = pixelGroupShape(0, 1),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, pageAccent.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(52.dp)
                                                .clip(PolygonShape(ExpressivePolygons.Squircle))
                                                .background(pageContainer)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.FolderOpen,
                                                contentDescription = null,
                                                tint = pageOnContainer,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = strings.onboardingLocalTitle,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = strings.onboardingLocalSub,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (localTrackCount > 0) {
                                        Surface(
                                            shape = CircleShape,
                                            color = pageAccent.copy(alpha = 0.14f)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = pageAccent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "$localTrackCount ${strings.tracksCountSuffix}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = pageAccent
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f),
                                        border = BorderStroke(0.8.dp, pageAccent.copy(alpha = 0.24f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(
                                                    text = strings.onboardingAudioPermTitle,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = if (hasAudioPermission) strings.onboardingAudioPermGranted else strings.onboardingLocalSub,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (hasAudioPermission) {
                                                FilledTonalButton(
                                                    onClick = onScanDeviceAudio,
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.testTag("onboarding_scan_device_button")
                                                ) {
                                                    Text(
                                                        text = strings.settingsScanDeviceBtn,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            } else {
                                                FilledTonalButton(
                                                    onClick = onRequestAudioPermission,
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.testTag("onboarding_request_perm_button")
                                                ) {
                                                    Text(
                                                        text = strings.onboardingAudioPermBtn,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val folderInteraction = remember { MutableInteractionSource() }
                                        Button(
                                            onClick = onImportFolder,
                                            interactionSource = folderInteraction,
                                            shape = RoundedCornerShape(18.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = pageAccent,
                                                contentColor = MaterialTheme.colorScheme.onSecondary
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp)
                                                .expressivePressBounce(folderInteraction, pressedScale = 1.05f)
                                                .testTag("onboarding_import_folder_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CreateNewFolder,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = strings.actionFolder,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        val filesInteraction = remember { MutableInteractionSource() }
                                        FilledTonalButton(
                                            onClick = onImportFiles,
                                            interactionSource = filesInteraction,
                                            shape = RoundedCornerShape(18.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp)
                                                .expressivePressBounce(filesInteraction, pressedScale = 1.05f)
                                                .testTag("onboarding_import_files_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AudioFile,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = strings.actionFiles,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Page 2: Spotify Optional Connect & PKCE Guide
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 12.dp)
                        ) {
                            Surface(
                                shape = pixelGroupShape(0, 1),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, pageAccent.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(18.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(PolygonShape(ExpressivePolygons.Cookie8))
                                                .background(pageContainer)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CloudSync,
                                                contentDescription = null,
                                                tint = pageOnContainer,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = strings.onboardingSpotifyTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = strings.onboardingSpotifySub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (authState.isConnected) {
                                        Surface(
                                            shape = CircleShape,
                                            color = pageContainer
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = pageOnContainer,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "${strings.statusSpotifyConnectedPrefix}${authState.userDisplayName ?: "OK"}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = pageOnContainer
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        onClick = { showSpotifyGuide = !showSpotifyGuide },
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                                        border = BorderStroke(0.8.dp, pageAccent.copy(alpha = 0.28f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("onboarding_spotify_guide_toggle")
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Info,
                                                        contentDescription = null,
                                                        tint = pageAccent,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = strings.onboardingSpotifyGuideTitle,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = pageAccent
                                                    )
                                                }
                                                Text(
                                                    text = if (showSpotifyGuide) "−" else "+",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = pageAccent
                                                )
                                            }

                                            AnimatedVisibility(visible = showSpotifyGuide) {
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(strings.onboardingSpotifyStep1, style = MaterialTheme.typography.bodySmall)
                                                    Text(strings.onboardingSpotifyStep2, style = MaterialTheme.typography.bodySmall)
                                                    Text(strings.onboardingSpotifyStep3, style = MaterialTheme.typography.bodySmall)
                                                    Text(strings.onboardingSpotifyDevHint, style = MaterialTheme.typography.bodySmall)
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    FilledTonalButton(
                                                        onClick = {
                                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                            cm?.setPrimaryClip(ClipData.newPlainText("Volna Redirect URI", "volna://spotify-callback"))
                                                            copiedRedirectFeedback = true
                                                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        },
                                                        shape = RoundedCornerShape(14.dp),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(44.dp)
                                                            .testTag("onboarding_copy_redirect_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = if (copiedRedirectFeedback) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = if (copiedRedirectFeedback) strings.onboardingCopiedToast else strings.onboardingCopyRedirectBtn,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = clientIdInput,
                                        onValueChange = { clientIdInput = it },
                                        label = { Text(strings.onboardingClientIdLabel) },
                                        placeholder = { Text(strings.onboardingClientIdHint) },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Filled.Key, contentDescription = null)
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("onboarding_client_id_input")
                                    )

                                    Text(
                                        text = strings.onboardingRedirectHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedButton(
                                            onClick = { onSaveCustomClientId(trimmedInput) },
                                            enabled = isInputValid,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(46.dp)
                                                .testTag("onboarding_save_client_id_button")
                                        ) {
                                            Text(
                                                text = strings.onboardingSaveIdBtn,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (clientIdInput.isNotEmpty() || customSpotifyClientId.isNotEmpty()) {
                                            TextButton(
                                                onClick = {
                                                    clientIdInput = ""
                                                    onSaveCustomClientId("")
                                                },
                                                modifier = Modifier.height(46.dp)
                                            ) {
                                                Text(strings.onboardingClearIdBtn)
                                            }
                                        }
                                    }

                                    val spotifyInteraction = remember { MutableInteractionSource() }
                                    Button(
                                        onClick = {
                                            if (isInputValid && trimmedInput != customSpotifyClientId) {
                                                onSaveCustomClientId(trimmedInput)
                                            }
                                            onConnectSpotify()
                                        },
                                        enabled = canConnectSpotify && !authState.isConnected,
                                        interactionSource = spotifyInteraction,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = pageAccent,
                                            contentColor = MaterialTheme.colorScheme.onTertiary
                                        ),
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .expressivePressBounce(spotifyInteraction, pressedScale = 1.05f)
                                            .testTag("onboarding_connect_spotify_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CloudSync,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = strings.connectSpotifyBtn,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Page 3: Capabilities & Honest Limitations + Finish
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 12.dp)
                        ) {
                            Surface(
                                shape = pixelGroupShape(0, 1),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, pageAccent.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(PolygonShape(ExpressivePolygons.Clover4))
                                                .background(pageContainer)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                tint = pageOnContainer,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Text(
                                            text = strings.onboardingCapabilitiesTitle,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    OnboardingFeatureRow(
                                        icon = Icons.Filled.GraphicEq,
                                        accent = pageAccent,
                                        title = strings.onboardingCap1Title,
                                        subtitle = strings.onboardingCap1Sub
                                    )
                                    OnboardingFeatureRow(
                                        icon = Icons.Filled.Waves,
                                        accent = pageAccent,
                                        title = strings.onboardingCap2Title,
                                        subtitle = strings.onboardingCap2Sub
                                    )

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                                    Text(
                                        text = strings.onboardingLimitationsTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = pageAccent
                                    )
                                    Text(
                                        text = "• ${strings.onboardingLim1Text}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "• ${strings.onboardingLim2Text}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Animated Expressive Page Indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                repeat(4) { idx ->
                    val isSelected = pagerState.currentPage == idx
                    val dotWidth by animateDpAsState(
                        targetValue = if (isSelected) 28.dp else 9.dp,
                        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow),
                        label = "onbDotW_$idx"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (isSelected) pageAccent else MaterialTheme.colorScheme.outlineVariant,
                        animationSpec = tween(240),
                        label = "onbDotColor_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .height(9.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                            .clickable {
                                coroutineScope.launch { pagerState.animateScrollToPage(idx) }
                            }
                    )
                }
            }

            // Bottom Action Row: Back + Next / Start Listening
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedVisibility(visible = pagerState.currentPage > 0) {
                    val backInt = remember { MutableInteractionSource() }
                    FilledTonalButton(
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            coroutineScope.launch {
                                pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
                            }
                        },
                        interactionSource = backInt,
                        shape = CircleShape,
                        modifier = Modifier
                            .height(54.dp)
                            .expressivePressBounce(backInt, pressedScale = 1.05f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.onboardingBackBtn,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.onboardingBackBtn, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (pagerState.currentPage < 3) {
                    val nextInt = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            coroutineScope.launch {
                                pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost(3))
                            }
                        },
                        interactionSource = nextInt,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = pageAccent),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .expressivePressBounce(nextInt, pressedScale = 1.04f)
                            .testTag("onboarding_next_button")
                    ) {
                        Text(
                            text = strings.onboardingNextBtn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    val startInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            if (isInputValid && trimmedInput != customSpotifyClientId) {
                                onSaveCustomClientId(trimmedInput)
                            }
                            onComplete()
                        },
                        interactionSource = startInteraction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = pageAccent),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .expressivePressBounce(startInteraction, pressedScale = 1.05f)
                            .testTag("onboarding_start_button")
                    ) {
                        Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.onboardingStartBtn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingFeatureRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
