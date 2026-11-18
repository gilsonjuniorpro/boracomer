package com.boracomer.feature.operations.orders

import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.support.domain.SupportTicket

sealed interface OperationsOrdersUiState {
    data object Loading : OperationsOrdersUiState

    data class Ready(
        val orders: List<PlacedOrder>,
        val supportTickets: List<SupportTicket> = emptyList(),
        val latencyMillis: Long,
        val forceFailure: Boolean,
    ) : OperationsOrdersUiState
}
