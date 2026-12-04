package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.GenreKey
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.data.model.SortOption
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.CinetraPosterCard
import com.example.ui.components.CinetraSectionHeader
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DeviceFormFactor

@Composable
fun CatalogGridScreen(
    mediaType: MediaType,
    items: List<MediaItemModel>,
    watchlistIds: Set<String>,
    formFactor: DeviceFormFactor,
    onOpenDetails: (MediaItemModel) -> Unit,
    onPlayMedia: (MediaItemModel) -> Unit,
    onToggleWatchlist: (MediaItemModel) -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    var selectedGenre by remember { mutableStateOf<GenreKey?>(null) }
    var sortOption by remember { mutableStateOf(SortOption.POPULAR) }
    var showSortMenu by remember { mutableStateOf(false) }

    val featured = remember(items) { items.firstOrNull { it.isFeatured } ?: items.first() }
    val highlightRow = remember(items, mediaType) {
        if (mediaType == MediaType.MOVIE) {
            items.filter { it.isTrending }.ifEmpty { items }
        } else {
            items.filter { it.isPopular }.ifEmpty { items }
        }
    }

    val availableGenres = remember(items) {
        items.flatMap { it.genres }.distinct()
    }

    val filteredAndSorted = remember(items, selectedGenre, sortOption, language) {
        val base = if (selectedGenre == null) items else items.filter { selectedGenre in it.genres }
        when (sortOption) {
            SortOption.POPULAR -> base.sortedByDescending { it.isPopular || it.isTrending }
            SortOption.LATEST -> base.sortedByDescending { it.releaseYear }
            SortOption.RATING -> base.sortedByDescending { it.rating }
            SortOption.TITLE_AZ -> base.sortedBy { it.title.get(language) }
        }
    }

    val columns = when (formFactor) {
        DeviceFormFactor.TV -> 5
        DeviceFormFactor.TABLET -> 4
        DeviceFormFactor.PHONE -> 2
    }

    val screenTitle = if (mediaType == MediaType.MOVIE) strings.navMovies else strings.navSeries
    val featuredTitle = if (mediaType == MediaType.MOVIE) strings.featuredMovies else strings.featuredSeries
    val highlightTitle = if (mediaType == MediaType.MOVIE) strings.trendingMovies else strings.popularSeries
    val latestTitle = if (mediaType == MediaType.MOVIE) strings.latestReleases else strings.latestSeries

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag(if (mediaType == MediaType.MOVIE) "movies_screen" else "series_screen"),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Header + Sort Button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = screenTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Box {
                    OutlinedButton(
                        onClick = { showSortMenu = true },
                        modifier = Modifier.testTag("sort_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = null,
                            tint = CrimsonPrimary
                        )
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text(sortOption.localizedLabel(strings), color = TextPrimary)
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        containerColor = CharcoalElevated
                    ) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.localizedLabel(strings),
                                        color = if (option == sortOption) CrimsonPrimary else TextPrimary
                                    )
                                },
                                onClick = {
                                    sortOption = option
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Featured Banner
        item {
            CinetraSectionHeader(title = featuredTitle)
            FeaturedHeroBanner(
                item = featured,
                isInWatchlist = featured.id in watchlistIds,
                formFactor = formFactor,
                onPlay = { onPlayMedia(featured) },
                onDetails = { onOpenDetails(featured) },
                onToggleWatchlist = { onToggleWatchlist(featured) },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }

        // Trending / Popular Horizontal Strip
        item {
            Spacer(modifier = Modifier.height(14.dp))
            CinetraSectionHeader(title = highlightTitle)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(highlightRow, key = { "hl_${it.id}" }) { item ->
                    CinetraPosterCard(
                        item = item,
                        cardWidth = if (formFactor == DeviceFormFactor.TV) 180.dp else 148.dp,
                        subtitleOverride = if (item.type == MediaType.SERIES) {
                            "${item.seasons.size} ${strings.seasonsCount}"
                        } else null,
                        isInWatchlist = item.id in watchlistIds,
                        onToggleWatchlist = { onToggleWatchlist(item) },
                        onClick = { onOpenDetails(item) }
                    )
                }
            }
        }

        // Genre Filter Chips + Grid Header
        item {
            Spacer(modifier = Modifier.height(16.dp))
            CinetraSectionHeader(title = latestTitle)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedGenre == null,
                        onClick = { selectedGenre = null },
                        label = { Text(strings.allGenres) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonPrimary,
                            selectedLabelColor = TextPrimary,
                            containerColor = CharcoalSurface,
                            labelColor = TextSecondary
                        )
                    )
                }
                items(availableGenres) { genre ->
                    FilterChip(
                        selected = selectedGenre == genre,
                        onClick = { selectedGenre = genre },
                        label = { Text(genre.localizedLabel(strings)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonPrimary,
                            selectedLabelColor = TextPrimary,
                            containerColor = CharcoalSurface,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        // Responsive Poster Grid rows inside LazyColumn
        val gridRows = filteredAndSorted.chunked(columns)
        items(gridRows) { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { item ->
                    Box(modifier = Modifier.weight(1f)) {
                        CinetraPosterCard(
                            item = item,
                            cardWidth = null,
                            subtitleOverride = if (item.type == MediaType.SERIES) {
                                "${item.seasons.size} ${strings.seasonsCount}"
                            } else null,
                            isInWatchlist = item.id in watchlistIds,
                            onToggleWatchlist = { onToggleWatchlist(item) },
                            onClick = { onOpenDetails(item) }
                        )
                    }
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
