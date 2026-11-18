package com.boracomer.core.checkout.data

import com.boracomer.core.address.data.CoverageSeed
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderFulfillment
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CheckoutQuoteCalculatorPickupTest {

    private val centroAddress = CoverageSeed.demoAddresses.first { it.id.value == "addr_centro_demo" }
    private val centroCoverage = CoverageSeed.coverageFor(centroAddress) as CoverageStatus.InCoverage

    @Test
    fun build_pickup_waivesDeliveryFeeAndShortensEta() {
        val result = CheckoutQuoteCalculator.build(
            cart = sampleCart(subtotalMinor = 2_000),
            address = centroAddress,
            coverage = centroCoverage,
            fulfillment = OrderFulfillment.PICKUP,
        )

        val quote = result.getOrThrow()
        assertThat(quote.fulfillment).isEqualTo(OrderFulfillment.PICKUP)
        assertThat(quote.deliveryFee.amountMinor).isEqualTo(0)
        assertThat(quote.etaMinutesMin).isEqualTo(CheckoutQuoteCalculator.PICKUP_ETA_MINUTES_MIN)
        assertThat(quote.etaMinutesMax).isEqualTo(CheckoutQuoteCalculator.PICKUP_ETA_MINUTES_MAX)
        assertThat(quote.total.amountMinor).isEqualTo(2_000 + CheckoutQuoteCalculator.SERVICE_FEE_MINOR)
    }

    private fun sampleCart(subtotalMinor: Long): Cart {
        val line = CartLine(
            id = CartLineId("line_1"),
            menuItemId = MenuItemId("itm_1"),
            name = "Prato demo",
            unitPrice = Money.brl(subtotalMinor),
            quantity = 1,
            notes = "",
            selectedModifiers = emptyList(),
        )
        return Cart(
            restaurantId = RestaurantId("rst_demo"),
            restaurantName = "Demo Bistro",
            lines = listOf(line),
        )
    }
}
