package com.boracomer.feature.restaurant.orders

import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.payment.domain.PaymentMethodId
import com.boracomer.core.restaurant.data.InMemoryRestaurantStoreRepository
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
class RestaurantOrdersRejectViewModelTest {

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
    fun onRejectOrder_cancelsPlacedOrder() = runTest(dispatcher) {
        val order = sampleOrder(OrderStatus.PLACED)
        val repo = FakeOrders(MutableStateFlow(listOf(order)))
        val viewModel = RestaurantOrdersViewModel(repo, InMemoryRestaurantStoreRepository())
        advanceUntilIdle()

        viewModel.onRejectOrder(order.id)
        advanceUntilIdle()

        assertThat(repo.lastStatus).isEqualTo(OrderStatus.CANCELLED)
    }

    @Test
    fun onRejectOrder_ignoresNonPlaced() = runTest(dispatcher) {
        val order = sampleOrder(OrderStatus.PREPARING)
        val repo = FakeOrders(MutableStateFlow(listOf(order)))
        val viewModel = RestaurantOrdersViewModel(repo, InMemoryRestaurantStoreRepository())
        advanceUntilIdle()

        viewModel.onRejectOrder(order.id)
        advanceUntilIdle()

        assertThat(repo.lastStatus).isNull()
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
        placedAtEpochMillis = 1_700_000_001_200L,
        status = status,
    )

    private class FakeOrders(
        private val orders: MutableStateFlow<List<PlacedOrder>>,
    ) : OrderRepository {
        var lastStatus: OrderStatus? = null
        override suspend fun placeOrder(paymentMethodId: PaymentMethodId) = error("unused")
        override suspend fun getOrder(orderId: OrderId): Result<PlacedOrder> =
            Result.success(orders.value.first { it.id == orderId })
        override fun observeOrder(orderId: OrderId): Flow<PlacedOrder?> =
            orders.map { list -> list.firstOrNull { it.id == orderId } }
        override fun observeOrders(): Flow<List<PlacedOrder>> = orders
        override suspend fun updateStatus(orderId: OrderId, status: OrderStatus): Result<PlacedOrder> {
            lastStatus = status
            return Result.success(orders.value.first { it.id == orderId }.copy(status = status))
        }

        override suspend fun confirmDelivery(orderId: OrderId, pin: String) = error("unused")
        override suspend fun reorder(orderId: OrderId) = error("unused")
        override suspend fun refundOrder(orderId: OrderId) = error("unused")
    }
}
