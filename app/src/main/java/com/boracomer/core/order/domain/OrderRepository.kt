package com.boracomer.core.order.domain

import com.boracomer.core.payment.domain.PaymentMethodId

interface OrderRepository {
    suspend fun placeOrder(paymentMethodId: PaymentMethodId): Result<PlacedOrder>

    suspend fun getOrder(orderId: OrderId): Result<PlacedOrder>
}
