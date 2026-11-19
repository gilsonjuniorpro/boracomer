package com.boracomer.core.catalog.domain

import kotlinx.coroutines.flow.Flow

interface FavoriteRestaurantsRepository {
    val favoriteIds: Flow<Set<RestaurantId>>

    suspend fun toggleFavorite(restaurantId: RestaurantId)

    suspend fun clearFavorites()
}
