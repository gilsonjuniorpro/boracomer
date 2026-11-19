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
import com.boracomer.core.order.domain.CourierTipPresets
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryOrderFulfillmentTest {

    private val clock = DemoClock { 1_700_000_000_500L }
    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }

    @Test
    fun placeOrder_pickup_persistsModalityAndDropsTip() = runTest {
        val repository = InMemoryOrderRepository(
            checkoutRepository = FakeCheckoutRepository(),
            cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore),
            clock = clock,
            networkSimulator = network,
            notificationRepository = InMemoryDemoNotificationRepository(clock),
        )

        val order = repository.placeOrder(
            paymentMethodId = PaymentMethodSeed.defaultSelection().id,
            tip = CourierTipPresets.medium,
            fulfillment = OrderFulfillment.PICKUP,
        ).getOrThrow()

        assertThat(order.fulfillment).isEqualTo(OrderFulfillment.PICKUP)
        assertThat(order.tip.amountMinor).isEqualTo(0)
        assertThat(order.total.amountMinor).isEqualTo(2_199)
    }

    private class FakeCheckoutRepository : CheckoutRepository {
        override suspend fun quote(fulfillment: OrderFulfillment): Result<CheckoutQuote> {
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
            val deliveryFee = if (fulfillment == OrderFulfillment.PICKUP) 0L else 799L
            return Result.success(
                CheckoutQuote(
                    restaurantId = RestaurantId("rst_demo"),
                    restaurantName = "Demo Bistro",
                    address = address,
                    coverageAreaName = "Centro",
                    etaMinutesMin = if (fulfillment == OrderFulfillment.PICKUP) 15 else 25,
                    etaMinutesMax = if (fulfillment == OrderFulfillment.PICKUP) 25 else 45,
                    lines = listOf(line),
                    subtotal = Money.brl(2_000),
                    deliveryFee = Money.brl(deliveryFee),
                    serviceFee = Money.brl(199),
                    total = Money.brl(2_000 + deliveryFee + 199),
                    fulfillment = fulfillment,
                ),
            )
        }
    }
}
