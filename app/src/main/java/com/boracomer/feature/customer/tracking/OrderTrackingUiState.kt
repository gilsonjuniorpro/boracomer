package com.boracomer.feature.customer.tracking

import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlacedOrder

sealed interface OrderTrackingUiState {
    data object Loading : OrderTrackingUiState

    data class Ready(
        val order: PlacedOrder,
        val steps: List<OrderStatus>,
        val currentStepIndex: Int,
    ) : OrderTrackingUiState

    data object NotFound : OrderTrackingUiState
}
