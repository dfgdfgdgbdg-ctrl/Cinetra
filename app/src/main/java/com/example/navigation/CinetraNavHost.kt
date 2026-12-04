package com.example.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.model.MediaType
import com.example.ui.components.CinetraBottomBar
import com.example.ui.components.CinetraTvSidebar
import com.example.ui.components.MainNavTab
import com.example.ui.screens.CatalogGridScreen
import com.example.ui.screens.DetailsScreen
import com.example.ui.screens.EnterNameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LivePlayerScreen
import com.example.ui.screens.LiveTvScreen
import com.example.ui.screens.NoInternetScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VodPlayerScreen
import com.example.ui.theme.ObsidianBg
import com.example.util.DeviceFormFactor
import com.example.util.rememberDeviceFormFactor
import com.example.viewmodel.MainViewModel

@Composable
fun CinetraNavHost(
    viewModel: MainViewModel,
    windowSizeClass: WindowSizeClass
) {
    val navController = rememberNavController()
    val formFactor = rememberDeviceFormFactor(windowSizeClass)

    val prefs by viewModel.userPreferences.collectAsStateWithLifecycle()
    val splashFinished by viewModel.splashFinished.collectAsStateWithLifecycle()
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val watchlistIds by viewModel.watchlistIds.collectAsStateWithLifecycle()
    val watchlistEntries by viewModel.watchlistEntries.collectAsStateWithLifecycle()
    val watchHistoryEntries by viewModel.watchHistoryEntries.collectAsStateWithLifecycle()
    val favoriteChannelIds by viewModel.favoriteChannelIds.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainNavTab.HOME) }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        NavHost(
            navController = navController,
            startDestination = AppRoute.Splash,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable<AppRoute.Splash> {
                SplashScreen()
                LaunchedEffect(splashFinished, prefs.isLoaded, prefs.userName) {
                    if (splashFinished && prefs.isLoaded) {
                        val nextRoute = if (prefs.userName.isBlank()) {
                            AppRoute.EnterName
                        } else {
                            AppRoute.MainShell
                        }
                        navController.navigate(nextRoute) {
                            popUpTo<AppRoute.Splash> { inclusive = true }
                        }
                    }
                }
            }

            composable<AppRoute.EnterName> {
                EnterNameScreen(
                    onSaveName = { enteredName ->
                        viewModel.saveUserName(enteredName)
                        currentTab = MainNavTab.HOME
                        navController.navigate(AppRoute.MainShell) {
                            popUpTo<AppRoute.EnterName> { inclusive = true }
                        }
                    },
                    onSelectLanguage = { lang -> viewModel.setLanguage(lang) }
                )
            }

            composable<AppRoute.MainShell> {
                // On Android back inside secondary tabs, return to Home tab first
                BackHandler(enabled = currentTab != MainNavTab.HOME) {
                    currentTab = MainNavTab.HOME
                }

                val useSidebar = formFactor != DeviceFormFactor.PHONE

                val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
                    Box(modifier = contentModifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "mainTabTransition"
                        ) { tab ->
                            when (tab) {
                                MainNavTab.HOME -> HomeScreen(
                                    userName = prefs.userName,
                                    featuredItem = viewModel.catalogRepository.getFeaturedBanner(),
                                    continueWatching = watchHistoryEntries,
                                    trendingMovies = viewModel.catalogRepository.movies.filter { it.isTrending },
                                    popularSeries = viewModel.catalogRepository.series.filter { it.isPopular },
                                    recentlyAdded = viewModel.catalogRepository.allVodItems.filter { it.isRecentlyAdded },
                                    recommendedMovies = viewModel.catalogRepository.movies.filter { it.isRecommended },
                                    liveChannels = viewModel.catalogRepository.liveChannels,
                                    watchlistIds = watchlistIds,
                                    favoriteChannelIds = favoriteChannelIds,
                                    formFactor = formFactor,
                                    onOpenDetails = { item ->
                                        navController.navigate(AppRoute.Details(item.id))
                                    },
                                    onPlayMedia = { item, epId ->
                                        navController.navigate(AppRoute.VodPlayer(item.id, epId))
                                    },
                                    onToggleWatchlist = { viewModel.toggleWatchlist(it) },
                                    onPlayChannel = { channel ->
                                        navController.navigate(AppRoute.LivePlayer(channel.id))
                                    },
                                    onToggleFavoriteChannel = { viewModel.toggleFavoriteChannel(it) },
                                    onSeeAllMovies = { currentTab = MainNavTab.MOVIES },
                                    onSeeAllSeries = { currentTab = MainNavTab.SERIES },
                                    onSeeAllLiveTv = { currentTab = MainNavTab.LIVE_TV },
                                    onOpenProfile = { currentTab = MainNavTab.PROFILE }
                                )

                                MainNavTab.SEARCH -> SearchScreen(
                                    allMedia = viewModel.catalogRepository.allVodItems,
                                    allChannels = viewModel.catalogRepository.liveChannels,
                                    watchlistIds = watchlistIds,
                                    favoriteChannelIds = favoriteChannelIds,
                                    formFactor = formFactor,
                                    onOpenDetails = { item ->
                                        navController.navigate(AppRoute.Details(item.id))
                                    },
                                    onToggleWatchlist = { viewModel.toggleWatchlist(it) },
                                    onPlayChannel = { channel ->
                                        navController.navigate(AppRoute.LivePlayer(channel.id))
                                    },
                                    onToggleFavoriteChannel = { viewModel.toggleFavoriteChannel(it) }
                                )

                                MainNavTab.LIVE_TV -> LiveTvScreen(
                                    channels = viewModel.catalogRepository.liveChannels,
                                    favoriteChannelIds = favoriteChannelIds,
                                    formFactor = formFactor,
                                    onPlayChannel = { channel ->
                                        navController.navigate(AppRoute.LivePlayer(channel.id))
                                    },
                                    onToggleFavorite = { viewModel.toggleFavoriteChannel(it) }
                                )

                                MainNavTab.MOVIES -> CatalogGridScreen(
                                    mediaType = MediaType.MOVIE,
                                    items = viewModel.catalogRepository.movies,
                                    watchlistIds = watchlistIds,
                                    formFactor = formFactor,
                                    onOpenDetails = { item ->
                                        navController.navigate(AppRoute.Details(item.id))
                                    },
                                    onPlayMedia = { item ->
                                        navController.navigate(AppRoute.VodPlayer(item.id, null))
                                    },
                                    onToggleWatchlist = { viewModel.toggleWatchlist(it) }
                                )

                                MainNavTab.SERIES -> CatalogGridScreen(
                                    mediaType = MediaType.SERIES,
                                    items = viewModel.catalogRepository.series,
                                    watchlistIds = watchlistIds,
                                    formFactor = formFactor,
                                    onOpenDetails = { item ->
                                        navController.navigate(AppRoute.Details(item.id))
                                    },
                                    onPlayMedia = { item ->
                                        val firstEpId = item.seasons.firstOrNull()?.episodes?.firstOrNull()?.id
                                        navController.navigate(AppRoute.VodPlayer(item.id, firstEpId))
                                    },
                                    onToggleWatchlist = { viewModel.toggleWatchlist(it) }
                                )

                                MainNavTab.PROFILE -> ProfileScreen(
                                    userName = prefs.userName,
                                    watchlistEntries = watchlistEntries,
                                    watchHistoryEntries = watchHistoryEntries,
                                    onSaveName = { viewModel.saveUserName(it) },
                                    onSelectLanguage = { viewModel.setLanguage(it) },
                                    onOpenDetails = { item ->
                                        navController.navigate(AppRoute.Details(item.id))
                                    },
                                    onPlayHistoryItem = { entry ->
                                        navController.navigate(
                                            AppRoute.VodPlayer(entry.mediaItem.id, entry.history.episodeId)
                                        )
                                    },
                                    onRemoveWatchlistItem = { viewModel.removeFromWatchlist(it) },
                                    onRemoveHistoryItem = { viewModel.removeHistoryItem(it) },
                                    onClearWatchHistory = { viewModel.clearWatchHistory() },
                                    onClearAllLocalData = {
                                        viewModel.clearAllLocalData()
                                        navController.navigate(AppRoute.EnterName) {
                                            popUpTo<AppRoute.MainShell> { inclusive = true }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                if (useSidebar) {
                    Row(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
                        CinetraTvSidebar(
                            currentTab = currentTab,
                            onSelectTab = { currentTab = it },
                            isExpandedTv = formFactor == DeviceFormFactor.TV
                        )
                        mainContent(Modifier.weight(1f))
                    }
                } else {
                    Scaffold(
                        containerColor = ObsidianBg,
                        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            CinetraBottomBar(
                                currentTab = currentTab,
                                onSelectTab = { currentTab = it }
                            )
                        }
                    ) { innerPadding ->
                        mainContent(Modifier.padding(innerPadding))
                    }
                }
            }

            composable<AppRoute.Details> { backStackEntry ->
                val args = backStackEntry.toRoute<AppRoute.Details>()
                val item = viewModel.catalogRepository.findMediaById(args.mediaId)
                if (item != null) {
                    val itemHistory = watchHistoryEntries
                        .filter { it.mediaItem.id == item.id }
                        .map { it.history }
                    DetailsScreen(
                        item = item,
                        relatedItems = viewModel.catalogRepository.getRelatedMedia(item),
                        isInWatchlist = item.id in watchlistIds,
                        watchlistIds = watchlistIds,
                        watchHistoryForItem = itemHistory,
                        formFactor = formFactor,
                        onBack = { navController.popBackStack() },
                        onPlay = { epId ->
                            navController.navigate(AppRoute.VodPlayer(item.id, epId))
                        },
                        onToggleWatchlist = { viewModel.toggleWatchlist(item) },
                        onOpenRelated = { related ->
                            navController.navigate(AppRoute.Details(related.id))
                        },
                        onToggleRelatedWatchlist = { viewModel.toggleWatchlist(it) }
                    )
                }
            }

            composable<AppRoute.VodPlayer> { backStackEntry ->
                val args = backStackEntry.toRoute<AppRoute.VodPlayer>()
                val item = viewModel.catalogRepository.findMediaById(args.mediaId)
                if (item != null) {
                    VodPlayerScreen(
                        mediaItem = item,
                        initialEpisodeId = args.episodeId,
                        autoPlayNextEpisode = prefs.autoPlayNextEpisode,
                        onToggleAutoPlayNext = { viewModel.setAutoPlayNextEpisode(it) },
                        onLoadResumePosition = { mediaId, episodeId ->
                            viewModel.getResumePositionMs(mediaId, episodeId)
                        },
                        onSaveProgress = { mediaId, episodeId, seasonNum, epNum, type, pos, dur ->
                            viewModel.recordPlaybackProgress(
                                mediaId = mediaId,
                                episodeId = episodeId,
                                seasonNumber = seasonNum,
                                episodeNumber = epNum,
                                type = type,
                                positionMs = pos,
                                durationMs = dur
                            )
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable<AppRoute.LivePlayer> { backStackEntry ->
                val args = backStackEntry.toRoute<AppRoute.LivePlayer>()
                LivePlayerScreen(
                    initialChannelId = args.channelId,
                    channels = viewModel.catalogRepository.liveChannels,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // Automatic Offline Interstitial (dismisses automatically when internet returns!)
        if (!isConnected && splashFinished) {
            NoInternetScreen(
                onRetry = { viewModel.refreshConnectivity() }
            )
        }
    }
}
