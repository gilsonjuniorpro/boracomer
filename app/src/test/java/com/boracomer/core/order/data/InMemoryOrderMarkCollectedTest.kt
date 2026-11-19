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
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.UpdateOrderStatusError
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryOrderMarkCollectedTest {

    private val clock = DemoClock { 1_700_000_000_500L }
    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }

    @Test
    fun markCollected_requiredBeforeConfirmDelivery() = runTest {
        val repository = repository()
        val order = advanceToOutForDelivery(repository)

        assertThat(repository.confirmDelivery(order.id, InMemoryOrderRepository.DEMO_DELIVERY_PIN).exceptionOrNull())
            .isEqualTo(UpdateOrderStatusError.InvalidTransition)

        val collected = repository.markCollected(order.id).getOrThrow()
        assertThat(collected.collectedFromRestaurant).isTrue()
        assertThat(
            repository.confirmDelivery(order.id, InMemoryOrderRepository.DEMO_DELIVERY_PIN).getOrThrow().status,
        ).isEqualTo(OrderStatus.DELIVERED)
    }

    @Test
    fun markCollected_rejectsWhenAlreadyCollected() = runTest {
        val repository = repository()
        val order = advanceToOutForDelivery(repository)
        repository.markCollected(order.id).getOrThrow()

        assertThat(repository.markCollected(order.id).exceptionOrNull())
            .isEqualTo(MarkCollectedError.AlreadyCollected)
    }

    private suspend fun advanceToOutForDelivery(repository: InMemoryOrderRepository) =
        repository.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow().also { order ->
            repository.updateStatus(order.id, OrderStatus.ACCEPTED).getOrThrow()
            repository.updateStatus(order.id, OrderStatus.PREPARING).getOrThrow()
            repository.updateStatus(order.id, OrderStatus.READY_FOR_PICKUP).getOrThrow()
            repository.updateStatus(order.id, OrderStatus.OUT_FOR_DELIVERY).getOrThrow()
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
