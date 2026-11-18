package com.boracomer.core.catalog.fakes

import com.boracomer.core.catalog.data.CatalogDataSource
import com.boracomer.core.catalog.data.dto.DiscoverRestaurantsRequestDto
import com.boracomer.core.catalog.data.dto.DiscoverRestaurantsResponseDto
import com.boracomer.core.catalog.data.dto.ListRestaurantsResponseDto
import com.boracomer.core.catalog.data.dto.RestaurantMenuResponseDto
import com.boracomer.core.catalog.data.dto.RestaurantResponseDto
import com.boracomer.core.catalog.data.dto.RestaurantSummaryDto
import com.boracomer.core.catalog.domain.CatalogError

class FakeCatalogDataSource(
    var response: ListRestaurantsResponseDto = ListRestaurantsResponseDto(emptyList()),
    var discoverResponse: DiscoverRestaurantsResponseDto? = null,
    var restaurantResponse: RestaurantResponseDto? = null,
    var menuResponse: RestaurantMenuResponseDto? = null,
    var error: Throwable? = null,
) : CatalogDataSource {
    override suspend fun listRestaurants(): ListRestaurantsResponseDto {
        error?.let { throw it }
        return response
    }

    override suspend fun discoverRestaurants(
        request: DiscoverRestaurantsRequestDto,
    ): DiscoverRestaurantsResponseDto {
        error?.let { throw it }
        return discoverResponse ?: DiscoverRestaurantsResponseDto(
            restaurants = response.restaurants,
            availableCuisines = response.restaurants.map { it.cuisine }.distinct().sorted(),
        )
    }

    override suspend fun getRestaurant(restaurantId: String): RestaurantResponseDto {
        error?.let { throw it }
        return restaurantResponse ?: throw CatalogError.NotFound
    }

    override suspend fun getMenu(restaurantId: String): RestaurantMenuResponseDto {
        error?.let { throw it }
        return menuResponse ?: throw CatalogError.NotFound
    }
}

fun sampleRestaurantDto(
    id: String = "rst_sample",
    availability: String = "OPEN",
    fulfillmentMode: String = "DELIVERY",
    deliveryFeeMinor: Long = 500,
): RestaurantSummaryDto =
    RestaurantSummaryDto(
        id = id,
        name = "Sample",
        cuisine = "Brasileira",
        availability = availability,
        fulfillmentMode = fulfillmentMode,
        etaMinutesMin = 20,
        etaMinutesMax = 30,
        deliveryFeeMinor = deliveryFeeMinor,
        currencyCode = "BRL",
        priceTier = 2,
    )
