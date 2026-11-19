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
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.UpdateOrderStatusError
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.concurrent.atomic.AtomicLong

class InMemoryOrderUpdateStatusTest {

    private val now = AtomicLong(1_700_000_000_800L)
    private val clock = DemoClock { now.getAndIncrement() }
    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }

    @Test
    fun updateStatus_advancesRestaurantPath() = runTest {
        val repository = repository()
        val order = repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()

        assertThat(repository.updateStatus(order.id, OrderStatus.ACCEPTED).getOrThrow().status)
            .isEqualTo(OrderStatus.ACCEPTED)
        assertThat(repository.updateStatus(order.id, OrderStatus.PREPARING).getOrThrow().status)
            .isEqualTo(OrderStatus.PREPARING)
        assertThat(repository.updateStatus(order.id, OrderStatus.READY_FOR_PICKUP).getOrThrow().status)
            .isEqualTo(OrderStatus.READY_FOR_PICKUP)
    }

    @Test
    fun updateStatus_rejectsInvalidJump() = runTest {
        val repository = repository()
        val order = repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()

        val result = repository.updateStatus(order.id, OrderStatus.DELIVERED)
        assertThat(result.exceptionOrNull()).isEqualTo(UpdateOrderStatusError.InvalidTransition)
    }

    private fun repository() = InMemoryOrderRepository(
        checkoutRepository = FakeCheckoutRepository(sampleQuote()),
        cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore),
        clock = clock,
        networkSimulator = network,
            notificationRepository = InMemoryDemoNotificationRepository(clock),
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

    private class FakeCheckoutRepository(
        private val quote: CheckoutQuote,
    ) : CheckoutRepository {
        override suspend fun quote(fulfillment: OrderFulfillment): Result<CheckoutQuote> = Result.success(quote)
    }
}
