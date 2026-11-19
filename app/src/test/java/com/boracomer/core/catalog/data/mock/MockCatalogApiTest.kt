package com.boracomer.core.catalog.data.mock

import com.boracomer.core.catalog.domain.CatalogError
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

    @Test
    fun getRestaurant_unknownId_throwsNotFound() = runTest {
        val api = MockCatalogApi(
            DemoNetworkSimulator().apply { latencyMillis = 0 },
            InMemoryRestaurantStoreRepository(),
        )

        val error = runCatching { api.getRestaurant("rst_missing") }.exceptionOrNull()

        assertThat(error).isEqualTo(CatalogError.NotFound)
    }

    @Test
    fun getRestaurant_knownId_returnsSummary() = runTest {
        val api = MockCatalogApi(
            DemoNetworkSimulator().apply { latencyMillis = 0 },
            InMemoryRestaurantStoreRepository(),
        )
        val id = CatalogSeed.restaurants.first().id

        val response = api.getRestaurant(id)

        assertThat(response.restaurant.id).isEqualTo(id)
    }
}
