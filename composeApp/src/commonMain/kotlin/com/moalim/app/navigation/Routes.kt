package com.moalim.app.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data class DetailsRoute(
    val title: String,
    val platformName: String,
)
