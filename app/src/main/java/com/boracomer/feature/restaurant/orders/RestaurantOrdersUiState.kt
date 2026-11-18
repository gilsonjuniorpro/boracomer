package com.boracomer.feature.restaurant.orders

import com.boracomer.core.order.domain.PlacedOrder

sealed interface RestaurantOrdersUiState {
    data object Loading : RestaurantOrdersUiState

    data class Ready(
        val storePaused: Boolean,
        val managedRestaurantName: String,
        val incoming: List<PlacedOrder>,
        val active: List<PlacedOrder>,
        val awaitingHandoff: List<PlacedOrder> = emptyList(),
        val cancelled: List<PlacedOrder> = emptyList(),
    ) : RestaurantOrdersUiState
}
