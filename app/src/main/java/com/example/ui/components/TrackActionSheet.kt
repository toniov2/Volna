package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.ui.i18n.rememberAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackActionSheet(
    track: Track,
    onDismiss: () -> Unit,
    onPlayNow: (Track) -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToQueueEnd: (Track) -> Unit,
    onPlayNext: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onDeleteTrack: (Track) -> Unit,
    onToggleOfflineDownload: (Track) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenInfo: (Track) -> Unit,
    onEditTrack: (Track) -> Unit = {}
) {
    val context = LocalContext.current
    val strings = rememberAppStrings()
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    fun triggerHaptic() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, bottom = 26.dp)
        ) {
            // Top Track Header: Rounded Square Artwork + Title/Artist + Quick Info Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                TrackArtwork(
                    artworkResName = track.artworkResName,
                    artworkUrl = track.artworkUrl,
                    contentDescription = track.title,
                    shape = RoundedCornerShape(16.dp),
                    maxDecodeSizePx = 180,
                    modifier = Modifier.size(62.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${track.artist} • ${track.audioFormat}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = {
                        triggerHaptic()
                        onDismiss()
                        onOpenInfo(track)
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = strings.trackInfoMenu,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Row 1: Play + Like + Share (matching Pixel Player action sheet)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SheetActionPill(
                    label = strings.sheetPlayBtn,
                    icon = Icons.Filled.PlayArrow,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = {
                        triggerHaptic()
                        onDismiss()
                        onPlayNow(track)
                    },
                    modifier = Modifier
                        .weight(1.75f)
                        .testTag("sheet_play_button")
                )

                SheetIconPill(
                    icon = if (track.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = strings.likeCd,
                    containerColor = if (track.isLiked) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = if (track.isLiked) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    onClick = {
                        triggerHaptic()
                        onToggleLike(track)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_like_button")
                )

                SheetIconPill(
                    icon = Icons.Filled.Share,
                    contentDescription = strings.shareMenu,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        triggerHaptic()
                        shareTrackIntent(context, track, strings.shareChooserTitle)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_share_button")
                )
            }

            // Row 2: Add to queue + Play next
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SheetActionPill(
                    label = strings.addToQueueMenu,
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = {
                        triggerHaptic()
                        onAddToQueueEnd(track)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1.35f)
                        .testTag("sheet_add_queue_button")
                )

                SheetActionPill(
                    label = strings.playNextMenu,
                    icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = {
                        triggerHaptic()
                        onPlayNext(track)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_play_next_button")
                )
            }

            // Row 3: Playlist + Edit Tags/Art + Delete
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SheetActionPill(
                    label = strings.sheetPlaylistBtn,
                    icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        triggerHaptic()
                        onDismiss()
                        onAddToPlaylist(track)
                    },
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("sheet_playlist_button")
                )

                SheetIconPill(
                    icon = Icons.Filled.Edit,
                    contentDescription = strings.editTrackMenu,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.primary,
                    onClick = {
                        triggerHaptic()
                        onDismiss()
                        onEditTrack(track)
                    },
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("sheet_edit_track_button")
                )

                SheetActionPill(
                    label = strings.deleteTrackMenu,
                    icon = Icons.Filled.DeleteOutline,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    onClick = {
                        triggerHaptic()
                        showDeleteConfirm = true
                    },
                    modifier = Modifier
                        .weight(1.05f)
                        .testTag("sheet_delete_button")
                )
            }

            // Optional Share Lyrics Quote pill when track has lyrics
            if (!track.lyrics.isNullOrBlank()) {
                SheetActionPill(
                    label = strings.shareQuoteMenu,
                    icon = Icons.Filled.FormatQuote,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = {
                        triggerHaptic()
                        shareTrackQuoteIntent(context, track, strings.shareQuoteChooser)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Row 4: Full-width Offline / Download Pill (if track supports downloading or is offline Spotify)
            if (!track.streamUri.isNullOrBlank() || track.sourceType == TrackSource.SPOTIFY) {
                SheetActionPill(
                    label = if (track.isPlayableOffline) strings.sheetOfflineSavedBtn else strings.sheetOfflineDownloadBtn,
                    icon = if (track.isPlayableOffline) Icons.Filled.CheckCircle else Icons.Filled.CloudDownload,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (track.isPlayableOffline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        triggerHaptic()
                        onToggleOfflineDownload(track)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Bottom Split Bar: Equalizer / Options | Info
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                ) {
                    SheetActionPill(
                        label = strings.sheetOptionsBtn,
                        icon = Icons.Filled.Tune,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        height = 46.dp,
                        onClick = {
                            triggerHaptic()
                            onDismiss()
                            onOpenEqualizer()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SheetActionPill(
                        label = strings.sheetInfoBtn,
                        icon = Icons.Filled.Info,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        height = 46.dp,
                        onClick = {
                            triggerHaptic()
                            onDismiss()
                            onOpenInfo(track)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        VolnaConfirmDialog(
            title = strings.deleteTrackConfirmTitle,
            message = "${track.title} — ${track.artist}\n\n${strings.deleteTrackConfirmMsg}",
            confirmLabel = strings.confirmDeleteBtn,
            cancelLabel = strings.cancelBtn,
            isDestructive = true,
            confirmTestTag = "confirm_delete_track_button",
            onConfirm = {
                showDeleteConfirm = false
                onDeleteTrack(track)
                onDismiss()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
private fun SheetActionPill(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 54.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .height(height)
            .expressivePressBounce(interactionSource, pressedScale = 1.04f)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(PaddingValues(horizontal = 14.dp))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SheetIconPill(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .height(54.dp)
            .expressivePressBounce(interactionSource, pressedScale = 1.06f)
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

fun shareTrackIntent(context: Context, track: Track, chooserTitle: String) {
    val spotifyUrl = track.spotifyUri
        ?.takeIf { it.startsWith("spotify:track:") }
        ?.removePrefix("spotify:track:")
        ?.let { "\nhttps://open.spotify.com/track/$it" }
        .orEmpty()

    val shareText = buildString {
        append("${track.title} — ${track.artist}")
        if (track.album.isNotBlank()) append("\n${track.album}")
        if (track.audioFormat.isNotBlank()) append(" (${track.audioFormat})")
        append(spotifyUrl)
    }

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, track.title)
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(chooser) }
}

fun shareTrackQuoteIntent(context: Context, track: Track, chooserTitle: String) {
    val lines = track.lyrics.orEmpty()
        .lines()
        .map { it.replace(Regex("""^\[\d{2}:\d{2}(?:\.\d+)?]"""), "").trim() }
        .filter { it.isNotBlank() }
        .take(4)
    val quoteBlock = if (lines.isNotEmpty()) {
        "«" + lines.joinToString("\n") + "»"
    } else {
        track.title
    }
    val text = "$quoteBlock\n\n— ${track.artist} · ${track.title}"
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, track.title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(chooser) }
}

