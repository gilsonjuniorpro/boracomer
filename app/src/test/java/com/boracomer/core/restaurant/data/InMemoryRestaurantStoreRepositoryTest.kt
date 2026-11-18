package com.boracomer.core.restaurant.data

import com.boracomer.core.catalog.data.mock.MockCatalogApi
import com.boracomer.core.demo.DemoNetworkSimulator
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryRestaurantStoreRepositoryTest {

    @Test
    fun setPaused_updatesFlowAndCatalogOverlay() = runTest {
        val store = InMemoryRestaurantStoreRepository()
        val api = MockCatalogApi(DemoNetworkSimulator().apply { latencyMillis = 0 }, store)

        assertThat(store.isPaused.first()).isFalse()
        val open = api.listRestaurants().restaurants.first { it.id == store.managedRestaurantId.value }
        assertThat(open.availability).isEqualTo("OPEN")

        store.setPaused(true)
        assertThat(store.isPaused.first()).isTrue()
        val paused = api.listRestaurants().restaurants.first { it.id == store.managedRestaurantId.value }
        assertThat(paused.availability).isEqualTo("PAUSED")
    }
}
