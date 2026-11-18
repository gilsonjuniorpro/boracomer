package com.boracomer.core.catalog.fakes

import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.RestaurantDiscoveryFilter
import com.boracomer.core.catalog.domain.RestaurantDiscoveryResult
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.domain.RestaurantMenu
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.catalog.domain.applyDiscoveryFilter

class FakeCatalogRepository(
    var result: Result<List<RestaurantSummary>> = Result.success(emptyList()),
    var restaurantResult: Result<RestaurantSummary> = Result.failure(IllegalStateException("unset")),
    var menuResult: Result<RestaurantMenu> = Result.failure(IllegalStateException("unset")),
    var discoverResult: Result<RestaurantDiscoveryResult>? = null,
) : CatalogRepository {
    var listCalls: Int = 0
        private set
    var discoverCalls: Int = 0
        private set
    var lastDiscoverFilter: RestaurantDiscoveryFilter? = null
        private set

    override suspend fun listRestaurants(): Result<List<RestaurantSummary>> {
        listCalls += 1
        return result
    }

    override suspend fun discoverRestaurants(
        filter: RestaurantDiscoveryFilter,
    ): Result<RestaurantDiscoveryResult> {
        discoverCalls += 1
        lastDiscoverFilter = filter
        discoverResult?.let { return it }
        return result.map { restaurants ->
            RestaurantDiscoveryResult(
                restaurants = restaurants.applyDiscoveryFilter(filter),
                availableCuisines = restaurants.map { it.cuisine }.distinct().sorted(),
            )
        }
    }

    override suspend fun getRestaurant(restaurantId: RestaurantId): Result<RestaurantSummary> =
        restaurantResult

    override suspend fun getMenu(restaurantId: RestaurantId): Result<RestaurantMenu> =
        menuResult
}
