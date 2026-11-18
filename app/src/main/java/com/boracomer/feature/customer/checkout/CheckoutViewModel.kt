package com.boracomer.feature.customer.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.checkout.domain.CheckoutQuoteError
import com.boracomer.core.checkout.domain.CheckoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val checkoutRepository: CheckoutRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<CheckoutUiState>(CheckoutUiState.Loading)
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = CheckoutUiState.Loading
            val result = checkoutRepository.quote()
            _uiState.value = result.fold(
                onSuccess = { CheckoutUiState.Ready(it) },
                onFailure = { error ->
                    when (error) {
                        CheckoutQuoteError.EmptyCart ->
                            CheckoutUiState.Blocked(CheckoutBlockedReason.EMPTY_CART)
                        CheckoutQuoteError.MissingAddress ->
                            CheckoutUiState.Blocked(CheckoutBlockedReason.MISSING_ADDRESS)
                        CheckoutQuoteError.OutOfCoverage ->
                            CheckoutUiState.Blocked(CheckoutBlockedReason.OUT_OF_COVERAGE)
                        else -> CheckoutUiState.Failure
                    }
                },
            )
        }
    }
}
