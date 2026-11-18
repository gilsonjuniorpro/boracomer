package com.boracomer.feature.restaurant.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class RestaurantOrdersViewModel @Inject constructor(
    orderRepository: OrderRepository,
) : ViewModel() {

    val uiState: StateFlow<RestaurantOrdersUiState> = orderRepository.observeOrders()
        .map { orders ->
            RestaurantOrdersUiState.Ready(
                incoming = orders.filter { it.status == OrderStatus.PLACED },
                active = orders.filter {
                    it.status == OrderStatus.ACCEPTED ||
                        it.status == OrderStatus.PREPARING ||
                        it.status == OrderStatus.READY_FOR_PICKUP
                },
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = RestaurantOrdersUiState.Loading,
        )
}
