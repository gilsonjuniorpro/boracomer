package com.boracomer.core.order.data

import com.boracomer.core.cart.domain.AddCartItemRequest
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.cart.domain.CartRepository
import com.boracomer.core.checkout.domain.CheckoutRepository
import com.boracomer.core.demo.DemoClock
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.MarkCollectedError
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderLine
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderSchedulePresets
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.OrderStatusTransitions
import com.boracomer.core.order.domain.PlaceOrderError
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.order.domain.RateOrderError
import com.boracomer.core.order.domain.RedistributeCourierError
import com.boracomer.core.order.domain.RefundError
import com.boracomer.core.order.domain.RejectOrderError
import com.boracomer.core.order.domain.ReorderError
import com.boracomer.core.order.domain.UpdateOrderEtaError
import com.boracomer.core.order.domain.UpdateOrderStatusError
import com.boracomer.core.notification.domain.DemoNotificationRepository
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.boracomer.core.payment.domain.PaymentMethodId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryOrderRepository @Inject constructor(
    private val checkoutRepository: CheckoutRepository,
    private val cartRepository: CartRepository,
    private val clock: DemoClock,
    private val networkSimulator: DemoNetworkSimulator,
    private val notificationRepository: DemoNotificationRepository,
) : OrderRepository {

    private val ordersState = MutableStateFlow<Map<String, PlacedOrder>>(emptyMap())
    private val sequence = AtomicLong(0)

    override suspend fun placeOrder(
        paymentMethodId: PaymentMethodId,
        deliveryInstructions: String,
        tip: Money,
        promoCode: String,
        promoDiscount: Money,
        fulfillment: OrderFulfillment,
        scheduleDelayMinutes: Int,
    ): Result<PlacedOrder> =
        networkSimulator.run {
            val paymentMethod = PaymentMethodSeed.findById(paymentMethodId)
                ?: return@run Result.failure(PlaceOrderError.InvalidPaymentMethod)
            if (scheduleDelayMinutes !in OrderSchedulePresets.delayMinutes) {
                return@run Result.failure(PlaceOrderError.InvalidSchedule)
            }

            val quoteResult = checkoutRepository.quote(fulfillment)
            val quote = quoteResult.getOrElse { error ->
                return@run Result.failure(PlaceOrderError.QuoteUnavailable(error))
            }

            val effectiveTip = if (fulfillment == OrderFulfillment.PICKUP) Money.brl(0) else tip
            val orderTotal = Money(
                amountMinor = (
                    quote.total.amountMinor + effectiveTip.amountMinor - promoDiscount.amountMinor
                    ).coerceAtLeast(0),
                currencyCode = quote.total.currencyCode,
            )
            val placedAt = clock.nowEpochMillis()
            val order = PlacedOrder(
                id = OrderId("ord_${sequence.incrementAndGet()}"),
                restaurantId = quote.restaurantId,
                restaurantName = quote.restaurantName,
                addressShortLine = quote.address.shortLine,
                paymentMethodId = paymentMethod.id,
                paymentMethodTitle = paymentMethod.title,
                total = orderTotal,
                etaMinutesMin = quote.etaMinutesMin,
                etaMinutesMax = quote.etaMinutesMax,
                placedAtEpochMillis = placedAt,
                status = OrderStatus.PLACED,
                lines = quote.lines.map { line ->
                    OrderLine(
                        menuItemId = line.menuItemId,
                        name = line.name,
                        unitPrice = line.unitPrice,
                        quantity = line.quantity,
                        notes = line.notes,
                        selectedModifiers = line.selectedModifiers,
                    )
                },
                deliveryInstructions = deliveryInstructions.trim(),
                tip = effectiveTip,
                promoCode = promoCode.trim().uppercase(),
                promoDiscount = promoDiscount,
                fulfillment = fulfillment,
                scheduledForEpochMillis = OrderSchedulePresets.scheduledForEpochMillis(
                    nowEpochMillis = placedAt,
                    delayMinutes = scheduleDelayMinutes,
                ),
            )
            ordersState.update { current -> current + (order.id.value to order) }
            cartRepository.clear()
            notificationRepository.publish(
                title = "Pedido confirmado",
                body = "${order.restaurantName} · ${order.id.value}",
            )
            Result.success(order)
        }

    override suspend fun getOrder(orderId: OrderId): Result<PlacedOrder> = networkSimulator.run {
        val order = ordersState.value[orderId.value]
        if (order == null) {
            Result.failure(NoSuchElementException("Order not found: ${orderId.value}"))
        } else {
            Result.success(order)
        }
    }

    override fun observeOrder(orderId: OrderId): Flow<PlacedOrder?> =
        ordersState.asStateFlow().map { it[orderId.value] }

    override fun observeOrders(): Flow<List<PlacedOrder>> =
        ordersState.asStateFlow().map { orders ->
            orders.values.sortedByDescending { it.placedAtEpochMillis }
        }

    override suspend fun updateStatus(orderId: OrderId, status: OrderStatus): Result<PlacedOrder> =
        networkSimulator.run {
            val current = ordersState.value[orderId.value]
                ?: return@run Result.failure(UpdateOrderStatusError.NotFound)
            if (!OrderStatusTransitions.canTransition(current.status, status)) {
                return@run Result.failure(UpdateOrderStatusError.InvalidTransition)
            }
            val updated = when (status) {
                OrderStatus.OUT_FOR_DELIVERY -> current.copy(
                    status = status,
                    deliveryPin = DEMO_DELIVERY_PIN,
                    collectedFromRestaurant = false,
                )
                OrderStatus.DELIVERED, OrderStatus.CANCELLED -> current.copy(
                    status = status,
                    deliveryPin = null,
                    collectedFromRestaurant = false,
                )
                else -> current.copy(status = status)
            }
            ordersState.update { it + (orderId.value to updated) }
            notificationRepository.publish(
                title = "Status atualizado",
                body = "${updated.restaurantName} · ${updated.status.name}",
            )
            Result.success(updated)
        }

    override suspend fun confirmDelivery(orderId: OrderId, pin: String): Result<PlacedOrder> =
        networkSimulator.run {
            val current = ordersState.value[orderId.value]
                ?: return@run Result.failure(UpdateOrderStatusError.NotFound)
            if (current.status != OrderStatus.OUT_FOR_DELIVERY) {
                return@run Result.failure(UpdateOrderStatusError.InvalidTransition)
            }
            if (!current.collectedFromRestaurant) {
                return@run Result.failure(UpdateOrderStatusError.InvalidTransition)
            }
            if (pin != current.deliveryPin) {
                return@run Result.failure(UpdateOrderStatusError.InvalidDeliveryPin)
            }
            val updated = current.copy(
                status = OrderStatus.DELIVERED,
                deliveryPin = null,
                collectedFromRestaurant = false,
            )
            ordersState.update { it + (orderId.value to updated) }
            notificationRepository.publish(
                title = "Pedido entregue",
                body = "${updated.restaurantName} · ${updated.id.value}",
            )
            Result.success(updated)
        }

    override suspend fun reorder(orderId: OrderId): Result<Cart> = networkSimulator.run {
        val order = ordersState.value[orderId.value]
            ?: return@run Result.failure(ReorderError.NotFound)
        cartRepository.replaceWith(
            restaurantId = order.restaurantId,
            restaurantName = order.restaurantName,
            lines = order.lines.map { line ->
                AddCartItemRequest(
                    restaurantId = order.restaurantId,
                    restaurantName = order.restaurantName,
                    menuItemId = line.menuItemId,
                    name = line.name,
                    unitPrice = line.unitPrice,
                    quantity = line.quantity,
                    notes = line.notes,
                    selectedModifiers = line.selectedModifiers,
                    replaceExistingRestaurant = true,
                )
            },
        )
    }

    override suspend fun refundOrder(orderId: OrderId): Result<PlacedOrder> = networkSimulator.run {
        val current = ordersState.value[orderId.value]
            ?: return@run Result.failure(RefundError.NotFound)
        if (current.refunded) {
            return@run Result.failure(RefundError.AlreadyRefunded)
        }
        val eligible = current.status == OrderStatus.CANCELLED ||
            current.status == OrderStatus.DELIVERED
        if (!eligible) {
            return@run Result.failure(RefundError.NotEligible)
        }
        val updated = current.copy(refunded = true)
        ordersState.update { it + (orderId.value to updated) }
        Result.success(updated)
    }

    override suspend fun rejectOrder(orderId: OrderId, reason: String): Result<PlacedOrder> =
        networkSimulator.run {
            val trimmed = reason.trim()
            if (trimmed.isEmpty()) {
                return@run Result.failure(RejectOrderError.BlankReason)
            }
            val current = ordersState.value[orderId.value]
                ?: return@run Result.failure(RejectOrderError.NotFound)
            if (current.status != OrderStatus.PLACED) {
                return@run Result.failure(RejectOrderError.InvalidStatus)
            }
            val updated = current.copy(
                status = OrderStatus.CANCELLED,
                deliveryPin = null,
                rejectionReason = trimmed,
            )
            ordersState.update { it + (orderId.value to updated) }
            Result.success(updated)
        }

    override suspend fun rateOrder(orderId: OrderId, rating: Int): Result<PlacedOrder> =
        networkSimulator.run {
            if (rating !in 1..5) {
                return@run Result.failure(RateOrderError.InvalidRating)
            }
            val current = ordersState.value[orderId.value]
                ?: return@run Result.failure(RateOrderError.NotFound)
            if (current.status != OrderStatus.DELIVERED) {
                return@run Result.failure(RateOrderError.NotDelivered)
            }
            if (current.rating != null) {
                return@run Result.failure(RateOrderError.AlreadyRated)
            }
            val updated = current.copy(rating = rating)
            ordersState.update { it + (orderId.value to updated) }
            Result.success(updated)
        }

    override suspend fun updateEta(
        orderId: OrderId,
        etaMinutesMin: Int,
        etaMinutesMax: Int,
    ): Result<PlacedOrder> = networkSimulator.run {
        if (etaMinutesMin <= 0 || etaMinutesMax < etaMinutesMin) {
            return@run Result.failure(UpdateOrderEtaError.InvalidRange)
        }
        val current = ordersState.value[orderId.value]
            ?: return@run Result.failure(UpdateOrderEtaError.NotFound)
        val editable = current.status == OrderStatus.ACCEPTED ||
            current.status == OrderStatus.PREPARING
        if (!editable) {
            return@run Result.failure(UpdateOrderEtaError.InvalidStatus)
        }
        val updated = current.copy(
            etaMinutesMin = etaMinutesMin,
            etaMinutesMax = etaMinutesMax,
        )
        ordersState.update { it + (orderId.value to updated) }
        Result.success(updated)
    }

    override suspend fun markCollected(orderId: OrderId): Result<PlacedOrder> =
        networkSimulator.run {
            val current = ordersState.value[orderId.value]
                ?: return@run Result.failure(MarkCollectedError.NotFound)
            if (current.status != OrderStatus.OUT_FOR_DELIVERY) {
                return@run Result.failure(MarkCollectedError.InvalidStatus)
            }
            if (current.collectedFromRestaurant) {
                return@run Result.failure(MarkCollectedError.AlreadyCollected)
            }
            val updated = current.copy(collectedFromRestaurant = true)
            ordersState.update { it + (orderId.value to updated) }
            Result.success(updated)
        }

    override suspend fun redistributeCourier(orderId: OrderId): Result<PlacedOrder> =
        networkSimulator.run {
            val current = ordersState.value[orderId.value]
                ?: return@run Result.failure(RedistributeCourierError.NotFound)
            if (current.fulfillment == OrderFulfillment.PICKUP) {
                return@run Result.failure(RedistributeCourierError.PickupOnly)
            }
            val eligible = current.status == OrderStatus.READY_FOR_PICKUP ||
                current.status == OrderStatus.OUT_FOR_DELIVERY
            if (!eligible) {
                return@run Result.failure(RedistributeCourierError.InvalidStatus)
            }
            val updated = current.copy(
                status = OrderStatus.READY_FOR_PICKUP,
                deliveryPin = null,
                collectedFromRestaurant = false,
                redistributionCount = current.redistributionCount + 1,
            )
            ordersState.update { it + (orderId.value to updated) }
            Result.success(updated)
        }

    override suspend fun clearAll() {
        ordersState.value = emptyMap()
        sequence.set(0)
    }

    companion object {
        const val DEMO_DELIVERY_PIN = "4242"
    }
}
