package com.boracomer.core.catalog.fakes

import com.boracomer.core.catalog.data.CatalogDataSource
import com.boracomer.core.catalog.data.dto.ListRestaurantsResponseDto
import com.boracomer.core.catalog.data.dto.RestaurantSummaryDto

class FakeCatalogDataSource(
    var response: ListRestaurantsResponseDto = ListRestaurantsResponseDto(emptyList()),
    var error: Throwable? = null,
) : CatalogDataSource {
    override suspend fun listRestaurants(): ListRestaurantsResponseDto {
        error?.let { throw it }
        return response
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
