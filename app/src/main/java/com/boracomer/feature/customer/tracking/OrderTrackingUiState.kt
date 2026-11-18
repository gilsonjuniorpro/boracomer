package com.boracomer.feature.customer.tracking

import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.support.domain.SupportIssueType
import com.boracomer.core.support.domain.SupportTicket

sealed interface OrderTrackingUiState {
    data object Loading : OrderTrackingUiState

    data class Ready(
        val order: PlacedOrder,
        val steps: List<OrderStatus>,
        val currentStepIndex: Int,
        val openTicket: SupportTicket? = null,
        val selectedIssueType: SupportIssueType? = null,
        val supportError: Boolean = false,
    ) : OrderTrackingUiState

    data object NotFound : OrderTrackingUiState
}
