package com.boracomer.core.restaurant.domain

import com.boracomer.core.catalog.domain.RestaurantId
import kotlinx.coroutines.flow.Flow

interface RestaurantStoreRepository {
    /** Demo restaurant controlled by the restaurant profile hub. */
    val managedRestaurantId: RestaurantId

    val isPaused: Flow<Boolean>

    suspend fun setPaused(paused: Boolean)

    fun isPausedNow(): Boolean
}
