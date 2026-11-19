package com.boracomer.core.restaurant.data

import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryRestaurantStoreSelectTest {

    @Test
    fun setManagedRestaurantId_switchesStoreAndClearsPauseSoldOut() = runTest {
        val store = InMemoryRestaurantStoreRepository()
        store.setPaused(true)
        store.setMenuItemSoldOut(MenuItemId("itm_bolinho_bacalhau"), soldOut = true)

        val napoli = RestaurantId("rst_napoli_forno")
        store.setManagedRestaurantId(napoli)

        assertThat(store.managedRestaurantIdNow()).isEqualTo(napoli)
        assertThat(store.isPausedNow()).isFalse()
        assertThat(store.soldOutMenuItemIds.first()).isEmpty()
    }
}
