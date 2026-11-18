package com.boracomer.feature.customer.tracking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.OrderStatusTimeline
import com.boracomer.core.support.domain.SupportIssueType
import com.boracomer.core.support.domain.SupportRepository
import com.boracomer.core.support.domain.SupportTicketStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderTrackingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val orderRepository: OrderRepository,
    private val supportRepository: SupportRepository,
) : ViewModel() {

    private val orderId = OrderId(
        checkNotNull(savedStateHandle.get<String>("orderId")) {
            "orderId is required"
        },
    )

    private val selectedIssueType = MutableStateFlow<SupportIssueType?>(null)
    private val supportError = MutableStateFlow(false)

    val uiState: StateFlow<OrderTrackingUiState> = combine(
        orderRepository.observeOrder(orderId),
        supportRepository.observeTicketsForOrder(orderId),
        selectedIssueType,
        supportError,
    ) { order, tickets, issueType, error ->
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
                openTicket = tickets.firstOrNull { it.status == SupportTicketStatus.OPEN },
                selectedIssueType = issueType,
                supportError = error,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = OrderTrackingUiState.Loading,
    )

    fun onRateOrder(rating: Int) {
        viewModelScope.launch {
            orderRepository.rateOrder(orderId, rating)
        }
    }

    fun onSelectSupportIssue(issueType: SupportIssueType) {
        selectedIssueType.value = issueType
        supportError.value = false
    }

    fun onOpenSupportTicket() {
        val issueType = selectedIssueType.value ?: return
        viewModelScope.launch {
            val result = supportRepository.openTicket(orderId, issueType)
            supportError.value = result.isFailure
            if (result.isSuccess) {
                selectedIssueType.value = null
            }
        }
    }
}
