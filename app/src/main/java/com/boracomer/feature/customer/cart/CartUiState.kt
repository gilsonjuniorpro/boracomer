package com.boracomer.feature.customer.cart

import com.boracomer.core.cart.domain.Cart

sealed interface CartUiState {
    data object Loading : CartUiState

    data class Content(
        val cart: Cart,
    ) : CartUiState
}
