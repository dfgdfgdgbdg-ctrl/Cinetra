package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LiveChannelModel
import com.example.data.model.MediaItemModel
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.CinetraLiveChannelCard
import com.example.ui.components.CinetraPosterCard
import com.example.ui.components.CinetraSectionHeader
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DeviceFormFactor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    allMedia: List<MediaItemModel>,
    allChannels: List<LiveChannelModel>,
    watchlistIds: Set<String>,
    favoriteChannelIds: Set<String>,
    formFactor: DeviceFormFactor,
    onOpenDetails: (MediaItemModel) -> Unit,
    onToggleWatchlist: (MediaItemModel) -> Unit,
    onPlayChannel: (LiveChannelModel) -> Unit,
    onToggleFavoriteChannel: (LiveChannelModel) -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    var query by remember { mutableStateOf("") }

    val suggestions = remember(language) {
        listOf(
            allMedia.firstOrNull()?.title?.get(language) ?: "Orbital",
            allMedia.getOrNull(2)?.title?.get(language) ?: "Sintel",
            strings.genreSciFi,
            strings.genreAction,
            "News",
            "Sports"
        ).distinct()
    }

    val trimmed = query.trim()
    val matchedMedia = remember(trimmed, allMedia, language) {
        if (trimmed.isEmpty()) emptyList()
        else allMedia.filter { item ->
            item.title.get(language).contains(trimmed, ignoreCase = true) ||
                item.title.en.contains(trimmed, ignoreCase = true) ||
                item.description.get(language).contains(trimmed, ignoreCase = true) ||
                item.genres.any { it.localizedLabel(strings).contains(trimmed, ignoreCase = true) }
        }
    }

    val matchedChannels = remember(trimmed, allChannels, language) {
        if (trimmed.isEmpty()) emptyList()
        else allChannels.filter { channel ->
            channel.name.contains(trimmed, ignoreCase = true) ||
                channel.category.localizedLabel(strings).contains(trimmed, ignoreCase = true) ||
                channel.epgSchedule.any { it.title.get(language).contains(trimmed, ignoreCase = true) }
        }
    }

    val columns = when (formFactor) {
        DeviceFormFactor.TV -> 5
        DeviceFormFactor.TABLET -> 4
        DeviceFormFactor.PHONE -> 2
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("search_screen")
    ) {
        // Modern Search Bar
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(
                    text = strings.searchPlaceholder,
                    color = TextSecondary,
                    maxLines = 1
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = strings.navSearch,
                    tint = CrimsonPrimary
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { query = "" },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clear_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.clearSearch,
                            tint = TextPrimary
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CrimsonPrimary,
                unfocusedBorderColor = SubtleBorder,
                focusedContainerColor = CharcoalSurface,
                unfocusedContainerColor = CharcoalSurface,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .testTag("search_input")
        )

        if (trimmed.isEmpty()) {
            // Suggestions + Discovery Prompt
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = CinemaGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.suggestedSearches,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { chipText ->
                        AssistChip(
                            onClick = { query = chipText },
                            label = { Text(chipText, color = TextPrimary) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = CharcoalElevated
                            ),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.testTag("suggestion_chip_$chipText")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_cinema_1796405209295),
                            contentDescription = null,
                            modifier = Modifier
                                .size(170.dp)
                                .clip(RoundedCornerShape(22.dp))
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = strings.searchEmptyPromptTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.searchEmptyPromptDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else if (matchedMedia.isEmpty() && matchedChannels.isEmpty()) {
            // Empty Search State
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .testTag("search_no_results"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_cinema_1796405209295),
                        contentDescription = null,
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(22.dp))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = strings.searchNoResultsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.searchNoResultsDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (matchedChannels.isNotEmpty()) {
                    item {
                        CinetraSectionHeader(title = "${strings.liveChannelsSection} (${matchedChannels.size})")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(matchedChannels, key = { it.id }) { channel ->
                                CinetraLiveChannelCard(
                                    channel = channel,
                                    isFavorite = channel.id in favoriteChannelIds,
                                    cardWidth = 250.dp,
                                    onPlay = { onPlayChannel(channel) },
                                    onToggleFavorite = { onToggleFavoriteChannel(channel) }
                                )
                            }
                        }
                    }
                }

                if (matchedMedia.isNotEmpty()) {
                    item {
                        CinetraSectionHeader(title = "${strings.moviesAndSeriesSection} (${matchedMedia.size})")
                    }
                    item {
                        val rows = matchedMedia.chunked(columns)
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { item ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            CinetraPosterCard(
                                                item = item,
                                                cardWidth = null,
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
                }
            }
        }
    }
}
