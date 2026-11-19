package com.boracomer.core.order.data

import com.boracomer.core.address.data.CoverageSeed
import com.boracomer.core.cart.data.InMemoryCartRepository
import com.boracomer.core.cart.data.NoOpCartSnapshotStore
import com.boracomer.core.cart.domain.AddCartItemRequest
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.checkout.domain.CheckoutQuote
import com.boracomer.core.checkout.domain.CheckoutRepository
import com.boracomer.core.demo.DemoClock
import com.boracomer.core.notification.data.InMemoryDemoNotificationRepository
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.PlaceOrderError
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.boracomer.core.payment.domain.PaymentMethodId
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryOrderRepositoryTest {

    private val clock = DemoClock { 1_700_000_000_500L }
    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }

    @Test
    fun placeOrder_persistsOrderAndClearsCart() = runTest {
        val cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        cartRepository.addItem(sampleCartRequest())
        assertThat(cartRepository.cart.first().isEmpty).isFalse()

        val quote = sampleQuote()
        val repository = InMemoryOrderRepository(
            checkoutRepository = FakeCheckoutRepository(Result.success(quote)),
            cartRepository = cartRepository,
            clock = clock,
            networkSimulator = network,
            notificationRepository = InMemoryDemoNotificationRepository(clock),
        )

        val result = repository.placeOrder(PaymentMethodSeed.defaultSelection().id)

        assertThat(result.isSuccess).isTrue()
        val order = result.getOrThrow()
        assertThat(order.restaurantName).isEqualTo("Demo Bistro")
        assertThat(order.paymentMethodTitle).isEqualTo("PIX")
        assertThat(order.total.amountMinor).isEqualTo(2_998)
        assertThat(cartRepository.cart.first().isEmpty).isTrue()

        val fetched = repository.getOrder(order.id).getOrThrow()
        assertThat(fetched.id).isEqualTo(order.id)
    }

    @Test
    fun placeOrder_invalidPayment_fails() = runTest {
        val repository = InMemoryOrderRepository(
            checkoutRepository = FakeCheckoutRepository(Result.success(sampleQuote())),
            cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore),
            clock = clock,
            networkSimulator = network,
            notificationRepository = InMemoryDemoNotificationRepository(clock),
        )

        val result = repository.placeOrder(PaymentMethodId("pay_unknown"))

        assertThat(result.exceptionOrNull()).isEqualTo(PlaceOrderError.InvalidPaymentMethod)
    }

    @Test
    fun getOrder_unknownId_fails() = runTest {
        val repository = InMemoryOrderRepository(
            checkoutRepository = FakeCheckoutRepository(Result.success(sampleQuote())),
            cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore),
            clock = clock,
            networkSimulator = network,
            notificationRepository = InMemoryDemoNotificationRepository(clock),
        )

        val result = repository.getOrder(OrderId("ord_missing"))

        assertThat(result.isFailure).isTrue()
    }

    private fun sampleCartRequest() = AddCartItemRequest(
        restaurantId = RestaurantId("rst_demo"),
        restaurantName = "Demo Bistro",
        menuItemId = MenuItemId("itm_1"),
        name = "Prato demo",
        unitPrice = Money.brl(2_000),
        quantity = 1,
        notes = "",
        selectedModifiers = emptyList(),
    )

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

    @Test
    fun clearAll_wipesOrders() = runTest {
        val cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        cartRepository.addItem(sampleCartRequest())
        val repository = InMemoryOrderRepository(
            checkoutRepository = FakeCheckoutRepository(Result.success(sampleQuote())),
            cartRepository = cartRepository,
            clock = clock,
            networkSimulator = network,
            notificationRepository = InMemoryDemoNotificationRepository(clock),
        )
        val order = repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()
        assertThat(repository.observeOrders().first()).isNotEmpty()

        repository.clearAll()

        assertThat(repository.observeOrders().first()).isEmpty()
        assertThat(repository.getOrder(order.id).isFailure).isTrue()
    }

    private class FakeCheckoutRepository(
        private val quoteResult: Result<CheckoutQuote>,
    ) : CheckoutRepository {
        override suspend fun quote(fulfillment: OrderFulfillment): Result<CheckoutQuote> = quoteResult
    }
}
