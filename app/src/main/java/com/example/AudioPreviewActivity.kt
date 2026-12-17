package com.example

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.ui.components.PlayPauseMorphIcon
import com.example.ui.components.WavyProgressSeekBar
import com.example.ui.components.formatDuration
import com.example.ui.theme.VolnaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

internal data class AudioPreviewMeta(
    val title: String,
    val artist: String,
    val formatLabel: String,
    val durationMs: Long = 0L,
    val artworkBitmap: Bitmap? = null
)

internal fun parsePreviewFallbackMeta(displayName: String?, uriString: String?): Triple<String, String, String> {
    val rawName = displayName?.takeIf { it.isNotBlank() }
        ?: uriString?.substringAfterLast('/')?.substringBefore('?')?.takeIf { it.isNotBlank() }
        ?: "Audio Track"
    val ext = rawName.substringAfterLast('.', "").uppercase().takeIf { it.length in 2..5 } ?: "AUDIO"
    val base = rawName.substringBeforeLast('.').ifBlank { rawName }
    val split = base.split(" - ", limit = 2)
    return if (split.size == 2) {
        Triple(split[1].trim().ifBlank { base }, split[0].trim().ifBlank { "Volna" }, ext)
    } else {
        Triple(base, "Volna", ext)
    }
}

class AudioPreviewActivity : ComponentActivity() {

    companion object {
        const val EXTRA_OPEN_AUDIO_URI = "com.example.volna.EXTRA_OPEN_AUDIO_URI"
    }

    private var exoPlayer: ExoPlayer? = null
    private val activeUriState = mutableStateOf<Uri?>(null)
    private val isPlayingState = mutableStateOf(false)
    private val positionMsState = mutableLongStateOf(0L)
    private val durationMsState = mutableLongStateOf(0L)
    private val hasErrorState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialUri = intent?.data
        if (initialUri == null) {
            finish()
            return
        }

        initPlayer()
        loadUri(initialUri)

        setContent {
            val isDark = isSystemInDarkTheme()
            val uri = activeUriState.value
            var meta by remember(uri) {
                val (fallbackTitle, fallbackArtist, fallbackFmt) = parsePreviewFallbackMeta(null, uri?.toString())
                mutableStateOf(AudioPreviewMeta(fallbackTitle, fallbackArtist, fallbackFmt))
            }

            LaunchedEffect(uri) {
                if (uri != null) {
                    meta = withContext(Dispatchers.IO) {
                        extractAudioPreviewMeta(applicationContext, uri)
                    }
                }
            }

            LaunchedEffect(isPlayingState.value) {
                while (true) {
                    exoPlayer?.let { player ->
                        positionMsState.longValue = player.currentPosition.coerceAtLeast(0L)
                        val pDur = player.duration
                        if (pDur > 0L && pDur != C.TIME_UNSET) {
                            durationMsState.longValue = pDur
                        }
                    }
                    delay(250L)
                }
            }

            VolnaTheme(darkTheme = isDark, dynamicColor = true) {
                AudioPreviewOverlay(
                    meta = meta,
                    isPlaying = isPlayingState.value,
                    positionMs = positionMsState.longValue,
                    durationMs = maxOf(durationMsState.longValue, meta.durationMs),
                    hasError = hasErrorState.value,
                    onTogglePlayPause = { togglePlayPause() },
                    onSeekTo = { target ->
                        exoPlayer?.seekTo(target)
                        positionMsState.longValue = target
                    },
                    onOpenInVolna = { openInFullApp(uri) },
                    onDismiss = { finish() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val uri = intent.data ?: return
        loadUri(uri)
    }

    override fun onDestroy() {
        exoPlayer?.release()
        exoPlayer = null
        super.onDestroy()
    }

    private fun initPlayer() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                isPlayingState.value = isPlaying
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    val dur = player.duration
                    if (dur > 0L && dur != C.TIME_UNSET) {
                        durationMsState.longValue = dur
                    }
                } else if (playbackState == Player.STATE_ENDED) {
                    isPlayingState.value = false
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                hasErrorState.value = true
                isPlayingState.value = false
            }
        })
        exoPlayer = player
    }

    private fun loadUri(uri: Uri) {
        activeUriState.value = uri
        hasErrorState.value = false
        positionMsState.longValue = 0L
        durationMsState.longValue = 0L
        val player = exoPlayer ?: return
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.playWhenReady = true
    }

    private fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.playbackState == Player.STATE_ENDED) {
            player.seekTo(0L)
            player.play()
        } else if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    private fun openInFullApp(uri: Uri?) {
        exoPlayer?.stop()
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (uri != null) {
                putExtra(EXTRA_OPEN_AUDIO_URI, uri.toString())
                clipData = ClipData.newUri(contentResolver, "audio", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        startActivity(launchIntent)
        finish()
    }
}

private fun extractAudioPreviewMeta(context: Context, uri: Uri): AudioPreviewMeta {
    var displayName: String? = null
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) displayName = cursor.getString(idx)
            }
        }
    }
    val (fallbackTitle, fallbackArtist, fallbackFormat) = parsePreviewFallbackMeta(displayName, uri.toString())

    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            ?.takeIf { it.isNotBlank() } ?: fallbackTitle
        val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            ?.takeIf { it.isNotBlank() } ?: fallbackArtist
        val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        val mime = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE)
        val fmt = when {
            mime?.contains("flac", ignoreCase = true) == true -> "FLAC"
            mime?.contains("ogg", ignoreCase = true) == true -> "OGG"
            mime?.contains("opus", ignoreCase = true) == true -> "OPUS"
            mime?.contains("wav", ignoreCase = true) == true -> "WAV"
            mime?.contains("mp4", ignoreCase = true) == true || mime?.contains("aac", ignoreCase = true) == true -> "M4A"
            mime?.contains("mpeg", ignoreCase = true) == true -> "MP3"
            else -> fallbackFormat
        }
        val bitmap = retriever.embeddedPicture?.let { bytes ->
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }
        AudioPreviewMeta(
            title = title,
            artist = artist,
            formatLabel = fmt,
            durationMs = durationMs,
            artworkBitmap = bitmap
        )
    } catch (_: Exception) {
        AudioPreviewMeta(
            title = fallbackTitle,
            artist = fallbackArtist,
            formatLabel = fallbackFormat
        )
    } finally {
        runCatching { retriever.release() }
    }
}

@Composable
private fun AudioPreviewOverlay(
    meta: AudioPreviewMeta,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    hasError: Boolean,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenInVolna: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val scrimInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.24f))
            .clickable(
                interactionSource = scrimInteraction,
                indication = null,
                onClick = onDismiss
            )
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 6.dp,
                shadowElevation = 10.dp,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
                ),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = cardInteraction,
                        indication = null,
                        onClick = {}
                    )
                    .testTag("audio_preview_card")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Header row: Badge + Format pill + Close
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.preview_badge),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = meta.formatLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("audio_preview_close")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Main Track Info + Play/Pause Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            if (meta.artworkBitmap != null) {
                                Image(
                                    bitmap = meta.artworkBitmap.asImageBitmap(),
                                    contentDescription = meta.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = meta.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (hasError) stringResource(R.string.preview_error) else meta.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        val previewPlayCorner by animateDpAsState(
                            targetValue = if (isPlaying) 14.dp else 24.dp,
                            animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                            label = "previewPlayCorner"
                        )
                        Surface(
                            onClick = onTogglePlayPause,
                            shape = RoundedCornerShape(previewPlayCorner),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .size(48.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("audio_preview_play_pause")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                PlayPauseMorphIcon(
                                    isPlaying = isPlaying,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    size = 24.dp,
                                    contentDescription = stringResource(R.string.action_play)
                                )
                            }
                        }
                    }

                    // Seek slider + timestamps
                    val safeDuration = durationMs.coerceAtLeast(1L)
                    val sliderFrac = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
                    var seekStickSignal by remember { mutableIntStateOf(0) }
                    Column {
                        WavyProgressSeekBar(
                            progress = sliderFrac,
                            isPlaying = isPlaying,
                            animationsLevel = "expressive",
                            totalDurationMs = durationMs,
                            activeColor = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                            stickMorphSignal = seekStickSignal,
                            onSeekFraction = { frac ->
                                if (durationMs > 0L) {
                                    seekStickSignal++
                                    onSeekTo((frac * durationMs).toLong())
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = formatDuration(positionMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (durationMs > 0L) formatDuration(durationMs) else "--:--",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Open in full Volna button
                    FilledTonalButton(
                        onClick = onOpenInVolna,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("audio_preview_open_volna")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.preview_open_in_volna),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
