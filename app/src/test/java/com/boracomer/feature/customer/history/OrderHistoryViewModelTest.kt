package com.boracomer.feature.customer.history

import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.domain.PaymentMethodId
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
class OrderHistoryViewModelTest {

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
    fun observeOrders_exposesHistory() = runTest(dispatcher) {
        val orders = listOf(
            sampleOrder("ord_2"),
            sampleOrder("ord_1"),
        )
        val viewModel = OrderHistoryViewModel(FakeOrders(MutableStateFlow(orders)))
        advanceUntilIdle()

        val state = viewModel.uiState.value as OrderHistoryUiState.Ready
        assertThat(state.orders.map { it.id.value }).containsExactly("ord_2", "ord_1").inOrder()
    }

    private fun sampleOrder(id: String) = PlacedOrder(
        id = OrderId(id),
        restaurantId = RestaurantId("rst_demo"),
        restaurantName = "Demo Bistro",
        addressShortLine = "Rua Direita, 100 — Centro",
        paymentMethodId = PaymentMethodId("pay_pix_demo"),
        paymentMethodTitle = "PIX",
        total = Money.brl(2_998),
        etaMinutesMin = 25,
        etaMinutesMax = 45,
        placedAtEpochMillis = 1_700_000_001_100L,
        status = OrderStatus.DELIVERED,
    )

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
}
