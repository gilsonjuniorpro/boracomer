package com.boracomer.feature.operations.orders

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boracomer.R
import com.boracomer.core.address.domain.CoverageFees
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.money.Money
import com.boracomer.core.money.formatBrl
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderOpsFlagsMapper
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.support.domain.SupportIssueType
import com.boracomer.core.support.domain.SupportTicket
import com.boracomer.core.support.domain.SupportTicketId
import com.boracomer.core.support.domain.SupportTicketStatus

@Composable
fun OperationsOrdersRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OperationsOrdersViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OperationsOrdersScreen(
        uiState = uiState,
        onSwitchProfile = onSwitchProfile,
        onCancelOrder = viewModel::onCancelOrder,
        onRefundOrder = viewModel::onRefundOrder,
        onRedistributeCourier = viewModel::onRedistributeCourier,
        onResolveSupportTicket = viewModel::onResolveSupportTicket,
        onCoverageFeesSelected = viewModel::onCoverageFeesSelected,
        onLatencySelected = viewModel::onLatencySelected,
        onForceFailureChanged = viewModel::onForceFailureChanged,
        modifier = modifier,
    )
}

@Composable
fun OperationsOrdersScreen(
    uiState: OperationsOrdersUiState,
    onSwitchProfile: () -> Unit,
    onCancelOrder: (OrderId) -> Unit,
    onRefundOrder: (OrderId) -> Unit,
    onRedistributeCourier: (OrderId) -> Unit,
    onResolveSupportTicket: (SupportTicketId) -> Unit,
    onCoverageFeesSelected: (CoverageFees) -> Unit,
    onLatencySelected: (Long) -> Unit,
    onForceFailureChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
    ) {
        Text(
            text = stringResource(R.string.operations_orders_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.operations_orders_supporting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (uiState) {
            OperationsOrdersUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            is OperationsOrdersUiState.Ready -> {
                Text(
                    text = stringResource(R.string.operations_fees_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.operations_fees_supporting),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CoverageFees.presets.forEach { fees ->
                        FilterChip(
                            selected = uiState.coverageFees == fees,
                            onClick = { onCoverageFeesSelected(fees) },
                            label = {
                                Text(
                                    text = stringResource(
                                        R.string.operations_fees_preset,
                                        Money.brl(fees.deliveryFeeMinor).formatBrl(),
                                        Money.brl(fees.serviceFeeMinor).formatBrl(),
                                    ),
                                )
                            },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.operations_network_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.operations_network_supporting),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DemoNetworkSimulator.LATENCY_PRESETS_MILLIS.forEach { latency ->
                        FilterChip(
                            selected = uiState.latencyMillis == latency,
                            onClick = { onLatencySelected(latency) },
                            label = {
                                Text(
                                    text = stringResource(
                                        R.string.operations_network_latency_value,
                                        latency.toInt(),
                                    ),
                                )
                            },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !uiState.forceFailure,
                        onClick = { onForceFailureChanged(false) },
                        label = { Text(text = stringResource(R.string.operations_network_stable)) },
                    )
                    FilterChip(
                        selected = uiState.forceFailure,
                        onClick = { onForceFailureChanged(true) },
                        label = { Text(text = stringResource(R.string.operations_network_failing)) },
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Text(
                            text = stringResource(R.string.operations_support_section),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    val openTickets = uiState.supportTickets.filter {
                        it.status == SupportTicketStatus.OPEN
                    }
                    if (openTickets.isEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = stringResource(R.string.operations_support_empty))
                                Text(
                                    text = stringResource(R.string.operations_support_empty_supporting),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(openTickets, key = { "sup_${it.id.value}" }) { ticket ->
                            SupportTicketRow(
                                ticket = ticket,
                                onResolve = { onResolveSupportTicket(ticket.id) },
                            )
                            HorizontalDivider()
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.operations_orders_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    if (uiState.orders.isEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = stringResource(R.string.operations_orders_empty))
                                Text(
                                    text = stringResource(R.string.operations_orders_empty_supporting),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(uiState.orders, key = { it.id.value }) { order ->
                            OperationsOrderRow(
                                order = order,
                                onCancelOrder = onCancelOrder,
                                onRefundOrder = onRefundOrder,
                                onRedistributeCourier = onRedistributeCourier,
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }

        OutlinedButton(onClick = onSwitchProfile, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.action_switch_demo_profile))
        }
    }
}

@Composable
private fun SupportTicketRow(
    ticket: SupportTicket,
    onResolve: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(
                R.string.operations_support_row,
                ticket.id.value,
                ticket.orderId.value,
                supportIssueLabel(ticket.issueType),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.tertiary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedButton(onClick = onResolve) {
            Text(text = stringResource(R.string.operations_support_action_resolve))
        }
    }
}

@Composable
private fun supportIssueLabel(issueType: SupportIssueType): String = stringResource(
    when (issueType) {
        SupportIssueType.DELAY -> R.string.support_issue_delay
        SupportIssueType.MISSING_ITEM -> R.string.support_issue_missing_item
        SupportIssueType.WRONG_ORDER -> R.string.support_issue_wrong_order
        SupportIssueType.DELIVERY_PROBLEM -> R.string.support_issue_delivery_problem
    },
)

@Composable
private fun OperationsOrderRow(
    order: PlacedOrder,
    onCancelOrder: (OrderId) -> Unit,
    onRefundOrder: (OrderId) -> Unit,
    onRedistributeCourier: (OrderId) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.operations_orders_row_id, order.id.value),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(text = stringResource(R.string.operations_orders_row_restaurant, order.restaurantName))
        Text(text = stringResource(R.string.operations_orders_row_status, statusLabel(order.status)))
        Text(text = stringResource(R.string.operations_orders_row_total, order.total.formatBrl()))
        if (order.redistributionCount > 0) {
            Text(
                text = stringResource(
                    R.string.operations_orders_row_redistributions,
                    order.redistributionCount,
                ),
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
        val flags = OrderOpsFlagsMapper.from(order)
        if (flags.tipMinor > 0L) {
            Text(
                text = stringResource(
                    R.string.operations_orders_row_tip,
                    Money.brl(flags.tipMinor).formatBrl(),
                ),
            )
        }
        flags.promoCode?.let { code ->
            Text(text = stringResource(R.string.operations_orders_row_promo, code))
        }
        flags.rating?.let { rating ->
            Text(text = stringResource(R.string.operations_orders_row_rating, rating))
        }
        flags.rejectionReason?.let { reason ->
            Text(
                text = stringResource(R.string.operations_orders_row_reject_reason, reason),
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (flags.refunded) {
            Text(
                text = stringResource(R.string.operations_orders_row_refunded),
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
        val canCancel = order.status != OrderStatus.CANCELLED && order.status != OrderStatus.DELIVERED
        if (canCancel) {
            Button(
                onClick = { onCancelOrder(order.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.operations_orders_action_cancel))
            }
        }
        val canRedistribute = order.fulfillment == OrderFulfillment.DELIVERY &&
            (order.status == OrderStatus.READY_FOR_PICKUP ||
                order.status == OrderStatus.OUT_FOR_DELIVERY)
        if (canRedistribute) {
            OutlinedButton(
                onClick = { onRedistributeCourier(order.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.operations_orders_action_redistribute))
            }
        }
        val canRefund = !order.refunded &&
            (order.status == OrderStatus.CANCELLED || order.status == OrderStatus.DELIVERED)
        if (canRefund) {
            OutlinedButton(
                onClick = { onRefundOrder(order.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.operations_orders_action_refund))
            }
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
