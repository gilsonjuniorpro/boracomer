package com.boracomer.core.payment.data

import com.boracomer.core.payment.domain.PaymentMethodId
import com.boracomer.core.payment.domain.PaymentMethodType
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PaymentMethodSeedTest {

    @Test
    fun methods_includePixCardAndCash() {
        val types = PaymentMethodSeed.methods.map { it.type }.toSet()

        assertThat(types).containsExactly(
            PaymentMethodType.PIX,
            PaymentMethodType.CREDIT_CARD,
            PaymentMethodType.CASH_ON_DELIVERY,
        )
    }

    @Test
    fun findById_returnsMatchingMethod() {
        val method = PaymentMethodSeed.findById(PaymentMethodId("pay_card_demo"))

        assertThat(method).isNotNull()
        assertThat(method!!.type).isEqualTo(PaymentMethodType.CREDIT_CARD)
        assertThat(method.title).contains("Cartão")
    }

    @Test
    fun defaultSelection_isFirstSeededMethod() {
        assertThat(PaymentMethodSeed.defaultSelection())
            .isEqualTo(PaymentMethodSeed.methods.first())
    }
}
