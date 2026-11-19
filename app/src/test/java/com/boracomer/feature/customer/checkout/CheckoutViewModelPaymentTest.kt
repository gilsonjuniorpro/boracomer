package com.boracomer.feature.customer.checkout

import com.boracomer.core.address.data.CoverageSeed
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.checkout.domain.CheckoutQuote
import com.boracomer.core.checkout.domain.CheckoutRepository
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.boracomer.core.payment.domain.PaymentMethodId
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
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
class CheckoutViewModelPaymentTest {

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
    fun refresh_defaultsToFirstPaymentMethod() = runTest(dispatcher) {
        val viewModel = CheckoutViewModel(
            FakeCheckoutRepository(sampleQuote()),
            UnusedOrderRepository(),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value as CheckoutUiState.Ready
        assertThat(state.selectedPaymentMethodId)
            .isEqualTo(PaymentMethodSeed.defaultSelection().id)
        assertThat(state.paymentMethods).hasSize(3)
    }

    @Test
    fun onSelectPaymentMethod_updatesReadyState() = runTest(dispatcher) {
        val viewModel = CheckoutViewModel(
            FakeCheckoutRepository(sampleQuote()),
            UnusedOrderRepository(),
        )
        advanceUntilIdle()

        val cardId = PaymentMethodId("pay_card_demo")
        viewModel.onSelectPaymentMethod(cardId)
        advanceUntilIdle()

        val state = viewModel.uiState.first { ready ->
            ready is CheckoutUiState.Ready && ready.selectedPaymentMethodId == cardId
        } as CheckoutUiState.Ready
        assertThat(state.selectedPaymentMethod.title).contains("Cartão")
    }

    @Test
    fun onSelectPaymentMethod_ignoresUnknownId() = runTest(dispatcher) {
        val viewModel = CheckoutViewModel(
            FakeCheckoutRepository(sampleQuote()),
            UnusedOrderRepository(),
        )
        advanceUntilIdle()
        val before = (viewModel.uiState.value as CheckoutUiState.Ready).selectedPaymentMethodId

        viewModel.onSelectPaymentMethod(PaymentMethodId("pay_unknown"))
        advanceUntilIdle()

        val after = (viewModel.uiState.value as CheckoutUiState.Ready).selectedPaymentMethodId
        assertThat(after).isEqualTo(before)
    }

    private fun sampleQuote(): CheckoutQuote {
        val address = CoverageSeed.demoAddresses.first()
        val line = CartLine(
            id = CartLineId("line_1"),
            menuItemId = MenuItemId("itm_1"),
            name = "Prato demo",
            unitPrice = Money.brl(2_000),
            quantity = 1,
            notes = "",
            selectedModifiers = emptyList(),
        )
        return CheckoutQuote(
            restaurantId = RestaurantId("rst_demo"),
            restaurantName = "Demo Bistro",
            address = address,
            coverageAreaName = "Centro",
            etaMinutesMin = 25,
            etaMinutesMax = 45,
            lines = listOf(line),
            subtotal = Money.brl(2_000),
            deliveryFee = Money.brl(799),
            serviceFee = Money.brl(199),
            total = Money.brl(2_998),
        )
    }

    private class FakeCheckoutRepository(
        private val quote: CheckoutQuote,
    ) : CheckoutRepository {
        override suspend fun quote(fulfillment: OrderFulfillment): Result<CheckoutQuote> = Result.success(quote)
    }

    private class UnusedOrderRepository : OrderRepository {
        override suspend fun placeOrder(paymentMethodId: PaymentMethodId, deliveryInstructions: String, tip: Money, promoCode: String, promoDiscount: Money, fulfillment: OrderFulfillment, scheduleDelayMinutes: Int): Result<PlacedOrder> {
            error("placeOrder should not be called in payment selection tests")
        }

        override suspend fun getOrder(orderId: OrderId): Result<PlacedOrder> {
            error("getOrder should not be called in payment selection tests")
        }

        override fun observeOrder(orderId: OrderId): Flow<PlacedOrder?> = flowOf(null)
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
}
