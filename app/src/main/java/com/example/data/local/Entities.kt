package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val mediaId: String,
    val mediaType: String,
    val addedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val historyId: String, // mediaId for movies, "${mediaId}_${episodeId}" for episodes
    val mediaId: String,
    val episodeId: String?,
    val seasonNumber: Int?,
    val episodeNumber: Int?,
    val mediaType: String,
    val positionMs: Long,
    val durationMs: Long,
    val watchedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_channels")
data class FavoriteChannelEntity(
    @PrimaryKey val channelId: String,
    val addedAtEpochMs: Long = System.currentTimeMillis()
)
