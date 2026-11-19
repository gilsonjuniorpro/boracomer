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
import com.boracomer.core.support.domain.SupportTicketId
import com.boracomer.core.support.domain.SupportTicketStatus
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
class OperationsOrdersViewModelTest {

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
    fun observeOrders_exposesAllOrders() = runTest(dispatcher) {
        val orders = listOf(
            sampleOrder("ord_1", OrderStatus.PLACED),
            sampleOrder("ord_2", OrderStatus.CANCELLED),
        )
        val viewModel = OperationsOrdersViewModel(
            FakeOrders(MutableStateFlow(orders)),
            FakeSupport(),
            InMemoryCoverageFeesRepository(),
            DemoNetworkSimulator(),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value as OperationsOrdersUiState.Ready
        assertThat(state.orders.map { it.id.value }).containsExactly("ord_1", "ord_2").inOrder()
    }

    @Test
    fun onCancelOrder_requestsCancelledStatus() = runTest(dispatcher) {
        val repo = FakeOrders(MutableStateFlow(listOf(sampleOrder("ord_1", OrderStatus.PREPARING))))
        val viewModel = OperationsOrdersViewModel(repo, FakeSupport(), InMemoryCoverageFeesRepository(), DemoNetworkSimulator())
        advanceUntilIdle()

        viewModel.onCancelOrder(OrderId("ord_1"))
        advanceUntilIdle()

        assertThat(repo.lastUpdated).isEqualTo(OrderId("ord_1") to OrderStatus.CANCELLED)
    }

    @Test
    fun onResolveSupportTicket_delegatesToRepository() = runTest(dispatcher) {
        val support = FakeSupport()
        val viewModel = OperationsOrdersViewModel(
            FakeOrders(MutableStateFlow(emptyList())),
            support,
            InMemoryCoverageFeesRepository(),
            DemoNetworkSimulator(),
        )
        advanceUntilIdle()

        viewModel.onResolveSupportTicket(SupportTicketId("sup_1"))
        advanceUntilIdle()

        assertThat(support.lastResolved).isEqualTo(SupportTicketId("sup_1"))
    }

    private fun sampleOrder(id: String, status: OrderStatus) = PlacedOrder(
        id = OrderId(id),
        restaurantId = RestaurantId("rst_demo"),
        restaurantName = "Demo Bistro",
        addressShortLine = "Rua Direita, 100 — Centro",
        paymentMethodId = PaymentMethodId("pay_pix_demo"),
        paymentMethodTitle = "PIX",
        total = Money.brl(2_998),
        etaMinutesMin = 25,
        etaMinutesMax = 45,
        placedAtEpochMillis = 1_700_000_001_000L,
        status = status,
    )

    private class FakeOrders(
        private val orders: MutableStateFlow<List<PlacedOrder>>,
    ) : OrderRepository {
        var lastUpdated: Pair<OrderId, OrderStatus>? = null

        override suspend fun placeOrder(paymentMethodId: PaymentMethodId, deliveryInstructions: String, tip: Money, promoCode: String, promoDiscount: Money, fulfillment: OrderFulfillment, scheduleDelayMinutes: Int) = error("unused")
        override suspend fun getOrder(orderId: OrderId) = error("unused")
        override fun observeOrder(orderId: OrderId): Flow<PlacedOrder?> =
            orders.map { list -> list.firstOrNull { it.id == orderId } }
        override fun observeOrders(): Flow<List<PlacedOrder>> = orders
        override suspend fun updateStatus(orderId: OrderId, status: OrderStatus): Result<PlacedOrder> {
            lastUpdated = orderId to status
            val updated = orders.value.map {
                if (it.id == orderId) it.copy(status = status) else it
            }
            orders.value = updated
            return Result.success(updated.first { it.id == orderId })
        }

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
        var lastResolved: SupportTicketId? = null

        override suspend fun openTicket(orderId: OrderId, issueType: SupportIssueType) = error("unused")
        override suspend fun resolveTicket(ticketId: SupportTicketId): Result<SupportTicket> {
            lastResolved = ticketId
            return Result.success(
                SupportTicket(
                    id = ticketId,
                    orderId = OrderId("ord_1"),
                    issueType = SupportIssueType.DELAY,
                    status = SupportTicketStatus.RESOLVED,
                    createdAtEpochMillis = 1_700_000_000_900L,
                ),
            )
        }
        override fun observeTicketsForOrder(orderId: OrderId) = flowOf(emptyList<SupportTicket>())
        override fun observeTickets() = flowOf(emptyList<SupportTicket>())
        override suspend fun clearAll() = Unit
    }
}
