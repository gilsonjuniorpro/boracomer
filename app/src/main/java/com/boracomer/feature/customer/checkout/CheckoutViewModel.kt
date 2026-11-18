package com.boracomer.feature.customer.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.checkout.domain.CheckoutQuoteError
import com.boracomer.core.checkout.domain.CheckoutRepository
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.CourierTipPresets
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.boracomer.core.payment.domain.PaymentMethodId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val checkoutRepository: CheckoutRepository,
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val paymentMethods = PaymentMethodSeed.methods
    private var selectedPaymentMethodId: PaymentMethodId = PaymentMethodSeed.defaultSelection().id
    private var deliveryInstructions: String = ""
    private var selectedTip: Money = CourierTipPresets.none

    private val _uiState = MutableStateFlow<CheckoutUiState>(CheckoutUiState.Loading)
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    private val _orderPlaced = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val orderPlaced: SharedFlow<String> = _orderPlaced.asSharedFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = CheckoutUiState.Loading
            val result = checkoutRepository.quote()
            _uiState.value = result.fold(
                onSuccess = { quote ->
                    CheckoutUiState.Ready(
                        quote = quote,
                        paymentMethods = paymentMethods,
                        selectedPaymentMethodId = selectedPaymentMethodId,
                        deliveryInstructions = deliveryInstructions,
                        selectedTip = selectedTip,
                    )
                },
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

    fun onSelectPaymentMethod(paymentMethodId: PaymentMethodId) {
        if (PaymentMethodSeed.findById(paymentMethodId) == null) return
        selectedPaymentMethodId = paymentMethodId
        val current = _uiState.value
        if (current is CheckoutUiState.Ready && !current.isPlacingOrder) {
            _uiState.value = current.copy(
                selectedPaymentMethodId = paymentMethodId,
                placeOrderError = false,
            )
        }
    }

    fun onDeliveryInstructionsChange(value: String) {
        deliveryInstructions = value
        val current = _uiState.value
        if (current is CheckoutUiState.Ready && !current.isPlacingOrder) {
            _uiState.value = current.copy(deliveryInstructions = value)
        }
    }

    fun onSelectTip(tip: Money) {
        if (tip !in CourierTipPresets.all) return
        selectedTip = tip
        val current = _uiState.value
        if (current is CheckoutUiState.Ready && !current.isPlacingOrder) {
            _uiState.value = current.copy(selectedTip = tip, placeOrderError = false)
        }
    }

    fun onPlaceOrder() {
        val current = _uiState.value
        if (current !is CheckoutUiState.Ready || current.isPlacingOrder) return

        viewModelScope.launch {
            _uiState.value = current.copy(isPlacingOrder = true, placeOrderError = false)
            val result = orderRepository.placeOrder(
                paymentMethodId = selectedPaymentMethodId,
                deliveryInstructions = deliveryInstructions,
                tip = selectedTip,
            )
            result.fold(
                onSuccess = { order ->
                    _orderPlaced.emit(order.id.value)
                },
                onFailure = {
                    val latest = _uiState.value
                    if (latest is CheckoutUiState.Ready) {
                        _uiState.value = latest.copy(isPlacingOrder = false, placeOrderError = true)
                    }
                },
            )
        }
    }
}
