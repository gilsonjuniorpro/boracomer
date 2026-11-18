package com.boracomer.core.order.domain

import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.payment.domain.PaymentMethodId

data class OrderId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

enum class OrderStatus {
    PLACED,
}

data class PlacedOrder(
    val id: OrderId,
    val restaurantId: RestaurantId,
    val restaurantName: String,
    val addressShortLine: String,
    val paymentMethodId: PaymentMethodId,
    val paymentMethodTitle: String,
    val total: Money,
    val etaMinutesMin: Int,
    val etaMinutesMax: Int,
    val placedAtEpochMillis: Long,
    val status: OrderStatus = OrderStatus.PLACED,
) {
    init {
        require(restaurantName.isNotBlank())
        require(addressShortLine.isNotBlank())
        require(paymentMethodTitle.isNotBlank())
        require(etaMinutesMin > 0)
        require(etaMinutesMax >= etaMinutesMin)
        require(placedAtEpochMillis > 0)
    }
}

sealed class PlaceOrderError : Exception() {
    data object InvalidPaymentMethod : PlaceOrderError() {
        private fun readResolve(): Any = InvalidPaymentMethod
    }

    data class QuoteUnavailable(override val cause: Throwable?) : PlaceOrderError()
}
