package com.boracomer.feature.operations.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.address.domain.CoverageFees
import com.boracomer.core.address.domain.CoverageFeesRepository
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.support.domain.SupportRepository
import com.boracomer.core.support.domain.SupportTicketId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OperationsOrdersViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
    private val supportRepository: SupportRepository,
    private val coverageFeesRepository: CoverageFeesRepository,
    private val networkSimulator: DemoNetworkSimulator,
) : ViewModel() {

    val uiState: StateFlow<OperationsOrdersUiState> = combine(
        orderRepository.observeOrders(),
        supportRepository.observeTickets(),
        coverageFeesRepository.fees,
        networkSimulator.latencyMillisFlow,
        networkSimulator.forceFailureFlow,
    ) { orders, tickets, fees, latency, forceFailure ->
        OperationsOrdersUiState.Ready(
            orders = orders,
            supportTickets = tickets,
            coverageFees = fees,
            latencyMillis = latency,
            forceFailure = forceFailure,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = OperationsOrdersUiState.Loading,
    )

    fun onCancelOrder(orderId: OrderId) {
        viewModelScope.launch {
            orderRepository.updateStatus(orderId, OrderStatus.CANCELLED)
        }
    }

    fun onRefundOrder(orderId: OrderId) {
        viewModelScope.launch {
            orderRepository.refundOrder(orderId)
        }
    }

    fun onRedistributeCourier(orderId: OrderId) {
        viewModelScope.launch {
            orderRepository.redistributeCourier(orderId)
        }
    }

    fun onResolveSupportTicket(ticketId: SupportTicketId) {
        viewModelScope.launch {
            supportRepository.resolveTicket(ticketId)
        }
    }

    fun onCoverageFeesSelected(fees: CoverageFees) {
        viewModelScope.launch {
            coverageFeesRepository.setFees(fees)
        }
    }

    fun onLatencySelected(latencyMillis: Long) {
        networkSimulator.latencyMillis = latencyMillis
    }

    fun onForceFailureChanged(enabled: Boolean) {
        networkSimulator.forceFailure = enabled
    }
}
