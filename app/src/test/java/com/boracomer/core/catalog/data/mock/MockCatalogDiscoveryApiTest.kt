package com.boracomer.core.catalog.data.mock

import com.boracomer.core.catalog.data.dto.DiscoverRestaurantsRequestDto
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.restaurant.data.InMemoryRestaurantStoreRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MockCatalogDiscoveryApiTest {

    @Test
    fun discoverRestaurants_matchesDishNameFromSeedMenu() = runTest {
        val api = MockCatalogApi(DemoNetworkSimulator().apply { latencyMillis = 0 }, InMemoryRestaurantStoreRepository())

        val response = api.discoverRestaurants(
            DiscoverRestaurantsRequestDto(query = "margherita"),
        )

        assertThat(response.restaurants.map { it.id }).containsExactly("rst_napoli_forno")
        assertThat(response.availableCuisines).isNotEmpty()
    }

    @Test
    fun discoverRestaurants_filtersByCuisineAndEta() = runTest {
        val api = MockCatalogApi(DemoNetworkSimulator().apply { latencyMillis = 0 }, InMemoryRestaurantStoreRepository())

        val response = api.discoverRestaurants(
            DiscoverRestaurantsRequestDto(
                cuisine = "Hambúrguer",
                maxEtaMinutes = 25,
            ),
        )

        assertThat(response.restaurants.map { it.id }).containsExactly("rst_burger_garage")
    }
}
