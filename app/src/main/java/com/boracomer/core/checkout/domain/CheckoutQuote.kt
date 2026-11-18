package com.boracomer.core.checkout.domain

import com.boracomer.core.address.domain.DeliveryAddress
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderFulfillment

data class CheckoutQuote(
    val restaurantId: RestaurantId,
    val restaurantName: String,
    val address: DeliveryAddress,
    val coverageAreaName: String,
    val etaMinutesMin: Int,
    val etaMinutesMax: Int,
    val lines: List<CartLine>,
    val subtotal: Money,
    val deliveryFee: Money,
    val serviceFee: Money,
    val total: Money,
    val fulfillment: OrderFulfillment = OrderFulfillment.DELIVERY,
) {
    init {
        require(restaurantName.isNotBlank())
        require(coverageAreaName.isNotBlank())
        require(lines.isNotEmpty())
        require(etaMinutesMin > 0)
        require(etaMinutesMax >= etaMinutesMin)
        require(total.amountMinor == subtotal.amountMinor + deliveryFee.amountMinor + serviceFee.amountMinor)
    }
}

sealed class CheckoutQuoteError : Exception() {
    data object EmptyCart : CheckoutQuoteError() {
        private fun readResolve(): Any = EmptyCart
    }

    data object MissingAddress : CheckoutQuoteError() {
        private fun readResolve(): Any = MissingAddress
    }

    data object OutOfCoverage : CheckoutQuoteError() {
        private fun readResolve(): Any = OutOfCoverage
    }
}
