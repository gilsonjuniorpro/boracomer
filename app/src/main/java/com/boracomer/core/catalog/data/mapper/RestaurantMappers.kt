package com.boracomer.core.catalog.data.mapper

import com.boracomer.core.catalog.data.dto.RestaurantSummaryDto
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.FulfillmentMode
import com.boracomer.core.catalog.domain.RestaurantAvailability
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.money.Money

fun RestaurantSummaryDto.toDomain(): RestaurantSummary =
    RestaurantSummary(
        id = RestaurantId(id),
        name = name,
        cuisine = cuisine,
        availability = availability.toAvailability(),
        fulfillmentMode = fulfillmentMode.toFulfillmentMode(),
        etaMinutesMin = etaMinutesMin,
        etaMinutesMax = etaMinutesMax,
        deliveryFee = Money(amountMinor = deliveryFeeMinor, currencyCode = currencyCode),
        priceTier = priceTier,
    )

private fun String.toAvailability(): RestaurantAvailability =
    runCatching { RestaurantAvailability.valueOf(this) }
        .getOrElse { throw CatalogError.Unknown("Unknown availability: $this") }

private fun String.toFulfillmentMode(): FulfillmentMode =
    runCatching { FulfillmentMode.valueOf(this) }
        .getOrElse { throw CatalogError.Unknown("Unknown fulfillment mode: $this") }
