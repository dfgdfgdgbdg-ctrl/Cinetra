package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LiveChannelModel
import com.example.data.model.MediaItemModel
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.components.CinetraAsyncImage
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
import com.example.util.formatDurationMinutes
import com.example.viewmodel.ContinueWatchingEntry
import java.util.Calendar

@Composable
fun HomeScreen(
    userName: String,
    featuredItem: MediaItemModel,
    continueWatching: List<ContinueWatchingEntry>,
    trendingMovies: List<MediaItemModel>,
    popularSeries: List<MediaItemModel>,
    recentlyAdded: List<MediaItemModel>,
    recommendedMovies: List<MediaItemModel>,
    liveChannels: List<LiveChannelModel>,
    watchlistIds: Set<String>,
    favoriteChannelIds: Set<String>,
    formFactor: DeviceFormFactor,
    onOpenDetails: (MediaItemModel) -> Unit,
    onPlayMedia: (MediaItemModel, String?) -> Unit,
    onToggleWatchlist: (MediaItemModel) -> Unit,
    onPlayChannel: (LiveChannelModel) -> Unit,
    onToggleFavoriteChannel: (LiveChannelModel) -> Unit,
    onSeeAllMovies: () -> Unit,
    onSeeAllSeries: () -> Unit,
    onSeeAllLiveTv: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = when {
        hour < 12 -> strings.greetingMorning
        hour < 18 -> strings.greetingAfternoon
        else -> strings.greetingEvening
    }

    val posterWidth = when (formFactor) {
        DeviceFormFactor.TV -> 185.dp
        DeviceFormFactor.TABLET -> 170.dp
        DeviceFormFactor.PHONE -> 148.dp
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Personalized Greeting Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = userName.ifBlank { strings.appName },
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenProfile)
                        .testTag("home_avatar_button"),
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, CinemaGold),
                    color = CharcoalElevated
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_user_avatar_1796405209690),
                        contentDescription = strings.navProfile
                    )
                }
            }
        }

        // Featured Hero Banner
        item {
            FeaturedHeroBanner(
                item = featuredItem,
                isInWatchlist = featuredItem.id in watchlistIds,
                formFactor = formFactor,
                onPlay = { onPlayMedia(featuredItem, null) },
                onDetails = { onOpenDetails(featuredItem) },
                onToggleWatchlist = { onToggleWatchlist(featuredItem) },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        // Continue Watching (ONLY rendered when user actually has real watch history!)
        if (continueWatching.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(14.dp))
                CinetraSectionHeader(title = strings.continueWatching)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(continueWatching, key = { it.history.historyId }) { entry ->
                        val progress = (entry.history.positionMs.toFloat() /
                            entry.history.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0.03f, 1f)
                        val episodeLabel = if (entry.history.seasonNumber != null && entry.history.episodeNumber != null) {
                            "S${entry.history.seasonNumber} • ${strings.episodeLabel} ${entry.history.episodeNumber}"
                        } else null
                        CinetraPosterCard(
                            item = entry.mediaItem,
                            cardWidth = posterWidth,
                            progressFraction = progress,
                            subtitleOverride = episodeLabel,
                            onClick = { onPlayMedia(entry.mediaItem, entry.history.episodeId) }
                        )
                    }
                }
            }
        }

        // Trending Movies
        item {
            Spacer(modifier = Modifier.height(16.dp))
            CinetraSectionHeader(
                title = strings.trendingMovies,
                actionLabel = strings.seeAll,
                onActionClick = onSeeAllMovies
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(trendingMovies, key = { "trend_${it.id}" }) { movie ->
                    CinetraPosterCard(
                        item = movie,
                        cardWidth = posterWidth,
                        isInWatchlist = movie.id in watchlistIds,
                        onToggleWatchlist = { onToggleWatchlist(movie) },
                        onClick = { onOpenDetails(movie) }
                    )
                }
            }
        }

        // Live TV Preview
        item {
            Spacer(modifier = Modifier.height(16.dp))
            CinetraSectionHeader(
                title = strings.liveTvPreview,
                actionLabel = strings.seeAll,
                onActionClick = onSeeAllLiveTv
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(liveChannels, key = { "live_${it.id}" }) { channel ->
                    CinetraLiveChannelCard(
                        channel = channel,
                        isFavorite = channel.id in favoriteChannelIds,
                        cardWidth = if (formFactor == DeviceFormFactor.TV) 280.dp else 245.dp,
                        onPlay = { onPlayChannel(channel) },
                        onToggleFavorite = { onToggleFavoriteChannel(channel) }
                    )
                }
            }
        }

        // Popular Series
        item {
            Spacer(modifier = Modifier.height(16.dp))
            CinetraSectionHeader(
                title = strings.popularSeries,
                actionLabel = strings.seeAll,
                onActionClick = onSeeAllSeries
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(popularSeries, key = { "pop_${it.id}" }) { series ->
                    CinetraPosterCard(
                        item = series,
                        cardWidth = posterWidth,
                        subtitleOverride = "${series.seasons.size} ${strings.seasonsCount}",
                        isInWatchlist = series.id in watchlistIds,
                        onToggleWatchlist = { onToggleWatchlist(series) },
                        onClick = { onOpenDetails(series) }
                    )
                }
            }
        }

        // Recently Added
        item {
            Spacer(modifier = Modifier.height(16.dp))
            CinetraSectionHeader(title = strings.recentlyAdded)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(recentlyAdded, key = { "recent_${it.id}" }) { item ->
                    CinetraPosterCard(
                        item = item,
                        cardWidth = posterWidth,
                        isInWatchlist = item.id in watchlistIds,
                        onToggleWatchlist = { onToggleWatchlist(item) },
                        onClick = { onOpenDetails(item) }
                    )
                }
            }
        }

        // Recommended Movies
        item {
            Spacer(modifier = Modifier.height(16.dp))
            CinetraSectionHeader(title = strings.recommendedMovies)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(recommendedMovies, key = { "rec_${it.id}" }) { movie ->
                    CinetraPosterCard(
                        item = movie,
                        cardWidth = posterWidth,
                        isInWatchlist = movie.id in watchlistIds,
                        onToggleWatchlist = { onToggleWatchlist(movie) },
                        onClick = { onOpenDetails(movie) }
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedHeroBanner(
    item: MediaItemModel,
    isInWatchlist: Boolean,
    formFactor: DeviceFormFactor,
    onPlay: () -> Unit,
    onDetails: () -> Unit,
    onToggleWatchlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    var focused by remember { mutableStateOf(false) }

    val bannerHeight = when (formFactor) {
        DeviceFormFactor.TV -> 340.dp
        DeviceFormFactor.TABLET -> 310.dp
        DeviceFormFactor.PHONE -> 270.dp
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .testTag("featured_hero_banner"),
        shape = RoundedCornerShape(24.dp),
        color = CharcoalSurface,
        border = BorderStroke(if (focused) 2.5.dp else 1.dp, if (focused) CrimsonPrimary else SubtleBorder)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                            colors = listOf(
                                Color.Transparent,
                                ObsidianBg.copy(alpha = 0.45f),
                                ObsidianBg.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.featuredLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianBg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CinemaGold)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${item.rating} • ${item.releaseYear} • ${formatDurationMinutes(item.durationMinutes, strings.minutesShort)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }

                Text(
                    text = item.title.get(language),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.description.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onPlay,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonPrimary,
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hero_play_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.watchNow, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onDetails,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SubtleBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CharcoalSurface.copy(alpha = 0.72f),
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hero_details_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.detailsLabel)
                    }

                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleWatchlist)
                            .testTag("hero_watchlist_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = CharcoalSurface.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, if (isInWatchlist) CinemaGold else SubtleBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isInWatchlist) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isInWatchlist) strings.removeFromWatchlist else strings.addToWatchlist,
                                tint = if (isInWatchlist) CinemaGold else TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
