package com.boracomer.feature.customer.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.cart.domain.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
) : ViewModel() {

    val uiState: StateFlow<CartUiState> = cartRepository.cart
        .map<Cart, CartUiState> { CartUiState.Content(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CartUiState.Loading,
        )

    fun onIncreaseQuantity(lineId: CartLineId) {
        viewModelScope.launch {
            val line = currentLine(lineId) ?: return@launch
            cartRepository.updateLineQuantity(lineId, line.quantity + 1)
        }
    }

    fun onDecreaseQuantity(lineId: CartLineId) {
        viewModelScope.launch {
            val line = currentLine(lineId) ?: return@launch
            cartRepository.updateLineQuantity(lineId, line.quantity - 1)
        }
    }

    fun onNotesChange(lineId: CartLineId, notes: String) {
        viewModelScope.launch {
            cartRepository.updateLineNotes(lineId, notes)
        }
    }

    fun onRemoveLine(lineId: CartLineId) {
        viewModelScope.launch {
            cartRepository.removeLine(lineId)
        }
    }

    fun onClearCart() {
        viewModelScope.launch {
            cartRepository.clear()
        }
    }

    private fun currentLine(lineId: CartLineId) =
        (uiState.value as? CartUiState.Content)?.cart?.lines?.firstOrNull { it.id == lineId }
}
