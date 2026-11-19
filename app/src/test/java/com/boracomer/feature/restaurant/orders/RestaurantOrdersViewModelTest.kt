package com.boracomer.feature.restaurant.orders

import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.domain.PaymentMethodId
import com.boracomer.core.restaurant.data.InMemoryRestaurantStoreRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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
class RestaurantOrdersViewModelTest {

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
    fun observeOrders_splitsIncomingAndActive() = runTest(dispatcher) {
        val orders = listOf(
            sampleOrder("ord_1", OrderStatus.PLACED, placedAt = 3),
            sampleOrder("ord_2", OrderStatus.PREPARING, placedAt = 2),
            sampleOrder("ord_3", OrderStatus.DELIVERED, placedAt = 1),
        )
        val viewModel = RestaurantOrdersViewModel(
            FakeOrderRepository(MutableStateFlow(orders)),
            InMemoryRestaurantStoreRepository(),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value as RestaurantOrdersUiState.Ready
        assertThat(state.incoming.map { it.id.value }).containsExactly("ord_1")
        assertThat(state.active.map { it.id.value }).containsExactly("ord_2")
    }

    @Test
    fun observeOrders_listsCancelledWithReason() = runTest(dispatcher) {
        val orders = listOf(
            sampleOrder("ord_1", OrderStatus.CANCELLED, placedAt = 2).copy(rejectionReason = "Sem ingredientes"),
            sampleOrder("ord_2", OrderStatus.CANCELLED, placedAt = 1),
            sampleOrder("ord_3", OrderStatus.PLACED, placedAt = 3),
        )
        val viewModel = RestaurantOrdersViewModel(
            FakeOrderRepository(MutableStateFlow(orders)),
            InMemoryRestaurantStoreRepository(),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value as RestaurantOrdersUiState.Ready
        assertThat(state.cancelled.map { it.id.value }).containsExactly("ord_1")
    }

    @Test
    fun onToggleMenuItemSoldOut_updatesUiState() = runTest(dispatcher) {
        val store = InMemoryRestaurantStoreRepository()
        val viewModel = RestaurantOrdersViewModel(
            FakeOrderRepository(MutableStateFlow(emptyList())),
            store,
        )
        advanceUntilIdle()
        val itemId = MenuItemId("itm_bolinho_bacalhau")

        viewModel.onToggleMenuItemSoldOut(itemId, soldOut = true)
        advanceUntilIdle()

        val state = viewModel.uiState.value as RestaurantOrdersUiState.Ready
        assertThat(state.soldOutMenuItemIds).containsExactly(itemId)
        assertThat(store.soldOutMenuItemIds.first()).containsExactly(itemId)
    }

    private fun sampleOrder(id: String, status: OrderStatus, placedAt: Long) = PlacedOrder(
        id = OrderId(id),
        restaurantId = RestaurantId("rst_boteco_do_centro"),
        restaurantName = "Boteco do Centro",
        addressShortLine = "Rua Direita, 100 — Centro",
        paymentMethodId = PaymentMethodId("pay_pix_demo"),
        paymentMethodTitle = "PIX",
        total = Money.brl(2_998),
        etaMinutesMin = 25,
        etaMinutesMax = 45,
        placedAtEpochMillis = placedAt,
        status = status,
    )

    private class FakeOrderRepository(
        private val orders: MutableStateFlow<List<PlacedOrder>>,
    ) : OrderRepository {
        override suspend fun placeOrder(paymentMethodId: PaymentMethodId, deliveryInstructions: String, tip: Money, promoCode: String, promoDiscount: Money, fulfillment: OrderFulfillment, scheduleDelayMinutes: Int) = error("unused")
        override suspend fun getOrder(orderId: OrderId) = error("unused")
        override fun observeOrder(orderId: OrderId): Flow<PlacedOrder?> =
            orders.map { list -> list.firstOrNull { it.id == orderId } }
        override fun observeOrders(): Flow<List<PlacedOrder>> = orders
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
}

