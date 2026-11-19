package com.boracomer.core.restaurant.data

import com.boracomer.core.catalog.data.mock.MockCatalogApi
import com.boracomer.core.catalog.domain.MenuItemId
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
        val open = api.listRestaurants().restaurants.first { it.id == store.managedRestaurantIdNow().value }
        assertThat(open.availability).isEqualTo("OPEN")

        store.setPaused(true)
        assertThat(store.isPaused.first()).isTrue()
        val paused = api.listRestaurants().restaurants.first { it.id == store.managedRestaurantIdNow().value }
        assertThat(paused.availability).isEqualTo("PAUSED")
    }

    @Test
    fun setMenuItemSoldOut_marksManagedMenuItemUnavailable() = runTest {
        val store = InMemoryRestaurantStoreRepository()
        val api = MockCatalogApi(DemoNetworkSimulator().apply { latencyMillis = 0 }, store)
        val itemId = MenuItemId("itm_bolinho_bacalhau")

        store.setMenuItemSoldOut(itemId, soldOut = true)

        assertThat(store.soldOutMenuItemIds.first()).containsExactly(itemId)
        val menu = api.getMenu(store.managedRestaurantIdNow().value)
        val item = menu.categories.flatMap { it.items }.first { it.id == itemId.value }
        assertThat(item.available).isFalse()

        store.setMenuItemSoldOut(itemId, soldOut = false)
        val restored = api.getMenu(store.managedRestaurantIdNow().value)
            .categories.flatMap { it.items }.first { it.id == itemId.value }
        assertThat(restored.available).isTrue()
    }
}
