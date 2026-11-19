package com.boracomer.core.restaurant.data

import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.restaurant.domain.RestaurantStoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryRestaurantStoreRepository @Inject constructor() : RestaurantStoreRepository {
    override val managedRestaurantId: RestaurantId = RestaurantId(MANAGED_RESTAURANT_ID)

    private val pausedState = MutableStateFlow(false)
    private val soldOutState = MutableStateFlow<Set<MenuItemId>>(emptySet())

    override val isPaused: Flow<Boolean> = pausedState.asStateFlow()
    override val soldOutMenuItemIds: Flow<Set<MenuItemId>> = soldOutState.asStateFlow()

    override suspend fun setPaused(paused: Boolean) {
        pausedState.value = paused
    }

    override fun isPausedNow(): Boolean = pausedState.value

    override suspend fun setMenuItemSoldOut(menuItemId: MenuItemId, soldOut: Boolean) {
        soldOutState.update { current ->
            if (soldOut) current + menuItemId else current - menuItemId
        }
    }

    override fun soldOutMenuItemIdsNow(): Set<MenuItemId> = soldOutState.value

    companion object {
        const val MANAGED_RESTAURANT_ID = "rst_boteco_do_centro"
    }
}
