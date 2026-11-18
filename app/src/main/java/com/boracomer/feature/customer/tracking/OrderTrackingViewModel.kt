package com.boracomer.feature.customer.tracking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.OrderStatusTimeline
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderTrackingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val orderId = OrderId(
        checkNotNull(savedStateHandle.get<String>("orderId")) {
            "orderId is required"
        },
    )

    val uiState: StateFlow<OrderTrackingUiState> = orderRepository.observeOrder(orderId)
        .map { order ->
            if (order == null) {
                OrderTrackingUiState.NotFound
            } else {
                val steps = if (order.status == OrderStatus.CANCELLED) {
                    listOf(OrderStatus.CANCELLED)
                } else {
                    OrderStatusTimeline.customerVisibleSteps
                }
                val index = when (order.status) {
                    OrderStatus.CANCELLED -> 0
                    else -> OrderStatusTimeline.indexOf(order.status).coerceAtLeast(0)
                }
                OrderTrackingUiState.Ready(
                    order = order,
                    steps = steps,
                    currentStepIndex = index,
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = OrderTrackingUiState.Loading,
        )

    fun onRateOrder(rating: Int) {
        viewModelScope.launch {
            orderRepository.rateOrder(orderId, rating)
        }
    }
}
