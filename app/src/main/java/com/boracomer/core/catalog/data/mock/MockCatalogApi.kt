package com.boracomer.core.catalog.data.mock

import com.boracomer.core.catalog.data.CatalogDataSource
import com.boracomer.core.catalog.data.dto.ListRestaurantsResponseDto
import com.boracomer.core.demo.DemoNetworkSimulator
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-process catalog API used by the demo environment. Validates and serves seed data
 * with optional latency/failure injection for realistic UI states.
 */
@Singleton
class MockCatalogApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
) : CatalogDataSource {
    override suspend fun listRestaurants(): ListRestaurantsResponseDto =
        networkSimulator.run {
            ListRestaurantsResponseDto(restaurants = CatalogSeed.restaurants)
        }
}
