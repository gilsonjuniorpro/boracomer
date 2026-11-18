package com.boracomer.core.catalog.data.mock

import com.boracomer.core.catalog.data.CatalogDataSource
import com.boracomer.core.catalog.data.dto.ListRestaurantsResponseDto
import com.boracomer.core.catalog.data.dto.RestaurantMenuResponseDto
import com.boracomer.core.catalog.data.dto.RestaurantResponseDto
import com.boracomer.core.catalog.domain.CatalogError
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

    override suspend fun getRestaurant(restaurantId: String): RestaurantResponseDto =
        networkSimulator.run {
            val restaurant = CatalogSeed.restaurantById(restaurantId)
                ?: throw CatalogError.NotFound
            RestaurantResponseDto(restaurant = restaurant)
        }

    override suspend fun getMenu(restaurantId: String): RestaurantMenuResponseDto =
        networkSimulator.run {
            CatalogSeed.menuByRestaurantId(restaurantId)
                ?: throw CatalogError.NotFound
        }
}
