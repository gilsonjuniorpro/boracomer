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
import com.boracomer.core.order.domain.MarkCollectedError
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlaceOrderError
import com.boracomer.core.order.domain.RateOrderError
import com.boracomer.core.order.domain.RedistributeCourierError
import com.boracomer.core.order.domain.RefundError
import com.boracomer.core.order.domain.RejectOrderError
import com.boracomer.core.order.domain.UpdateOrderEtaError
import com.boracomer.core.order.domain.UpdateOrderStatusError
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.concurrent.atomic.AtomicLong

class InMemoryOrderNotFoundErrorsTest {

    private val now = AtomicLong(1_700_000_001_000L)
    private val clock = DemoClock { now.getAndIncrement() }
    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }
    private val missing = OrderId("ord_missing")

    @Test
    fun mutatingUnknownOrder_returnsNotFound() = runTest {
        val repository = repository(Result.success(sampleQuote()))

        assertThat(repository.updateStatus(missing, OrderStatus.ACCEPTED).exceptionOrNull())
            .isEqualTo(UpdateOrderStatusError.NotFound)
        assertThat(
            repository.updateEta(missing, etaMinutesMin = 30, etaMinutesMax = 40).exceptionOrNull(),
        ).isEqualTo(UpdateOrderEtaError.NotFound)
        assertThat(repository.rejectOrder(missing, "Sem ingredientes").exceptionOrNull())
            .isEqualTo(RejectOrderError.NotFound)
        assertThat(repository.refundOrder(missing).exceptionOrNull())
            .isEqualTo(RefundError.NotFound)
        assertThat(repository.rateOrder(missing, 5).exceptionOrNull())
            .isEqualTo(RateOrderError.NotFound)
        assertThat(repository.markCollected(missing).exceptionOrNull())
            .isEqualTo(MarkCollectedError.NotFound)
        assertThat(repository.redistributeCourier(missing).exceptionOrNull())
            .isEqualTo(RedistributeCourierError.NotFound)
        assertThat(repository.confirmDelivery(missing, "0000").exceptionOrNull())
            .isEqualTo(UpdateOrderStatusError.NotFound)
    }

    @Test
    fun placeOrder_invalidSchedule_fails() = runTest {
        val repository = repository(Result.success(sampleQuote()))

        val result = repository.placeOrder(
            paymentMethodId = PaymentMethodSeed.defaultSelection().id,
            scheduleDelayMinutes = 99,
        )

        assertThat(result.exceptionOrNull()).isEqualTo(PlaceOrderError.InvalidSchedule)
    }

    @Test
    fun placeOrder_quoteFailure_isUnavailable() = runTest {
        val repository = repository(Result.failure(IllegalStateException("quote boom")))

        val result = repository.placeOrder(
            paymentMethodId = PaymentMethodSeed.defaultSelection().id,
        )

        assertThat(result.exceptionOrNull()).isInstanceOf(PlaceOrderError.QuoteUnavailable::class.java)
    }

    @Test
    fun rateOrder_invalidRating_fails() = runTest {
        val repository = repository(Result.success(sampleQuote()))
        val order = repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()
        repository.updateStatus(order.id, OrderStatus.ACCEPTED).getOrThrow()
        repository.updateStatus(order.id, OrderStatus.PREPARING).getOrThrow()
        repository.updateStatus(order.id, OrderStatus.READY_FOR_PICKUP).getOrThrow()
        repository.updateStatus(order.id, OrderStatus.OUT_FOR_DELIVERY).getOrThrow()
        repository.markCollected(order.id).getOrThrow()
        repository.confirmDelivery(order.id, InMemoryOrderRepository.DEMO_DELIVERY_PIN).getOrThrow()

        assertThat(repository.rateOrder(order.id, 0).exceptionOrNull())
            .isEqualTo(RateOrderError.InvalidRating)
    }

    @Test
    fun updateEta_invalidRange_fails() = runTest {
        val repository = repository(Result.success(sampleQuote()))
        val order = repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()
        repository.updateStatus(order.id, OrderStatus.ACCEPTED).getOrThrow()

        assertThat(
            repository.updateEta(order.id, etaMinutesMin = 40, etaMinutesMax = 30).exceptionOrNull(),
        ).isEqualTo(UpdateOrderEtaError.InvalidRange)
    }

    @Test
    fun markCollected_wrongStatus_fails() = runTest {
        val repository = repository(Result.success(sampleQuote()))
        val order = repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()

        assertThat(repository.markCollected(order.id).exceptionOrNull())
            .isEqualTo(MarkCollectedError.InvalidStatus)
    }

    @Test
    fun redistributeCourier_pickupOnly_fails() = runTest {
        val repository = repository(Result.success(sampleQuote().copy(fulfillment = OrderFulfillment.PICKUP)))
        val order = repository.placeOrder(
            paymentMethodId = PaymentMethodSeed.defaultSelection().id,
            fulfillment = OrderFulfillment.PICKUP,
        ).getOrThrow()

        assertThat(repository.redistributeCourier(order.id).exceptionOrNull())
            .isEqualTo(RedistributeCourierError.PickupOnly)
    }

    @Test
    fun confirmDelivery_wrongStatus_fails() = runTest {
        val repository = repository(Result.success(sampleQuote()))
        val order = repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()

        assertThat(repository.confirmDelivery(order.id, "0000").exceptionOrNull())
            .isEqualTo(UpdateOrderStatusError.InvalidTransition)
    }

    private fun repository(quote: Result<CheckoutQuote>) = InMemoryOrderRepository(
        checkoutRepository = FakeCheckoutRepository(quote),
        cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore),
        clock = clock,
        networkSimulator = network,
            notificationRepository = InMemoryDemoNotificationRepository(clock),
    )

    private class FakeCheckoutRepository(
        private val quote: Result<CheckoutQuote>,
    ) : CheckoutRepository {
        override suspend fun quote(fulfillment: OrderFulfillment): Result<CheckoutQuote> = quote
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
            fulfillment = OrderFulfillment.DELIVERY,
        )
    }
}
