package com.boracomer.core.checkout.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DemoPromoCodesTest {

    @Test
    fun discountFor_bora10_isCaseInsensitive() {
        assertThat(DemoPromoCodes.discountFor("bora10")!!.amountMinor).isEqualTo(1_000)
    }

    @Test
    fun discountFor_unknown_returnsNull() {
        assertThat(DemoPromoCodes.discountFor("NADA")).isNull()
    }
}
