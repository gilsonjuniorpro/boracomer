package com.boracomer.core.courier.domain

import com.boracomer.core.order.domain.PlacedOrder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object CourierNavigationUri {
    fun forDeliveryAddress(order: PlacedOrder): String {
        val query = URLEncoder.encode(order.addressShortLine, StandardCharsets.UTF_8.toString())
        return "https://maps.google.com/?q=$query"
    }
}
