package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.graphics.shapes.Morph
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.data.model.FolderGroup
import com.example.data.model.LibrarySortMode
import com.example.data.model.PlaybackUiState
import com.example.data.model.Playlist
import com.example.data.model.SpotifyAuthState
import com.example.data.model.Track
import com.example.ui.components.ExpressiveFilterGroup
import com.example.ui.components.ExpressiveShapeIconButton
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.TrackArtwork
import com.example.ui.components.TrackListRow
import com.example.ui.components.VolnaConfirmDialog
import com.example.ui.components.VolnaPixelDialog
import com.example.ui.components.expressivePressBounce
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.MorphPathBuffer
import com.example.ui.theme.PolygonShape
import kotlinx.coroutines.launch

enum class LibraryTabMode {
    PLAYLISTS,
    ALL_TRACKS,
    ALBUMS,
    ARTISTS,
    FOLDERS,
    LIKED,
    DOWNLOADED
}

@Composable
fun LibraryScreen(
    playlists: List<Playlist>,
    allTracks: List<Track>,
    likedTracks: List<Track>,
    downloadedTracks: List<Track>,
    albums: List<AlbumGroup>,
    artists: List<ArtistGroup>,
    folders: List<FolderGroup>,
    sortMode: LibrarySortMode,
    authState: SpotifyAuthState,
    isSyncingSpotify: Boolean,
    playbackState: PlaybackUiState,
    requestedTab: LibraryTabMode?,
    onConsumedRequestedTab: () -> Unit,
    onSelectSortMode: (LibrarySortMode) -> Unit,
    onImportAudioClick: () -> Unit,
    onImportFolderClick: () -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    onOpenAlbum: (AlbumGroup) -> Unit,
    onOpenArtist: (ArtistGroup) -> Unit,
    onOpenFolder: (FolderGroup) -> Unit,
    onOpenAccountMenu: () -> Unit,
    onOpenSettings: () -> Unit,
    onSyncSpotify: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onLikeTrack: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onOpenTrackActions: (Track) -> Unit,
    onBatchLike: (List<String>) -> Unit,
    onBatchAddToQueue: (List<Track>) -> Unit,
    onBatchAddToPlaylist: (List<Track>) -> Unit,
    onBatchDeleteTracks: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    onBatchEditTags: (List<Track>) -> Unit = {},
    onAddToQueueNext: (Track) -> Unit = {},
    libraryGridFolders: Boolean = false,
    backGestureNavigatesFolders: Boolean = true,
    smoothCornersEnabled: Boolean = true,
    showScrollbar: Boolean = true
) {
    val strings = rememberAppStrings()
    val bottomOverlayPadding = LocalBottomOverlayPadding.current
    val playlistsListState = rememberLazyListState()
    val albumsListState = rememberLazyListState()
    val artistsListState = rememberLazyListState()
    val foldersListState = rememberLazyListState()
    val allTracksListState = rememberLazyListState()
    val likedListState = rememberLazyListState()
    val downloadedListState = rememberLazyListState()
    var selectedTab by remember { mutableStateOf(LibraryTabMode.PLAYLISTS) }
    val activeListState = when (selectedTab) {
        LibraryTabMode.PLAYLISTS -> playlistsListState
        LibraryTabMode.ALBUMS -> albumsListState
        LibraryTabMode.ARTISTS -> artistsListState
        LibraryTabMode.FOLDERS -> foldersListState
        LibraryTabMode.ALL_TRACKS -> allTracksListState
        LibraryTabMode.LIKED -> likedListState
        LibraryTabMode.DOWNLOADED -> downloadedListState
    }
    val isScrolledDown by remember(selectedTab) {
        derivedStateOf {
            activeListState.firstVisibleItemIndex > 0 || activeListState.firstVisibleItemScrollOffset > 48
        }
    }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showBatchDeleteConfirm by remember { mutableStateOf(false) }
    var playlistPendingDelete by remember { mutableStateOf<Playlist?>(null) }
    var inlineFilter by remember { mutableStateOf("") }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedTrackIds by remember { mutableStateOf(emptySet<String>()) }

    BackHandler(enabled = backGestureNavigatesFolders && selectedTab != LibraryTabMode.PLAYLISTS) {
        selectedTab = LibraryTabMode.PLAYLISTS
    }

    LaunchedEffect(requestedTab) {
        if (requestedTab != null) {
            selectedTab = requestedTab
            onConsumedRequestedTab()
        }
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab != LibraryTabMode.ALL_TRACKS &&
            selectedTab != LibraryTabMode.LIKED &&
            selectedTab != LibraryTabMode.DOWNLOADED
        ) {
            selectionMode = false
            selectedTrackIds = emptySet()
        }
    }

    val tabOptions = remember(strings) {
        listOf(
            LibraryTabMode.PLAYLISTS to strings.tabPlaylists,
            LibraryTabMode.ALL_TRACKS to strings.tabTracks,
            LibraryTabMode.ALBUMS to strings.tabAlbums,
            LibraryTabMode.ARTISTS to strings.tabArtists,
            LibraryTabMode.FOLDERS to strings.tabFolders,
            LibraryTabMode.LIKED to strings.tabLiked,
            LibraryTabMode.DOWNLOADED to strings.tabDownloaded
        )
    }

    val sortOptions = remember(strings) {
        listOf(
            LibrarySortMode.DATE_ADDED to strings.sortDateAdded,
            LibrarySortMode.TITLE to strings.sortTitle,
            LibrarySortMode.ARTIST to strings.sortArtist,
            LibrarySortMode.DURATION to strings.sortDuration,
            LibrarySortMode.MOST_PLAYED to strings.sortMostPlayed,
            LibrarySortMode.FORMAT_HIRES to strings.sortHiRes
        )
    }

    val queryLower = inlineFilter.trim().lowercase()
    val filteredPlaylists = remember(playlists, queryLower) {
        if (queryLower.isBlank()) playlists
        else playlists.filter {
            it.name.lowercase().contains(queryLower) || it.description.lowercase().contains(queryLower)
        }
    }
    val filteredAllTracks = remember(allTracks, queryLower) {
        if (queryLower.isBlank()) allTracks
        else allTracks.filter {
            it.title.lowercase().contains(queryLower) ||
                it.artist.lowercase().contains(queryLower) ||
                it.album.lowercase().contains(queryLower)
        }
    }
    val filteredLikedTracks = remember(likedTracks, queryLower) {
        if (queryLower.isBlank()) likedTracks
        else likedTracks.filter {
            it.title.lowercase().contains(queryLower) || it.artist.lowercase().contains(queryLower)
        }
    }
    val filteredDownloadedTracks = remember(downloadedTracks, queryLower) {
        if (queryLower.isBlank()) downloadedTracks
        else downloadedTracks.filter {
            it.title.lowercase().contains(queryLower) || it.artist.lowercase().contains(queryLower)
        }
    }
    val filteredAlbums = remember(albums, queryLower) {
        if (queryLower.isBlank()) albums
        else albums.filter {
            it.title.lowercase().contains(queryLower) || it.artist.lowercase().contains(queryLower)
        }
    }
    val filteredArtists = remember(artists, queryLower) {
        if (queryLower.isBlank()) artists
        else artists.filter { it.name.lowercase().contains(queryLower) }
    }
    val filteredFolders = remember(folders, queryLower) {
        if (queryLower.isBlank()) folders
        else folders.filter { it.name.lowercase().contains(queryLower) }
    }

    val isTrackTab = selectedTab == LibraryTabMode.ALL_TRACKS ||
        selectedTab == LibraryTabMode.LIKED ||
        selectedTab == LibraryTabMode.DOWNLOADED

    val currentTrackList = when (selectedTab) {
        LibraryTabMode.ALL_TRACKS -> filteredAllTracks
        LibraryTabMode.LIKED -> filteredLikedTracks
        LibraryTabMode.DOWNLOADED -> filteredDownloadedTracks
        else -> emptyList()
    }

    val cardCorner = if (smoothCornersEnabled) 20.dp else 11.dp
    val playlistRowShape = remember { RoundedCornerShape(20.dp) }
    val folderCardShape = remember(cardCorner) { RoundedCornerShape(cardCorner) }
    val folderSquircleShape = remember { PolygonShape(ExpressivePolygons.Squircle) }
    val roundedCoverShape = remember(smoothCornersEnabled) {
        RoundedCornerShape(if (smoothCornersEnabled) 16.dp else 10.dp)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val folderGridColumns = if (maxWidth >= 680.dp) 3 else 2
        val folderRows = remember(filteredFolders, folderGridColumns, libraryGridFolders) {
            if (libraryGridFolders) filteredFolders.chunked(folderGridColumns) else emptyList()
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Header & Collapsible 2x2 Action Cards
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.libraryTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isTrackTab && currentTrackList.isNotEmpty()) {
                            ExpressiveShapeIconButton(
                                icon = if (selectionMode) Icons.Filled.Close else Icons.Filled.Checklist,
                                contentDescription = strings.batchSelectMode,
                                checked = selectionMode,
                                restPolygon = ExpressivePolygons.SoftCircle,
                                activePolygon = ExpressivePolygons.Cookie8,
                                size = 48.dp,
                                onClick = {
                                    selectionMode = !selectionMode
                                    if (!selectionMode) selectedTrackIds = emptySet()
                                }
                            )
                        }
                        ExpressiveShapeIconButton(
                            icon = Icons.Filled.Settings,
                            contentDescription = strings.settingsTitle,
                            restPolygon = ExpressivePolygons.SoftCircle,
                            activePolygon = ExpressivePolygons.Squircle,
                            size = 48.dp,
                            onClick = onOpenSettings
                        )
                    }
                }

                AnimatedVisibility(
                    visible = !isScrolledDown,
                    enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LibraryActionCard(
                                label = strings.actionFiles,
                                icon = Icons.Filled.FolderOpen,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                onClick = onImportAudioClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("import_audio_button")
                            )
                            LibraryActionCard(
                                label = strings.actionFolder,
                                icon = Icons.Filled.CreateNewFolder,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.primary,
                                onClick = onImportFolderClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("import_folder_button")
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LibraryActionCard(
                                label = strings.newPlaylist,
                                icon = Icons.Filled.Add,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                badgeShape = remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 10f) },
                                spinIconOnClick = true,
                                onClick = { showCreateDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("create_playlist_button")
                            )
                            LibraryActionCard(
                                label = if (authState.isConnected) {
                                    if (isSyncingSpotify) strings.menuSpotifySyncing else "Spotify Sync"
                                } else "Spotify",
                                icon = Icons.Filled.CloudSync,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                badgeShape = remember { PolygonShape(ExpressivePolygons.Clover4, rotationDegrees = 14f) },
                                onClick = {
                                    if (authState.isConnected) onSyncSpotify() else onOpenAccountMenu()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("spotify_connect_button")
                            )
                        }
                    }
                }
            }

            // 7 Category Tabs
            ExpressiveFilterGroup(
                options = tabOptions,
                selected = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Inline Library Filter
            OutlinedTextField(
                value = inlineFilter,
                onValueChange = { inlineFilter = it },
                placeholder = { Text(strings.filterLibraryHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (inlineFilter.isNotEmpty()) {
                        IconButton(onClick = { inlineFilter = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = strings.searchClear)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            )

            // Sort Chips for Track Tabs
            AnimatedVisibility(visible = isTrackTab) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    item {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = strings.sortLabel,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    items(
                        items = sortOptions,
                        key = { it.first.name },
                        contentType = { "sort_chip" }
                    ) { (mode, label) ->
                        FilterChip(
                            selected = sortMode == mode,
                            onClick = { onSelectSortMode(mode) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            // Multi-Select Batch Action Bar
            AnimatedVisibility(visible = selectionMode && selectedTrackIds.isNotEmpty()) {
                val chosenTracks = remember(currentTrackList, selectedTrackIds) {
                    currentTrackList.filter { it.id in selectedTrackIds }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${chosenTracks.size} ${strings.selectedCountSuffix}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(onClick = {
                                onBatchLike(chosenTracks.map { it.id })
                                selectionMode = false
                                selectedTrackIds = emptySet()
                            }) {
                                Icon(Icons.Filled.Favorite, contentDescription = strings.batchLike)
                            }
                            IconButton(onClick = {
                                onBatchAddToQueue(chosenTracks)
                                selectionMode = false
                                selectedTrackIds = emptySet()
                            }) {
                                Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = strings.batchQueue)
                            }
                            IconButton(onClick = {
                                onBatchAddToPlaylist(chosenTracks)
                                selectionMode = false
                                selectedTrackIds = emptySet()
                            }) {
                                Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = strings.addToPlaylistMenu)
                            }
                            IconButton(
                                onClick = {
                                    onBatchEditTags(chosenTracks)
                                    selectionMode = false
                                    selectedTrackIds = emptySet()
                                },
                                modifier = Modifier.testTag("library_batch_edit_button")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = strings.batchEditTagsTitle)
                            }
                            IconButton(onClick = { showBatchDeleteConfirm = true }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = strings.batchDelete)
                            }
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    (slideInHorizontally(tween(175, easing = FastOutSlowInEasing)) {
                        if (forward) it / 5 else -it / 5
                    } + fadeIn(tween(150))) togetherWith
                        (slideOutHorizontally(tween(140, easing = FastOutSlowInEasing)) {
                            if (forward) -it / 6 else it / 6
                        } + fadeOut(tween(120)))
                },
                label = "libraryTabContent",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { currentTab ->
                val tabListState = when (currentTab) {
                    LibraryTabMode.PLAYLISTS -> playlistsListState
                    LibraryTabMode.ALBUMS -> albumsListState
                    LibraryTabMode.ARTISTS -> artistsListState
                    LibraryTabMode.FOLDERS -> foldersListState
                    LibraryTabMode.ALL_TRACKS -> allTracksListState
                    LibraryTabMode.LIKED -> likedListState
                    LibraryTabMode.DOWNLOADED -> downloadedListState
                }
                LazyColumn(
                    state = tabListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = bottomOverlayPadding + 12.dp)
                ) {
                    when (currentTab) {
                        LibraryTabMode.PLAYLISTS -> {
                            if (filteredPlaylists.isEmpty()) {
                                item {
                                    EmptyLibraryNotice(
                                        title = strings.emptyPlaylistsTitle,
                                        subtitle = strings.emptyPlaylistsSubtitle
                                    )
                                }
                            } else {
                                itemsIndexed(
                                    items = filteredPlaylists,
                                    key = { _, it -> it.id },
                                    contentType = { _, _ -> "playlist_row" }
                                ) { idx, playlist ->
                                    val interactionSource = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = { onOpenPlaylist(playlist) },
                                        interactionSource = interactionSource,
                                        shape = com.example.ui.components.pixelGroupShape(idx, filteredPlaylists.size),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 1.5.dp)
                                            .expressivePressBounce(interactionSource, pressedScale = 1.015f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(10.dp)
                                        ) {
                                            TrackArtwork(
                                                artworkResName = playlist.artworkResName,
                                                artworkUrl = playlist.artworkUrl,
                                                contentDescription = playlist.name,
                                                shape = roundedCoverShape,
                                                maxDecodeSizePx = 180,
                                                modifier = Modifier.size(64.dp)
                                            )
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = playlist.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${playlist.trackCount} ${strings.tracksCountSuffix} • ${if (playlist.isSpotifySynced) "Spotify" else strings.playlistLocal}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                            if (playlist.id.startsWith("pl_user_")) {
                                                IconButton(
                                                    onClick = { playlistPendingDelete = playlist },
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.DeleteOutline,
                                                        contentDescription = strings.deletePlaylist,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        LibraryTabMode.ALBUMS -> {
                            if (filteredAlbums.isEmpty()) {
                                item(contentType = "empty_notice") {
                                    EmptyLibraryNotice(
                                        title = strings.emptyTracksTitle,
                                        subtitle = strings.emptyTracksSubtitle
                                    )
                                }
                            } else {
                                itemsIndexed(
                                    items = filteredAlbums,
                                    key = { _, it -> "${it.title}_${it.artist}" },
                                    contentType = { _, _ -> "collection_row" }
                                ) { idx, album ->
                                    CollectionGroupRow(
                                        title = album.title,
                                        subtitle = "${album.artist} • ${album.tracks.size} ${strings.tracksCountSuffix}",
                                        artworkResName = album.artworkResName,
                                        artworkUrl = album.artworkUrl,
                                        fallbackIcon = Icons.Filled.Album,
                                        shape = com.example.ui.components.pixelGroupShape(idx, filteredAlbums.size),
                                        onClick = { onOpenAlbum(album) }
                                    )
                                }
                            }
                        }

                        LibraryTabMode.ARTISTS -> {
                            if (filteredArtists.isEmpty()) {
                                item(contentType = "empty_notice") {
                                    EmptyLibraryNotice(
                                        title = strings.emptyTracksTitle,
                                        subtitle = strings.emptyTracksSubtitle
                                    )
                                }
                            } else {
                                itemsIndexed(
                                    items = filteredArtists,
                                    key = { _, it -> it.name },
                                    contentType = { _, _ -> "collection_row" }
                                ) { idx, artist ->
                                    CollectionGroupRow(
                                        title = artist.name,
                                        subtitle = "${artist.tracks.size} ${strings.tracksCountSuffix}",
                                        artworkResName = artist.artworkResName,
                                        artworkUrl = artist.artworkUrl,
                                        fallbackIcon = Icons.Filled.Person,
                                        shape = com.example.ui.components.pixelGroupShape(idx, filteredArtists.size),
                                        onClick = { onOpenArtist(artist) }
                                    )
                                }
                            }
                        }

                        LibraryTabMode.FOLDERS -> {
                            if (filteredFolders.isEmpty()) {
                                item(contentType = "empty_notice") {
                                    EmptyLibraryNotice(
                                        title = strings.emptyTracksTitle,
                                        subtitle = strings.emptyTracksSubtitle
                                    )
                                }
                            } else if (libraryGridFolders) {
                                items(
                                    items = folderRows,
                                    key = { row -> row.joinToString("_") { it.name } },
                                    contentType = { "folder_grid_row" }
                                ) { rowFolders ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 5.dp)
                                    ) {
                                        rowFolders.forEach { folder ->
                                            val interactionSource = remember { MutableInteractionSource() }
                                            Surface(
                                                onClick = { onOpenFolder(folder) },
                                                interactionSource = interactionSource,
                                                shape = folderCardShape,
                                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                                contentColor = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.Start,
                                                    modifier = Modifier.padding(14.dp)
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .size(46.dp)
                                                            .clip(folderSquircleShape)
                                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Folder,
                                                            contentDescription = folder.name,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(24.dp)
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Text(
                                                        text = folder.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${folder.tracks.size} ${strings.tracksCountSuffix}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        repeat(folderGridColumns - rowFolders.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(
                                    items = filteredFolders,
                                    key = { _, it -> it.name },
                                    contentType = { _, _ -> "folder_row" }
                                ) { idx, folder ->
                                    val interactionSource = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = { onOpenFolder(folder) },
                                        interactionSource = interactionSource,
                                        shape = com.example.ui.components.pixelGroupShape(idx, filteredFolders.size),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 1.5.dp)
                                            .expressivePressBounce(interactionSource, pressedScale = 1.015f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .clip(folderSquircleShape)
                                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Folder,
                                                    contentDescription = folder.name,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = folder.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${folder.tracks.size} ${strings.tracksCountSuffix}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        LibraryTabMode.ALL_TRACKS -> {
                            if (filteredAllTracks.isEmpty()) {
                                item(contentType = "empty_notice") {
                                    EmptyLibraryNotice(
                                        title = strings.emptyTracksTitle,
                                        subtitle = strings.emptyTracksSubtitle
                                    )
                                }
                            } else {
                                itemsIndexed(
                                    items = filteredAllTracks,
                                    key = { _, it -> it.id },
                                    contentType = { _, _ -> "track_row" }
                                ) { idx, track ->
                                    val isCurrent = playbackState.currentTrack?.id == track.id
                                    TrackListRow(
                                        track = track,
                                        isCurrent = isCurrent,
                                        isPlaying = isCurrent && playbackState.isPlaying,
                                        shape = com.example.ui.components.pixelGroupShape(idx, filteredAllTracks.size),
                                        onPlayClick = { onPlayTrack(track, filteredAllTracks) },
                                        onLikeClick = { onLikeTrack(track) },
                                        onDownloadClick = { onDownloadTrack(track) },
                                        onOpenActions = { onOpenTrackActions(track) },
                                        onAddToQueueNextClick = { onAddToQueueNext(track) },
                                        selectionMode = selectionMode,
                                        isSelected = track.id in selectedTrackIds,
                                        onToggleSelect = {
                                            selectionMode = true
                                            selectedTrackIds = if (track.id in selectedTrackIds) {
                                                selectedTrackIds - track.id
                                            } else {
                                                selectedTrackIds + track.id
                                            }
                                            if (selectedTrackIds.isEmpty()) selectionMode = false
                                        },
                                        modifier = Modifier.animateItem()
                                    )
                                }
                            }
                        }

                        LibraryTabMode.LIKED -> {
                            if (filteredLikedTracks.isEmpty()) {
                                item(contentType = "empty_notice") {
                                    EmptyLibraryNotice(
                                        title = strings.emptyLikedTitle,
                                        subtitle = strings.emptyLikedSubtitle
                                    )
                                }
                            } else {
                                itemsIndexed(
                                    items = filteredLikedTracks,
                                    key = { _, it -> it.id },
                                    contentType = { _, _ -> "track_row" }
                                ) { idx, track ->
                                    val isCurrent = playbackState.currentTrack?.id == track.id
                                    TrackListRow(
                                        track = track,
                                        isCurrent = isCurrent,
                                        isPlaying = isCurrent && playbackState.isPlaying,
                                        shape = com.example.ui.components.pixelGroupShape(idx, filteredLikedTracks.size),
                                        onPlayClick = { onPlayTrack(track, filteredLikedTracks) },
                                        onLikeClick = { onLikeTrack(track) },
                                        onDownloadClick = { onDownloadTrack(track) },
                                        onOpenActions = { onOpenTrackActions(track) },
                                        onAddToQueueNextClick = { onAddToQueueNext(track) },
                                        selectionMode = selectionMode,
                                        isSelected = track.id in selectedTrackIds,
                                        onToggleSelect = {
                                            selectionMode = true
                                            selectedTrackIds = if (track.id in selectedTrackIds) {
                                                selectedTrackIds - track.id
                                            } else {
                                                selectedTrackIds + track.id
                                            }
                                            if (selectedTrackIds.isEmpty()) selectionMode = false
                                        },
                                        modifier = Modifier.animateItem()
                                    )
                                }
                            }
                        }

                        LibraryTabMode.DOWNLOADED -> {
                            if (filteredDownloadedTracks.isEmpty()) {
                                item(contentType = "empty_notice") {
                                    EmptyLibraryNotice(
                                        title = strings.emptyDownloadedTitle,
                                        subtitle = strings.emptyDownloadedSubtitle
                                    )
                                }
                            } else {
                                itemsIndexed(
                                    items = filteredDownloadedTracks,
                                    key = { _, it -> it.id },
                                    contentType = { _, _ -> "track_row" }
                                ) { idx, track ->
                                    val isCurrent = playbackState.currentTrack?.id == track.id
                                    TrackListRow(
                                        track = track,
                                        isCurrent = isCurrent,
                                        isPlaying = isCurrent && playbackState.isPlaying,
                                        shape = com.example.ui.components.pixelGroupShape(idx, filteredDownloadedTracks.size),
                                        onPlayClick = { onPlayTrack(track, filteredDownloadedTracks) },
                                        onLikeClick = { onLikeTrack(track) },
                                        onDownloadClick = { onDownloadTrack(track) },
                                        onOpenActions = { onOpenTrackActions(track) },
                                        onAddToQueueNextClick = { onAddToQueueNext(track) },
                                        selectionMode = selectionMode,
                                        isSelected = track.id in selectedTrackIds,
                                        onToggleSelect = {
                                            selectionMode = true
                                            selectedTrackIds = if (track.id in selectedTrackIds) {
                                                selectedTrackIds - track.id
                                            } else {
                                                selectedTrackIds + track.id
                                            }
                                            if (selectedTrackIds.isEmpty()) selectionMode = false
                                        },
                                        modifier = Modifier.animateItem()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val showScrollTrack by remember(showScrollbar, selectedTab) {
            derivedStateOf { showScrollbar && (activeListState.canScrollForward || activeListState.canScrollBackward) }
        }
        val scrollFraction by remember(selectedTab) {
            derivedStateOf {
                val totalItems = activeListState.layoutInfo.totalItemsCount.coerceAtLeast(1)
                (activeListState.firstVisibleItemIndex.toFloat() / totalItems.toFloat()).coerceIn(0f, 1f)
            }
        }
        if (showScrollTrack) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 4.dp, top = 120.dp, bottom = bottomOverlayPadding + 16.dp)
                    .width(4.dp)
                    .fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset { IntOffset(0, (scrollFraction * 220f).dp.roundToPx()) }
                        .width(4.dp)
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.42f))
                )
            }
        }
    }

    if (showCreateDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, desc ->
                onCreatePlaylist(name, desc)
                showCreateDialog = false
            }
        )
    }

    if (showBatchDeleteConfirm && selectedTrackIds.isNotEmpty()) {
        val count = selectedTrackIds.size
        VolnaConfirmDialog(
            title = "${strings.deleteBatchConfirmTitle} ($count)",
            message = strings.deleteBatchConfirmMsg,
            confirmLabel = strings.confirmDeleteBtn,
            cancelLabel = strings.cancelBtn,
            isDestructive = true,
            onConfirm = {
                onBatchDeleteTracks(selectedTrackIds.toList())
                showBatchDeleteConfirm = false
                selectionMode = false
                selectedTrackIds = emptySet()
            },
            onDismiss = { showBatchDeleteConfirm = false }
        )
    }

    playlistPendingDelete?.let { pl ->
        VolnaConfirmDialog(
            title = strings.deletePlaylistConfirmTitle,
            message = "${pl.name}\n\n${strings.deletePlaylistConfirmMsg}",
            confirmLabel = strings.confirmDeleteBtn,
            cancelLabel = strings.cancelBtn,
            isDestructive = true,
            onConfirm = {
                onDeletePlaylist(pl.id)
                playlistPendingDelete = null
            },
            onDismiss = { playlistPendingDelete = null }
        )
    }
}

@Composable
private fun LibraryActionCard(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeShape: Shape = RoundedCornerShape(12.dp),
    spinIconOnClick: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val iconRotation = remember { Animatable(0f) }
    val resolvedShape = badgeShape
    val isPressed by interactionSource.collectIsPressedAsState()
    val badgeMorph = remember { Morph(ExpressivePolygons.Squircle, ExpressivePolygons.Cookie8) }
    val badgePathBuffer = remember { MorphPathBuffer() }
    val badgeMorphProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.40f, stiffness = Spring.StiffnessMediumLow),
        label = "libActionBadgeMorph"
    )
    val badgeColor = contentColor.copy(alpha = 0.14f)

    Surface(
        onClick = {
            if (spinIconOnClick) {
                scope.launch {
                    iconRotation.animateTo(
                        targetValue = iconRotation.value + 90f,
                        animationSpec = spring(
                            dampingRatio = 0.42f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
            }
            onClick()
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .height(60.dp)
            .expressivePressBounce(interactionSource, pressedScale = 1.06f)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .then(
                        if (badgeShape == RoundedCornerShape(12.dp)) {
                            Modifier.drawBehind {
                                val path = badgePathBuffer.build(
                                    morph = badgeMorph,
                                    progress = badgeMorphProgress,
                                    width = size.width,
                                    height = size.height
                                )
                                drawPath(path = path, color = badgeColor)
                            }
                        } else {
                            Modifier
                                .clip(resolvedShape)
                                .background(badgeColor)
                        }
                    )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = iconRotation.value }
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CollectionGroupRow(
    title: String,
    subtitle: String,
    artworkResName: String?,
    artworkUrl: String?,
    fallbackIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 1.5.dp)
            .expressivePressBounce(interactionSource, pressedScale = 1.015f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(10.dp)
        ) {
            if (!artworkUrl.isNullOrBlank() || !artworkResName.isNullOrBlank()) {
                TrackArtwork(
                    artworkResName = artworkResName,
                    artworkUrl = artworkUrl,
                    contentDescription = title,
                    shape = RoundedCornerShape(16.dp),
                    maxDecodeSizePx = 180,
                    modifier = Modifier.size(58.dp)
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(remember { PolygonShape(ExpressivePolygons.Squircle) })
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EmptyLibraryNotice(title: String, subtitle: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 10f) })
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(
                    imageVector = Icons.Filled.LibraryMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    val strings = rememberAppStrings()
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    VolnaPixelDialog(
        onDismissRequest = onDismiss,
        title = strings.newPlaylist,
        badgeIcon = Icons.AutoMirrored.Filled.PlaylistAdd,
        badgeColor = MaterialTheme.colorScheme.primaryContainer,
        badgeTint = MaterialTheme.colorScheme.primary,
        dismissButton = {
            FilledTonalButton(onClick = onDismiss, shape = CircleShape) {
                Text(strings.cancelBtn)
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name, description) },
                enabled = name.isNotBlank(),
                shape = CircleShape
            ) {
                Text(strings.createBtn, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(strings.playlistNameLabel) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text(strings.playlistDescLabel) },
            maxLines = 2,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistSheet(
    tracksToAdd: List<Track>,
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (Playlist) -> Unit
) {
    val strings = rememberAppStrings()
    val headerLabel = if (tracksToAdd.size == 1) {
        "${strings.addToPlaylistTitle}: «${tracksToAdd.first().title}»"
    } else {
        "${strings.addToPlaylistTitle} (${tracksToAdd.size})"
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = headerLabel,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(12.dp))
            playlists.filter { !it.isSpotifySynced }.forEach { playlist ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectPlaylist(playlist) }
                        .padding(vertical = 10.dp, horizontal = 8.dp)
                ) {
                    TrackArtwork(
                        artworkResName = playlist.artworkResName,
                        artworkUrl = playlist.artworkUrl,
                        contentDescription = playlist.name,
                        shape = RoundedCornerShape(12.dp),
                        maxDecodeSizePx = 180,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = playlist.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${playlist.trackCount} ${strings.tracksCountSuffix}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
