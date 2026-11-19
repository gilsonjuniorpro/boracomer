package com.boracomer.core.order.domain

import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.money.Money
import com.boracomer.core.payment.domain.PaymentMethodId
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    suspend fun placeOrder(
        paymentMethodId: PaymentMethodId,
        deliveryInstructions: String = "",
        tip: Money = Money.brl(0),
        promoCode: String = "",
        promoDiscount: Money = Money.brl(0),
        fulfillment: OrderFulfillment = OrderFulfillment.DELIVERY,
        scheduleDelayMinutes: Int = OrderSchedulePresets.ASAP_MINUTES,
    ): Result<PlacedOrder>

    suspend fun getOrder(orderId: OrderId): Result<PlacedOrder>

    fun observeOrder(orderId: OrderId): Flow<PlacedOrder?>

    fun observeOrders(): Flow<List<PlacedOrder>>

    suspend fun updateStatus(orderId: OrderId, status: OrderStatus): Result<PlacedOrder>

    suspend fun confirmDelivery(orderId: OrderId, pin: String): Result<PlacedOrder>

    suspend fun reorder(orderId: OrderId): Result<Cart>

    suspend fun refundOrder(orderId: OrderId): Result<PlacedOrder>

    suspend fun rejectOrder(orderId: OrderId, reason: String): Result<PlacedOrder>

    suspend fun rateOrder(orderId: OrderId, rating: Int): Result<PlacedOrder>

    suspend fun updateEta(
        orderId: OrderId,
        etaMinutesMin: Int,
        etaMinutesMax: Int,
    ): Result<PlacedOrder>

    suspend fun markCollected(orderId: OrderId): Result<PlacedOrder>

    suspend fun redistributeCourier(orderId: OrderId): Result<PlacedOrder>

    /** Wipes in-memory demo orders so a presentation can restart cleanly. */
    suspend fun clearAll()
}
