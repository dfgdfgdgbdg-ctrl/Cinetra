package com.example.data.model

import com.example.localization.AppLanguage
import com.example.localization.AppStrings

enum class MediaType {
    MOVIE,
    SERIES
}

enum class GenreKey {
    ACTION,
    SCI_FI,
    DRAMA,
    ANIMATION,
    DOCUMENTARY,
    THRILLER,
    ADVENTURE;

    fun localizedLabel(strings: AppStrings): String = when (this) {
        ACTION -> strings.genreAction
        SCI_FI -> strings.genreSciFi
        DRAMA -> strings.genreDrama
        ANIMATION -> strings.genreAnimation
        DOCUMENTARY -> strings.genreDocumentary
        THRILLER -> strings.genreThriller
        ADVENTURE -> strings.genreAdventure
    }
}

enum class LiveCategoryKey {
    NEWS,
    SPORTS,
    CINEMA,
    DOCUMENTARY,
    MUSIC,
    KIDS;

    fun localizedLabel(strings: AppStrings): String = when (this) {
        NEWS -> strings.catNews
        SPORTS -> strings.catSports
        CINEMA -> strings.catCinema
        DOCUMENTARY -> strings.catDocumentary
        MUSIC -> strings.catMusic
        KIDS -> strings.catKids
    }
}

enum class SortOption {
    POPULAR,
    LATEST,
    RATING,
    TITLE_AZ;

    fun localizedLabel(strings: AppStrings): String = when (this) {
        POPULAR -> strings.sortPopular
        LATEST -> strings.sortLatest
        RATING -> strings.sortRating
        TITLE_AZ -> strings.sortTitleAz
    }
}

data class LocalizedText(
    val en: String,
    val fr: String,
    val ar: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.FRENCH -> fr
        AppLanguage.ARABIC -> ar
    }
}

data class EpisodeModel(
    val id: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: LocalizedText,
    val synopsis: LocalizedText,
    val durationMinutes: Int,
    val thumbnailUrl: String,
    val streamUrl: String
)

data class SeasonModel(
    val seasonNumber: Int,
    val episodes: List<EpisodeModel>
)

data class MediaItemModel(
    val id: String,
    val type: MediaType,
    val title: LocalizedText,
    val description: LocalizedText,
    val releaseYear: Int,
    val genres: List<GenreKey>,
    val rating: Double,
    val durationMinutes: Int,
    val director: String,
    val cast: List<String>,
    val posterUrl: String,
    val backdropUrl: String,
    val streamUrl: String,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isRecentlyAdded: Boolean = false,
    val isRecommended: Boolean = false,
    val isPopular: Boolean = false,
    val useLocalHeroDrawable: Boolean = false,
    val seasons: List<SeasonModel> = emptyList()
)

data class EpgProgramModel(
    val id: String,
    val title: LocalizedText,
    val description: LocalizedText,
    val startHourOffsetMinutes: Int,
    val durationMinutes: Int,
    val category: LocalizedText
)

data class LiveChannelModel(
    val id: String,
    val number: Int,
    val name: String,
    val category: LiveCategoryKey,
    val logoInitials: String,
    val accentColorHex: Long,
    val thumbnailUrl: String,
    val streamUrl: String,
    val fallbackStreamUrl: String,
    val resolutionBadge: String,
    val epgSchedule: List<EpgProgramModel>
)
