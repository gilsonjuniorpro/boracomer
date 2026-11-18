package com.boracomer.core.order.domain

import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.payment.domain.PaymentMethodId
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OrderReceiptMapperTest {

    @Test
    fun from_mapsPaymentLinesAndTotals() {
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
            placedAtEpochMillis = 1_700_000_000_600L,
            lines = listOf(
                OrderLine(
                    menuItemId = MenuItemId("itm_1"),
                    name = "Prato demo",
                    unitPrice = Money.brl(2_000),
                    quantity = 1,
                ),
            ),
            tip = Money.brl(500),
            promoCode = "BORA10",
            promoDiscount = Money.brl(1_000),
            fulfillment = OrderFulfillment.DELIVERY,
        )

        val receipt = OrderReceiptMapper.from(order)

        assertThat(receipt.paymentMethodTitle).isEqualTo("PIX")
        assertThat(receipt.lines).hasSize(1)
        assertThat(receipt.lines.first().lineTotal.amountMinor).isEqualTo(2_000)
        assertThat(receipt.tip.amountMinor).isEqualTo(500)
        assertThat(receipt.promoCode).isEqualTo("BORA10")
        assertThat(receipt.total.amountMinor).isEqualTo(2_498)
    }
}
