package com.boracomer.core.catalog.data

import com.boracomer.core.catalog.domain.FavoriteRestaurantsRepository
import com.boracomer.core.catalog.domain.RestaurantId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreFavoriteRestaurantsRepository @Inject constructor(
    private val preferences: FavoriteRestaurantsPreferencesDataSource,
) : FavoriteRestaurantsRepository {
    private val mutex = Mutex()

    override val favoriteIds: Flow<Set<RestaurantId>> =
        preferences.favoriteIds.map { ids -> ids.map(::RestaurantId).toSet() }

    override suspend fun toggleFavorite(restaurantId: RestaurantId) {
        mutex.withLock {
            val current = preferences.favoriteIds.first()
            val updated = if (restaurantId.value in current) {
                current - restaurantId.value
            } else {
                current + restaurantId.value
            }
            preferences.setFavoriteIds(updated)
        }
    }

    override suspend fun clearFavorites() {
        mutex.withLock {
            preferences.setFavoriteIds(emptySet())
        }
    }
}
