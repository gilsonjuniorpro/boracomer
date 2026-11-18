package com.boracomer.core.order.domain

object OrderDeliveryNotes {
    fun forCourier(order: PlacedOrder): String? =
        order.deliveryInstructions.trim().takeIf { it.isNotEmpty() }
}
