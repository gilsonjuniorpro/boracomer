package com.boracomer.core.checkout.domain

import com.boracomer.core.order.domain.OrderFulfillment

interface CheckoutRepository {
    suspend fun quote(
        fulfillment: OrderFulfillment = OrderFulfillment.DELIVERY,
    ): Result<CheckoutQuote>
}
