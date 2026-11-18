package com.boracomer.core.catalog.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RestaurantSummaryDto(
    val id: String,
    val name: String,
    val cuisine: String,
    val availability: String,
    val fulfillmentMode: String,
    val etaMinutesMin: Int,
    val etaMinutesMax: Int,
    val deliveryFeeMinor: Long,
    val currencyCode: String,
    val priceTier: Int,
)

@Serializable
data class ListRestaurantsResponseDto(
    val restaurants: List<RestaurantSummaryDto>,
)

@Serializable
data class CatalogErrorDto(
    val code: String,
    val message: String,
)
