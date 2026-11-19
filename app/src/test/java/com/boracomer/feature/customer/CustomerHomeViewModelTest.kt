package com.boracomer.feature.customer

import com.boracomer.core.address.domain.AddressId
import com.boracomer.core.address.domain.AddressRepository
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress
import com.boracomer.core.demo.DemoClock
import com.boracomer.core.notification.data.InMemoryDemoNotificationRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CustomerHomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val clock = DemoClock { 1_700_000_003_000L }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onClearNotifications_clearsLatestBanner() = runTest(dispatcher) {
        val notifications = InMemoryDemoNotificationRepository(clock)
        notifications.publish(title = "Pedido confirmado", body = "ord_1")
        val viewModel = CustomerHomeViewModel(
            addressRepository = FakeAddressRepository(),
            notificationRepository = notifications,
        )
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.latestNotification).isNotNull()

        viewModel.onClearNotifications()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.latestNotification).isNull()
        assertThat(notifications.observeNotifications().first()).isEmpty()
    }

    private class FakeAddressRepository : AddressRepository {
        override val savedAddresses: Flow<List<DeliveryAddress>> = flowOf(emptyList())
        override val selectedAddress: Flow<DeliveryAddress?> = MutableStateFlow(null).asStateFlow()
        override suspend fun saveAddress(address: DeliveryAddress) = Result.success(address)
        override suspend fun selectAddress(addressId: AddressId): Result<DeliveryAddress> =
            Result.failure(IllegalStateException("unused"))
        override suspend fun clearSelectedAddress() = Unit
        override suspend fun checkCoverage(address: DeliveryAddress) =
            Result.success(CoverageStatus.OutOfCoverage)
    }
}
