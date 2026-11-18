package com.boracomer.core.order.domain

import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.payment.domain.PaymentMethodId
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OrderOpsFlagsMapperTest {

    @Test
    fun from_mapsPresentFlags() {
        val order = PlacedOrder(
            id = OrderId("ord_1"),
            restaurantId = RestaurantId("rst_demo"),
            restaurantName = "Demo Bistro",
            addressShortLine = "Rua Direita, 100 — Centro",
            paymentMethodId = PaymentMethodId("pay_pix_demo"),
            paymentMethodTitle = "PIX",
            total = Money.brl(2_498),
            etaMinutesMin = 25,
            etaMinutesMax = 45,
            placedAtEpochMillis = 1_700_000_000_900L,
            status = OrderStatus.CANCELLED,
            tip = Money.brl(500),
            promoCode = "BORA10",
            promoDiscount = Money.brl(1_000),
            rating = 4,
            rejectionReason = "Sem ingredientes",
            refunded = true,
        )

        val flags = OrderOpsFlagsMapper.from(order)
        assertThat(flags.hasAny).isTrue()
        assertThat(flags.tipMinor).isEqualTo(500)
        assertThat(flags.promoCode).isEqualTo("BORA10")
        assertThat(flags.rating).isEqualTo(4)
        assertThat(flags.rejectionReason).isEqualTo("Sem ingredientes")
        assertThat(flags.refunded).isTrue()
    }

    @Test
    fun from_emptyWhenNoFlags() {
        val order = PlacedOrder(
            id = OrderId("ord_2"),
            restaurantId = RestaurantId("rst_demo"),
            restaurantName = "Demo Bistro",
            addressShortLine = "Rua Direita, 100 — Centro",
            paymentMethodId = PaymentMethodId("pay_pix_demo"),
            paymentMethodTitle = "PIX",
            total = Money.brl(2_998),
            etaMinutesMin = 25,
            etaMinutesMax = 45,
            placedAtEpochMillis = 1_700_000_000_900L,
        )
        assertThat(OrderOpsFlagsMapper.from(order).hasAny).isFalse()
    }
}
