package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.model.GenreCategory
import com.example.data.model.LibraryFilter
import com.example.data.model.PlaybackUiState
import com.example.data.model.SpotifyAuthState
import com.example.data.model.Track
import com.example.ui.components.ExpressiveFilterGroup
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.TrackListRow
import com.example.ui.components.expressivePressBounce
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.PolygonShape

@Composable
fun SearchScreen(
    query: String,
    selectedFilter: LibraryFilter,
    results: List<Track>,
    recentSearches: List<String>,
    genres: List<GenreCategory>,
    isSearchingSpotify: Boolean,
    authState: SpotifyAuthState,
    playbackState: PlaybackUiState,
    onQueryChange: (String) -> Unit,
    onSelectFilter: (LibraryFilter) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onLikeTrack: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onOpenTrackActions: (Track) -> Unit,
    modifier: Modifier = Modifier,
    blurEnabled: Boolean = true,
    onAddToQueueNext: (Track) -> Unit = {},
    onSearchSubmit: (String) -> Unit = {}
) {
    val strings = rememberAppStrings()
    val focusManager = LocalFocusManager.current
    val bottomOverlayPadding = LocalBottomOverlayPadding.current
    val formatQuickFilters = remember { listOf("FLAC", "WAV", "MP3", "OGG", "OPUS") }
    val filterOptions = remember(strings) {
        listOf(
            LibraryFilter.ALL to strings.filterAll,
            LibraryFilter.OFFLINE to strings.filterOffline,
            LibraryFilter.LOCAL to strings.filterLocal,
            LibraryFilter.SPOTIFY to strings.filterSpotify
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val genreColumns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 540.dp -> 3
            else -> 2
        }
        val trackColumns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 540.dp -> 2
            else -> 1
        }
        val gridCardShape = remember { RoundedCornerShape(18.dp) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomOverlayPadding + 12.dp)
        ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                Text(
                    text = strings.navSearch,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text(strings.searchHint) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Clear, contentDescription = strings.searchClear)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.14f)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        onSearchSubmit(query)
                        focusManager.clearFocus()
                    }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )
            }
        }

        // Quick Audio Format Filter Chips (FLAC, WAV, MP3, OGG, OPUS)
        item(contentType = "format_chips_row") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(
                    items = formatQuickFilters,
                    key = { it },
                    contentType = { "format_chip" }
                ) { fmt ->
                    val isSelected = query.equals(fmt, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onQueryChange(if (isSelected) "" else fmt) },
                        label = { Text(fmt, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
        }

        if (query.isBlank() && recentSearches.isNotEmpty()) {
            item(contentType = "recent_searches_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    items(
                        items = recentSearches,
                        key = { it },
                        contentType = { "recent_chip" }
                    ) { item ->
                        AssistChip(
                            onClick = { onQueryChange(item) },
                            label = { Text(item) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }
        }

        item {
            ExpressiveFilterGroup(
                options = filterOptions,
                selected = selectedFilter,
                onSelect = onSelectFilter,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        item {
            AnimatedVisibility(visible = isSearchingSpotify, enter = fadeIn(), exit = fadeOut()) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        if (query.isBlank()) {
            item {
                Text(
                    text = strings.searchGenres,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            item {
                val rows = genres.chunked(genreColumns)
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    rows.forEach { rowGenres ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowGenres.forEach { genre ->
                                val localizedTitle = if (strings.isEnglish) {
                                    when (genre.id) {
                                        "g_ambient" -> "Ambient"
                                        "g_lofi" -> "Lo-Fi & Chill"
                                        "g_synth" -> "Synthwave"
                                        "g_acoustic" -> "Acoustic"
                                        "g_electro" -> "Electronic"
                                        "g_flac" -> "FLAC & Lossless"
                                        else -> genre.title
                                    }
                                } else genre.title

                                GenreExpressiveCard(
                                    genreId = genre.id,
                                    title = localizedTitle,
                                    accentIndex = genre.accentIndex,
                                    onClick = { onQueryChange(genre.query) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(genreColumns - rowGenres.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = if (authState.isConnected) strings.searchLocalReady else strings.searchCollection,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        } else {
            item {
                Text(
                    text = "${strings.searchFoundPrefix} ${results.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }

        if (results.isEmpty() && (query.isNotBlank() || selectedFilter != LibraryFilter.ALL)) {
            item {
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
                        Text(
                            text = if (query.isNotBlank()) "${strings.searchNothingTitle} «$query»" else strings.emptyCategoryTitle,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (authState.isConnected) strings.searchNothingConnected else strings.searchNothingOffline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (selectedFilter != LibraryFilter.ALL) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { onSelectFilter(LibraryFilter.ALL) },
                                shape = CircleShape,
                                modifier = Modifier.testTag("search_reset_filter_button")
                            ) {
                                Text(strings.filterResetBtn)
                            }
                        }
                    }
                }
            }
        } else if (trackColumns == 1) {
            itemsIndexed(
                items = results,
                key = { _, it -> it.id },
                contentType = { _, _ -> "track_row" }
            ) { idx, track ->
                val isCurrent = playbackState.currentTrack?.id == track.id
                TrackListRow(
                    track = track,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && playbackState.isPlaying,
                    shape = com.example.ui.components.pixelGroupShape(idx, results.size),
                    onPlayClick = { onPlayTrack(track, results) },
                    onLikeClick = { onLikeTrack(track) },
                    onDownloadClick = { onDownloadTrack(track) },
                    onOpenActions = { onOpenTrackActions(track) },
                    onAddToQueueNextClick = { onAddToQueueNext(track) },
                    modifier = Modifier.animateItem()
                )
            }
        } else {
            val chunkedResults = results.chunked(trackColumns)
            items(
                items = chunkedResults,
                key = { row -> row.joinToString("_") { it.id } },
                contentType = { "track_grid_row" }
            ) { rowTracks ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    rowTracks.forEach { track ->
                        val isCurrent = playbackState.currentTrack?.id == track.id
                        TrackListRow(
                            track = track,
                            isCurrent = isCurrent,
                            isPlaying = isCurrent && playbackState.isPlaying,
                            shape = gridCardShape,
                            outerPadding = PaddingValues(0.dp),
                            onPlayClick = { onPlayTrack(track, results) },
                            onLikeClick = { onLikeTrack(track) },
                            onDownloadClick = { onDownloadTrack(track) },
                            onOpenActions = { onOpenTrackActions(track) },
                            onAddToQueueNextClick = { onAddToQueueNext(track) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(trackColumns - rowTracks.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun GenreExpressiveCard(
    genreId: String,
    title: String,
    accentIndex: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val (bg, fg, polygon) = when (accentIndex % 6) {
        0 -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            ExpressivePolygons.Cookie8
        )
        1 -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            ExpressivePolygons.Clover6
        )
        2 -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            ExpressivePolygons.Star8
        )
        3 -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHighest,
            MaterialTheme.colorScheme.primary,
            ExpressivePolygons.Scallop10
        )
        4 -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            ExpressivePolygons.PillStar
        )
        else -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            ExpressivePolygons.Diamond8
        )
    }
    val genreIcon = when (genreId) {
        "g_ambient" -> Icons.Filled.Waves
        "g_lofi" -> Icons.Filled.Headphones
        "g_synth" -> Icons.Filled.GraphicEq
        "g_acoustic" -> Icons.Filled.MusicNote
        "g_electro" -> Icons.Filled.Bolt
        "g_flac" -> Icons.Filled.HighQuality
        else -> Icons.Filled.MusicNote
    }
    val emblemShape = remember(polygon) { PolygonShape(polygon) }
    val cardShape = remember { RoundedCornerShape(22.dp) }
    val inf = rememberInfiniteTransition(label = "genreEmblem_$genreId")
    val slowSpin by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000 + (accentIndex % 3) * 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "genreSpin_$genreId"
    )

    Box(
        modifier = modifier
            .height(92.dp)
            .expressivePressBounce(interactionSource, pressedScale = 1.04f)
            .clip(cardShape)
            .background(bg)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(62.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 12.dp, y = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = slowSpin }
                    .clip(emblemShape)
                    .background(fg.copy(alpha = 0.17f))
            )
            Icon(
                imageVector = genreIcon,
                contentDescription = null,
                tint = fg.copy(alpha = 0.88f),
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(end = 36.dp)
        )
    }
}
