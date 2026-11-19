package com.boracomer.feature.courier.offers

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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boracomer.R
import com.boracomer.core.courier.domain.CourierNavigationUri
import com.boracomer.core.money.formatBrl
import com.boracomer.core.order.domain.OrderDeliveryNotes
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.PlacedOrder

@Composable
fun CourierOffersRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CourierOffersViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    CourierOffersScreen(
        uiState = uiState,
        onSwitchProfile = onSwitchProfile,
        onToggleOnline = viewModel::onToggleOnline,
        onAcceptOffer = viewModel::onAcceptOffer,
        onOpenMaps = { order ->
            uriHandler.openUri(CourierNavigationUri.forDeliveryAddress(order))
        },
        onMarkCollected = viewModel::onMarkCollected,
        onPinDraftChange = viewModel::onPinDraftChange,
        onConfirmDelivery = viewModel::onConfirmDelivery,
        modifier = modifier,
    )
}

@Composable
fun CourierOffersScreen(
    uiState: CourierOffersUiState,
    onSwitchProfile: () -> Unit,
    onToggleOnline: (Boolean) -> Unit,
    onAcceptOffer: (OrderId) -> Unit,
    onOpenMaps: (PlacedOrder) -> Unit,
    onMarkCollected: (OrderId) -> Unit,
    onPinDraftChange: (String) -> Unit,
    onConfirmDelivery: (OrderId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
    ) {
        Text(
            text = stringResource(R.string.courier_offers_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.courier_offers_supporting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (uiState) {
            CourierOffersUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            is CourierOffersUiState.Ready -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = uiState.isOnline,
                        onClick = { onToggleOnline(true) },
                        label = { Text(text = stringResource(R.string.courier_offers_online)) },
                    )
                    FilterChip(
                        selected = !uiState.isOnline,
                        onClick = { onToggleOnline(false) },
                        label = { Text(text = stringResource(R.string.courier_offers_offline)) },
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.courier_earnings_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        R.string.courier_earnings_deliveries,
                        uiState.earnings.completedDeliveries,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(
                        R.string.courier_earnings_base,
                        uiState.earnings.baseEarnings.formatBrl(),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(
                        R.string.courier_earnings_tips,
                        uiState.earnings.tips.formatBrl(),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(
                        R.string.courier_earnings_total,
                        uiState.earnings.total.formatBrl(),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Text(
                            text = stringResource(R.string.courier_offers_active_section),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    val active = uiState.activeDelivery
                    if (active == null) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = stringResource(R.string.courier_offers_active_empty))
                                Text(
                                    text = stringResource(R.string.courier_offers_active_empty_supporting),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        item {
                            ActiveDeliveryCard(
                                order = active,
                                pinDraft = uiState.pinDraft,
                                pinError = uiState.pinError,
                                onOpenMaps = { onOpenMaps(active) },
                                onMarkCollected = { onMarkCollected(active.id) },
                                onPinDraftChange = onPinDraftChange,
                                onConfirmDelivery = { onConfirmDelivery(active.id) },
                            )
                            HorizontalDivider()
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.courier_offers_available_section),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    if (!uiState.isOnline) {
                        item { Text(text = stringResource(R.string.courier_offers_go_online_hint)) }
                    } else if (uiState.offers.isEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = stringResource(R.string.courier_offers_available_empty))
                                Text(
                                    text = stringResource(R.string.courier_offers_available_empty_supporting),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(uiState.offers, key = { it.id.value }) { order ->
                            CourierOfferRow(
                                order = order,
                                onOpenMaps = { onOpenMaps(order) },
                                onAccept = { onAcceptOffer(order.id) },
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
private fun ActiveDeliveryCard(
    order: PlacedOrder,
    pinDraft: String,
    pinError: Boolean,
    onOpenMaps: () -> Unit,
    onMarkCollected: () -> Unit,
    onPinDraftChange: (String) -> Unit,
    onConfirmDelivery: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.courier_offers_row_id, order.id.value),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(text = stringResource(R.string.courier_offers_row_restaurant, order.restaurantName))
        Text(text = stringResource(R.string.courier_offers_row_address, order.addressShortLine))
        Text(text = stringResource(R.string.courier_offers_row_total, order.total.formatBrl()))
        OrderDeliveryNotes.forCourier(order)?.let { instructions ->
            Text(
                text = stringResource(R.string.courier_offers_row_instructions, instructions),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
        OutlinedButton(onClick = onOpenMaps, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.courier_offers_action_open_maps))
        }
        if (!order.collectedFromRestaurant) {
            Button(onClick = onMarkCollected, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.courier_offers_action_collect))
            }
        } else {
            Text(
                text = stringResource(R.string.courier_offers_collected),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            order.deliveryPin?.let { pin ->
                Text(
                    text = stringResource(R.string.courier_delivery_pin_expected, pin),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            OutlinedTextField(
                value = pinDraft,
                onValueChange = onPinDraftChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.courier_delivery_pin_label)) },
                singleLine = true,
                isError = pinError,
            )
            if (pinError) {
                Text(
                    text = stringResource(R.string.courier_delivery_pin_error),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Button(onClick = onConfirmDelivery, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.courier_offers_action_delivered))
            }
        }
    }
}

@Composable
private fun CourierOfferRow(
    order: PlacedOrder,
    onOpenMaps: () -> Unit,
    onAccept: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.courier_offers_row_id, order.id.value),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(text = stringResource(R.string.courier_offers_row_restaurant, order.restaurantName))
        Text(text = stringResource(R.string.courier_offers_row_address, order.addressShortLine))
        Text(text = stringResource(R.string.courier_offers_row_total, order.total.formatBrl()))
        OrderDeliveryNotes.forCourier(order)?.let { instructions ->
            Text(
                text = stringResource(R.string.courier_offers_row_instructions, instructions),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
        OutlinedButton(onClick = onOpenMaps, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.courier_offers_action_open_maps))
        }
        Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.courier_offers_action_accept))
        }
    }
}
