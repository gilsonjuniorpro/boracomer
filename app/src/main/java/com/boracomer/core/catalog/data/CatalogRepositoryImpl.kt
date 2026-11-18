package com.boracomer.core.catalog.data

import com.boracomer.core.catalog.data.dto.DiscoverRestaurantsRequestDto
import com.boracomer.core.catalog.data.mapper.toDomain
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.RestaurantDiscoveryFilter
import com.boracomer.core.catalog.domain.RestaurantDiscoveryResult
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.domain.RestaurantMenu
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.demo.DemoNetworkSimulator
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CatalogRepositoryImpl @Inject constructor(
    private val dataSource: CatalogDataSource,
) : CatalogRepository {
    override suspend fun listRestaurants(): Result<List<RestaurantSummary>> =
        runCatching {
            dataSource.listRestaurants().restaurants.map { it.toDomain() }
        }.toCatalogResult()

    override suspend fun discoverRestaurants(
        filter: RestaurantDiscoveryFilter,
    ): Result<RestaurantDiscoveryResult> =
        runCatching {
            val response = dataSource.discoverRestaurants(
                DiscoverRestaurantsRequestDto(
                    query = filter.query,
                    cuisine = filter.cuisine,
                    maxPriceTier = filter.maxPriceTier,
                    maxEtaMinutes = filter.maxEtaMinutes,
                ),
            )
            RestaurantDiscoveryResult(
                restaurants = response.restaurants.map { it.toDomain() },
                availableCuisines = response.availableCuisines,
            )
        }.toCatalogResult()

    override suspend fun getRestaurant(restaurantId: RestaurantId): Result<RestaurantSummary> =
        runCatching {
            dataSource.getRestaurant(restaurantId.value).restaurant.toDomain()
        }.toCatalogResult()

    override suspend fun getMenu(restaurantId: RestaurantId): Result<RestaurantMenu> =
        runCatching {
            dataSource.getMenu(restaurantId.value).toDomain()
        }.toCatalogResult()
}

private fun <T> Result<T>.toCatalogResult(): Result<T> =
    fold(
        onSuccess = { Result.success(it) },
        onFailure = { Result.failure(it.toCatalogError()) },
    )

private fun Throwable.toCatalogError(): CatalogError =
    when {
        this is CatalogError -> this
        message == DemoNetworkSimulator.FORCED_FAILURE_MESSAGE -> CatalogError.Unavailable
        else -> CatalogError.Unknown(message ?: "Unknown catalog error")
    }
