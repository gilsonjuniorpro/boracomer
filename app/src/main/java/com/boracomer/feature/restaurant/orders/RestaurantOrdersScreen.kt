package com.boracomer.feature.restaurant.orders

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boracomer.R
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.formatBrl
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.OrderStatusTransitions
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.order.domain.RestaurantEtaPresets
import com.boracomer.core.order.domain.RestaurantRejectReasons

@Composable
fun RestaurantOrdersRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RestaurantOrdersViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RestaurantOrdersScreen(
        uiState = uiState,
        onSwitchProfile = onSwitchProfile,
        onAdvanceOrder = viewModel::onAdvanceOrder,
        onRejectOrder = viewModel::onRejectOrder,
        onBumpEta = viewModel::onBumpEta,
        onConfirmCourierHandoff = viewModel::onConfirmCourierHandoff,
        onToggleStorePaused = viewModel::onToggleStorePaused,
        onToggleMenuItemSoldOut = viewModel::onToggleMenuItemSoldOut,
        onSelectManagedRestaurant = viewModel::onSelectManagedRestaurant,
        modifier = modifier,
    )
}

@Composable
fun RestaurantOrdersScreen(
    uiState: RestaurantOrdersUiState,
    onSwitchProfile: () -> Unit,
    onAdvanceOrder: (OrderId) -> Unit,
    onRejectOrder: (OrderId, String) -> Unit,
    onBumpEta: (OrderId, Int) -> Unit,
    onConfirmCourierHandoff: (OrderId) -> Unit,
    onToggleStorePaused: (Boolean) -> Unit,
    onToggleMenuItemSoldOut: (MenuItemId, Boolean) -> Unit,
    onSelectManagedRestaurant: (RestaurantId) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
    ) {
        Text(
            text = stringResource(R.string.restaurant_orders_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.restaurant_orders_supporting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (uiState) {
            RestaurantOrdersUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            is RestaurantOrdersUiState.Ready -> {
                Text(
                    text = stringResource(
                        R.string.restaurant_store_managed,
                        uiState.managedRestaurantName,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (uiState.managedRestaurantOptions.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.restaurant_store_pick_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        uiState.managedRestaurantOptions.forEach { option ->
                            FilterChip(
                                selected = option.id == uiState.managedRestaurantId,
                                onClick = { onSelectManagedRestaurant(option.id) },
                                label = { Text(text = option.name) },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !uiState.storePaused,
                        onClick = { onToggleStorePaused(false) },
                        label = { Text(text = stringResource(R.string.restaurant_store_open)) },
                    )
                    FilterChip(
                        selected = uiState.storePaused,
                        onClick = { onToggleStorePaused(true) },
                        label = { Text(text = stringResource(R.string.restaurant_store_paused)) },
                    )
                }
                Text(
                    text = stringResource(
                        if (uiState.storePaused) {
                            R.string.restaurant_store_paused_hint
                        } else {
                            R.string.restaurant_store_open_hint
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.restaurant_sold_out_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    uiState.soldOutPresets.forEach { item ->
                        val soldOut = item.id in uiState.soldOutMenuItemIds
                        FilterChip(
                            selected = soldOut,
                            onClick = { onToggleMenuItemSoldOut(item.id, !soldOut) },
                            label = {
                                Text(
                                    text = stringResource(
                                        if (soldOut) {
                                            R.string.restaurant_sold_out_chip_unavailable
                                        } else {
                                            R.string.restaurant_sold_out_chip_available
                                        },
                                        item.name,
                                    ),
                                )
                            },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Text(
                            text = stringResource(R.string.restaurant_orders_incoming_section),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    if (uiState.incoming.isEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = stringResource(R.string.restaurant_orders_incoming_empty))
                                Text(
                                    text = stringResource(R.string.restaurant_orders_incoming_empty_supporting),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(uiState.incoming, key = { it.id.value }) { order ->
                            RestaurantOrderRow(
                                order = order,
                                onAdvanceOrder = onAdvanceOrder,
                                onRejectOrder = onRejectOrder,
                                onBumpEta = onBumpEta,
                                onConfirmCourierHandoff = onConfirmCourierHandoff,
                            )
                            HorizontalDivider()
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.restaurant_orders_active_section),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    if (uiState.active.isEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = stringResource(R.string.restaurant_orders_active_empty))
                                Text(
                                    text = stringResource(R.string.restaurant_orders_active_empty_supporting),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(uiState.active, key = { "active_${it.id.value}" }) { order ->
                            RestaurantOrderRow(
                                order = order,
                                onAdvanceOrder = onAdvanceOrder,
                                onRejectOrder = onRejectOrder,
                                onBumpEta = onBumpEta,
                                onConfirmCourierHandoff = onConfirmCourierHandoff,
                            )
                            HorizontalDivider()
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.restaurant_orders_handoff_section),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    if (uiState.awaitingHandoff.isEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = stringResource(R.string.restaurant_orders_handoff_empty))
                                Text(
                                    text = stringResource(R.string.restaurant_orders_handoff_empty_supporting),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(uiState.awaitingHandoff, key = { "handoff_${it.id.value}" }) { order ->
                            RestaurantOrderRow(
                                order = order,
                                onAdvanceOrder = onAdvanceOrder,
                                onRejectOrder = onRejectOrder,
                                onBumpEta = onBumpEta,
                                onConfirmCourierHandoff = onConfirmCourierHandoff,
                            )
                            HorizontalDivider()
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.restaurant_orders_cancelled_section),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    if (uiState.cancelled.isEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = stringResource(R.string.restaurant_orders_cancelled_empty))
                                Text(
                                    text = stringResource(R.string.restaurant_orders_cancelled_empty_supporting),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(uiState.cancelled, key = { "cancelled_${it.id.value}" }) { order ->
                            RestaurantOrderRow(
                                order = order,
                                onAdvanceOrder = onAdvanceOrder,
                                onRejectOrder = onRejectOrder,
                                onBumpEta = onBumpEta,
                                onConfirmCourierHandoff = onConfirmCourierHandoff,
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onSwitchProfile,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.action_switch_demo_profile))
        }
    }
}

@Composable
private fun RestaurantOrderRow(
    order: PlacedOrder,
    onAdvanceOrder: (OrderId) -> Unit,
    onRejectOrder: (OrderId, String) -> Unit,
    onBumpEta: (OrderId, Int) -> Unit,
    onConfirmCourierHandoff: (OrderId) -> Unit,
) {
    var selectedReason by rememberSaveable(order.id.value) { mutableStateOf<String?>(null) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.restaurant_orders_row_id, order.id.value),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(text = stringResource(R.string.restaurant_orders_row_address, order.addressShortLine))
        Text(text = stringResource(R.string.restaurant_orders_row_total, order.total.formatBrl()))
        Text(
            text = stringResource(
                R.string.restaurant_orders_eta,
                order.etaMinutesMin,
                order.etaMinutesMax,
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(R.string.restaurant_orders_row_status, statusLabel(order.status)),
            color = MaterialTheme.colorScheme.secondary,
        )
        order.rejectionReason?.let { reason ->
            Text(
                text = stringResource(R.string.restaurant_orders_row_reject_reason, reason),
                color = MaterialTheme.colorScheme.error,
            )
        }
        val next = OrderStatusTransitions.nextRestaurantStatus(order.status)
        if (next != null) {
            Button(
                onClick = { onAdvanceOrder(order.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = advanceLabel(order.status))
            }
        }
        if (order.status == OrderStatus.OUT_FOR_DELIVERY && !order.collectedFromRestaurant) {
            Button(
                onClick = { onConfirmCourierHandoff(order.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.restaurant_orders_action_confirm_handoff))
            }
        }
        val canBumpEta = order.status == OrderStatus.ACCEPTED ||
            order.status == OrderStatus.PREPARING
        if (canBumpEta) {
            Text(
                text = stringResource(R.string.restaurant_orders_eta_bump),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RestaurantEtaPresets.bumpMinutes.forEach { minutes ->
                    OutlinedButton(onClick = { onBumpEta(order.id, minutes) }) {
                        Text(
                            text = stringResource(
                                R.string.restaurant_orders_eta_bump_value,
                                minutes,
                            ),
                        )
                    }
                }
            }
        }
        if (order.status == OrderStatus.PLACED) {
            Text(
                text = stringResource(R.string.restaurant_orders_reject_reason_label),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RestaurantRejectReasons.presets.forEach { reason ->
                    FilterChip(
                        selected = selectedReason == reason,
                        onClick = { selectedReason = reason },
                        label = { Text(text = reason) },
                    )
                }
            }
            OutlinedButton(
                onClick = {
                    val reason = selectedReason ?: return@OutlinedButton
                    onRejectOrder(order.id, reason)
                },
                enabled = selectedReason != null,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.restaurant_orders_action_reject))
            }
        }
    }
}

@Composable
private fun advanceLabel(status: OrderStatus): String = stringResource(
    when (status) {
        OrderStatus.PLACED -> R.string.restaurant_orders_action_accept
        OrderStatus.ACCEPTED -> R.string.restaurant_orders_action_start_prep
        OrderStatus.PREPARING -> R.string.restaurant_orders_action_mark_ready
        else -> R.string.restaurant_orders_action_accept
    },
)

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
