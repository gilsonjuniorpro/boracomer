package com.boracomer.core.catalog.data.mock

import com.boracomer.core.catalog.data.dto.RestaurantSummaryDto
import com.boracomer.core.money.Money

/**
 * Reproducible demo restaurants shared by all profiles later.
 */
object CatalogSeed {
    val restaurants: List<RestaurantSummaryDto> = listOf(
        RestaurantSummaryDto(
            id = "rst_boteco_do_centro",
            name = "Boteco do Centro",
            cuisine = "Brasileira",
            availability = "OPEN",
            fulfillmentMode = "DELIVERY_AND_PICKUP",
            etaMinutesMin = 25,
            etaMinutesMax = 40,
            deliveryFeeMinor = 599,
            currencyCode = Money.DEFAULT_CURRENCY_CODE,
            priceTier = 2,
        ),
        RestaurantSummaryDto(
            id = "rst_napoli_forno",
            name = "Napoli Forno",
            cuisine = "Italiana",
            availability = "OPEN",
            fulfillmentMode = "DELIVERY",
            etaMinutesMin = 35,
            etaMinutesMax = 50,
            deliveryFeeMinor = 799,
            currencyCode = Money.DEFAULT_CURRENCY_CODE,
            priceTier = 3,
        ),
        RestaurantSummaryDto(
            id = "rst_temaki_house",
            name = "Temaki House",
            cuisine = "Japonesa",
            availability = "PAUSED",
            fulfillmentMode = "DELIVERY_AND_PICKUP",
            etaMinutesMin = 40,
            etaMinutesMax = 55,
            deliveryFeeMinor = 699,
            currencyCode = Money.DEFAULT_CURRENCY_CODE,
            priceTier = 3,
        ),
        RestaurantSummaryDto(
            id = "rst_green_bowl",
            name = "Green Bowl",
            cuisine = "Saudável",
            availability = "CLOSED",
            fulfillmentMode = "PICKUP",
            etaMinutesMin = 15,
            etaMinutesMax = 25,
            deliveryFeeMinor = 0,
            currencyCode = Money.DEFAULT_CURRENCY_CODE,
            priceTier = 2,
        ),
        RestaurantSummaryDto(
            id = "rst_burger_garage",
            name = "Burger Garage",
            cuisine = "Hambúrguer",
            availability = "OPEN",
            fulfillmentMode = "DELIVERY_AND_PICKUP",
            etaMinutesMin = 20,
            etaMinutesMax = 35,
            deliveryFeeMinor = 499,
            currencyCode = Money.DEFAULT_CURRENCY_CODE,
            priceTier = 2,
        ),
    )
}
