package com.boracomer.feature.restaurant.orders

import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.restaurant.domain.RestaurantSoldOutPresets

sealed interface RestaurantOrdersUiState {
    data object Loading : RestaurantOrdersUiState

    data class Ready(
        val storePaused: Boolean,
        val managedRestaurantName: String,
        val soldOutMenuItemIds: Set<MenuItemId> = emptySet(),
        val soldOutPresets: List<RestaurantSoldOutPresets.Item> = RestaurantSoldOutPresets.managedItems,
        val incoming: List<PlacedOrder>,
        val active: List<PlacedOrder>,
        val awaitingHandoff: List<PlacedOrder> = emptyList(),
        val cancelled: List<PlacedOrder> = emptyList(),
    ) : RestaurantOrdersUiState
}
