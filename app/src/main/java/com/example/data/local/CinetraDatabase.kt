package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WatchlistEntity::class,
        WatchHistoryEntity::class,
        FavoriteChannelEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CinetraDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun favoriteChannelDao(): FavoriteChannelDao

    companion object {
        @Volatile
        private var INSTANCE: CinetraDatabase? = null

        fun getInstance(context: Context): CinetraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CinetraDatabase::class.java,
                    "cinetra_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
