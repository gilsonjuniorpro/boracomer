package com.boracomer.core.catalog.data

import com.boracomer.core.catalog.domain.FavoriteRestaurantsRepository
import com.boracomer.core.catalog.domain.RestaurantId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryFavoriteRestaurantsRepository @Inject constructor() : FavoriteRestaurantsRepository {
    private val favorites = MutableStateFlow<Set<RestaurantId>>(emptySet())

    override val favoriteIds: StateFlow<Set<RestaurantId>> = favorites.asStateFlow()

    override suspend fun toggleFavorite(restaurantId: RestaurantId) {
        favorites.update { current ->
            if (restaurantId in current) {
                current - restaurantId
            } else {
                current + restaurantId
            }
        }
    }

    override suspend fun clearFavorites() {
        favorites.value = emptySet()
    }
}
