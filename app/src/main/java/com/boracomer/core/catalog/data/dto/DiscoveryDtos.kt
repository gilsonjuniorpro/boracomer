package com.boracomer.core.catalog.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class DiscoverRestaurantsRequestDto(
    val query: String = "",
    val cuisine: String? = null,
    val maxPriceTier: Int? = null,
    val maxEtaMinutes: Int? = null,
)

@Serializable
data class DiscoverRestaurantsResponseDto(
    val restaurants: List<RestaurantSummaryDto>,
    val availableCuisines: List<String>,
)
