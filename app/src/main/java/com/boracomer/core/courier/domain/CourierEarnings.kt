package com.boracomer.core.courier.domain

import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlacedOrder

data class CourierEarningsSummary(
    val completedDeliveries: Int,
    val baseEarnings: Money,
    val tips: Money,
    val total: Money,
) {
    init {
        require(completedDeliveries >= 0)
        require(total.amountMinor == baseEarnings.amountMinor + tips.amountMinor)
    }
}

object CourierEarningsCalculator {
    const val BASE_FEE_MINOR_PER_DELIVERY: Long = 600

    fun summarize(orders: List<PlacedOrder>): CourierEarningsSummary {
        val delivered = orders.filter { it.status == OrderStatus.DELIVERED }
        val tipsMinor = delivered.sumOf { it.tip.amountMinor }
        val baseMinor = delivered.size * BASE_FEE_MINOR_PER_DELIVERY
        return CourierEarningsSummary(
            completedDeliveries = delivered.size,
            baseEarnings = Money.brl(baseMinor),
            tips = Money.brl(tipsMinor),
            total = Money.brl(baseMinor + tipsMinor),
        )
    }
}
