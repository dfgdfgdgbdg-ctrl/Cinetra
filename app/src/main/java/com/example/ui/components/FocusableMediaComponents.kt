package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.LiveChannelModel
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalHighest
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class MainNavTab {
    HOME,
    SEARCH,
    LIVE_TV,
    MOVIES,
    SERIES,
    PROFILE
}

@Composable
fun CinetraShimmerBox(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )
    val brush = Brush.linearGradient(
        colors = listOf(
            CharcoalSurface,
            CharcoalElevated,
            CharcoalHighest,
            CharcoalElevated,
            CharcoalSurface
        ),
        start = Offset(translateAnim - 400f, 0f),
        end = Offset(translateAnim, 400f)
    )
    Box(modifier = modifier.background(brush))
}

@Composable
fun CinetraAsyncImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    useLocalHeroFallback: Boolean = false,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (useLocalHeroFallback) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_showcase_1796405208606),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(url)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            loading = {
                CinetraShimmerBox(modifier = Modifier.fillMaxSize())
            },
            error = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(CharcoalElevated, CharcoalSurface, ObsidianBg)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        )
    }
}

@Composable
fun CinetraSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.verticalGradient(listOf(CrimsonPrimary, CinemaGold))
                    )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = actionLabel,
                    tint = CrimsonPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun CinetraPosterCard(
    item: MediaItemModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp? = 156.dp,
    aspectRatio: Float = 0.72f,
    progressFraction: Float? = null,
    subtitleOverride: String? = null,
    isInWatchlist: Boolean = false,
    onToggleWatchlist: (() -> Unit)? = null
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(stiffness = 450f),
        label = "posterScale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) CrimsonPrimary else SubtleBorder.copy(alpha = 0.45f),
        animationSpec = tween(180),
        label = "posterBorder"
    )

    val widthModifier = if (cardWidth != null) modifier.width(cardWidth) else modifier.fillMaxWidth()

    Surface(
        modifier = widthModifier
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("media_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        color = CharcoalSurface,
        border = BorderStroke(if (isFocused) 2.5.dp else 1.dp, borderColor),
        tonalElevation = if (isFocused) 8.dp else 2.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio)
            ) {
                CinetraAsyncImage(
                    url = item.posterUrl,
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
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.9f)
                                )
                            )
                        )
                )
                // Rating pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ObsidianBg.copy(alpha = 0.78f))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = CinemaGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = item.rating.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Type badge or Watchlist quick button
                if (onToggleWatchlist != null) {
                    IconButton(
                        onClick = onToggleWatchlist,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(36.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(ObsidianBg.copy(alpha = 0.72f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isInWatchlist) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isInWatchlist) strings.removeFromWatchlist else strings.addToWatchlist,
                                tint = if (isInWatchlist) CinemaGold else TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = if (item.type == MediaType.SERIES) strings.seriesLabel else strings.movieLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CrimsonPrimary.copy(alpha = 0.85f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                if (progressFraction != null) {
                    LinearProgressIndicator(
                        progress = { progressFraction.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(4.dp),
                        color = CrimsonPrimary,
                        trackColor = SubtleBorder
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.title.get(language),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleOverride
                        ?: "${item.releaseYear} • ${item.genres.firstOrNull()?.localizedLabel(strings).orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LiveBadgePill(
    label: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "livePulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(CrimsonPrimary)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(TextPrimary.copy(alpha = alpha))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
fun CinetraLiveChannelCard(
    channel: LiveChannelModel,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp? = 250.dp
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    val currentProgram = channel.epgSchedule.firstOrNull()
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.04f else 1f,
        animationSpec = spring(stiffness = 450f),
        label = "channelScale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) CrimsonPrimary else SubtleBorder,
        animationSpec = tween(180),
        label = "channelBorder"
    )

    val widthMod = if (cardWidth != null) modifier.width(cardWidth) else modifier.fillMaxWidth()

    Surface(
        modifier = widthMod
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onPlay)
            .testTag("live_channel_card_${channel.id}"),
        shape = RoundedCornerShape(18.dp),
        color = CharcoalSurface,
        border = BorderStroke(if (isFocused) 2.5.dp else 1.dp, borderColor)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            ) {
                CinetraAsyncImage(
                    url = channel.thumbnailUrl,
                    contentDescription = channel.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.25f),
                                    ObsidianBg.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                LiveBadgePill(
                    label = strings.liveBadge,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = channel.resolutionBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = LiveEmerald,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianBg.copy(alpha = 0.8f))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = strings.favoritesCategory,
                            tint = if (isFavorite) CrimsonPrimary else TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Channel Logo Badge + Name
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(channel.accentColorHex)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = channel.logoInitials,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${channel.number} • ${channel.name}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = channel.category.localizedLabel(strings),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = currentProgram?.title?.get(language) ?: channel.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = strings.watchNow,
                        tint = CinemaGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
                LinearProgressIndicator(
                    progress = { 0.45f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = Color(channel.accentColorHex),
                    trackColor = SubtleBorder
                )
            }
        }
    }
}

private data class NavItemSpec(
    val tab: MainNavTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val showLiveIndicator: Boolean = false
)

@Composable
private fun rememberNavItems(): List<NavItemSpec> {
    val strings = LocalAppStrings.current
    return listOf(
        NavItemSpec(MainNavTab.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
        NavItemSpec(MainNavTab.SEARCH, strings.navSearch, Icons.Rounded.Search, Icons.Outlined.Search, "nav_search"),
        NavItemSpec(
            tab = MainNavTab.LIVE_TV,
            label = strings.navLiveTv,
            selectedIcon = Icons.Rounded.Sensors,
            unselectedIcon = Icons.Outlined.Sensors,
            testTag = "nav_live_tv",
            showLiveIndicator = true
        ),
        NavItemSpec(MainNavTab.MOVIES, strings.navMovies, Icons.Rounded.Movie, Icons.Outlined.Movie, "nav_movies"),
        NavItemSpec(MainNavTab.SERIES, strings.navSeries, Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary, "nav_series"),
        NavItemSpec(MainNavTab.PROFILE, strings.navProfile, Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle, "nav_profile")
    )
}

@Composable
private fun NavTabIcon(
    item: NavItemSpec,
    selected: Boolean,
    tint: Color,
    iconSize: Dp,
    scale: Float = 1f
) {
    val livePulse = if (item.showLiveIndicator) {
        val infiniteTransition = rememberInfiniteTransition(label = "navLivePulse")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "navLiveDot"
        )
        alpha
    } else 1f

    Box(contentAlignment = Alignment.Center) {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
            tint = tint,
            modifier = Modifier
                .size(iconSize)
                .scale(scale)
        )
        if (item.showLiveIndicator) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-2).dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(ObsidianBg)
                    .padding(1.2.dp)
                    .clip(CircleShape)
                    .background(LiveEmerald.copy(alpha = livePulse))
            )
        }
    }
}

@Composable
fun CinetraBottomBar(
    currentTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val navItems = rememberNavItems()
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        ObsidianBg.copy(alpha = 0.85f),
                        ObsidianBg
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = CharcoalElevated.copy(alpha = 0.94f),
            tonalElevation = 10.dp,
            shadowElevation = 16.dp,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        SubtleBorder.copy(alpha = 0.9f),
                        CrimsonPrimary.copy(alpha = 0.38f),
                        CinemaGold.copy(alpha = 0.22f),
                        SubtleBorder.copy(alpha = 0.85f)
                    )
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                navItems.forEach { item ->
                    val selected = currentTab == item.tab
                    val itemWeight by animateFloatAsState(
                        targetValue = if (selected) 1.45f else 0.91f,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                        label = "navWeight_${item.tab.name}"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = 460f),
                        label = "navScale_${item.tab.name}"
                    )
                    val containerColor by animateColorAsState(
                        targetValue = if (selected) CrimsonPrimary.copy(alpha = 0.22f) else Color.Transparent,
                        animationSpec = tween(220),
                        label = "navBg_${item.tab.name}"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) CrimsonPrimary else TextSecondary,
                        animationSpec = tween(220),
                        label = "navIcon_${item.tab.name}"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) TextPrimary else TextMuted,
                        animationSpec = tween(220),
                        label = "navLabel_${item.tab.name}"
                    )

                    Surface(
                        modifier = Modifier
                            .weight(itemWeight)
                            .height(54.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable {
                                if (!selected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(item.tab)
                                }
                            }
                            .testTag(item.testTag),
                        shape = RoundedCornerShape(22.dp),
                        color = containerColor,
                        border = if (selected) {
                            BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.45f))
                        } else null
                    ) {
                        val indicatorWidth by animateDpAsState(
                            targetValue = if (selected) 24.dp else 0.dp,
                            animationSpec = spring(dampingRatio = 0.75f, stiffness = 450f),
                            label = "navIndicator_${item.tab.name}"
                        )
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (indicatorWidth > 0.dp) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 2.dp)
                                        .width(indicatorWidth)
                                        .height(2.5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(CrimsonPrimary, CinemaGold)
                                            )
                                        )
                                )
                            }

                            Column(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                NavTabIcon(
                                    item = item,
                                    selected = selected,
                                    tint = iconTint,
                                    iconSize = 21.dp,
                                    scale = iconScale
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = if (selected) 10.5.sp else 9.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        letterSpacing = 0.1.sp
                                    ),
                                    color = labelColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CinetraTvSidebar(
    currentTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    isExpandedTv: Boolean,
    modifier: Modifier = Modifier
) {
    val navItems = rememberNavItems()
    val strings = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(if (isExpandedTv) 232.dp else 94.dp)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = CharcoalSurface,
        tonalElevation = 6.dp,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    SubtleBorder.copy(alpha = 0.7f),
                    CrimsonPrimary.copy(alpha = 0.25f),
                    SubtleBorder.copy(alpha = 0.5f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            CharcoalElevated.copy(alpha = 0.45f),
                            CharcoalSurface,
                            ObsidianBg.copy(alpha = 0.96f)
                        )
                    )
                )
                .padding(vertical = 20.dp, horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isExpandedTv) Arrangement.Start else Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.45f)),
                    color = CharcoalElevated
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_cinetra_mark_1796405206966),
                        contentDescription = strings.appName,
                        modifier = Modifier.size(40.dp)
                    )
                }
                if (isExpandedTv) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            navItems.forEach { item ->
                val selected = currentTab == item.tab
                var focused by remember { mutableStateOf(false) }

                val scale by animateFloatAsState(
                    targetValue = if (focused) 1.03f else 1f,
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 420f),
                    label = "railScale_${item.tab.name}"
                )
                val bgColor by animateColorAsState(
                    targetValue = when {
                        selected -> CrimsonPrimary.copy(alpha = 0.20f)
                        focused -> CharcoalHighest
                        else -> Color.Transparent
                    },
                    animationSpec = tween(200),
                    label = "railBg_${item.tab.name}"
                )
                val iconTint by animateColorAsState(
                    targetValue = when {
                        selected -> CrimsonPrimary
                        focused -> TextPrimary
                        else -> TextSecondary
                    },
                    animationSpec = tween(200),
                    label = "railTint_${item.tab.name}"
                )

                val border = when {
                    focused -> BorderStroke(2.dp, CrimsonPrimary)
                    selected -> BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.42f))
                    else -> null
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(scale)
                        .minimumInteractiveComponentSize()
                        .onFocusChanged { focused = it.isFocused }
                        .focusable()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (!selected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTab(item.tab)
                            }
                        }
                        .testTag(item.testTag),
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                    border = border
                ) {
                    if (isExpandedTv) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.5.dp)
                                    .height(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) {
                                            Brush.verticalGradient(listOf(CrimsonPrimary, CinemaGold))
                                        } else {
                                            Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            NavTabIcon(
                                item = item,
                                selected = selected,
                                tint = iconTint,
                                iconSize = 22.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected || focused) TextPrimary else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .width(3.dp)
                                        .height(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.verticalGradient(listOf(CrimsonPrimary, CinemaGold))
                                        )
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                NavTabIcon(
                                    item = item,
                                    selected = selected,
                                    tint = iconTint,
                                    iconSize = 22.dp
                                )
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected || focused) TextPrimary else TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
