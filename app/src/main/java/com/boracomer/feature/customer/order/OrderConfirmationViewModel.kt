package com.boracomer.feature.customer.order

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderConfirmationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val orderId = OrderId(
        checkNotNull(savedStateHandle.get<String>("orderId")) {
            "orderId is required"
        },
    )

    private val _uiState = MutableStateFlow<OrderConfirmationUiState>(OrderConfirmationUiState.Loading)
    val uiState: StateFlow<OrderConfirmationUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = OrderConfirmationUiState.Loading
            val result = orderRepository.getOrder(orderId)
            _uiState.value = result.fold(
                onSuccess = { OrderConfirmationUiState.Ready(it) },
                onFailure = { OrderConfirmationUiState.NotFound },
            )
        }
    }
}
