package com.boracomer.core.order.data

import com.boracomer.core.address.data.CoverageSeed
import com.boracomer.core.cart.data.InMemoryCartRepository
import com.boracomer.core.cart.data.NoOpCartSnapshotStore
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
import com.boracomer.core.order.domain.ReorderError
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryOrderReorderTest {

    private val clock = DemoClock { 1_700_000_000_500L }
    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }

    @Test
    fun reorder_restoresCartFromOrderLines() = runTest {
        val cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        val repository = InMemoryOrderRepository(
            checkoutRepository = FakeCheckoutRepository(Result.success(sampleQuote())),
            cartRepository = cartRepository,
            clock = clock,
            networkSimulator = network,
            notificationRepository = InMemoryDemoNotificationRepository(clock),
        )
        val order = repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()
        assertThat(cartRepository.cart.first().isEmpty).isTrue()
        assertThat(order.lines).hasSize(1)

        val cart = repository.reorder(order.id).getOrThrow()
        assertThat(cart.restaurantName).isEqualTo("Demo Bistro")
        assertThat(cart.lines).hasSize(1)
        assertThat(cart.lines.single().name).isEqualTo("Prato demo")
        assertThat(cart.lines.single().quantity).isEqualTo(2)
        assertThat(cartRepository.cart.first().isEmpty).isFalse()
    }

    @Test
    fun reorder_missingOrderFails() = runTest {
        val repository = InMemoryOrderRepository(
            checkoutRepository = FakeCheckoutRepository(Result.success(sampleQuote())),
            cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore),
            clock = clock,
            networkSimulator = network,
            notificationRepository = InMemoryDemoNotificationRepository(clock),
        )
        assertThat(repository.reorder(OrderId("ord_missing")).exceptionOrNull())
            .isInstanceOf(ReorderError.NotFound::class.java)
    }

    private fun sampleQuote(): CheckoutQuote {
        val address = CoverageSeed.demoAddresses.first()
        val line = CartLine(
            id = CartLineId("line_1"),
            menuItemId = MenuItemId("itm_1"),
            name = "Prato demo",
            unitPrice = Money.brl(2_000),
            quantity = 2,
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
            subtotal = Money.brl(4_000),
            deliveryFee = Money.brl(799),
            serviceFee = Money.brl(199),
            total = Money.brl(4_998),
        )
    }

    private class FakeCheckoutRepository(
        private val quoteResult: Result<CheckoutQuote>,
    ) : CheckoutRepository {
        override suspend fun quote(fulfillment: OrderFulfillment): Result<CheckoutQuote> = quoteResult
    }
}
