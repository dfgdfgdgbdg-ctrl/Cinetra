package com.example.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoute {
    @Serializable
    data object Splash : AppRoute

    @Serializable
    data object EnterName : AppRoute

    @Serializable
    data object MainShell : AppRoute

    @Serializable
    data class Details(val mediaId: String) : AppRoute

    @Serializable
    data class VodPlayer(
        val mediaId: String,
        val episodeId: String? = null
    ) : AppRoute

    @Serializable
    data class LivePlayer(val channelId: String) : AppRoute
}
