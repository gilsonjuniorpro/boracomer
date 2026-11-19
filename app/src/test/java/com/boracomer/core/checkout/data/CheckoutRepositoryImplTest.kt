package com.boracomer.core.checkout.data

import com.boracomer.core.address.data.CoverageSeed
import com.boracomer.core.address.data.InMemoryCoverageFeesRepository
import com.boracomer.core.address.domain.AddressId
import com.boracomer.core.address.domain.AddressRepository
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress
import com.boracomer.core.cart.data.InMemoryCartRepository
import com.boracomer.core.cart.data.NoOpCartSnapshotStore
import com.boracomer.core.cart.domain.AddCartItemRequest
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.demo.DemoClock
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderFulfillment
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CheckoutRepositoryImplTest {

    private val clock = DemoClock { 1_700_000_000_000L }
    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }

    @Test
    fun quote_deliveryWithSelectedAddress_returnsQuote() = runTest {
        val cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        cartRepository.addItem(
            AddCartItemRequest(
                restaurantId = RestaurantId("rst_demo"),
                restaurantName = "Demo",
                menuItemId = MenuItemId("itm_1"),
                name = "Prato",
                unitPrice = Money.brl(2_000),
                quantity = 1,
                selectedModifiers = emptyList(),
            ),
        ).getOrThrow()
        val address = CoverageSeed.demoAddresses.first { it.id.value == "addr_centro_demo" }
        val addressRepository = FakeAddressRepository(selected = address)
        val repository = CheckoutRepositoryImpl(
            cartRepository = cartRepository,
            addressRepository = addressRepository,
            coverageFeesRepository = InMemoryCoverageFeesRepository(),
            networkSimulator = network,
        )

        val quote = repository.quote(OrderFulfillment.DELIVERY).getOrThrow()

        assertThat(quote.subtotal.amountMinor).isEqualTo(2_000)
        assertThat(quote.coverageAreaName).isEqualTo("Centro")
    }

    @Test
    fun quote_withoutSelectedAddress_failsMissingAddress() = runTest {
        val cartRepository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        cartRepository.addItem(
            AddCartItemRequest(
                restaurantId = RestaurantId("rst_demo"),
                restaurantName = "Demo",
                menuItemId = MenuItemId("itm_1"),
                name = "Prato",
                unitPrice = Money.brl(2_000),
                quantity = 1,
                selectedModifiers = emptyList(),
            ),
        ).getOrThrow()
        val repository = CheckoutRepositoryImpl(
            cartRepository = cartRepository,
            addressRepository = FakeAddressRepository(selected = null),
            coverageFeesRepository = InMemoryCoverageFeesRepository(),
            networkSimulator = network,
        )

        assertThat(repository.quote().isFailure).isTrue()
    }

    private class FakeAddressRepository(
        selected: DeliveryAddress?,
    ) : AddressRepository {
        private val selectedState = MutableStateFlow(selected)
        private val savedState = MutableStateFlow(listOfNotNull(selected))

        override val savedAddresses: Flow<List<DeliveryAddress>> = savedState.asStateFlow()
        override val selectedAddress: Flow<DeliveryAddress?> = selectedState.asStateFlow()

        override suspend fun saveAddress(address: DeliveryAddress) = Result.success(address)

        override suspend fun selectAddress(addressId: AddressId): Result<DeliveryAddress> =
            Result.failure(IllegalStateException("unused"))

        override suspend fun clearSelectedAddress() {
            selectedState.value = null
        }

        override suspend fun checkCoverage(address: DeliveryAddress): Result<CoverageStatus> =
            Result.success(CoverageSeed.coverageFor(address))
    }
}
