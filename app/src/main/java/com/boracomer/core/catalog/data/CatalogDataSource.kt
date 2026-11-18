package com.boracomer.core.catalog.data

import com.boracomer.core.catalog.data.dto.DiscoverRestaurantsRequestDto
import com.boracomer.core.catalog.data.dto.DiscoverRestaurantsResponseDto
import com.boracomer.core.catalog.data.dto.ListRestaurantsResponseDto
import com.boracomer.core.catalog.data.dto.RestaurantMenuResponseDto
import com.boracomer.core.catalog.data.dto.RestaurantResponseDto

/**
 * Transport-facing catalog boundary. Mock and future Retrofit adapters implement this.
 */
interface CatalogDataSource {
    suspend fun listRestaurants(): ListRestaurantsResponseDto

    suspend fun discoverRestaurants(
        request: DiscoverRestaurantsRequestDto,
    ): DiscoverRestaurantsResponseDto

    suspend fun getRestaurant(restaurantId: String): RestaurantResponseDto

    suspend fun getMenu(restaurantId: String): RestaurantMenuResponseDto
}
