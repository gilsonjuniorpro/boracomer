package com.boracomer.feature.customer.restaurants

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
class RestaurantListDiscoveryViewModelTest {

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
    fun onQueryChange_updatesFilterAndRediscovers() = runTest(dispatcher) {
        val boteco = sampleRestaurant(id = "rst_boteco", name = "Boteco", cuisine = "Brasileira")
        val napoli = sampleRestaurant(id = "rst_napoli", name = "Napoli", cuisine = "Italiana")
        val repository = FakeCatalogRepository(Result.success(listOf(boteco, napoli)))
        val viewModel = RestaurantListViewModel(repository, InMemoryFavoriteRestaurantsRepository())
        advanceUntilIdle()

        viewModel.onQueryChange("napoli")
        advanceUntilIdle()

        val state = viewModel.uiState.value as RestaurantListUiState.Success
        assertThat(state.filter.query).isEqualTo("napoli")
        assertThat(state.restaurants).containsExactly(napoli)
        assertThat(repository.discoverCalls).isEqualTo(2)
        assertThat(repository.lastDiscoverFilter?.query).isEqualTo("napoli")
    }

    @Test
    fun clearFilters_restoresUnfilteredDiscovery() = runTest(dispatcher) {
        val restaurants = listOf(
            sampleRestaurant(id = "rst_a", name = "A", cuisine = "Brasileira"),
            sampleRestaurant(id = "rst_b", name = "B", cuisine = "Italiana"),
        )
        val repository = FakeCatalogRepository(Result.success(restaurants))
        val viewModel = RestaurantListViewModel(repository, InMemoryFavoriteRestaurantsRepository())
        advanceUntilIdle()

        viewModel.onCuisineSelected("Italiana")
        advanceUntilIdle()
        viewModel.clearFilters()
        advanceUntilIdle()

        val state = viewModel.uiState.value as RestaurantListUiState.Success
        assertThat(state.filter.hasActiveConstraints).isFalse()
        assertThat(state.restaurants).containsExactlyElementsIn(restaurants)
    }

    @Test
    fun activeFiltersWithNoMatches_emitEmptySuccess() = runTest(dispatcher) {
        val repository = FakeCatalogRepository(
            Result.success(
                listOf(sampleRestaurant(id = "rst_a", name = "A", cuisine = "Brasileira")),
            ),
        )
        val viewModel = RestaurantListViewModel(repository, InMemoryFavoriteRestaurantsRepository())
        advanceUntilIdle()

        viewModel.onCuisineSelected("Japonesa")
        advanceUntilIdle()

        val state = viewModel.uiState.value as RestaurantListUiState.Success
        assertThat(state.restaurants).isEmpty()
        assertThat(state.filter.cuisine).isEqualTo("Japonesa")
    }

    private fun sampleRestaurant(
        id: String,
        name: String,
        cuisine: String,
    ): RestaurantSummary =
        RestaurantSummary(
            id = RestaurantId(id),
            name = name,
            cuisine = cuisine,
            availability = RestaurantAvailability.OPEN,
            fulfillmentMode = FulfillmentMode.DELIVERY,
            etaMinutesMin = 20,
            etaMinutesMax = 30,
            deliveryFee = Money.brl(500),
            priceTier = 2,
        )
}
