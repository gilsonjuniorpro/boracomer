package com.boracomer.core.money

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MoneyFormatTest {

    @Test
    fun formatBrl_formatsMinorUnitsAsCurrency() {
        val formatted = Money.brl(1_290).formatBrl()

        assertThat(formatted).contains("12")
        assertThat(formatted).contains("90")
    }
}
