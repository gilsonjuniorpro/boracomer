package com.boracomer.core.cart.domain

import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CartTotalsTest {

    @Test
    fun emptyCart_subtotalIsZeroBrl() {
        val cart = Cart(restaurantId = null, restaurantName = null, lines = emptyList())

        assertThat(cart.isEmpty).isTrue()
        assertThat(cart.itemCount).isEqualTo(0)
        assertThat(cart.subtotal).isEqualTo(Money.brl(0))
    }
}
