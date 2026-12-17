package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.ui.components.VolnaPixelDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PlaybackProgress
import com.example.data.model.PlaybackUiState
import com.example.data.model.Track
import com.example.data.model.TrackBookmark
import com.example.ui.components.ExpressiveShapeIconButton
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.TrackArtwork
import com.example.ui.components.TrackListRow
import com.example.ui.components.formatDuration
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun CollectionTracksScreen(
    title: String,
    subtitle: String,
    tracks: List<Track>,
    playbackState: PlaybackUiState,
    onBack: () -> Unit,
    onPlayAll: (List<Track>, Boolean) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onLikeTrack: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onOpenTrackActions: (Track) -> Unit,
    modifier: Modifier = Modifier,
    onAddToQueueNext: (Track) -> Unit = {}
) {
    val strings = rememberAppStrings()
    val bottomOverlayPadding = LocalBottomOverlayPadding.current
    BackHandler { onBack() }

    val lead = tracks.firstOrNull()

    LazyColumn(
        contentPadding = PaddingValues(bottom = bottomOverlayPadding + 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ExpressiveShapeIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.closeBtn,
                        restPolygon = ExpressivePolygons.SoftCircle,
                        activePolygon = ExpressivePolygons.Squircle,
                        onClick = onBack,
                        size = 46.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$subtitle • ${tracks.size} ${strings.tracksCountSuffix}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                if (lead != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    TrackArtwork(
                        artworkResName = lead.artworkResName,
                        artworkUrl = lead.artworkUrl,
                        contentDescription = title,
                        shape = RoundedCornerShape(22.dp),
                        maxDecodeSizePx = 360,
                        modifier = Modifier.size(132.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onPlayAll(tracks, false) },
                        enabled = tracks.isNotEmpty(),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.listenBtn)
                    }
                    FilledTonalButton(
                        onClick = { onPlayAll(tracks, true) },
                        enabled = tracks.isNotEmpty(),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Shuffle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.actionMix)
                    }
                }
            }
        }

        itemsIndexed(tracks, key = { _, it -> it.id }, contentType = { _, _ -> "track_row" }) { idx, track ->
            val isCurrent = playbackState.currentTrack?.id == track.id
            Box(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .animateItem()
            ) {
                TrackListRow(
                    track = track,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && playbackState.isPlaying,
                    shape = com.example.ui.components.pixelGroupShape(idx, tracks.size),
                    onPlayClick = { onPlayTrack(track, tracks) },
                    onLikeClick = { onLikeTrack(track) },
                    onDownloadClick = { onDownloadTrack(track) },
                    onOpenActions = { onOpenTrackActions(track) },
                    onAddToQueueNextClick = { onAddToQueueNext(track) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTracksToPlaylistDialog(
    allTracks: List<Track>,
    existingIds: Set<String>,
    onDismiss: () -> Unit,
    onAddSelected: (List<String>) -> Unit
) {
    val strings = rememberAppStrings()
    var query by remember { mutableStateOf("") }
    var chosenIds by remember { mutableStateOf(emptySet<String>()) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val candidates = remember(allTracks, existingIds, query) {
        val q = query.trim().lowercase()
        allTracks.filter {
            it.id !in existingIds &&
                (q.isBlank() || it.title.lowercase().contains(q) || it.artist.lowercase().contains(q))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.playlistAddTracksTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${candidates.size} ${strings.tracksCountSuffix}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (chosenIds.isNotEmpty()) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${chosenIds.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.filterLibraryHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = strings.searchClear)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_tracks_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            val itemClipShape = remember { RoundedCornerShape(18.dp) }
            val itemCoverShape = remember { RoundedCornerShape(12.dp) }

            if (candidates.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    Text(
                        text = strings.emptyTracksTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                ) {
                    items(candidates, key = { it.id }, contentType = { "playlist_candidate" }) { track ->
                        val picked = track.id in chosenIds
                        val rowColor by animateColorAsState(
                            targetValue = if (picked) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
                            },
                            animationSpec = tween(160),
                            label = "addTrackPickBg"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (picked) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            } else {
                                Color.Transparent
                            },
                            animationSpec = tween(160),
                            label = "addTrackPickBorder"
                        )
                        Surface(
                            onClick = {
                                chosenIds = if (picked) chosenIds - track.id else chosenIds + track.id
                            },
                            shape = itemClipShape,
                            color = rowColor,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                TrackArtwork(
                                    artworkResName = track.artworkResName,
                                    artworkUrl = track.artworkUrl,
                                    contentDescription = track.title,
                                    shape = itemCoverShape,
                                    maxDecodeSizePx = 180,
                                    modifier = Modifier.size(46.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${track.artist} • ${formatDuration(track.durationMs)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Icon(
                                    imageVector = if (picked) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                    contentDescription = null,
                                    tint = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(strings.cancelBtn, maxLines = 1)
                }
                Button(
                    onClick = { onAddSelected(chosenIds.toList()) },
                    enabled = chosenIds.isNotEmpty(),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1.35f)
                        .height(48.dp)
                        .testTag("add_tracks_confirm_button")
                ) {
                    Text(
                        text = if (chosenIds.isNotEmpty()) "${strings.addBtn} (${chosenIds.size})" else strings.addBtn,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
fun TrackEditorDialog(
    track: Track,
    onCopyCoverUri: suspend (Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (title: String, artist: String, album: String, genreTag: String, artworkUrl: String?) -> Unit
) {
    val strings = rememberAppStrings()
    val scope = rememberCoroutineScope()
    var title by remember(track.id) { mutableStateOf(track.title) }
    var artist by remember(track.id) { mutableStateOf(track.artist) }
    var album by remember(track.id) { mutableStateOf(track.album) }
    var genre by remember(track.id) { mutableStateOf(track.genreTag) }
    var artworkUrl by remember(track.id) { mutableStateOf(track.artworkUrl) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val copied = onCopyCoverUri(uri)
                if (!copied.isNullOrBlank()) {
                    artworkUrl = copied
                }
            }
        }
    }

    VolnaPixelDialog(
        onDismissRequest = onDismiss,
        title = strings.editTrackTitle,
        badgeIcon = Icons.Filled.Edit,
        badgeColor = MaterialTheme.colorScheme.primaryContainer,
        badgeTint = MaterialTheme.colorScheme.primary,
        dismissButton = {
            FilledTonalButton(onClick = onDismiss, shape = CircleShape) {
                Text(strings.cancelBtn)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, artist, album, genre, artworkUrl) },
                enabled = title.isNotBlank(),
                shape = CircleShape
            ) {
                Text(strings.lyricsSaveBtn, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TrackArtwork(
                    artworkResName = track.artworkResName,
                    artworkUrl = artworkUrl,
                    contentDescription = title,
                    shape = RoundedCornerShape(16.dp),
                    maxDecodeSizePx = 180,
                    modifier = Modifier.size(72.dp)
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.editTrackPickCoverBtn, maxLines = 2)
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.editTrackTitleLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = artist,
                onValueChange = { artist = it },
                label = { Text(strings.editTrackArtistLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = album,
                onValueChange = { album = it },
                label = { Text(strings.editTrackAlbumLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = genre,
                onValueChange = { genre = it },
                label = { Text(strings.editTrackGenreLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun BatchTrackEditorDialog(
    tracks: List<Track>,
    onCopyCoverUri: suspend (Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (artist: String?, album: String?, genreTag: String?, artworkUrl: String?) -> Unit
) {
    val strings = rememberAppStrings()
    val scope = rememberCoroutineScope()
    var artist by remember { mutableStateOf("") }
    var album by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var artworkUrl by remember { mutableStateOf<String?>(null) }
    val previewTrack = tracks.firstOrNull()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val copied = onCopyCoverUri(uri)
                if (!copied.isNullOrBlank()) {
                    artworkUrl = copied
                }
            }
        }
    }

    val hasChanges = artist.isNotBlank() || album.isNotBlank() || genre.isNotBlank() || artworkUrl != null
    VolnaPixelDialog(
        onDismissRequest = onDismiss,
        title = "${strings.batchEditTagsTitle} (${tracks.size})",
        subtitle = strings.batchEditTagsSub,
        badgeIcon = Icons.Filled.Edit,
        badgeColor = MaterialTheme.colorScheme.secondaryContainer,
        badgeTint = MaterialTheme.colorScheme.onSecondaryContainer,
        dismissButton = {
            FilledTonalButton(onClick = onDismiss, shape = CircleShape) {
                Text(strings.cancelBtn)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        artist.trim().takeIf { it.isNotBlank() },
                        album.trim().takeIf { it.isNotBlank() },
                        genre.trim().takeIf { it.isNotBlank() },
                        artworkUrl
                    )
                },
                enabled = hasChanges,
                shape = CircleShape
            ) {
                Text(strings.batchEditApplyBtn, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TrackArtwork(
                    artworkResName = previewTrack?.artworkResName,
                    artworkUrl = artworkUrl ?: previewTrack?.artworkUrl,
                    contentDescription = strings.batchEditTagsTitle,
                    shape = RoundedCornerShape(16.dp),
                    maxDecodeSizePx = 180,
                    modifier = Modifier.size(64.dp)
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.editTrackPickCoverBtn, maxLines = 2)
                }
            }

            OutlinedTextField(
                value = artist,
                onValueChange = { artist = it },
                label = { Text(strings.editTrackArtistLabel) },
                placeholder = { Text(strings.batchEditKeepHint) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = album,
                onValueChange = { album = it },
                label = { Text(strings.editTrackAlbumLabel) },
                placeholder = { Text(strings.batchEditKeepHint) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = genre,
                onValueChange = { genre = it },
                label = { Text(strings.editTrackGenreLabel) },
                placeholder = { Text(strings.batchEditKeepHint) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeningInsightsSheet(
    allTracks: List<Track>,
    totalListeningMs: Long,
    wrappedYear: Int = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
    onOpenWrapped: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val strings = rememberAppStrings()
    val totalPlays = remember(allTracks) { allTracks.sumOf { it.playCount } }
    val losslessCount = remember(allTracks) {
        allTracks.count { it.audioFormat.uppercase() in setOf("FLAC", "WAV", "ALAC", "OPUS") || it.sampleRateHz >= 48000 }
    }
    val losslessPct = if (allTracks.isNotEmpty()) ((losslessCount * 100f) / allTracks.size).toInt() else 0

    val topArtists = remember(allTracks) {
        allTracks.groupBy { it.artist.ifBlank { "Unknown" } }
            .map { (artist, items) -> artist to (items.sumOf { it.playCount } + items.size) }
            .sortedByDescending { it.second }
            .take(5)
    }
    val maxArtistScore = (topArtists.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    val formatBreakdown = remember(allTracks) {
        allTracks.groupingBy { it.audioFormat.uppercase().ifBlank { "AUDIO" } }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(6)
    }

    val timeStr = remember(totalListeningMs, strings.isEnglish) {
        val totalMin = (totalListeningMs / 60_000L).toInt()
        val hrs = totalMin / 60
        val mins = totalMin % 60
        if (hrs > 0) {
            if (strings.isEnglish) "${hrs}h ${mins}m" else "${hrs}ч ${mins}м"
        } else {
            "$totalMin ${strings.minUnitShort}"
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(strings.statsInsightsTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(strings.statsOverviewSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (onOpenWrapped != null) {
                com.example.ui.components.PixelGroupedNavRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "${strings.wrappedBannerTitle} $wrappedYear",
                    subtitle = strings.wrappedBannerSubtitle,
                    badgeColor = MaterialTheme.colorScheme.primary,
                    iconTint = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    trailingBadge = strings.wrappedOpenBtn,
                    onClick = {
                        onDismiss()
                        onOpenWrapped()
                    }
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatHighlightBox(
                    label = strings.accountStatsTime,
                    value = timeStr,
                    shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                    modifier = Modifier.weight(1f)
                )
                StatHighlightBox(
                    label = strings.accountStatsPlays,
                    value = totalPlays.toString(),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f)
                )
                StatHighlightBox(
                    label = strings.statsLosslessShare,
                    value = "$losslessPct%",
                    shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            if (topArtists.isNotEmpty()) {
                com.example.ui.components.PixelSectionHeader(strings.statsTopArtists)
                com.example.ui.components.PixelGroupCard(shape = RoundedCornerShape(20.dp)) {
                    topArtists.forEach { (artist, score) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(artist, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text("$score", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            LinearProgressIndicator(
                                progress = { (score.toFloat() / maxArtistScore).coerceIn(0.08f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }

            if (formatBreakdown.isNotEmpty()) {
                com.example.ui.components.PixelSectionHeader(strings.statsFormatsBreakdown)
                val topFormats = formatBreakdown.take(4)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    topFormats.forEachIndexed { idx, (fmt, count) ->
                        val fmtShape = when {
                            topFormats.size <= 1 -> RoundedCornerShape(20.dp)
                            idx == 0 -> RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 6.dp, bottomEnd = 6.dp)
                            idx == topFormats.lastIndex -> RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp)
                            else -> RoundedCornerShape(6.dp)
                        }
                        Surface(
                            shape = fmtShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                            ) {
                                Text(fmt, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("$count", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatHighlightBox(
    label: String,
    value: String,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(18.dp),
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksBottomSheet(
    track: Track,
    bookmarks: List<TrackBookmark>,
    positionMs: Long = 0L,
    progressFlow: StateFlow<PlaybackProgress> = remember {
        MutableStateFlow(PlaybackProgress(positionMs, 0L))
    },
    onDismiss: () -> Unit,
    onAddBookmark: (String?) -> Unit,
    onSeekToBookmark: (Long) -> Unit,
    onDeleteBookmark: (String) -> Unit
) {
    val strings = rememberAppStrings()
    val trackBookmarks = remember(bookmarks, track.id) {
        bookmarks.filter { it.trackId == track.id }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(strings.bookmarksTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }

            BookmarkInputRow(
                progressFlow = progressFlow,
                onAddBookmark = onAddBookmark
            )

            if (trackBookmarks.isEmpty()) {
                Text(
                    text = strings.bookmarkEmptyHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.height(240.dp)
                ) {
                    items(
                        count = trackBookmarks.size,
                        key = { idx -> trackBookmarks[idx].id },
                        contentType = { "bookmark_item" }
                    ) { idx ->
                        val bm = trackBookmarks[idx]
                        Surface(
                            onClick = {
                                onSeekToBookmark(bm.positionMs)
                                onDismiss()
                            },
                            shape = com.example.ui.components.pixelGroupShape(idx, trackBookmarks.size),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = formatDuration(bm.positionMs),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = bm.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = strings.deleteTrackMenu)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun BookmarkInputRow(
    progressFlow: StateFlow<PlaybackProgress>,
    onAddBookmark: (String?) -> Unit
) {
    val strings = rememberAppStrings()
    val prog by progressFlow.collectAsStateWithLifecycle()
    var customNote by remember { mutableStateOf("") }
    val formattedPos = formatDuration(prog.positionMs)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = customNote,
            onValueChange = { customNote = it },
            placeholder = { Text("${strings.bookmarkLabelPrefix} $formattedPos") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = {
                onAddBookmark(customNote.takeIf { it.isNotBlank() })
                customNote = ""
            }
        ) {
            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(formattedPos)
        }
    }
}
