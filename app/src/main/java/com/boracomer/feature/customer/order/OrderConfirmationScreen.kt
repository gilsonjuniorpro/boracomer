package com.boracomer.feature.customer.order

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

@Composable
fun OrderConfirmationRoute(
    onDone: () -> Unit,
    onTrackOrder: (orderId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrderConfirmationViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OrderConfirmationScreen(
        uiState = uiState,
        onDone = onDone,
        onTrackOrder = onTrackOrder,
        onRetry = viewModel::refresh,
        modifier = modifier,
    )
}

@Composable
fun OrderConfirmationScreen(
    uiState: OrderConfirmationUiState,
    onDone: () -> Unit,
    onTrackOrder: (orderId: String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
    ) {
        Text(
            text = stringResource(R.string.customer_order_confirmation_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (uiState) {
            OrderConfirmationUiState.Loading -> {
                val loadingDescription = stringResource(R.string.customer_order_confirmation_loading_a11y)
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .semantics { contentDescription = loadingDescription },
                )
            }

            is OrderConfirmationUiState.Ready -> {
                val order = uiState.order
                val summaryDescription = stringResource(
                    R.string.customer_order_confirmation_summary_a11y,
                    order.id.value,
                    order.restaurantName,
                )
                Column(modifier = Modifier.semantics { contentDescription = summaryDescription }) {
                Text(
                    text = stringResource(R.string.customer_order_confirmation_supporting),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.customer_order_confirmation_id, order.id.value),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        R.string.customer_order_confirmation_restaurant,
                        order.restaurantName,
                    ),
                )
                Text(
                    text = stringResource(
                        R.string.customer_order_confirmation_address,
                        order.addressShortLine,
                    ),
                )
                Text(
                    text = stringResource(
                        R.string.customer_order_confirmation_payment,
                        order.paymentMethodTitle,
                    ),
                )
                Text(
                    text = stringResource(
                        R.string.customer_order_confirmation_eta,
                        order.etaMinutesMin,
                        order.etaMinutesMax,
                    ),
                )
                Text(
                    text = stringResource(
                        R.string.customer_order_confirmation_total,
                        order.total.formatBrl(),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { onTrackOrder(order.id.value) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.customer_order_confirmation_track))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                    Text(text = stringResource(R.string.customer_order_confirmation_done))
                }
            }

            OrderConfirmationUiState.NotFound -> {
                Text(text = stringResource(R.string.customer_order_confirmation_not_found))
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onRetry) {
                    Text(text = stringResource(R.string.action_retry))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                    Text(text = stringResource(R.string.customer_order_confirmation_done))
                }
            }
        }
    }
}
