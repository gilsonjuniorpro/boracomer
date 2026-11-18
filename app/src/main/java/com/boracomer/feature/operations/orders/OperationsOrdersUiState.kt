package com.boracomer.feature.operations.orders

import com.boracomer.core.order.domain.PlacedOrder

sealed interface OperationsOrdersUiState {
    data object Loading : OperationsOrdersUiState

    data class Ready(
        val orders: List<PlacedOrder>,
        val latencyMillis: Long,
        val forceFailure: Boolean,
    ) : OperationsOrdersUiState
}
