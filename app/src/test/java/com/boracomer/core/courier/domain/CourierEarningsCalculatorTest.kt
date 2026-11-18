package com.boracomer.core.courier.domain

import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.payment.domain.PaymentMethodId
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CourierEarningsCalculatorTest {

    @Test
    fun summarize_countsDeliveredBaseAndTips() {
        val orders = listOf(
            sampleOrder("ord_1", OrderStatus.DELIVERED, tipMinor = 500),
            sampleOrder("ord_2", OrderStatus.DELIVERED, tipMinor = 0),
            sampleOrder("ord_3", OrderStatus.OUT_FOR_DELIVERY, tipMinor = 1_000),
        )

        val summary = CourierEarningsCalculator.summarize(orders)

        assertThat(summary.completedDeliveries).isEqualTo(2)
        assertThat(summary.baseEarnings.amountMinor)
            .isEqualTo(2 * CourierEarningsCalculator.BASE_FEE_MINOR_PER_DELIVERY)
        assertThat(summary.tips.amountMinor).isEqualTo(500)
        assertThat(summary.total.amountMinor)
            .isEqualTo(summary.baseEarnings.amountMinor + summary.tips.amountMinor)
    }

    private fun sampleOrder(id: String, status: OrderStatus, tipMinor: Long) = PlacedOrder(
        id = OrderId(id),
        restaurantId = RestaurantId("rst_demo"),
        restaurantName = "Demo Bistro",
        addressShortLine = "Rua Direita, 100 — Centro",
        paymentMethodId = PaymentMethodId("pay_pix_demo"),
        paymentMethodTitle = "PIX",
        total = Money.brl(2_998 + tipMinor),
        etaMinutesMin = 25,
        etaMinutesMax = 45,
        placedAtEpochMillis = 1_700_000_000_900L,
        status = status,
        tip = Money.brl(tipMinor),
    )
}
