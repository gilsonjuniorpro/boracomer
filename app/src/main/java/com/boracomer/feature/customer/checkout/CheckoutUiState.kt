package com.boracomer.feature.customer.checkout

import com.boracomer.core.checkout.domain.CheckoutQuote
import com.boracomer.core.payment.domain.PaymentMethod
import com.boracomer.core.payment.domain.PaymentMethodId

sealed interface CheckoutUiState {
    data object Loading : CheckoutUiState

    data class Ready(
        val quote: CheckoutQuote,
        val paymentMethods: List<PaymentMethod>,
        val selectedPaymentMethodId: PaymentMethodId,
        val deliveryInstructions: String = "",
        val isPlacingOrder: Boolean = false,
        val placeOrderError: Boolean = false,
    ) : CheckoutUiState {
        val selectedPaymentMethod: PaymentMethod
            get() = paymentMethods.first { it.id == selectedPaymentMethodId }
    }

    data class Blocked(
        val reason: CheckoutBlockedReason,
    ) : CheckoutUiState

    data object Failure : CheckoutUiState
}

enum class CheckoutBlockedReason {
    EMPTY_CART,
    MISSING_ADDRESS,
    OUT_OF_COVERAGE,
}
