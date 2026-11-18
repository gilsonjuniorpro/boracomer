package com.boracomer.core.catalog.domain

import com.boracomer.core.money.Money

data class RestaurantId(val value: String) {
    init {
        require(value.isNotBlank()) { "RestaurantId must not be blank" }
    }
}

enum class FulfillmentMode {
    DELIVERY,
    PICKUP,
    DELIVERY_AND_PICKUP,
}

enum class RestaurantAvailability {
    OPEN,
    CLOSED,
    PAUSED,
}

/**
 * Summary shown in customer discovery. Detail/menu arrive in later PRs.
 */
data class RestaurantSummary(
    val id: RestaurantId,
    val name: String,
    val cuisine: String,
    val availability: RestaurantAvailability,
    val fulfillmentMode: FulfillmentMode,
    val etaMinutesMin: Int,
    val etaMinutesMax: Int,
    val deliveryFee: Money,
    val priceTier: Int,
) {
    init {
        require(name.isNotBlank())
        require(cuisine.isNotBlank())
        require(etaMinutesMin > 0)
        require(etaMinutesMax >= etaMinutesMin)
        require(priceTier in 1..4)
    }
}
