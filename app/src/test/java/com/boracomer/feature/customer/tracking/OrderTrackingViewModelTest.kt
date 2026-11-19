package com.boracomer.feature.customer.tracking

import androidx.lifecycle.SavedStateHandle
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.OrderStatusTimeline
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.payment.domain.PaymentMethodId
import com.boracomer.core.support.domain.SupportIssueType
import com.boracomer.core.support.domain.SupportRepository
import com.boracomer.core.support.domain.SupportTicket
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrderTrackingViewModelTest {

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
    fun observeOrder_mapsReadyTimeline() = runTest(dispatcher) {
        val order = sampleOrder(OrderStatus.PREPARING)
        val viewModel = OrderTrackingViewModel(
            SavedStateHandle(mapOf("orderId" to order.id.value)),
            FakeOrderRepository(MutableStateFlow(order)),
            FakeSupportRepository(),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value as OrderTrackingUiState.Ready
        assertThat(state.steps).isEqualTo(OrderStatusTimeline.customerVisibleSteps)
        assertThat(state.currentStepIndex).isEqualTo(2)
    }

    @Test
    fun observeOrder_missing_mapsNotFound() = runTest(dispatcher) {
        val viewModel = OrderTrackingViewModel(
            SavedStateHandle(mapOf("orderId" to "ord_missing")),
            FakeOrderRepository(MutableStateFlow(null)),
            FakeSupportRepository(),
        )
        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(OrderTrackingUiState.NotFound)
    }

    private fun sampleOrder(status: OrderStatus) = PlacedOrder(
        id = OrderId("ord_1"),
        restaurantId = RestaurantId("rst_demo"),
        restaurantName = "Demo Bistro",
        addressShortLine = "Rua Direita, 100 — Centro",
        paymentMethodId = PaymentMethodId("pay_pix_demo"),
        paymentMethodTitle = "PIX",
        total = Money.brl(2_998),
        etaMinutesMin = 25,
        etaMinutesMax = 45,
        placedAtEpochMillis = 1_700_000_000_600L,
        status = status,
    )

    private class FakeOrderRepository(
        private val orderFlow: MutableStateFlow<PlacedOrder?>,
    ) : OrderRepository {
        override suspend fun placeOrder(paymentMethodId: PaymentMethodId, deliveryInstructions: String, tip: Money, promoCode: String, promoDiscount: Money, fulfillment: OrderFulfillment, scheduleDelayMinutes: Int) = error("unused")
        override suspend fun getOrder(orderId: OrderId) = error("unused")
        override fun observeOrder(orderId: OrderId): Flow<PlacedOrder?> = orderFlow
        override fun observeOrders(): Flow<List<PlacedOrder>> = flowOf(emptyList())
        override suspend fun updateStatus(orderId: OrderId, status: com.boracomer.core.order.domain.OrderStatus) = error("unused")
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

    private class FakeSupportRepository : SupportRepository {
        override suspend fun openTicket(orderId: OrderId, issueType: SupportIssueType) = error("unused")
        override suspend fun resolveTicket(ticketId: com.boracomer.core.support.domain.SupportTicketId) =
            error("unused")
        override fun observeTicketsForOrder(orderId: OrderId): Flow<List<SupportTicket>> = flowOf(emptyList())
        override fun observeTickets(): Flow<List<SupportTicket>> = flowOf(emptyList())
        override suspend fun clearAll() = Unit
    }
}
