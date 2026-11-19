package com.boracomer.core.catalog.data.dto

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CatalogDtoDefaultsTest {

    @Test
    fun discoverRequest_defaultsAreEmpty() {
        val request = DiscoverRestaurantsRequestDto()

        assertThat(request.query).isEmpty()
        assertThat(request.cuisine).isNull()
        assertThat(request.maxPriceTier).isNull()
        assertThat(request.maxEtaMinutes).isNull()
    }

    @Test
    fun restaurantResponse_wrapsSummary() {
        val summary = RestaurantSummaryDto(
            id = "rst_1",
            name = "Demo",
            cuisine = "Brasileira",
            availability = "OPEN",
            fulfillmentMode = "DELIVERY",
            etaMinutesMin = 20,
            etaMinutesMax = 30,
            deliveryFeeMinor = 500,
            currencyCode = "BRL",
            priceTier = 2,
        )

        assertThat(RestaurantResponseDto(summary).restaurant).isEqualTo(summary)
    }

    @Test
    fun modifierOptionDto_keepsPriceDelta() {
        val option = ModifierOptionDto(
            id = "opt_1",
            name = "Bacon",
            priceDeltaMinor = 500,
            currencyCode = "BRL",
        )

        assertThat(option.priceDeltaMinor).isEqualTo(500)
    }
}
