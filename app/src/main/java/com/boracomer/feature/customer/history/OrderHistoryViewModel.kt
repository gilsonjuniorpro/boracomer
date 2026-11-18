package com.boracomer.feature.customer.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderHistoryViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val reorderInFlight = MutableStateFlow(false)
    private val reorderError = MutableStateFlow(false)
    private val _events = MutableSharedFlow<OrderHistoryEvent>()
    val events = _events.asSharedFlow()

    val uiState: StateFlow<OrderHistoryUiState> = combine(
        orderRepository.observeOrders(),
        reorderInFlight,
        reorderError,
    ) { orders, inFlight, error ->
        OrderHistoryUiState.Ready(
            orders = orders,
            reorderInFlight = inFlight,
            reorderError = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = OrderHistoryUiState.Loading,
    )

    fun onReorder(orderId: OrderId) {
        viewModelScope.launch {
            reorderError.value = false
            reorderInFlight.value = true
            val result = orderRepository.reorder(orderId)
            reorderInFlight.value = false
            if (result.isSuccess) {
                _events.emit(OrderHistoryEvent.OpenCart)
            } else {
                reorderError.value = true
            }
        }
    }
}

sealed interface OrderHistoryEvent {
    data object OpenCart : OrderHistoryEvent
}
