package com.boracomer.core.courier.domain

import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.payment.domain.PaymentMethodId
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CourierNavigationUriTest {

    @Test
    fun forDeliveryAddress_encodesQuery() {
        val order = PlacedOrder(
            id = OrderId("ord_1"),
            restaurantId = RestaurantId("rst_demo"),
            restaurantName = "Demo Bistro",
            addressShortLine = "Rua Direita, 100 — Centro",
            paymentMethodId = PaymentMethodId("pay_pix_demo"),
            paymentMethodTitle = "PIX",
            total = Money.brl(2_998),
            etaMinutesMin = 25,
            etaMinutesMax = 45,
            placedAtEpochMillis = 1_700_000_000_600L,
        )

        val uri = CourierNavigationUri.forDeliveryAddress(order)

        assertThat(uri).startsWith("https://maps.google.com/?q=")
        assertThat(uri).contains("Rua")
        assertThat(uri).contains("Centro")
    }
}
