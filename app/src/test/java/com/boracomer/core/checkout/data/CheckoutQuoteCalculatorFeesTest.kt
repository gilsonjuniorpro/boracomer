package com.boracomer.core.checkout.data

import com.boracomer.core.address.data.CoverageSeed
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CheckoutQuoteCalculatorFeesTest {
    @Test
    fun build_usesConfiguredDeliveryAndServiceFees() {
        val address = CoverageSeed.demoAddresses.first { it.id.value == "addr_centro_demo" }
        val coverage = CoverageSeed.coverageFor(address) as CoverageStatus.InCoverage
        val line = CartLine(
            id = CartLineId("line_1"),
            menuItemId = MenuItemId("itm_1"),
            name = "Prato demo",
            unitPrice = Money.brl(2_000),
            quantity = 1,
            notes = "",
            selectedModifiers = emptyList(),
        )
        val quote = CheckoutQuoteCalculator.build(
            cart = Cart(
                restaurantId = RestaurantId("rst_demo"),
                restaurantName = "Demo Bistro",
                lines = listOf(line),
            ),
            address = address,
            coverage = coverage,
            deliveryFeeMinor = 499L,
            serviceFeeMinor = 299L,
        ).getOrThrow()

        assertThat(quote.deliveryFee.amountMinor).isEqualTo(499L)
        assertThat(quote.serviceFee.amountMinor).isEqualTo(299L)
        assertThat(quote.total.amountMinor).isEqualTo(2_000 + 499 + 299)
    }
}
