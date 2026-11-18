package com.boracomer.core.catalog.data

import com.boracomer.core.catalog.data.dto.ListRestaurantsResponseDto

/**
 * Transport-facing catalog boundary. Mock and future Retrofit adapters implement this.
 */
interface CatalogDataSource {
    suspend fun listRestaurants(): ListRestaurantsResponseDto
}
