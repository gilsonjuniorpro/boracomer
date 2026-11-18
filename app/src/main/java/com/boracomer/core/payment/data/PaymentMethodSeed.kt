package com.boracomer.core.payment.data

import com.boracomer.core.payment.domain.PaymentMethod
import com.boracomer.core.payment.domain.PaymentMethodId
import com.boracomer.core.payment.domain.PaymentMethodType

object PaymentMethodSeed {
    val methods: List<PaymentMethod> = listOf(
        PaymentMethod(
            id = PaymentMethodId("pay_pix_demo"),
            type = PaymentMethodType.PIX,
            title = "PIX",
            subtitle = "Aprovação imediata na demonstração",
        ),
        PaymentMethod(
            id = PaymentMethodId("pay_card_demo"),
            type = PaymentMethodType.CREDIT_CARD,
            title = "Cartão de crédito",
            subtitle = "Visa •••• 4242",
        ),
        PaymentMethod(
            id = PaymentMethodId("pay_cash_demo"),
            type = PaymentMethodType.CASH_ON_DELIVERY,
            title = "Dinheiro na entrega",
            subtitle = "Pague ao entregador",
        ),
    )

    fun findById(id: PaymentMethodId): PaymentMethod? = methods.firstOrNull { it.id == id }

    fun defaultSelection(): PaymentMethod = methods.first()
}
