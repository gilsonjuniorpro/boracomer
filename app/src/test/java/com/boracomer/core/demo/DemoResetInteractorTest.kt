package com.boracomer.core.demo

import com.boracomer.core.address.data.CoverageSeed
import com.boracomer.core.address.domain.AddressId
import com.boracomer.core.address.domain.AddressRepository
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress
import com.boracomer.core.cart.data.InMemoryCartRepository
import com.boracomer.core.cart.data.NoOpCartSnapshotStore
import com.boracomer.core.cart.domain.AddCartItemRequest
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.catalog.data.InMemoryFavoriteRestaurantsRepository
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.checkout.domain.CheckoutQuote
import com.boracomer.core.checkout.domain.CheckoutRepository
import com.boracomer.core.courier.data.InMemoryCourierAvailabilityRepository
import com.boracomer.core.demo.domain.DemoProfile
import com.boracomer.core.demo.fakes.FakeDemoSessionRepository
import com.boracomer.core.money.Money
import com.boracomer.core.notification.data.InMemoryDemoNotificationRepository
import com.boracomer.core.order.data.InMemoryOrderRepository
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.restaurant.data.InMemoryRestaurantStoreRepository
import com.boracomer.core.support.data.InMemorySupportRepository
import com.boracomer.core.support.domain.SupportIssueType
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DemoResetInteractorTest {

    private val clock = DemoClock { 1_700_000_000_000L }
    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }

    @Test
    fun reset_clearsCartFavoritesOrdersCourierAndSession() = runTest {
        val cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        cartRepository.addItem(sampleCartRequest())

        val favorites = InMemoryFavoriteRestaurantsRepository()
        favorites.toggleFavorite(RestaurantId("rst_boteco_do_centro"))

        val notifications = InMemoryDemoNotificationRepository(clock)
        notifications.publish("Pedido", "Aceito")

        val orderCart = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        orderCart.addItem(sampleCartRequest())
        val orders = InMemoryOrderRepository(
            checkoutRepository = FakeCheckoutRepository(Result.success(sampleQuote())),
            cartRepository = orderCart,
            clock = clock,
            networkSimulator = network,
            notificationRepository = notifications,
        )
        orders.placeOrder(PaymentMethodSeed.defaultSelection().id).getOrThrow()

        val address = FakeAddressRepository(CoverageSeed.demoAddresses.first())
        val session = FakeDemoSessionRepository(initialProfile = DemoProfile.CUSTOMER)
        val courier = InMemoryCourierAvailabilityRepository()
        courier.setOnline(true)
        val store = InMemoryRestaurantStoreRepository()
        store.setManagedRestaurantId(RestaurantId("rst_napoli_forno"))
        store.setPaused(true)
        val support = InMemorySupportRepository(clock, network)
        support.openTicket(OrderId("ord_demo"), SupportIssueType.DELAY).getOrThrow()

        DemoResetInteractor(
            cartRepository = cartRepository,
            favoriteRestaurantsRepository = favorites,
            orderRepository = orders,
            notificationRepository = notifications,
            addressRepository = address,
            demoSessionRepository = session,
            courierAvailabilityRepository = courier,
            restaurantStoreRepository = store,
            supportRepository = support,
        ).reset()

        assertThat(cartRepository.cart.first().isEmpty).isTrue()
        assertThat(favorites.favoriteIds.first()).isEmpty()
        assertThat(orders.observeOrders().first()).isEmpty()
        assertThat(notifications.observeNotifications().first()).isEmpty()
        assertThat(support.observeTickets().first()).isEmpty()
        assertThat(address.selected.value).isNull()
        assertThat(session.activeProfile.value).isNull()
        assertThat(courier.isOnline.first()).isFalse()
        assertThat(store.isPausedNow()).isFalse()
        assertThat(store.managedRestaurantIdNow().value)
            .isEqualTo(InMemoryRestaurantStoreRepository.DEFAULT_MANAGED_RESTAURANT_ID)
    }

    private class FakeAddressRepository(
        initial: DeliveryAddress,
    ) : AddressRepository {
        val selected = MutableStateFlow<DeliveryAddress?>(initial)
        override val savedAddresses: Flow<List<DeliveryAddress>> = MutableStateFlow(listOf(initial))
        override val selectedAddress: Flow<DeliveryAddress?> = selected
        override suspend fun saveAddress(address: DeliveryAddress) = Result.success(address)
        override suspend fun selectAddress(addressId: AddressId) =
            Result.success(selected.value ?: error("none"))
        override suspend fun clearSelectedAddress() {
            selected.value = null
        }
        override suspend fun checkCoverage(address: DeliveryAddress) =
            Result.success(CoverageStatus.OutOfCoverage)
    }

    private class FakeCheckoutRepository(
        private val quoteResult: Result<CheckoutQuote>,
    ) : CheckoutRepository {
        override suspend fun quote(fulfillment: OrderFulfillment): Result<CheckoutQuote> = quoteResult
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
}
