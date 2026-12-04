package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.EpisodeModel
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.CinetraAsyncImage
import com.example.ui.components.CinetraPosterCard
import com.example.ui.components.CinetraSectionHeader
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DeviceFormFactor
import com.example.util.formatDurationMinutes

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsScreen(
    item: MediaItemModel,
    relatedItems: List<MediaItemModel>,
    isInWatchlist: Boolean,
    watchlistIds: Set<String>,
    watchHistoryForItem: List<WatchHistoryEntity>,
    formFactor: DeviceFormFactor,
    onBack: () -> Unit,
    onPlay: (String?) -> Unit,
    onToggleWatchlist: () -> Unit,
    onOpenRelated: (MediaItemModel) -> Unit,
    onToggleRelatedWatchlist: (MediaItemModel) -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    var selectedSeasonNumber by remember(item.id) {
        mutableIntStateOf(item.seasons.firstOrNull()?.seasonNumber ?: 1)
    }

    val latestHistory = watchHistoryForItem.maxByOrNull { it.watchedAtEpochMs }
    val hasResume = latestHistory != null && latestHistory.positionMs > 5_000L

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("details_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Large Cinematic Backdrop Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (formFactor == DeviceFormFactor.PHONE) 300.dp else 380.dp)
            ) {
                CinetraAsyncImage(
                    url = item.backdropUrl,
                    contentDescription = item.title.get(language),
                    useLocalHeroFallback = item.useLocalHeroDrawable,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.85f),
                                    ObsidianBg
                                )
                            )
                        )
                )

                // Back Button
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(14.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.65f))
                        .testTag("details_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.closeAction,
                        tint = TextPrimary
                    )
                }
            }
        }

        // Poster + Title + Metadata
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SubtleBorder),
                    color = CharcoalSurface,
                    modifier = Modifier
                        .width(if (formFactor == DeviceFormFactor.PHONE) 114.dp else 148.dp)
                        .aspectRatio(0.72f)
                ) {
                    CinetraAsyncImage(
                        url = item.posterUrl,
                        contentDescription = item.title.get(language),
                        useLocalHeroFallback = item.useLocalHeroDrawable,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.title.get(language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CharcoalElevated)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = CinemaGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = item.rating.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = item.releaseYear.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        Text(
                            text = "•",
                            color = TextMuted
                        )
                        Text(
                            text = if (item.type == MediaType.SERIES) {
                                "${item.seasons.size} ${strings.seasonsCount}"
                            } else {
                                formatDurationMinutes(item.durationMinutes, strings.minutesShort)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item.genres.forEach { genre ->
                            AssistChip(
                                onClick = {},
                                label = {
                                    Text(
                                        text = genre.localizedLabel(strings),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(containerColor = CharcoalElevated),
                                border = BorderStroke(1.dp, SubtleBorder)
                            )
                        }
                    }
                }
            }
        }

        // Action Buttons (Play / Resume + Add to Watchlist)
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        val targetEpId = if (item.type == MediaType.SERIES) {
                            latestHistory?.episodeId
                                ?: item.seasons.firstOrNull()?.episodes?.firstOrNull()?.id
                        } else null
                        onPlay(targetEpId)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("details_play_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasResume) strings.resumeAction else strings.playAction,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onToggleWatchlist,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, if (isInWatchlist) CinemaGold else SubtleBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isInWatchlist) CinemaGold.copy(alpha = 0.14f) else CharcoalSurface,
                        contentColor = if (isInWatchlist) CinemaGold else TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("details_watchlist_button")
                ) {
                    Icon(
                        imageVector = if (isInWatchlist) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isInWatchlist) strings.removeFromWatchlist else strings.addToWatchlist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Synopsis, Director & Cast
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = item.description.get(language),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${strings.directorLabel}: ${item.director}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "${strings.castLabel}: ${item.cast.joinToString(", ")}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Series Seasons & Episodes
        if (item.type == MediaType.SERIES && item.seasons.isNotEmpty()) {
            val activeSeason = item.seasons.firstOrNull { it.seasonNumber == selectedSeasonNumber }
                ?: item.seasons.first()

            item {
                Spacer(modifier = Modifier.height(22.dp))
                CinetraSectionHeader(title = strings.episodesTitle)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(item.seasons) { season ->
                        val selected = season.seasonNumber == activeSeason.seasonNumber
                        FilterChip(
                            selected = selected,
                            onClick = { selectedSeasonNumber = season.seasonNumber },
                            label = { Text("${strings.seasonLabel} ${season.seasonNumber}") },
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

            items(activeSeason.episodes, key = { it.id }) { episode ->
                val epHistory = watchHistoryForItem.firstOrNull { it.episodeId == episode.id }
                val progress = if (epHistory != null && epHistory.durationMs > 0L) {
                    (epHistory.positionMs.toFloat() / epHistory.durationMs.toFloat()).coerceIn(0.03f, 1f)
                } else null

                EpisodeRowCard(
                    episode = episode,
                    progress = progress,
                    onPlay = { onPlay(episode.id) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
        }

        // Related Titles
        if (relatedItems.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(22.dp))
                CinetraSectionHeader(title = strings.relatedTitles)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(relatedItems, key = { "rel_${it.id}" }) { rel ->
                        CinetraPosterCard(
                            item = rel,
                            cardWidth = if (formFactor == DeviceFormFactor.TV) 180.dp else 146.dp,
                            isInWatchlist = rel.id in watchlistIds,
                            onToggleWatchlist = { onToggleRelatedWatchlist(rel) },
                            onClick = { onOpenRelated(rel) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeRowCard(
    episode: EpisodeModel,
    progress: Float?,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    var focused by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onPlay)
            .testTag("episode_card_${episode.id}"),
        shape = RoundedCornerShape(16.dp),
        color = CharcoalSurface,
        border = BorderStroke(if (focused) 2.dp else 1.dp, if (focused) CrimsonPrimary else SubtleBorder)
    ) {
        Column {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(74.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    CinetraAsyncImage(
                        url = episode.thumbnailUrl,
                        contentDescription = episode.title.get(language),
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianBg.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(CrimsonPrimary.copy(alpha = 0.9f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = strings.playAction,
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${episode.episodeNumber}. ${episode.title.get(language)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = episode.synopsis.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${episode.durationMinutes} ${strings.minutesShort}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaGold
                    )
                }
            }
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = CrimsonPrimary,
                    trackColor = SubtleBorder
                )
            }
        }
    }
}
