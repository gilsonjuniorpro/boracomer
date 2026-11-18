package com.boracomer.feature.customer.history

import com.boracomer.core.order.domain.PlacedOrder

sealed interface OrderHistoryUiState {
    data object Loading : OrderHistoryUiState

    data class Ready(
        val orders: List<PlacedOrder>,
        val reorderInFlight: Boolean = false,
        val reorderError: Boolean = false,
    ) : OrderHistoryUiState
}
