package com.boracomer.feature.courier.offers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.courier.domain.CourierAvailabilityRepository
import com.boracomer.core.courier.domain.CourierEarningsCalculator
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.UpdateOrderStatusError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CourierOffersViewModel @Inject constructor(
    private val availabilityRepository: CourierAvailabilityRepository,
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val pinDraft = MutableStateFlow("")
    private val pinError = MutableStateFlow(false)

    val uiState: StateFlow<CourierOffersUiState> = combine(
        availabilityRepository.isOnline,
        orderRepository.observeOrders(),
        pinDraft,
        pinError,
    ) { online, orders, draft, error ->
        CourierOffersUiState.Ready(
            isOnline = online,
            offers = if (online) {
                orders.filter { it.status == OrderStatus.READY_FOR_PICKUP }
            } else {
                emptyList()
            },
            activeDelivery = orders.firstOrNull { it.status == OrderStatus.OUT_FOR_DELIVERY },
            earnings = CourierEarningsCalculator.summarize(orders),
            pinDraft = draft,
            pinError = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = CourierOffersUiState.Loading,
    )

    fun onToggleOnline(online: Boolean) {
        viewModelScope.launch {
            availabilityRepository.setOnline(online)
        }
    }

    fun onAcceptOffer(orderId: OrderId) {
        viewModelScope.launch {
            orderRepository.updateStatus(orderId, OrderStatus.OUT_FOR_DELIVERY)
            pinDraft.value = ""
            pinError.value = false
        }
    }

    fun onMarkCollected(orderId: OrderId) {
        viewModelScope.launch {
            orderRepository.markCollected(orderId)
        }
    }

    fun onPinDraftChange(value: String) {
        pinDraft.value = value.filter { it.isDigit() }.take(4)
        pinError.value = false
    }

    fun onConfirmDelivery(orderId: OrderId) {
        viewModelScope.launch {
            val result = orderRepository.confirmDelivery(orderId, pinDraft.value)
            result.fold(
                onSuccess = {
                    pinDraft.value = ""
                    pinError.value = false
                },
                onFailure = { error ->
                    pinError.value = error is UpdateOrderStatusError.InvalidDeliveryPin
                },
            )
        }
    }
}
