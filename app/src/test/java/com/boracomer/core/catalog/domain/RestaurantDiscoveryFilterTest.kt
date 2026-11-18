package com.boracomer.core.catalog.domain

import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RestaurantDiscoveryFilterTest {

    private val boteco = restaurant(
        id = "rst_boteco_do_centro",
        name = "Boteco do Centro",
        cuisine = "Brasileira",
        priceTier = 2,
        etaMin = 25,
    )
    private val napoli = restaurant(
        id = "rst_napoli_forno",
        name = "Napoli Forno",
        cuisine = "Italiana",
        priceTier = 3,
        etaMin = 35,
    )
    private val green = restaurant(
        id = "rst_green_bowl",
        name = "Green Bowl",
        cuisine = "Saudável",
        priceTier = 2,
        etaMin = 15,
    )

    @Test
    fun applyDiscoveryFilter_matchesRestaurantName() {
        val result = listOf(boteco, napoli).applyDiscoveryFilter(
            RestaurantDiscoveryFilter(query = "napoli"),
        )

        assertThat(result).containsExactly(napoli)
    }

    @Test
    fun applyDiscoveryFilter_matchesDishViaRestaurantIds() {
        val result = listOf(boteco, napoli).applyDiscoveryFilter(
            filter = RestaurantDiscoveryFilter(query = "feijoada"),
            restaurantIdsMatchingDishQuery = setOf(boteco.id),
        )

        assertThat(result).containsExactly(boteco)
    }

    @Test
    fun applyDiscoveryFilter_appliesCuisinePriceAndEta() {
        val result = listOf(boteco, napoli, green).applyDiscoveryFilter(
            RestaurantDiscoveryFilter(
                cuisine = "Brasileira",
                maxPriceTier = 2,
                maxEtaMinutes = 30,
            ),
        )

        assertThat(result).containsExactly(boteco)
    }

    @Test
    fun hasActiveConstraints_detectsAnyFilter() {
        assertThat(RestaurantDiscoveryFilter().hasActiveConstraints).isFalse()
        assertThat(RestaurantDiscoveryFilter(query = "pizza").hasActiveConstraints).isTrue()
        assertThat(RestaurantDiscoveryFilter(cuisine = "Italiana").hasActiveConstraints).isTrue()
    }

    private fun restaurant(
        id: String,
        name: String,
        cuisine: String,
        priceTier: Int,
        etaMin: Int,
    ): RestaurantSummary =
        RestaurantSummary(
            id = RestaurantId(id),
            name = name,
            cuisine = cuisine,
            availability = RestaurantAvailability.OPEN,
            fulfillmentMode = FulfillmentMode.DELIVERY,
            etaMinutesMin = etaMin,
            etaMinutesMax = etaMin + 10,
            deliveryFee = Money.brl(500),
            priceTier = priceTier,
        )
}
