package com.boracomer.feature.customer.restaurants

import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.FulfillmentMode
import com.boracomer.core.catalog.domain.RestaurantAvailability
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.catalog.data.InMemoryFavoriteRestaurantsRepository
import com.boracomer.core.catalog.fakes.FakeCatalogRepository
import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RestaurantListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_emitsSuccessWhenCatalogHasRestaurants() = runTest(dispatcher) {
        val restaurant = sampleRestaurant()
        val repository = FakeCatalogRepository(Result.success(listOf(restaurant)))
        val viewModel = RestaurantListViewModel(repository, InMemoryFavoriteRestaurantsRepository())

        advanceUntilIdle()

        val state = viewModel.uiState.value as RestaurantListUiState.Success
        assertThat(state.restaurants).containsExactly(restaurant)
        assertThat(repository.discoverCalls).isEqualTo(1)
    }

    @Test
    fun init_emitsEmptyWhenCatalogHasNoRestaurants() = runTest(dispatcher) {
        val viewModel = RestaurantListViewModel(FakeCatalogRepository(Result.success(emptyList())), InMemoryFavoriteRestaurantsRepository())

        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(RestaurantListUiState.Empty)
    }

    @Test
    fun init_emitsUnavailableError() = runTest(dispatcher) {
        val viewModel = RestaurantListViewModel(
            FakeCatalogRepository(Result.failure(CatalogError.Unavailable)),
            InMemoryFavoriteRestaurantsRepository(),
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value as RestaurantListUiState.Error
        assertThat(state.reason).isEqualTo(RestaurantListErrorReason.UNAVAILABLE)
        assertThat(state.canRetry).isTrue()
    }

    @Test
    fun refresh_retriesCatalogLoad() = runTest(dispatcher) {
        val repository = FakeCatalogRepository(Result.failure(CatalogError.Unavailable))
        val viewModel = RestaurantListViewModel(repository, InMemoryFavoriteRestaurantsRepository())
        advanceUntilIdle()

        repository.result = Result.success(listOf(sampleRestaurant()))
        viewModel.refresh()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isInstanceOf(RestaurantListUiState.Success::class.java)
        assertThat(repository.discoverCalls).isEqualTo(2)
    }

    private fun sampleRestaurant(): RestaurantSummary =
        RestaurantSummary(
            id = RestaurantId("rst_sample"),
            name = "Sample",
            cuisine = "Brasileira",
            availability = RestaurantAvailability.OPEN,
            fulfillmentMode = FulfillmentMode.DELIVERY,
            etaMinutesMin = 20,
            etaMinutesMax = 30,
            deliveryFee = Money.brl(500),
            priceTier = 2,
        )
}
