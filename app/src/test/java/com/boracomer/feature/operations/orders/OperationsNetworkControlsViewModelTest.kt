package com.boracomer.feature.operations.orders

import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.address.data.InMemoryCoverageFeesRepository
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.domain.PaymentMethodId
import com.boracomer.core.support.domain.SupportIssueType
import com.boracomer.core.support.domain.SupportRepository
import com.boracomer.core.support.domain.SupportTicket
import kotlinx.coroutines.flow.flowOf
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OperationsNetworkControlsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun networkControls_updateReadyState() = runTest(dispatcher) {
        val simulator = DemoNetworkSimulator()
        val viewModel = OperationsOrdersViewModel(
            FakeOrders(MutableStateFlow(emptyList())),
            FakeSupport(),
            InMemoryCoverageFeesRepository(),
            simulator,
        )
        advanceUntilIdle()

        viewModel.onLatencySelected(3_000L)
        viewModel.onForceFailureChanged(true)
        advanceUntilIdle()

        val state = viewModel.uiState.value as OperationsOrdersUiState.Ready
        assertThat(state.latencyMillis).isEqualTo(3_000L)
        assertThat(state.forceFailure).isTrue()
        assertThat(simulator.latencyMillis).isEqualTo(3_000L)
        assertThat(simulator.forceFailure).isTrue()
    }

    private class FakeOrders(
        private val orders: MutableStateFlow<List<PlacedOrder>>,
    ) : OrderRepository {
        override suspend fun placeOrder(paymentMethodId: PaymentMethodId, deliveryInstructions: String, tip: Money, promoCode: String, promoDiscount: Money, fulfillment: OrderFulfillment, scheduleDelayMinutes: Int) = error("unused")
        override suspend fun getOrder(orderId: OrderId) = error("unused")
        override fun observeOrder(orderId: OrderId): Flow<PlacedOrder?> =
            orders.map { list -> list.firstOrNull { it.id == orderId } }
        override fun observeOrders(): Flow<List<PlacedOrder>> = orders
        override suspend fun updateStatus(orderId: OrderId, status: OrderStatus) = error("unused")
        override suspend fun confirmDelivery(orderId: OrderId, pin: String) = error("unused")
        override suspend fun reorder(orderId: OrderId) = error("unused")
        override suspend fun refundOrder(orderId: OrderId) = error("unused")
        override suspend fun rejectOrder(orderId: OrderId, reason: String) = error("unused")
        override suspend fun rateOrder(orderId: OrderId, rating: Int) = error("unused")
        override suspend fun updateEta(orderId: OrderId, etaMinutesMin: Int, etaMinutesMax: Int) = error("unused")
        override suspend fun markCollected(orderId: OrderId) = error("unused")
        override suspend fun redistributeCourier(orderId: OrderId) = error("unused")
        override suspend fun clearAll() = Unit
    }

    private class FakeSupport : SupportRepository {
        override suspend fun openTicket(orderId: OrderId, issueType: SupportIssueType) = error("unused")
        override suspend fun resolveTicket(ticketId: com.boracomer.core.support.domain.SupportTicketId) =
            error("unused")
        override fun observeTicketsForOrder(orderId: OrderId) = flowOf(emptyList<SupportTicket>())
        override fun observeTickets() = flowOf(emptyList<SupportTicket>())
        override suspend fun clearAll() = Unit
    }
}
