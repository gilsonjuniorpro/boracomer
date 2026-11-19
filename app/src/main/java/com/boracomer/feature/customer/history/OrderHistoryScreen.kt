package com.boracomer.feature.customer.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boracomer.R
import com.boracomer.core.money.formatBrl
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderReceiptMapper
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlacedOrder
import kotlinx.coroutines.flow.collectLatest

@Composable
fun OrderHistoryRoute(
    onBack: () -> Unit,
    onOrderClick: (orderId: String) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrderHistoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { event ->
            when (event) {
                OrderHistoryEvent.OpenCart -> onOpenCart()
            }
        }
    }
    OrderHistoryScreen(
        uiState = uiState,
        onBack = onBack,
        onOrderClick = onOrderClick,
        onReorder = viewModel::onReorder,
        modifier = modifier,
    )
}

@Composable
fun OrderHistoryScreen(
    uiState: OrderHistoryUiState,
    onBack: () -> Unit,
    onOrderClick: (orderId: String) -> Unit,
    onReorder: (OrderId) -> Unit,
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
            text = stringResource(R.string.customer_order_history_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.customer_order_history_supporting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (uiState) {
            OrderHistoryUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            is OrderHistoryUiState.Ready -> {
                if (uiState.reorderError) {
                    Text(
                        text = stringResource(R.string.customer_order_history_reorder_error),
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (uiState.orders.isEmpty()) {
                    val emptyDescription = stringResource(R.string.customer_order_history_empty_a11y)
                    Column(
                        modifier = Modifier.semantics { contentDescription = emptyDescription },
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.customer_order_history_empty),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.customer_order_history_empty_supporting),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.orders, key = { it.id.value }) { order ->
                            OrderHistoryRow(
                                order = order,
                                reorderEnabled = !uiState.reorderInFlight && order.lines.isNotEmpty(),
                                onClick = { onOrderClick(order.id.value) },
                                onReorder = { onReorder(order.id) },
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryRow(
    order: PlacedOrder,
    reorderEnabled: Boolean,
    onClick: () -> Unit,
    onReorder: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.customer_order_history_row_id, order.id.value),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(text = stringResource(R.string.customer_order_history_row_restaurant, order.restaurantName))
        Text(text = stringResource(R.string.customer_order_history_row_total, order.total.formatBrl()))
        Text(
            text = stringResource(R.string.customer_order_history_row_status, statusLabel(order.status)),
            color = MaterialTheme.colorScheme.secondary,
        )
        if (order.lines.isNotEmpty()) {
            val receipt = OrderReceiptMapper.from(order)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.customer_order_history_receipt_title),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(
                    if (receipt.fulfillment == OrderFulfillment.PICKUP) {
                        R.string.customer_order_history_receipt_fulfillment_pickup
                    } else {
                        R.string.customer_order_history_receipt_fulfillment_delivery
                    },
                ),
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = stringResource(
                    R.string.customer_order_history_receipt_payment,
                    receipt.paymentMethodTitle,
                ),
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = stringResource(
                    R.string.customer_order_history_receipt_address,
                    receipt.addressShortLine,
                ),
                style = MaterialTheme.typography.bodySmall,
            )
            receipt.lines.forEach { line ->
                Text(
                    text = stringResource(
                        R.string.customer_order_history_receipt_line,
                        line.quantity,
                        line.label,
                        line.lineTotal.formatBrl(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (receipt.tip.amountMinor > 0L) {
                Text(
                    text = stringResource(
                        R.string.customer_order_history_receipt_tip,
                        receipt.tip.formatBrl(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (receipt.promoDiscount.amountMinor > 0L) {
                Text(
                    text = stringResource(
                        R.string.customer_order_history_receipt_promo,
                        receipt.promoCode,
                        receipt.promoDiscount.formatBrl(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        TextButton(
            onClick = onReorder,
            enabled = reorderEnabled,
        ) {
            Text(text = stringResource(R.string.customer_order_history_reorder))
        }
    }
}

@Composable
private fun statusLabel(status: OrderStatus): String = stringResource(
    when (status) {
        OrderStatus.PLACED -> R.string.order_status_placed
        OrderStatus.ACCEPTED -> R.string.order_status_accepted
        OrderStatus.PREPARING -> R.string.order_status_preparing
        OrderStatus.READY_FOR_PICKUP -> R.string.order_status_ready
        OrderStatus.OUT_FOR_DELIVERY -> R.string.order_status_out_for_delivery
        OrderStatus.DELIVERED -> R.string.order_status_delivered
        OrderStatus.CANCELLED -> R.string.order_status_cancelled
    },
)
