package com.boracomer.feature.restaurant.orders

import com.boracomer.core.order.domain.PlacedOrder

sealed interface RestaurantOrdersUiState {
    data object Loading : RestaurantOrdersUiState

    data class Ready(
        val incoming: List<PlacedOrder>,
        val active: List<PlacedOrder>,
    ) : RestaurantOrdersUiState
}
