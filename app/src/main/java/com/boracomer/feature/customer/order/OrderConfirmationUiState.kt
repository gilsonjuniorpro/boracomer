package com.boracomer.feature.customer.order

import com.boracomer.core.order.domain.PlacedOrder

sealed interface OrderConfirmationUiState {
    data object Loading : OrderConfirmationUiState

    data class Ready(
        val order: PlacedOrder,
    ) : OrderConfirmationUiState

    data object NotFound : OrderConfirmationUiState
}
