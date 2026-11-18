package com.boracomer.core.payment.domain

data class PaymentMethodId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

enum class PaymentMethodType {
    PIX,
    CREDIT_CARD,
    CASH_ON_DELIVERY,
}

data class PaymentMethod(
    val id: PaymentMethodId,
    val type: PaymentMethodType,
    val title: String,
    val subtitle: String,
) {
    init {
        require(title.isNotBlank())
        require(subtitle.isNotBlank())
    }
}
