package com.boracomer.core.catalog.data.mock

import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.restaurant.data.InMemoryRestaurantStoreRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MockCatalogApiTest {

    @Test
    fun listRestaurants_returnsSeedWithoutNetwork() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val api = MockCatalogApi(simulator, InMemoryRestaurantStoreRepository())

        val response = api.listRestaurants()

        assertThat(response.restaurants).hasSize(CatalogSeed.restaurants.size)
        assertThat(response.restaurants.map { it.id })
            .containsExactlyElementsIn(CatalogSeed.restaurants.map { it.id })
            .inOrder()
    }

    @Test
    fun listRestaurants_propagatesForcedFailure() = runTest {
        val simulator = DemoNetworkSimulator().apply {
            latencyMillis = 0
            forceFailure = true
        }
        val api = MockCatalogApi(simulator, InMemoryRestaurantStoreRepository())

        val error = runCatching { api.listRestaurants() }.exceptionOrNull()

        assertThat(error).isInstanceOf(IllegalStateException::class.java)
        assertThat(error).hasMessageThat().isEqualTo(DemoNetworkSimulator.FORCED_FAILURE_MESSAGE)
    }
}
