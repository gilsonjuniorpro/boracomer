package com.boracomer.core.restaurant.domain

import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface RestaurantStoreRepository {
    /** Demo restaurant controlled by the restaurant profile hub. */
    val managedRestaurantId: StateFlow<RestaurantId>

    val isPaused: Flow<Boolean>

    val soldOutMenuItemIds: Flow<Set<MenuItemId>>

    fun managedRestaurantIdNow(): RestaurantId

    suspend fun setManagedRestaurantId(restaurantId: RestaurantId)

    suspend fun setPaused(paused: Boolean)

    fun isPausedNow(): Boolean

    suspend fun setMenuItemSoldOut(menuItemId: MenuItemId, soldOut: Boolean)

    fun soldOutMenuItemIdsNow(): Set<MenuItemId>

    /** Restores Boteco do Centro as the managed store and clears pause/sold-out. */
    suspend fun resetToDefaultManagedRestaurant()
}
