package com.boracomer.core.catalog.domain

/**
 * Read-side catalog capabilities used by customer discovery.
 * Independent of Android, Retrofit and JSON serialization.
 */
interface CatalogRepository {
    suspend fun listRestaurants(): Result<List<RestaurantSummary>>

    suspend fun getRestaurant(restaurantId: RestaurantId): Result<RestaurantSummary>

    suspend fun getMenu(restaurantId: RestaurantId): Result<RestaurantMenu>
}
