package com.boracomer.feature.customer.tracking

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import com.boracomer.core.order.domain.OrderStatus

@Composable
fun OrderTrackingRoute(
    onBack: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrderTrackingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OrderTrackingScreen(
        uiState = uiState,
        onBack = onBack,
        onDone = onDone,
        onRateOrder = viewModel::onRateOrder,
        modifier = modifier,
    )
}

@Composable
fun OrderTrackingScreen(
    uiState: OrderTrackingUiState,
    onBack: () -> Unit,
    onDone: () -> Unit,
    onRateOrder: (Int) -> Unit,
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
            text = stringResource(R.string.customer_order_tracking_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (uiState) {
            OrderTrackingUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            is OrderTrackingUiState.Ready -> {
                Text(
                    text = stringResource(
                        R.string.customer_order_tracking_order_id,
                        uiState.order.id.value,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        R.string.customer_order_tracking_restaurant,
                        uiState.order.restaurantName,
                    ),
                )
                Spacer(modifier = Modifier.height(16.dp))
                uiState.steps.forEachIndexed { index, status ->
                    val label = stringResource(statusLabelRes(status))
                    val prefix = when {
                        index < uiState.currentStepIndex -> "✓ "
                        index == uiState.currentStepIndex -> "→ "
                        else -> "○ "
                    }
                    Text(
                        text = prefix + label,
                        style = if (index == uiState.currentStepIndex) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            MaterialTheme.typography.bodyLarge
                        },
                        color = when {
                            index < uiState.currentStepIndex -> MaterialTheme.colorScheme.secondary
                            index == uiState.currentStepIndex -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (uiState.order.status == OrderStatus.DELIVERED) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.customer_order_tracking_rating_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    val rating = uiState.order.rating
                    if (rating != null) {
                        Text(
                            text = stringResource(
                                R.string.customer_order_tracking_rating_saved,
                                rating,
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.customer_order_tracking_rating_supporting),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            (1..5).forEach { stars ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onRateOrder(stars) },
                                    label = {
                                        Text(
                                            text = stringResource(
                                                R.string.customer_order_tracking_rating_value,
                                                stars,
                                            ),
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                    Text(text = stringResource(R.string.customer_order_tracking_done))
                }
            }

            OrderTrackingUiState.NotFound -> {
                Text(text = stringResource(R.string.customer_order_tracking_not_found))
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                    Text(text = stringResource(R.string.customer_order_tracking_done))
                }
            }
        }
    }
}

private fun statusLabelRes(status: OrderStatus): Int = when (status) {
    OrderStatus.PLACED -> R.string.order_status_placed
    OrderStatus.ACCEPTED -> R.string.order_status_accepted
    OrderStatus.PREPARING -> R.string.order_status_preparing
    OrderStatus.READY_FOR_PICKUP -> R.string.order_status_ready
    OrderStatus.OUT_FOR_DELIVERY -> R.string.order_status_out_for_delivery
    OrderStatus.DELIVERED -> R.string.order_status_delivered
    OrderStatus.CANCELLED -> R.string.order_status_cancelled
}
