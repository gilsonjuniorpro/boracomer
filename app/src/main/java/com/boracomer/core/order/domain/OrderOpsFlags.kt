package com.boracomer.core.order.domain

data class OrderOpsFlags(
    val tipMinor: Long,
    val promoCode: String?,
    val rating: Int?,
    val rejectionReason: String?,
    val refunded: Boolean,
) {
    val hasAny: Boolean
        get() = tipMinor > 0 ||
            !promoCode.isNullOrBlank() ||
            rating != null ||
            !rejectionReason.isNullOrBlank() ||
            refunded
}

object OrderOpsFlagsMapper {
    fun from(order: PlacedOrder): OrderOpsFlags = OrderOpsFlags(
        tipMinor = order.tip.amountMinor,
        promoCode = order.promoCode.takeIf { it.isNotBlank() },
        rating = order.rating,
        rejectionReason = order.rejectionReason?.takeIf { it.isNotBlank() },
        refunded = order.refunded,
    )
}
