package com.boracomer.feature.operations.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OperationsOrdersViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
) : ViewModel() {

    val uiState: StateFlow<OperationsOrdersUiState> = orderRepository.observeOrders()
        .map { OperationsOrdersUiState.Ready(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = OperationsOrdersUiState.Loading,
        )

    fun onCancelOrder(orderId: OrderId) {
        viewModelScope.launch {
            orderRepository.updateStatus(orderId, OrderStatus.CANCELLED)
        }
    }
}
