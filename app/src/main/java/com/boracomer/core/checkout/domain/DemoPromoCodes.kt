package com.boracomer.core.checkout.domain

import com.boracomer.core.money.Money

object DemoPromoCodes {
    const val BORA10 = "BORA10"

    fun discountFor(code: String): Money? =
        when (code.trim().uppercase()) {
            BORA10 -> Money.brl(1_000)
            else -> null
        }
}
