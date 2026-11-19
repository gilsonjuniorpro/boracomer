package com.boracomer.feature.restaurant.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.OrderStatusTransitions
import com.boracomer.core.restaurant.domain.RestaurantStoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RestaurantOrdersViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
    private val restaurantStoreRepository: RestaurantStoreRepository,
) : ViewModel() {

    val uiState: StateFlow<RestaurantOrdersUiState> = combine(
        orderRepository.observeOrders(),
        restaurantStoreRepository.isPaused,
        restaurantStoreRepository.soldOutMenuItemIds,
    ) { orders, paused, soldOut ->
        RestaurantOrdersUiState.Ready(
            storePaused = paused,
            managedRestaurantName = "Boteco do Centro",
            soldOutMenuItemIds = soldOut,
            incoming = orders.filter { it.status == OrderStatus.PLACED },
            active = orders.filter {
                it.status == OrderStatus.ACCEPTED ||
                    it.status == OrderStatus.PREPARING ||
                    it.status == OrderStatus.READY_FOR_PICKUP
            },
            awaitingHandoff = orders.filter {
                it.status == OrderStatus.OUT_FOR_DELIVERY && !it.collectedFromRestaurant
            },
            cancelled = orders.filter {
                it.status == OrderStatus.CANCELLED && !it.rejectionReason.isNullOrBlank()
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = RestaurantOrdersUiState.Loading,
    )

    fun onAdvanceOrder(orderId: OrderId) {
        viewModelScope.launch {
            val order = orderRepository.getOrder(orderId).getOrNull() ?: return@launch
            val next = OrderStatusTransitions.nextRestaurantStatus(order.status) ?: return@launch
            orderRepository.updateStatus(orderId, next)
        }
    }

    fun onToggleStorePaused(paused: Boolean) {
        viewModelScope.launch {
            restaurantStoreRepository.setPaused(paused)
        }
    }

    fun onToggleMenuItemSoldOut(menuItemId: MenuItemId, soldOut: Boolean) {
        viewModelScope.launch {
            restaurantStoreRepository.setMenuItemSoldOut(menuItemId, soldOut)
        }
    }

    fun onRejectOrder(orderId: OrderId, reason: String) {
        viewModelScope.launch {
            orderRepository.rejectOrder(orderId, reason)
        }
    }

    fun onBumpEta(orderId: OrderId, extraMinutes: Int) {
        viewModelScope.launch {
            val order = orderRepository.getOrder(orderId).getOrNull() ?: return@launch
            orderRepository.updateEta(
                orderId = orderId,
                etaMinutesMin = order.etaMinutesMin + extraMinutes,
                etaMinutesMax = order.etaMinutesMax + extraMinutes,
            )
        }
    }

    fun onConfirmCourierHandoff(orderId: OrderId) {
        viewModelScope.launch {
            orderRepository.markCollected(orderId)
        }
    }
}
