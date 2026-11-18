package com.boracomer.core.catalog.data.mock

import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.restaurant.data.InMemoryRestaurantStoreRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MockCatalogMenuApiTest {

    @Test
    fun getMenu_returnsSeedForKnownRestaurant() = runTest {
        val api = MockCatalogApi(DemoNetworkSimulator().apply { latencyMillis = 0 }, InMemoryRestaurantStoreRepository())

        val menu = api.getMenu("rst_napoli_forno")

        assertThat(menu.restaurantId).isEqualTo("rst_napoli_forno")
        assertThat(menu.categories).isNotEmpty()
    }

    @Test
    fun getRestaurant_throwsNotFoundForUnknownId() = runTest {
        val api = MockCatalogApi(DemoNetworkSimulator().apply { latencyMillis = 0 }, InMemoryRestaurantStoreRepository())

        val error = runCatching { api.getRestaurant("rst_missing") }.exceptionOrNull()

        assertThat(error).isEqualTo(CatalogError.NotFound)
    }

    @Test
    fun getMenu_throwsNotFoundForUnknownId() = runTest {
        val api = MockCatalogApi(DemoNetworkSimulator().apply { latencyMillis = 0 }, InMemoryRestaurantStoreRepository())

        val error = runCatching { api.getMenu("rst_missing") }.exceptionOrNull()

        assertThat(error).isEqualTo(CatalogError.NotFound)
    }
}
