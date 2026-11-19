package com.boracomer.core.catalog.data.mock

import com.boracomer.core.catalog.data.CatalogDataSource
import com.boracomer.core.catalog.data.dto.DiscoverRestaurantsRequestDto
import com.boracomer.core.catalog.data.dto.DiscoverRestaurantsResponseDto
import com.boracomer.core.catalog.data.dto.ListRestaurantsResponseDto
import com.boracomer.core.catalog.data.dto.RestaurantMenuResponseDto
import com.boracomer.core.catalog.data.dto.RestaurantResponseDto
import com.boracomer.core.catalog.data.mapper.toDomain
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.RestaurantDiscoveryFilter
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.data.dto.RestaurantSummaryDto
import com.boracomer.core.catalog.domain.applyDiscoveryFilter
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.restaurant.domain.RestaurantStoreRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-process catalog API used by the demo environment. Validates and serves seed data
 * with optional latency/failure injection for realistic UI states.
 */
@Singleton
class MockCatalogApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
    private val restaurantStoreRepository: RestaurantStoreRepository,
) : CatalogDataSource {
    override suspend fun listRestaurants(): ListRestaurantsResponseDto =
        networkSimulator.run {
            ListRestaurantsResponseDto(restaurants = CatalogSeed.restaurants.map(::withStoreAvailability))
        }

    override suspend fun discoverRestaurants(
        request: DiscoverRestaurantsRequestDto,
    ): DiscoverRestaurantsResponseDto =
        networkSimulator.run {
            val filter = RestaurantDiscoveryFilter(
                query = request.query,
                cuisine = request.cuisine,
                maxPriceTier = request.maxPriceTier,
                maxEtaMinutes = request.maxEtaMinutes,
            )
            val dishMatches = CatalogSeed.restaurantIdsMatchingDishQuery(filter.normalizedQuery)
                .map(::RestaurantId)
                .toSet()
            val filtered = CatalogSeed.restaurants
                .map(::withStoreAvailability)
                .map { it.toDomain() }
                .applyDiscoveryFilter(filter, dishMatches)
            DiscoverRestaurantsResponseDto(
                restaurants = filtered.map { summary ->
                    withStoreAvailability(checkNotNull(CatalogSeed.restaurantById(summary.id.value)))
                },
                availableCuisines = CatalogSeed.availableCuisines(),
            )
        }

    override suspend fun getRestaurant(restaurantId: String): RestaurantResponseDto =
        networkSimulator.run {
            val restaurant = CatalogSeed.restaurantById(restaurantId)
                ?: throw CatalogError.NotFound
            RestaurantResponseDto(restaurant = withStoreAvailability(restaurant))
        }

    private fun withStoreAvailability(restaurant: RestaurantSummaryDto): RestaurantSummaryDto {
        val managed = restaurantStoreRepository.managedRestaurantIdNow().value
        if (restaurant.id != managed) return restaurant
        return if (restaurantStoreRepository.isPausedNow()) {
            restaurant.copy(availability = "PAUSED")
        } else {
            restaurant.copy(availability = "OPEN")
        }
    }

    override suspend fun getMenu(restaurantId: String): RestaurantMenuResponseDto =
        networkSimulator.run {
            val menu = CatalogSeed.menuByRestaurantId(restaurantId)
                ?: throw CatalogError.NotFound
            withSoldOutAvailability(restaurantId, menu)
        }

    private fun withSoldOutAvailability(
        restaurantId: String,
        menu: RestaurantMenuResponseDto,
    ): RestaurantMenuResponseDto {
        if (restaurantId != restaurantStoreRepository.managedRestaurantIdNow().value) {
            return menu
        }
        val soldOut = restaurantStoreRepository.soldOutMenuItemIdsNow().map { it.value }.toSet()
        if (soldOut.isEmpty()) return menu
        return menu.copy(
            categories = menu.categories.map { category ->
                category.copy(
                    items = category.items.map { item ->
                        if (item.id in soldOut) item.copy(available = false) else item
                    },
                )
            },
        )
    }
}
