package com.boracomer.core.checkout.data

import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.checkout.domain.CheckoutQuote
import com.boracomer.core.checkout.domain.CheckoutQuoteError
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderFulfillment

/**
 * Offline demo pricing: fixed service fee, free delivery above a subtotal threshold.
 * Pickup waives the delivery fee and shortens the ETA window.
 */
object CheckoutQuoteCalculator {
    const val SERVICE_FEE_MINOR = 199L
    const val DELIVERY_FEE_MINOR = 799L
    const val FREE_DELIVERY_THRESHOLD_MINOR = 5_000L
    const val PICKUP_ETA_MINUTES_MIN = 15
    const val PICKUP_ETA_MINUTES_MAX = 25

    fun build(
        cart: Cart,
        address: DeliveryAddress?,
        coverage: CoverageStatus?,
        fulfillment: OrderFulfillment = OrderFulfillment.DELIVERY,
        deliveryFeeMinor: Long = DELIVERY_FEE_MINOR,
        serviceFeeMinor: Long = SERVICE_FEE_MINOR,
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
        val deliveryFee = when {
            fulfillment == OrderFulfillment.PICKUP -> Money.brl(0)
            subtotal.amountMinor >= FREE_DELIVERY_THRESHOLD_MINOR -> Money.brl(0)
            else -> Money.brl(deliveryFeeMinor)
        }
        val serviceFee = Money.brl(serviceFeeMinor)
        val total = Money.brl(subtotal.amountMinor + deliveryFee.amountMinor + serviceFee.amountMinor)
        val etaMin = if (fulfillment == OrderFulfillment.PICKUP) {
            PICKUP_ETA_MINUTES_MIN
        } else {
            inCoverage.etaMinutesMin
        }
        val etaMax = if (fulfillment == OrderFulfillment.PICKUP) {
            PICKUP_ETA_MINUTES_MAX
        } else {
            inCoverage.etaMinutesMax
        }

        return Result.success(
            CheckoutQuote(
                restaurantId = cart.restaurantId,
                restaurantName = cart.restaurantName,
                address = address,
                coverageAreaName = inCoverage.areaName,
                etaMinutesMin = etaMin,
                etaMinutesMax = etaMax,
                lines = cart.lines,
                subtotal = subtotal,
                deliveryFee = deliveryFee,
                serviceFee = serviceFee,
                total = total,
                fulfillment = fulfillment,
            ),
        )
    }
}
