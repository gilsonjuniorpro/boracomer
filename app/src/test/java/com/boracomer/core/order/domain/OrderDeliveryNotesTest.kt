package com.boracomer.core.order.domain

import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.payment.domain.PaymentMethodId
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OrderDeliveryNotesTest {

    @Test
    fun forCourier_returnsTrimmedNotes() {
        val order = sampleOrder(instructions = "  Interfone 12  ")
        assertThat(OrderDeliveryNotes.forCourier(order)).isEqualTo("Interfone 12")
    }

    @Test
    fun forCourier_blankReturnsNull() {
        val order = sampleOrder(instructions = "   ")
        assertThat(OrderDeliveryNotes.forCourier(order)).isNull()
    }

    private fun sampleOrder(instructions: String) = PlacedOrder(
        id = OrderId("ord_1"),
        restaurantId = RestaurantId("rst_demo"),
        restaurantName = "Demo Bistro",
        addressShortLine = "Rua Direita, 100 — Centro",
        paymentMethodId = PaymentMethodId("pay_pix_demo"),
        paymentMethodTitle = "PIX",
        total = Money.brl(2_998),
        etaMinutesMin = 25,
        etaMinutesMax = 45,
        placedAtEpochMillis = 1_700_000_000_900L,
        deliveryInstructions = instructions,
    )
}
