package com.boracomer.feature.customer.checkout

import com.boracomer.core.checkout.domain.CheckoutQuote

sealed interface CheckoutUiState {
    data object Loading : CheckoutUiState

    data class Ready(
        val quote: CheckoutQuote,
    ) : CheckoutUiState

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
