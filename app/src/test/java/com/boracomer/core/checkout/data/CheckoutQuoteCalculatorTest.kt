package com.boracomer.core.checkout.data

import com.boracomer.core.address.data.CoverageSeed
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.checkout.domain.CheckoutQuoteError
import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CheckoutQuoteCalculatorTest {

    private val centroAddress = CoverageSeed.demoAddresses.first { it.id.value == "addr_centro_demo" }
    private val centroCoverage = CoverageSeed.coverageFor(centroAddress) as CoverageStatus.InCoverage

    @Test
    fun build_emptyCart_fails() {
        val result = CheckoutQuoteCalculator.build(
            cart = Cart(restaurantId = null, restaurantName = null, lines = emptyList()),
            address = centroAddress,
            coverage = centroCoverage,
        )

        assertThat(result.exceptionOrNull()).isEqualTo(CheckoutQuoteError.EmptyCart)
    }

    @Test
    fun build_missingAddress_fails() {
        val result = CheckoutQuoteCalculator.build(
            cart = sampleCart(subtotalMinor = 2_000),
            address = null,
            coverage = null,
        )

        assertThat(result.exceptionOrNull()).isEqualTo(CheckoutQuoteError.MissingAddress)
    }

    @Test
    fun build_outOfCoverage_fails() {
        val result = CheckoutQuoteCalculator.build(
            cart = sampleCart(subtotalMinor = 2_000),
            address = centroAddress,
            coverage = CoverageStatus.OutOfCoverage,
        )

        assertThat(result.exceptionOrNull()).isEqualTo(CheckoutQuoteError.OutOfCoverage)
    }

    @Test
    fun build_chargesDeliveryBelowThreshold() {
        val result = CheckoutQuoteCalculator.build(
            cart = sampleCart(subtotalMinor = 2_000),
            address = centroAddress,
            coverage = centroCoverage,
        )

        val quote = result.getOrThrow()
        assertThat(quote.subtotal.amountMinor).isEqualTo(2_000)
        assertThat(quote.deliveryFee.amountMinor).isEqualTo(CheckoutQuoteCalculator.DELIVERY_FEE_MINOR)
        assertThat(quote.serviceFee.amountMinor).isEqualTo(CheckoutQuoteCalculator.SERVICE_FEE_MINOR)
        assertThat(quote.total.amountMinor).isEqualTo(2_000 + 799 + 199)
        assertThat(quote.coverageAreaName).isEqualTo("Centro")
    }

    @Test
    fun build_waivesDeliveryAtOrAboveThreshold() {
        val result = CheckoutQuoteCalculator.build(
            cart = sampleCart(subtotalMinor = 5_000),
            address = centroAddress,
            coverage = centroCoverage,
        )

        val quote = result.getOrThrow()
        assertThat(quote.deliveryFee.amountMinor).isEqualTo(0)
        assertThat(quote.total.amountMinor).isEqualTo(5_000 + CheckoutQuoteCalculator.SERVICE_FEE_MINOR)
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
