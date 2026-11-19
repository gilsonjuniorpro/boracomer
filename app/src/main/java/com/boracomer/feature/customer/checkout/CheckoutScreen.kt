package com.boracomer.feature.customer.checkout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boracomer.R
import com.boracomer.core.checkout.domain.CheckoutQuote
import com.boracomer.core.money.Money
import com.boracomer.core.money.formatBrl
import com.boracomer.core.order.domain.CourierTipPresets
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.order.domain.OrderSchedulePresets
import com.boracomer.core.payment.domain.PaymentMethod
import com.boracomer.core.payment.domain.PaymentMethodId

@Composable
fun CheckoutRoute(
    onBack: () -> Unit,
    onOrderPlaced: (orderId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CheckoutViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.orderPlaced.collect { orderId ->
            onOrderPlaced(orderId)
        }
    }
    CheckoutScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::refresh,
        onSelectFulfillment = viewModel::onSelectFulfillment,
        onSelectScheduleDelay = viewModel::onSelectScheduleDelay,
        onSelectPaymentMethod = viewModel::onSelectPaymentMethod,
        onDeliveryInstructionsChange = viewModel::onDeliveryInstructionsChange,
        onSelectTip = viewModel::onSelectTip,
        onPromoDraftChange = viewModel::onPromoDraftChange,
        onApplyPromo = viewModel::onApplyPromo,
        onPlaceOrder = viewModel::onPlaceOrder,
        modifier = modifier,
    )
}

@Composable
fun CheckoutScreen(
    uiState: CheckoutUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSelectFulfillment: (OrderFulfillment) -> Unit,
    onSelectScheduleDelay: (Int) -> Unit,
    onSelectPaymentMethod: (PaymentMethodId) -> Unit,
    onDeliveryInstructionsChange: (String) -> Unit,
    onSelectTip: (Money) -> Unit,
    onPromoDraftChange: (String) -> Unit,
    onApplyPromo: () -> Unit,
    onPlaceOrder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
    ) {
        OutlinedButton(onClick = onBack) {
            Text(text = stringResource(R.string.action_back))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.customer_checkout_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (uiState) {
            CheckoutUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            is CheckoutUiState.Ready -> {
                CheckoutQuoteContent(
                    quote = uiState.quote,
                    paymentMethods = uiState.paymentMethods,
                    selectedPaymentMethodId = uiState.selectedPaymentMethodId,
                    fulfillment = uiState.fulfillment,
                    scheduleDelayMinutes = uiState.scheduleDelayMinutes,
                    deliveryInstructions = uiState.deliveryInstructions,
                    selectedTip = uiState.effectiveTip,
                    promoDraft = uiState.promoDraft,
                    appliedPromoCode = uiState.appliedPromoCode,
                    promoDiscount = uiState.promoDiscount,
                    promoError = uiState.promoError,
                    payableTotal = uiState.payableTotal,
                    isPlacingOrder = uiState.isPlacingOrder,
                    placeOrderError = uiState.placeOrderError,
                    onSelectFulfillment = onSelectFulfillment,
                    onSelectScheduleDelay = onSelectScheduleDelay,
                    onSelectPaymentMethod = onSelectPaymentMethod,
                    onDeliveryInstructionsChange = onDeliveryInstructionsChange,
                    onSelectTip = onSelectTip,
                    onPromoDraftChange = onPromoDraftChange,
                    onApplyPromo = onApplyPromo,
                    onPlaceOrder = onPlaceOrder,
                )
            }

            is CheckoutUiState.Blocked -> {
                Text(
                    text = stringResource(
                        when (uiState.reason) {
                            CheckoutBlockedReason.EMPTY_CART -> R.string.customer_checkout_blocked_empty_cart
                            CheckoutBlockedReason.MISSING_ADDRESS -> R.string.customer_checkout_blocked_missing_address
                            CheckoutBlockedReason.OUT_OF_COVERAGE -> R.string.customer_checkout_blocked_out_of_coverage
                        },
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (uiState.reason == CheckoutBlockedReason.EMPTY_CART) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.customer_checkout_blocked_empty_cart_supporting),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onBack) {
                    Text(text = stringResource(R.string.action_back))
                }
            }

            CheckoutUiState.Failure -> {
                Text(text = stringResource(R.string.customer_checkout_error_unknown))
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onRetry) {
                    Text(text = stringResource(R.string.action_retry))
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.CheckoutQuoteContent(
    quote: CheckoutQuote,
    paymentMethods: List<PaymentMethod>,
    selectedPaymentMethodId: PaymentMethodId,
    fulfillment: OrderFulfillment,
    scheduleDelayMinutes: Int,
    deliveryInstructions: String,
    selectedTip: Money,
    promoDraft: String,
    appliedPromoCode: String,
    promoDiscount: Money,
    promoError: Boolean,
    payableTotal: Money,
    isPlacingOrder: Boolean,
    placeOrderError: Boolean,
    onSelectFulfillment: (OrderFulfillment) -> Unit,
    onSelectScheduleDelay: (Int) -> Unit,
    onSelectPaymentMethod: (PaymentMethodId) -> Unit,
    onDeliveryInstructionsChange: (String) -> Unit,
    onSelectTip: (Money) -> Unit,
    onPromoDraftChange: (String) -> Unit,
    onApplyPromo: () -> Unit,
    onPlaceOrder: () -> Unit,
) {
    Text(
        text = stringResource(R.string.customer_checkout_restaurant, quote.restaurantName),
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        text = stringResource(
            if (fulfillment == OrderFulfillment.PICKUP) {
                R.string.customer_checkout_address_pickup
            } else {
                R.string.customer_checkout_address
            },
            quote.address.shortLine,
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = stringResource(
            R.string.customer_checkout_eta,
            quote.coverageAreaName,
            quote.etaMinutesMin,
            quote.etaMinutesMax,
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(12.dp))
    LazyColumn(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.customer_checkout_fulfillment_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.customer_checkout_fulfillment_supporting),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = fulfillment == OrderFulfillment.DELIVERY,
                    onClick = { onSelectFulfillment(OrderFulfillment.DELIVERY) },
                    enabled = !isPlacingOrder,
                    label = { Text(text = stringResource(R.string.customer_checkout_fulfillment_delivery)) },
                )
                FilterChip(
                    selected = fulfillment == OrderFulfillment.PICKUP,
                    onClick = { onSelectFulfillment(OrderFulfillment.PICKUP) },
                    enabled = !isPlacingOrder,
                    label = { Text(text = stringResource(R.string.customer_checkout_fulfillment_pickup)) },
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.customer_checkout_schedule_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.customer_checkout_schedule_supporting),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OrderSchedulePresets.delayMinutes.forEach { delay ->
                    FilterChip(
                        selected = scheduleDelayMinutes == delay,
                        onClick = { onSelectScheduleDelay(delay) },
                        enabled = !isPlacingOrder,
                        label = {
                            Text(
                                text = if (delay == OrderSchedulePresets.ASAP_MINUTES) {
                                    stringResource(R.string.customer_checkout_schedule_asap)
                                } else {
                                    stringResource(R.string.customer_checkout_schedule_later, delay)
                                },
                            )
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        items(quote.lines, key = { it.id.value }) { line ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(
                        R.string.customer_cart_line_title,
                        line.quantity,
                        line.name,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Text(text = line.lineTotal.formatBrl())
            }
            HorizontalDivider()
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            QuoteMoneyRow(
                label = stringResource(R.string.customer_checkout_subtotal),
                value = quote.subtotal.formatBrl(),
            )
            if (fulfillment == OrderFulfillment.DELIVERY) {
                QuoteMoneyRow(
                    label = stringResource(R.string.customer_checkout_delivery_fee),
                    value = if (quote.deliveryFee.amountMinor == 0L) {
                        stringResource(R.string.customer_checkout_delivery_free)
                    } else {
                        quote.deliveryFee.formatBrl()
                    },
                )
            }
            QuoteMoneyRow(
                label = stringResource(R.string.customer_checkout_service_fee),
                value = quote.serviceFee.formatBrl(),
            )
            if (fulfillment == OrderFulfillment.DELIVERY) {
                QuoteMoneyRow(
                    label = stringResource(R.string.customer_checkout_tip),
                    value = if (selectedTip.amountMinor == 0L) {
                        stringResource(R.string.customer_checkout_tip_none)
                    } else {
                        selectedTip.formatBrl()
                    },
                )
            }
            if (promoDiscount.amountMinor > 0L) {
                QuoteMoneyRow(
                    label = stringResource(R.string.customer_checkout_promo_discount, appliedPromoCode),
                    value = "-${promoDiscount.formatBrl()}",
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            QuoteMoneyRow(
                label = stringResource(R.string.customer_checkout_total),
                value = payableTotal.formatBrl(),
                emphasize = true,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.customer_checkout_promo_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.customer_checkout_promo_supporting),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = promoDraft,
                onValueChange = onPromoDraftChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isPlacingOrder,
                singleLine = true,
                label = { Text(text = stringResource(R.string.customer_checkout_promo_label)) },
                placeholder = { Text(text = stringResource(R.string.customer_checkout_promo_hint)) },
                isError = promoError,
            )
            if (promoError) {
                Text(
                    text = stringResource(R.string.customer_checkout_promo_error),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onApplyPromo,
                enabled = !isPlacingOrder && promoDraft.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.customer_checkout_promo_apply))
            }
            if (fulfillment == OrderFulfillment.DELIVERY) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.customer_checkout_tip_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.customer_checkout_tip_supporting),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CourierTipPresets.all.forEach { tip ->
                        FilterChip(
                            selected = selectedTip == tip,
                            onClick = { onSelectTip(tip) },
                            enabled = !isPlacingOrder,
                            label = {
                                Text(
                                    text = if (tip.amountMinor == 0L) {
                                        stringResource(R.string.customer_checkout_tip_none)
                                    } else {
                                        tip.formatBrl()
                                    },
                                )
                            },
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.customer_checkout_instructions_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.customer_checkout_instructions_supporting),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = deliveryInstructions,
                onValueChange = onDeliveryInstructionsChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isPlacingOrder,
                singleLine = false,
                minLines = 2,
                label = { Text(text = stringResource(R.string.customer_checkout_instructions_label)) },
                placeholder = { Text(text = stringResource(R.string.customer_checkout_instructions_hint)) },
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.customer_checkout_payment_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.customer_checkout_payment_supporting),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            paymentMethods.forEach { method ->
                PaymentMethodOption(
                    method = method,
                    selected = method.id == selectedPaymentMethodId,
                    onClick = { onSelectPaymentMethod(method.id) },
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(
                    R.string.customer_checkout_payment_selected,
                    paymentMethods.first { it.id == selectedPaymentMethodId }.title,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            if (placeOrderError) {
                Text(
                    text = stringResource(R.string.customer_checkout_place_order_error),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onPlaceOrder,
                enabled = !isPlacingOrder,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (isPlacingOrder) {
                        stringResource(R.string.customer_checkout_placing_order)
                    } else {
                        stringResource(R.string.customer_checkout_place_order)
                    },
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodOption(
    method: PaymentMethod,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        FilterChip(
            selected = selected,
            onClick = onClick,
            label = { Text(text = method.title) },
        )
        Text(
            text = method.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun QuoteMoneyRow(
    label: String,
    value: String,
    emphasize: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = if (emphasize) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.bodyLarge
            },
        )
        Text(
            text = value,
            style = if (emphasize) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.bodyLarge
            },
        )
    }
}
