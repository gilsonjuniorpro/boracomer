package com.boracomer.core.catalog.data

import com.boracomer.core.catalog.domain.FavoriteRestaurantsRepository
import com.boracomer.core.catalog.domain.RestaurantId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreFavoriteRestaurantsRepository @Inject constructor(
    private val preferences: FavoriteRestaurantsPreferencesDataSource,
) : FavoriteRestaurantsRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    private val favoritesState: StateFlow<Set<RestaurantId>> = preferences.favoriteIds
        .map { ids -> ids.map(::RestaurantId).toSet() }
        .stateIn(scope, SharingStarted.Eagerly, emptySet())

    override val favoriteIds: StateFlow<Set<RestaurantId>> = favoritesState

    override suspend fun toggleFavorite(restaurantId: RestaurantId) {
        mutex.withLock {
            val current = favoritesState.value
            val updated = if (restaurantId in current) {
                current - restaurantId
            } else {
                current + restaurantId
            }
            preferences.setFavoriteIds(updated.map { it.value }.toSet())
        }
    }
}
