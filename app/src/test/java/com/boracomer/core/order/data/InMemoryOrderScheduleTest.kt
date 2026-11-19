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
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryOrderScheduleTest {
    private val clock = DemoClock { 1_700_000_000_500L }
    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }

    @Test
    fun placeOrder_persistsScheduledOffset() = runTest {
        val repository = InMemoryOrderRepository(
            checkoutRepository = object : CheckoutRepository {
                override suspend fun quote(fulfillment: OrderFulfillment): Result<CheckoutQuote> =
                    Result.success(sampleQuote())
            },
            cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore),
            clock = clock,
            networkSimulator = network,
            notificationRepository = InMemoryDemoNotificationRepository(clock),
        )
        val order = repository.placeOrder(
            paymentMethodId = PaymentMethodSeed.defaultSelection().id,
            scheduleDelayMinutes = 30,
        ).getOrThrow()
        assertThat(order.scheduledForEpochMillis).isEqualTo(1_700_000_000_500L + 30 * 60_000L)
    }

    private fun sampleQuote(): CheckoutQuote {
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
            address = CoverageSeed.demoAddresses.first(),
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
}
