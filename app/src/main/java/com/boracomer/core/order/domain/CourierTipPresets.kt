package com.boracomer.core.order.domain

import com.boracomer.core.money.Money

object CourierTipPresets {
    val none: Money = Money.brl(0)
    val small: Money = Money.brl(200)
    val medium: Money = Money.brl(500)
    val large: Money = Money.brl(1_000)

    val all: List<Money> = listOf(none, small, medium, large)
}
