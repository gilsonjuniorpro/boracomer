package com.boracomer.feature.customer.checkout

import com.boracomer.core.checkout.domain.CheckoutQuote
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.CourierTipPresets
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.order.domain.OrderSchedulePresets
import com.boracomer.core.payment.domain.PaymentMethod
import com.boracomer.core.payment.domain.PaymentMethodId

sealed interface CheckoutUiState {
    data object Loading : CheckoutUiState

    data class Ready(
        val quote: CheckoutQuote,
        val paymentMethods: List<PaymentMethod>,
        val selectedPaymentMethodId: PaymentMethodId,
        val fulfillment: OrderFulfillment = OrderFulfillment.DELIVERY,
        val scheduleDelayMinutes: Int = OrderSchedulePresets.ASAP_MINUTES,
        val deliveryInstructions: String = "",
        val selectedTip: Money = CourierTipPresets.none,
        val promoDraft: String = "",
        val appliedPromoCode: String = "",
        val promoDiscount: Money = Money.brl(0),
        val promoError: Boolean = false,
        val isPlacingOrder: Boolean = false,
        val placeOrderError: Boolean = false,
    ) : CheckoutUiState {
        val selectedPaymentMethod: PaymentMethod
            get() = paymentMethods.first { it.id == selectedPaymentMethodId }

        val effectiveTip: Money
            get() = if (fulfillment == OrderFulfillment.PICKUP) Money.brl(0) else selectedTip

        val payableTotal: Money
            get() = Money(
                amountMinor = (
                    quote.total.amountMinor + effectiveTip.amountMinor - promoDiscount.amountMinor
                    ).coerceAtLeast(0),
                currencyCode = quote.total.currencyCode,
            )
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
