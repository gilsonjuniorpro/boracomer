package com.boracomer.core.checkout.data

import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.checkout.domain.CheckoutQuote
import com.boracomer.core.checkout.domain.CheckoutQuoteError
import com.boracomer.core.money.Money

/**
 * Offline demo pricing: fixed service fee, free delivery above a subtotal threshold.
 */
object CheckoutQuoteCalculator {
    const val SERVICE_FEE_MINOR = 199L
    const val DELIVERY_FEE_MINOR = 799L
    const val FREE_DELIVERY_THRESHOLD_MINOR = 5_000L

    fun build(
        cart: Cart,
        address: DeliveryAddress?,
        coverage: CoverageStatus?,
    ): Result<CheckoutQuote> {
        if (cart.isEmpty || cart.restaurantId == null || cart.restaurantName.isNullOrBlank()) {
            return Result.failure(CheckoutQuoteError.EmptyCart)
        }
        if (address == null) {
            return Result.failure(CheckoutQuoteError.MissingAddress)
        }
        val inCoverage = coverage as? CoverageStatus.InCoverage
            ?: return Result.failure(CheckoutQuoteError.OutOfCoverage)

        val subtotal = cart.subtotal
        val deliveryFee = if (subtotal.amountMinor >= FREE_DELIVERY_THRESHOLD_MINOR) {
            Money.brl(0)
        } else {
            Money.brl(DELIVERY_FEE_MINOR)
        }
        val serviceFee = Money.brl(SERVICE_FEE_MINOR)
        val total = Money.brl(subtotal.amountMinor + deliveryFee.amountMinor + serviceFee.amountMinor)

        return Result.success(
            CheckoutQuote(
                restaurantId = cart.restaurantId,
                restaurantName = cart.restaurantName,
                address = address,
                coverageAreaName = inCoverage.areaName,
                etaMinutesMin = inCoverage.etaMinutesMin,
                etaMinutesMax = inCoverage.etaMinutesMax,
                lines = cart.lines,
                subtotal = subtotal,
                deliveryFee = deliveryFee,
                serviceFee = serviceFee,
                total = total,
            ),
        )
    }
}
