package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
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
    blurEnabled: Boolean = true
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

    LazyColumn(
        modifier = modifier.fillMaxSize(),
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
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                            alpha = if (blurEnabled) 0.84f else 1f
                        ),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                            alpha = if (blurEnabled) 0.72f else 1f
                        ),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )
            }
        }

        // Quick Audio Format Filter Chips (FLAC, WAV, MP3, OGG, OPUS)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(formatQuickFilters) { fmt ->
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
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    items(recentSearches) { item ->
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
                val rows = genres.chunked(2)
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    rows.forEach { pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            pair.forEach { genre ->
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
                                    title = localizedTitle,
                                    accentIndex = genre.accentIndex,
                                    onClick = { onQueryChange(genre.query) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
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

        if (results.isEmpty() && query.isNotBlank()) {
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
                            text = "${strings.searchNothingTitle} «$query»",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (authState.isConnected) strings.searchNothingConnected else strings.searchNothingOffline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(results, key = { it.id }) { track ->
                val isCurrent = playbackState.currentTrack?.id == track.id
                TrackListRow(
                    track = track,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && playbackState.isPlaying,
                    onPlayClick = { onPlayTrack(track, results) },
                    onLikeClick = { onLikeTrack(track) },
                    onDownloadClick = { onDownloadTrack(track) },
                    onOpenActions = { onOpenTrackActions(track) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
private fun GenreExpressiveCard(
    title: String,
    accentIndex: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val (bg, fg, polygon) = when (accentIndex % 4) {
        0 -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            ExpressivePolygons.Cookie8
        )
        1 -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            ExpressivePolygons.Clover4
        )
        2 -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            ExpressivePolygons.SoftBurst10
        )
        else -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHighest,
            MaterialTheme.colorScheme.primary,
            ExpressivePolygons.RoundedHexagon
        )
    }
    val emblemShape = remember(polygon) { PolygonShape(polygon) }

    Box(
        modifier = modifier
            .height(92.dp)
            .expressivePressBounce(interactionSource, pressedScale = 1.04f)
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 18.dp, y = 18.dp)
                .rotate(18f)
                .clip(emblemShape)
                .background(fg.copy(alpha = 0.16f))
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.align(Alignment.TopStart)
        )
    }
}
