package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PlaybackUiState
import com.example.data.model.Playlist
import com.example.data.model.Track
import com.example.ui.components.BlurredArtworkBackdrop
import com.example.ui.components.ExpressiveShapeIconButton
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.TrackArtwork
import com.example.ui.components.TrackListRow
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.formatDuration
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.rememberArtworkPalette
import kotlinx.coroutines.launch

@Composable
fun PlaylistDetailScreen(
    playlist: Playlist?,
    playlistTracks: List<Track>,
    allCatalogTracks: List<Track>,
    playbackState: PlaybackUiState,
    blurEnabled: Boolean,
    blurRadiusDp: Float,
    adaptivePaletteEnabled: Boolean,
    onBack: () -> Unit,
    onPlayAll: (List<Track>, Boolean) -> Unit,
    onDownloadAll: (String) -> Unit,
    onUpdatePlaylistDetails: (String, String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onAddTracksToPlaylist: (String, List<String>) -> Unit,
    onReorderTracks: (String, List<String>) -> Unit,
    onRemoveTrackFromPlaylist: (String, String) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onLikeTrack: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onOpenTrackActions: (Track) -> Unit,
    onBatchLike: (List<String>) -> Unit,
    onBatchAddToQueue: (List<Track>) -> Unit,
    modifier: Modifier = Modifier,
    onBatchEditTags: (List<Track>) -> Unit = {}
) {
    val strings = rememberAppStrings()
    val bottomOverlayPadding = LocalBottomOverlayPadding.current +
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    BackHandler { onBack() }

    if (playlist == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = strings.emptyPlaylistsTitle, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = onBack) { Text(strings.closeBtn) }
            }
        }
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }
    var showAddTracksDialog by remember { mutableStateOf(false) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<String>()) }

    val filteredTracks = remember(playlistTracks, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) playlistTracks
        else playlistTracks.filter {
            it.title.lowercase().contains(q) ||
                it.artist.lowercase().contains(q) ||
                it.album.lowercase().contains(q)
        }
    }

    val totalDurationMs = remember(playlistTracks) { playlistTracks.sumOf { it.durationMs } }
    val palette = rememberArtworkPalette(
        artworkResName = playlist.artworkResName,
        artworkUrl = playlist.artworkUrl,
        enabled = adaptivePaletteEnabled,
        fallbackAccent = MaterialTheme.colorScheme.primary,
        fallbackTopTint = MaterialTheme.colorScheme.primaryContainer,
        fallbackBottomTint = MaterialTheme.colorScheme.background
    )

    val isEditable = !playlist.isSpotifySynced
    val roundedArtwork = remember { RoundedCornerShape(24.dp) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("playlist_detail_fullscreen")
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = bottomOverlayPadding + 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            // Hero Header Card (Full-width edge-to-edge)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    palette.surfaceTopTint.copy(alpha = 0.72f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                ) {
                    BlurredArtworkBackdrop(
                        artworkResName = playlist.artworkResName,
                        artworkUrl = playlist.artworkUrl,
                        blurEnabled = blurEnabled,
                        blurRadiusDp = blurRadiusDp,
                        scrimAlphaTop = 0.55f,
                        scrimAlphaBottom = 0.98f,
                        modifier = Modifier.matchParentSize()
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        // Top Nav Bar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ExpressiveShapeIconButton(
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.closeBtn,
                                restPolygon = ExpressivePolygons.SoftCircle,
                                activePolygon = ExpressivePolygons.Squircle,
                                onClick = onBack,
                                size = 46.dp,
                                modifier = Modifier.testTag("playlist_back_button")
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (playlistTracks.isNotEmpty()) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            selectionMode = !selectionMode
                                            if (!selectionMode) selectedIds = emptySet()
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = if (selectionMode) Icons.Filled.Close else Icons.Filled.Checklist,
                                            contentDescription = strings.batchSelectMode
                                        )
                                    }
                                }
                                if (isEditable) {
                                    FilledTonalIconButton(
                                        onClick = { showEditDialog = true },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = strings.playlistEditBtn
                                        )
                                    }
                                }
                                if (playlist.id.startsWith("pl_user_")) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            onDeletePlaylist(playlist.id)
                                            onBack()
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = strings.deletePlaylist,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        TrackArtwork(
                            artworkResName = playlist.artworkResName,
                            artworkUrl = playlist.artworkUrl,
                            contentDescription = playlist.name,
                            shape = roundedArtwork,
                            modifier = Modifier.size(152.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = playlist.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (playlist.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = playlist.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = "${playlistTracks.size} ${strings.tracksCountSuffix} • ${formatDuration(totalDurationMs)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Play / Shuffle / Add / Download Action Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { onPlayAll(playlistTracks, false) },
                                enabled = playlistTracks.isNotEmpty(),
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.listenBtn, maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = { onPlayAll(playlistTracks, true) },
                                enabled = playlistTracks.isNotEmpty(),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Filled.Shuffle, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.actionMix, maxLines = 1)
                            }
                            if (isEditable) {
                                val addInteraction = remember { MutableInteractionSource() }
                                val scope = rememberCoroutineScope()
                                val addAngle = remember { Animatable(0f) }
                                FilledTonalIconButton(
                                    onClick = {
                                        scope.launch {
                                            addAngle.animateTo(
                                                targetValue = addAngle.value + 90f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMediumLow
                                                )
                                            )
                                        }
                                        showAddTracksDialog = true
                                    },
                                    interactionSource = addInteraction,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .expressivePressBounce(addInteraction, pressedScale = 1.07f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("playlist_add_tracks_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = strings.playlistAddTracksBtn,
                                        modifier = Modifier.graphicsLayer { rotationZ = addAngle.value }
                                    )
                                }
                            }
                            FilledTonalIconButton(
                                onClick = { onDownloadAll(playlist.id) },
                                enabled = playlistTracks.isNotEmpty(),
                                modifier = Modifier
                                    .size(48.dp)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDownload,
                                    contentDescription = strings.downloadPlaylistCd
                                )
                            }
                        }
                    }
                }
            }

            // Inline Search Filter inside Playlist
            if (playlistTracks.isNotEmpty()) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.playlistSearchHint) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = strings.searchClear)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }

            // Multi-select Batch Bar
            item {
                AnimatedVisibility(visible = selectionMode && selectedIds.isNotEmpty()) {
                    val chosen = remember(playlistTracks, selectedIds) {
                        playlistTracks.filter { it.id in selectedIds }
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${chosen.size} ${strings.selectedCountSuffix}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = {
                                    onBatchLike(chosen.map { it.id })
                                    selectionMode = false
                                    selectedIds = emptySet()
                                }) {
                                    Icon(Icons.Filled.Favorite, contentDescription = strings.batchLike)
                                }
                                IconButton(onClick = {
                                    onBatchAddToQueue(chosen)
                                    selectionMode = false
                                    selectedIds = emptySet()
                                }) {
                                    Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = strings.batchQueue)
                                }
                                IconButton(onClick = {
                                    onBatchEditTags(chosen)
                                    selectionMode = false
                                    selectedIds = emptySet()
                                }) {
                                    Icon(Icons.Filled.Edit, contentDescription = strings.batchEditTagsTitle)
                                }
                                if (isEditable) {
                                    IconButton(onClick = {
                                        chosen.forEach { onRemoveTrackFromPlaylist(playlist.id, it.id) }
                                        selectionMode = false
                                        selectedIds = emptySet()
                                    }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = strings.batchDelete)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (filteredTracks.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LibraryMusic,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = strings.playlistEmptyHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isEditable) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(onClick = { showAddTracksDialog = true }) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.playlistAddTracksBtn)
                                }
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(filteredTracks, key = { _, t -> t.id }) { idx, track ->
                    val isCurrent = playbackState.currentTrack?.id == track.id
                    Column(modifier = Modifier.widthIn(max = 640.dp)) {
                        TrackListRow(
                            track = track,
                            isCurrent = isCurrent,
                            isPlaying = isCurrent && playbackState.isPlaying,
                            onPlayClick = { onPlayTrack(track, filteredTracks) },
                            onLikeClick = { onLikeTrack(track) },
                            onDownloadClick = { onDownloadTrack(track) },
                            onOpenActions = { onOpenTrackActions(track) },
                            extraMenuActionLabel = if (isEditable) strings.removeFromPlaylistMenu else null,
                            onExtraMenuAction = { onRemoveTrackFromPlaylist(playlist.id, track.id) },
                            selectionMode = selectionMode,
                            isSelected = track.id in selectedIds,
                            onToggleSelect = {
                                selectionMode = true
                                selectedIds = if (track.id in selectedIds) {
                                    selectedIds - track.id
                                } else {
                                    selectedIds + track.id
                                }
                                if (selectedIds.isEmpty()) selectionMode = false
                            },
                            modifier = Modifier.animateItem()
                        )
                        // Reorder controls when not searching & editable
                        if (isEditable && searchQuery.isBlank() && !selectionMode && filteredTracks.size > 1) {
                            Row(
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 22.dp, bottom = 2.dp)
                            ) {
                                if (idx > 0) {
                                    Surface(
                                        onClick = {
                                            val reordered = playlistTracks.map { it.id }.toMutableList()
                                            val tmp = reordered[idx]
                                            reordered[idx] = reordered[idx - 1]
                                            reordered[idx - 1] = tmp
                                            onReorderTracks(playlist.id, reordered)
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.ArrowUpward, contentDescription = strings.moveUpCd, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                if (idx < filteredTracks.lastIndex) {
                                    Surface(
                                        onClick = {
                                            val reordered = playlistTracks.map { it.id }.toMutableList()
                                            val tmp = reordered[idx]
                                            reordered[idx] = reordered[idx + 1]
                                            reordered[idx + 1] = tmp
                                            onReorderTracks(playlist.id, reordered)
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.ArrowDownward, contentDescription = strings.moveDownCd, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var editName by remember { mutableStateOf(playlist.name) }
        var editDesc by remember { mutableStateOf(playlist.description) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(strings.playlistEditTitle, style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text(strings.playlistNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        label = { Text(strings.playlistDescLabel) },
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePlaylistDetails(playlist.id, editName, editDesc)
                        showEditDialog = false
                    },
                    enabled = editName.isNotBlank()
                ) { Text(strings.lyricsSaveBtn) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text(strings.cancelBtn) }
            }
        )
    }

    if (showAddTracksDialog) {
        AddTracksToPlaylistDialog(
            allTracks = allCatalogTracks,
            existingIds = playlistTracks.map { it.id }.toSet(),
            onDismiss = { showAddTracksDialog = false },
            onAddSelected = { ids ->
                onAddTracksToPlaylist(playlist.id, ids)
                showAddTracksDialog = false
            }
        )
    }
}
