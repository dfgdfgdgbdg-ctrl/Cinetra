package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CinetraDatabase
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.WatchHistoryEntity
import com.example.data.local.WatchlistEntity
import com.example.data.model.LiveChannelModel
import com.example.data.model.MediaItemModel
import com.example.data.model.MediaType
import com.example.data.repository.CatalogRepository
import com.example.data.repository.LocalMediaRepository
import com.example.localization.AppLanguage
import com.example.util.ConnectivityMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ContinueWatchingEntry(
    val history: WatchHistoryEntity,
    val mediaItem: MediaItemModel
)

data class WatchlistUiEntry(
    val entity: WatchlistEntity,
    val mediaItem: MediaItemModel
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = CinetraDatabase.getInstance(application)
    private val preferencesRepository = UserPreferencesRepository(application)
    val catalogRepository = CatalogRepository()
    private val localMediaRepository = LocalMediaRepository(
        watchlistDao = database.watchlistDao(),
        watchHistoryDao = database.watchHistoryDao(),
        favoriteChannelDao = database.favoriteChannelDao()
    )
    private val connectivityMonitor = ConnectivityMonitor(application)

    val userPreferences: StateFlow<UserPreferences> = preferencesRepository.userPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val isConnected: StateFlow<Boolean> = connectivityMonitor.isConnected

    private val _splashFinished = MutableStateFlow(false)
    val splashFinished: StateFlow<Boolean> = _splashFinished.asStateFlow()

    val watchlistEntries: StateFlow<List<WatchlistUiEntry>> = localMediaRepository.watchlist
        .combine(MutableStateFlow(Unit)) { list, _ ->
            list.mapNotNull { entity ->
                catalogRepository.findMediaById(entity.mediaId)?.let { item ->
                    WatchlistUiEntry(entity = entity, mediaItem = item)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val watchlistIds: StateFlow<Set<String>> = localMediaRepository.watchlist
        .combine(MutableStateFlow(Unit)) { list, _ -> list.map { it.mediaId }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    val watchHistoryEntries: StateFlow<List<ContinueWatchingEntry>> = localMediaRepository.watchHistory
        .combine(MutableStateFlow(Unit)) { list, _ ->
            list.mapNotNull { entity ->
                catalogRepository.findMediaById(entity.mediaId)?.let { item ->
                    ContinueWatchingEntry(history = entity, mediaItem = item)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteChannelIds: StateFlow<Set<String>> = localMediaRepository.favoriteChannelIds
        .combine(MutableStateFlow(Unit)) { list, _ -> list.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    init {
        viewModelScope.launch {
            delay(1800L)
            _splashFinished.value = true
        }
    }

    fun saveUserName(name: String) {
        viewModelScope.launch {
            preferencesRepository.saveUserName(name)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.saveLanguage(language)
        }
    }

    fun setAutoPlayNextEpisode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoPlayNextEpisode(enabled)
        }
    }

    fun toggleWatchlist(item: MediaItemModel) {
        viewModelScope.launch {
            val isSaved = item.id in watchlistIds.value
            localMediaRepository.toggleWatchlist(item.id, item.type, isSaved)
        }
    }

    fun removeFromWatchlist(mediaId: String) {
        viewModelScope.launch {
            localMediaRepository.removeFromWatchlist(mediaId)
        }
    }

    fun recordPlaybackProgress(
        mediaId: String,
        episodeId: String?,
        seasonNumber: Int?,
        episodeNumber: Int?,
        type: MediaType,
        positionMs: Long,
        durationMs: Long
    ) {
        viewModelScope.launch {
            localMediaRepository.recordWatchProgress(
                mediaId = mediaId,
                episodeId = episodeId,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                type = type,
                positionMs = positionMs,
                durationMs = durationMs
            )
        }
    }

    suspend fun getResumePositionMs(mediaId: String, episodeId: String?): Long {
        return localMediaRepository.getSavedPositionMs(mediaId, episodeId)
    }

    suspend fun getLatestHistoryForMedia(mediaId: String): WatchHistoryEntity? {
        return localMediaRepository.getLatestHistoryForMedia(mediaId)
    }

    fun removeHistoryItem(historyId: String) {
        viewModelScope.launch {
            localMediaRepository.removeHistoryItem(historyId)
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            localMediaRepository.clearHistory()
        }
    }

    fun toggleFavoriteChannel(channel: LiveChannelModel) {
        viewModelScope.launch {
            val isFav = channel.id in favoriteChannelIds.value
            localMediaRepository.toggleFavoriteChannel(channel.id, isFav)
        }
    }

    fun refreshConnectivity(): Boolean = connectivityMonitor.refresh()

    fun clearAllLocalData() {
        viewModelScope.launch {
            localMediaRepository.clearAllLocalLibrary()
            preferencesRepository.clearAll()
        }
    }

    override fun onCleared() {
        super.onCleared()
        connectivityMonitor.unregister()
    }
}
