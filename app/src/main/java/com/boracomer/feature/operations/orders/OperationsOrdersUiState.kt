package com.boracomer.feature.operations.orders

import com.boracomer.core.address.domain.CoverageFees
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.support.domain.SupportTicket

sealed interface OperationsOrdersUiState {
    data object Loading : OperationsOrdersUiState

    data class Ready(
        val orders: List<PlacedOrder>,
        val supportTickets: List<SupportTicket> = emptyList(),
        val coverageFees: CoverageFees = CoverageFees.defaults,
        val latencyMillis: Long,
        val forceFailure: Boolean,
    ) : OperationsOrdersUiState
}
