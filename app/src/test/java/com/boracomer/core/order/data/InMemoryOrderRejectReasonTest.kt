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
import com.boracomer.core.order.domain.RejectOrderError
import com.boracomer.core.order.domain.RestaurantRejectReasons
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryOrderRejectReasonTest {

    private val clock = DemoClock { 1_700_000_000_500L }
    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }

    @Test
    fun rejectOrder_cancelsWithReason() = runTest {
        val repository = newRepository()
        val order = repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()

        val rejected = repository.rejectOrder(order.id, RestaurantRejectReasons.OUT_OF_STOCK).getOrThrow()
        assertThat(rejected.status).isEqualTo(OrderStatus.CANCELLED)
        assertThat(rejected.rejectionReason).isEqualTo(RestaurantRejectReasons.OUT_OF_STOCK)
    }

    @Test
    fun rejectOrder_blankReasonFails() = runTest {
        val repository = newRepository()
        val order = repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()
        assertThat(repository.rejectOrder(order.id, "   ").exceptionOrNull())
            .isInstanceOf(RejectOrderError.BlankReason::class.java)
    }

    @Test
    fun rejectOrder_nonPlacedFails() = runTest {
        val repository = newRepository()
        val order = repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()
        repository.updateStatus(order.id, OrderStatus.ACCEPTED).getOrThrow()
        assertThat(
            repository.rejectOrder(order.id, RestaurantRejectReasons.CLOSING_SOON).exceptionOrNull(),
        ).isInstanceOf(RejectOrderError.InvalidStatus::class.java)
    }

    private fun newRepository() = InMemoryOrderRepository(
        checkoutRepository = FakeCheckoutRepository(Result.success(sampleQuote())),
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
        private val quoteResult: Result<CheckoutQuote>,
    ) : CheckoutRepository {
        override suspend fun quote(fulfillment: OrderFulfillment): Result<CheckoutQuote> = quoteResult
    }
}
