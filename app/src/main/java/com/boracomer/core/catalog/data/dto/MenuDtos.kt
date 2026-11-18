package com.boracomer.core.catalog.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ModifierOptionDto(
    val id: String,
    val name: String,
    val priceDeltaMinor: Long,
    val currencyCode: String,
)

@Serializable
data class ModifierGroupDto(
    val id: String,
    val name: String,
    val required: Boolean,
    val minSelections: Int,
    val maxSelections: Int,
    val options: List<ModifierOptionDto>,
)

@Serializable
data class MenuItemDto(
    val id: String,
    val name: String,
    val description: String,
    val basePriceMinor: Long,
    val currencyCode: String,
    val available: Boolean,
    val allergens: List<String> = emptyList(),
    val photoUrl: String? = null,
    val modifierGroups: List<ModifierGroupDto> = emptyList(),
)

@Serializable
data class MenuCategoryDto(
    val id: String,
    val name: String,
    val items: List<MenuItemDto>,
)

@Serializable
data class RestaurantMenuResponseDto(
    val restaurantId: String,
    val categories: List<MenuCategoryDto>,
)

@Serializable
data class RestaurantResponseDto(
    val restaurant: RestaurantSummaryDto,
)
