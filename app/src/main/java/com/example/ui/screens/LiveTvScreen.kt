package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.EpgProgramModel
import com.example.data.model.LiveCategoryKey
import com.example.data.model.LiveChannelModel
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.CinetraAsyncImage
import com.example.ui.components.CinetraLiveChannelCard
import com.example.ui.components.LiveBadgePill
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DeviceFormFactor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class LiveTvLayoutMode {
    GRID,
    LIST,
    EPG
}

private enum class LiveCategoryTab {
    ALL,
    FAVORITES
}

@Composable
fun LiveTvScreen(
    channels: List<LiveChannelModel>,
    favoriteChannelIds: Set<String>,
    formFactor: DeviceFormFactor,
    onPlayChannel: (LiveChannelModel) -> Unit,
    onToggleFavorite: (LiveChannelModel) -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedSpecialTab by remember { mutableStateOf<LiveCategoryTab?>(LiveCategoryTab.ALL) }
    var selectedCategory by remember { mutableStateOf<LiveCategoryKey?>(null) }
    var layoutMode by remember {
        mutableStateOf(if (formFactor == DeviceFormFactor.TV) LiveTvLayoutMode.EPG else LiveTvLayoutMode.GRID)
    }

    val filteredChannels = remember(
        channels,
        favoriteChannelIds,
        searchQuery,
        selectedSpecialTab,
        selectedCategory,
        language
    ) {
        channels.filter { channel ->
            val matchesCategory = when {
                selectedSpecialTab == LiveCategoryTab.FAVORITES -> channel.id in favoriteChannelIds
                selectedCategory != null -> channel.category == selectedCategory
                else -> true
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                channel.name.contains(q, ignoreCase = true) ||
                channel.epgSchedule.any { it.title.get(language).contains(q, ignoreCase = true) }
            matchesCategory && matchesQuery
        }
    }

    val gridColumns = when (formFactor) {
        DeviceFormFactor.TV -> 3
        DeviceFormFactor.TABLET -> 2
        DeviceFormFactor.PHONE -> 1
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("live_tv_screen")
    ) {
        // Header & Layout Mode Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.navLiveTv,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                LiveBadgePill(label = strings.liveBadge)
            }

            SingleChoiceSegmentedButtonRow {
                val modes = listOf(
                    Triple(LiveTvLayoutMode.GRID, Icons.Rounded.GridView, strings.viewGrid),
                    Triple(LiveTvLayoutMode.LIST, Icons.AutoMirrored.Rounded.ViewList, strings.viewList),
                    Triple(LiveTvLayoutMode.EPG, Icons.Rounded.CalendarMonth, strings.viewEpg)
                )
                modes.forEachIndexed { index, (mode, icon, label) ->
                    SegmentedButton(
                        selected = layoutMode == mode,
                        onClick = { layoutMode = mode },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = CrimsonPrimary,
                            activeContentColor = TextPrimary,
                            inactiveContainerColor = CharcoalSurface,
                            inactiveContentColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("live_mode_${mode.name}")
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Channel Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(strings.searchChannelsPlaceholder, color = TextSecondary) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = CrimsonPrimary)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.clearSearch, tint = TextPrimary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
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
                .padding(horizontal = 20.dp)
                .testTag("live_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category Chips (All, Favorites, News, Sports, Cinema, Doc, Music, Kids)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val selected = selectedSpecialTab == LiveCategoryTab.ALL && selectedCategory == null
                FilterChip(
                    selected = selected,
                    onClick = {
                        selectedSpecialTab = LiveCategoryTab.ALL
                        selectedCategory = null
                    },
                    label = { Text(strings.allCategories) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonPrimary,
                        selectedLabelColor = TextPrimary,
                        containerColor = CharcoalSurface,
                        labelColor = TextSecondary
                    )
                )
            }
            item {
                val selected = selectedSpecialTab == LiveCategoryTab.FAVORITES
                FilterChip(
                    selected = selected,
                    onClick = {
                        selectedSpecialTab = LiveCategoryTab.FAVORITES
                        selectedCategory = null
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(strings.favoritesCategory) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonPrimary,
                        selectedLabelColor = TextPrimary,
                        containerColor = CharcoalSurface,
                        labelColor = TextSecondary
                    )
                )
            }
            items(LiveCategoryKey.entries) { cat ->
                val selected = selectedCategory == cat
                FilterChip(
                    selected = selected,
                    onClick = {
                        selectedSpecialTab = null
                        selectedCategory = cat
                    },
                    label = { Text(cat.localizedLabel(strings)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonPrimary,
                        selectedLabelColor = TextPrimary,
                        containerColor = CharcoalSurface,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredChannels.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (selectedSpecialTab == LiveCategoryTab.FAVORITES) {
                        strings.noFavoriteChannels
                    } else {
                        strings.noChannelsFound
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
        } else {
            when (layoutMode) {
                LiveTvLayoutMode.GRID -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridColumns),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredChannels, key = { it.id }) { channel ->
                            CinetraLiveChannelCard(
                                channel = channel,
                                isFavorite = channel.id in favoriteChannelIds,
                                cardWidth = null,
                                onPlay = { onPlayChannel(channel) },
                                onToggleFavorite = { onToggleFavorite(channel) }
                            )
                        }
                    }
                }

                LiveTvLayoutMode.LIST -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredChannels, key = { it.id }) { channel ->
                            LiveChannelListRow(
                                channel = channel,
                                isFavorite = channel.id in favoriteChannelIds,
                                onPlay = { onPlayChannel(channel) },
                                onToggleFavorite = { onToggleFavorite(channel) }
                            )
                        }
                    }
                }

                LiveTvLayoutMode.EPG -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text(
                                text = strings.epgScheduleTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = CinemaGold
                            )
                        }
                        items(filteredChannels, key = { it.id }) { channel ->
                            EpgChannelRow(
                                channel = channel,
                                isFavorite = channel.id in favoriteChannelIds,
                                onPlay = { onPlayChannel(channel) },
                                onToggleFavorite = { onToggleFavorite(channel) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveChannelListRow(
    channel: LiveChannelModel,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    val currentProgram = channel.epgSchedule.firstOrNull()
    val nextProgram = channel.epgSchedule.getOrNull(1)
    var focused by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onPlay),
        shape = RoundedCornerShape(16.dp),
        color = CharcoalSurface,
        border = BorderStroke(if (focused) 2.dp else 1.dp, if (focused) CrimsonPrimary else SubtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(channel.accentColorHex)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = channel.logoInitials,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${channel.number} • ${channel.name}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = channel.resolutionBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = LiveEmerald
                    )
                }
                Text(
                    text = "${strings.nowPlaying}: ${currentProgram?.title?.get(language).orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (nextProgram != null) {
                    Text(
                        text = "${strings.upNext}: ${nextProgram.title.get(language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = strings.favoritesCategory,
                    tint = if (isFavorite) CrimsonPrimary else TextSecondary
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CrimsonPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = strings.watchNow, tint = TextPrimary)
            }
        }
    }
}

@Composable
private fun EpgChannelRow(
    channel: LiveChannelModel,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    val nowMs = remember { System.currentTimeMillis() }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onPlay)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(channel.accentColorHex)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = channel.logoInitials,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(
                            text = "${channel.number} • ${channel.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "${channel.category.localizedLabel(strings)} • ${channel.resolutionBadge}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = strings.favoritesCategory,
                            tint = if (isFavorite) CrimsonPrimary else TextSecondary
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onPlay),
                        color = CrimsonPrimary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                            Text(strings.watchNow, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }
                }
            }

            // Horizontal EPG Time Blocks
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(channel.epgSchedule.indices.toList()) { idx ->
                    val program = channel.epgSchedule[idx]
                    val isNow = idx == 0
                    EpgSlotCard(
                        program = program,
                        isNowPlaying = isNow,
                        baseTimeMs = nowMs,
                        accentColor = Color(channel.accentColorHex),
                        onClick = onPlay
                    )
                }
            }
        }
    }
}

@Composable
private fun EpgSlotCard(
    program: EpgProgramModel,
    isNowPlaying: Boolean,
    baseTimeMs: Long,
    accentColor: Color,
    onClick: () -> Unit
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    val formatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val startMs = baseTimeMs + program.startHourOffsetMinutes * 60_000L
    val endMs = startMs + program.durationMinutes * 60_000L
    val timeWindow = "${formatter.format(Date(startMs))} – ${formatter.format(Date(endMs))}"

    Surface(
        modifier = Modifier
            .width(230.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (isNowPlaying) CharcoalElevated else ObsidianBg,
        border = BorderStroke(1.dp, if (isNowPlaying) accentColor else SubtleBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = timeWindow,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isNowPlaying) accentColor else TextMuted
                )
                if (isNowPlaying) {
                    Text(
                        text = strings.nowPlaying,
                        style = MaterialTheme.typography.labelSmall,
                        color = LiveEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = program.title.get(language),
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = program.description.get(language),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (isNowPlaying) {
                LinearProgressIndicator(
                    progress = { 0.42f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = accentColor,
                    trackColor = SubtleBorder
                )
            }
        }
    }
}
