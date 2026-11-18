package com.boracomer.core.catalog.fakes

import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.RestaurantSummary

class FakeCatalogRepository(
    var result: Result<List<RestaurantSummary>> = Result.success(emptyList()),
) : CatalogRepository {
    var listCalls: Int = 0
        private set

    override suspend fun listRestaurants(): Result<List<RestaurantSummary>> {
        listCalls += 1
        return result
    }
}
