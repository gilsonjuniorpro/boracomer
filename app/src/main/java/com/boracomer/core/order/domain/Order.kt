package com.boracomer.core.order.domain

import com.boracomer.core.cart.domain.SelectedModifier
import com.boracomer.core.catalog.domain.MenuItemId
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
    ACCEPTED,
    PREPARING,
    READY_FOR_PICKUP,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED,
}

data class OrderLine(
    val menuItemId: MenuItemId,
    val name: String,
    val unitPrice: Money,
    val quantity: Int,
    val notes: String = "",
    val selectedModifiers: List<SelectedModifier> = emptyList(),
) {
    init {
        require(quantity > 0)
        require(name.isNotBlank())
    }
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
    val deliveryPin: String? = null,
    val lines: List<OrderLine> = emptyList(),
    val refunded: Boolean = false,
    val rejectionReason: String? = null,
    val deliveryInstructions: String = "",
    val tip: Money = Money.brl(0),
    val rating: Int? = null,
    val promoCode: String = "",
    val promoDiscount: Money = Money.brl(0),
    val fulfillment: OrderFulfillment = OrderFulfillment.DELIVERY,
    val collectedFromRestaurant: Boolean = false,
    val redistributionCount: Int = 0,
    val scheduledForEpochMillis: Long? = null,
) {
    init {
        require(restaurantName.isNotBlank())
        require(addressShortLine.isNotBlank())
        require(paymentMethodTitle.isNotBlank())
        require(etaMinutesMin > 0)
        require(etaMinutesMax >= etaMinutesMin)
        require(placedAtEpochMillis > 0)
        require(redistributionCount >= 0)
        scheduledForEpochMillis?.let { require(it >= placedAtEpochMillis) }
        rating?.let { require(it in 1..5) }
    }
}

sealed class PlaceOrderError : Exception() {
    data object InvalidPaymentMethod : PlaceOrderError() {
        private fun readResolve(): Any = InvalidPaymentMethod
    }

    data object InvalidSchedule : PlaceOrderError() {
        private fun readResolve(): Any = InvalidSchedule
    }

    data class QuoteUnavailable(override val cause: Throwable?) : PlaceOrderError()
}

object OrderStatusTimeline {
    val customerVisibleSteps: List<OrderStatus> = listOf(
        OrderStatus.PLACED,
        OrderStatus.ACCEPTED,
        OrderStatus.PREPARING,
        OrderStatus.READY_FOR_PICKUP,
        OrderStatus.OUT_FOR_DELIVERY,
        OrderStatus.DELIVERED,
    )

    fun indexOf(status: OrderStatus): Int = customerVisibleSteps.indexOf(status)
}

object OrderStatusTransitions {
    private val allowed: Map<OrderStatus, Set<OrderStatus>> = mapOf(
        OrderStatus.PLACED to setOf(OrderStatus.ACCEPTED, OrderStatus.CANCELLED),
        OrderStatus.ACCEPTED to setOf(OrderStatus.PREPARING, OrderStatus.CANCELLED),
        OrderStatus.PREPARING to setOf(OrderStatus.READY_FOR_PICKUP, OrderStatus.CANCELLED),
        OrderStatus.READY_FOR_PICKUP to setOf(OrderStatus.OUT_FOR_DELIVERY, OrderStatus.CANCELLED),
        OrderStatus.OUT_FOR_DELIVERY to setOf(OrderStatus.DELIVERED, OrderStatus.CANCELLED),
    )

    fun canTransition(from: OrderStatus, to: OrderStatus): Boolean =
        allowed[from]?.contains(to) == true

    fun nextRestaurantStatus(current: OrderStatus): OrderStatus? = when (current) {
        OrderStatus.PLACED -> OrderStatus.ACCEPTED
        OrderStatus.ACCEPTED -> OrderStatus.PREPARING
        OrderStatus.PREPARING -> OrderStatus.READY_FOR_PICKUP
        else -> null
    }
}

sealed class UpdateOrderStatusError : Exception() {
    data object NotFound : UpdateOrderStatusError() {
        private fun readResolve(): Any = NotFound
    }

    data object InvalidTransition : UpdateOrderStatusError() {
        private fun readResolve(): Any = InvalidTransition
    }

    data object InvalidDeliveryPin : UpdateOrderStatusError() {
        private fun readResolve(): Any = InvalidDeliveryPin
    }
}

sealed class ReorderError : Exception() {
    data object NotFound : ReorderError() {
        private fun readResolve(): Any = NotFound
    }

    data object EmptyLines : ReorderError() {
        private fun readResolve(): Any = EmptyLines
    }
}

sealed class RefundError : Exception() {
    data object NotFound : RefundError() {
        private fun readResolve(): Any = NotFound
    }

    data object NotEligible : RefundError() {
        private fun readResolve(): Any = NotEligible
    }

    data object AlreadyRefunded : RefundError() {
        private fun readResolve(): Any = AlreadyRefunded
    }
}

sealed class RejectOrderError : Exception() {
    data object NotFound : RejectOrderError() {
        private fun readResolve(): Any = NotFound
    }

    data object InvalidStatus : RejectOrderError() {
        private fun readResolve(): Any = InvalidStatus
    }

    data object BlankReason : RejectOrderError() {
        private fun readResolve(): Any = BlankReason
    }
}

object RestaurantRejectReasons {
    const val OUT_OF_STOCK = "Sem ingredientes"
    const val CLOSING_SOON = "Loja fechando"
    const val INVALID_ORDER = "Pedido inválido"

    val presets: List<String> = listOf(OUT_OF_STOCK, CLOSING_SOON, INVALID_ORDER)
}

sealed class RateOrderError : Exception() {
    data object NotFound : RateOrderError() {
        private fun readResolve(): Any = NotFound
    }

    data object NotDelivered : RateOrderError() {
        private fun readResolve(): Any = NotDelivered
    }

    data object AlreadyRated : RateOrderError() {
        private fun readResolve(): Any = AlreadyRated
    }

    data object InvalidRating : RateOrderError() {
        private fun readResolve(): Any = InvalidRating
    }
}

sealed class UpdateOrderEtaError : Exception() {
    data object NotFound : UpdateOrderEtaError() {
        private fun readResolve(): Any = NotFound
    }

    data object InvalidStatus : UpdateOrderEtaError() {
        private fun readResolve(): Any = InvalidStatus
    }

    data object InvalidRange : UpdateOrderEtaError() {
        private fun readResolve(): Any = InvalidRange
    }
}

object RestaurantEtaPresets {
    val bumpMinutes: List<Int> = listOf(10, 20)
}

sealed class MarkCollectedError : Exception() {
    data object NotFound : MarkCollectedError() {
        private fun readResolve(): Any = NotFound
    }

    data object InvalidStatus : MarkCollectedError() {
        private fun readResolve(): Any = InvalidStatus
    }

    data object AlreadyCollected : MarkCollectedError() {
        private fun readResolve(): Any = AlreadyCollected
    }
}

sealed class RedistributeCourierError : Exception() {
    data object NotFound : RedistributeCourierError() {
        private fun readResolve(): Any = NotFound
    }

    data object InvalidStatus : RedistributeCourierError() {
        private fun readResolve(): Any = InvalidStatus
    }

    data object PickupOnly : RedistributeCourierError() {
        private fun readResolve(): Any = PickupOnly
    }
}
