package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CinetraDatabase
import com.example.data.model.MediaType
import com.example.data.repository.CatalogRepository
import com.example.data.repository.LocalMediaRepository
import com.example.localization.AppLanguage
import com.example.localization.stringsForLanguage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Cinetra`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Cinetra", appName)
    }

    @Test
    fun `watchlist and watch history are empty by default`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CinetraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = LocalMediaRepository(
            watchlistDao = db.watchlistDao(),
            watchHistoryDao = db.watchHistoryDao(),
            favoriteChannelDao = db.favoriteChannelDao()
        )

        assertTrue(repo.watchlist.first().isEmpty())
        assertTrue(repo.watchHistory.first().isEmpty())
        assertTrue(repo.favoriteChannelIds.first().isEmpty())

        db.close()
    }

    @Test
    fun `watchlist and watch history update only on explicit user actions`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CinetraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = LocalMediaRepository(
            watchlistDao = db.watchlistDao(),
            watchHistoryDao = db.watchHistoryDao(),
            favoriteChannelDao = db.favoriteChannelDao()
        )

        repo.toggleWatchlist("mov_orbital_horizon", MediaType.MOVIE, currentlySaved = false)
        assertEquals(1, repo.watchlist.first().size)

        repo.recordWatchProgress(
            mediaId = "mov_orbital_horizon",
            episodeId = null,
            seasonNumber = null,
            episodeNumber = null,
            type = MediaType.MOVIE,
            positionMs = 45_000L,
            durationMs = 180_000L
        )
        assertEquals(1, repo.watchHistory.first().size)
        assertEquals(45_000L, repo.getSavedPositionMs("mov_orbital_horizon", null))

        repo.clearAllLocalLibrary()
        assertTrue(repo.watchlist.first().isEmpty())
        assertTrue(repo.watchHistory.first().isEmpty())

        db.close()
    }

    @Test
    fun `localization supports EN FR and AR with RTL`() {
        assertFalse(AppLanguage.ENGLISH.isRtl)
        assertFalse(AppLanguage.FRENCH.isRtl)
        assertTrue(AppLanguage.ARABIC.isRtl)

        assertEquals("Your Watchlist Is Empty", stringsForLanguage(AppLanguage.ENGLISH).watchlistEmptyTitle)
        assertEquals("Votre liste de suivi est vide", stringsForLanguage(AppLanguage.FRENCH).watchlistEmptyTitle)
        assertEquals("قائمة المشاهدة فارغة", stringsForLanguage(AppLanguage.ARABIC).watchlistEmptyTitle)

        val catalog = CatalogRepository()
        assertTrue(catalog.movies.isNotEmpty())
        assertTrue(catalog.series.isNotEmpty())
        assertTrue(catalog.liveChannels.isNotEmpty())
    }
}
