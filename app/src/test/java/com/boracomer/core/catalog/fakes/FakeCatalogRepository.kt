package com.boracomer.core.catalog.fakes

import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.domain.RestaurantMenu
import com.boracomer.core.catalog.domain.RestaurantSummary

class FakeCatalogRepository(
    var result: Result<List<RestaurantSummary>> = Result.success(emptyList()),
    var restaurantResult: Result<RestaurantSummary> = Result.failure(IllegalStateException("unset")),
    var menuResult: Result<RestaurantMenu> = Result.failure(IllegalStateException("unset")),
) : CatalogRepository {
    var listCalls: Int = 0
        private set

    override suspend fun listRestaurants(): Result<List<RestaurantSummary>> {
        listCalls += 1
        return result
    }

    override suspend fun getRestaurant(restaurantId: RestaurantId): Result<RestaurantSummary> =
        restaurantResult

    override suspend fun getMenu(restaurantId: RestaurantId): Result<RestaurantMenu> =
        menuResult
}
