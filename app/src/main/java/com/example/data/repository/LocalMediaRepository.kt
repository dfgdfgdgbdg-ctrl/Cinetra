package com.example.data.repository

import com.example.data.local.FavoriteChannelDao
import com.example.data.local.FavoriteChannelEntity
import com.example.data.local.WatchHistoryDao
import com.example.data.local.WatchHistoryEntity
import com.example.data.local.WatchlistDao
import com.example.data.local.WatchlistEntity
import com.example.data.model.MediaType
import kotlinx.coroutines.flow.Flow

class LocalMediaRepository(
    private val watchlistDao: WatchlistDao,
    private val watchHistoryDao: WatchHistoryDao,
    private val favoriteChannelDao: FavoriteChannelDao
) {
    val watchlist: Flow<List<WatchlistEntity>> = watchlistDao.observeAll()
    val watchHistory: Flow<List<WatchHistoryEntity>> = watchHistoryDao.observeAll()
    val favoriteChannelIds: Flow<List<String>> = favoriteChannelDao.observeAllChannelIds()

    fun observeIsInWatchlist(mediaId: String): Flow<Boolean> =
        watchlistDao.observeIsInWatchlist(mediaId)

    suspend fun toggleWatchlist(mediaId: String, type: MediaType, currentlySaved: Boolean) {
        if (currentlySaved) {
            watchlistDao.deleteByMediaId(mediaId)
        } else {
            watchlistDao.insert(
                WatchlistEntity(
                    mediaId = mediaId,
                    mediaType = type.name,
                    addedAtEpochMs = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun removeFromWatchlist(mediaId: String) {
        watchlistDao.deleteByMediaId(mediaId)
    }

    suspend fun recordWatchProgress(
        mediaId: String,
        episodeId: String?,
        seasonNumber: Int?,
        episodeNumber: Int?,
        type: MediaType,
        positionMs: Long,
        durationMs: Long
    ) {
        val historyId = if (episodeId != null) "${mediaId}_${episodeId}" else mediaId
        watchHistoryDao.upsert(
            WatchHistoryEntity(
                historyId = historyId,
                mediaId = mediaId,
                episodeId = episodeId,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                mediaType = type.name,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(1L),
                watchedAtEpochMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun getSavedPositionMs(mediaId: String, episodeId: String?): Long {
        val historyId = if (episodeId != null) "${mediaId}_${episodeId}" else mediaId
        return watchHistoryDao.getByHistoryId(historyId)?.positionMs ?: 0L
    }

    suspend fun getLatestHistoryForMedia(mediaId: String): WatchHistoryEntity? {
        return watchHistoryDao.getLatestForMedia(mediaId)
    }

    suspend fun removeHistoryItem(historyId: String) {
        watchHistoryDao.deleteByHistoryId(historyId)
    }

    suspend fun clearHistory() {
        watchHistoryDao.clearAll()
    }

    suspend fun toggleFavoriteChannel(channelId: String, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) {
            favoriteChannelDao.deleteByChannelId(channelId)
        } else {
            favoriteChannelDao.insert(FavoriteChannelEntity(channelId = channelId))
        }
    }

    suspend fun clearAllLocalLibrary() {
        watchlistDao.clearAll()
        watchHistoryDao.clearAll()
        favoriteChannelDao.clearAll()
    }
}
