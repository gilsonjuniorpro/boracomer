package com.boracomer.core.money

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class MoneyTest {

    @Test
    fun brl_usesDefaultCurrency() {
        val money = Money.brl(1290)

        assertThat(money.amountMinor).isEqualTo(1290)
        assertThat(money.currencyCode).isEqualTo("BRL")
    }

    @Test
    fun constructor_usesDefaultCurrencyWhenOmitted() {
        val money = Money(amountMinor = 500)

        assertThat(money.currencyCode).isEqualTo(Money.DEFAULT_CURRENCY_CODE)
    }

    @Test
    fun negativeAmount_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            Money(amountMinor = -1)
        }
    }

    @Test
    fun invalidCurrencyCode_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            Money(amountMinor = 100, currencyCode = "REAL")
        }
    }
}
