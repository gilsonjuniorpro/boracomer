package com.boracomer.feature.customer.cart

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
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.money.formatBrl

@Composable
fun CartRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CartViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CartScreen(
        uiState = uiState,
        onBack = onBack,
        onRemoveLine = viewModel::onRemoveLine,
        onClearCart = viewModel::onClearCart,
        modifier = modifier,
    )
}

@Composable
fun CartScreen(
    uiState: CartUiState,
    onBack: () -> Unit,
    onRemoveLine: (CartLineId) -> Unit,
    onClearCart: () -> Unit,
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
            text = stringResource(R.string.customer_cart_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (uiState) {
            CartUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            is CartUiState.Content -> {
                if (uiState.cart.isEmpty) {
                    Text(text = stringResource(R.string.customer_cart_empty))
                } else {
                    Text(
                        text = stringResource(
                            R.string.customer_cart_restaurant,
                            uiState.cart.restaurantName.orEmpty(),
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(uiState.cart.lines, key = { it.id.value }) { line ->
                            CartLineRow(line = line, onRemove = { onRemoveLine(line.id) })
                            HorizontalDivider()
                        }
                    }
                    Text(
                        text = stringResource(
                            R.string.customer_cart_subtotal,
                            uiState.cart.subtotal.formatBrl(),
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onClearCart,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = stringResource(R.string.customer_cart_clear))
                    }
                }
            }
        }
    }
}

@Composable
private fun CartLineRow(
    line: CartLine,
    onRemove: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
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
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Text(text = line.lineTotal.formatBrl())
        }
        line.selectedModifiers.forEach { modifier ->
            Text(
                text = stringResource(
                    R.string.customer_cart_line_modifier,
                    modifier.groupName,
                    modifier.optionName,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (line.notes.isNotBlank()) {
            Text(
                text = stringResource(R.string.customer_cart_line_notes, line.notes),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Button(onClick = onRemove) {
            Text(text = stringResource(R.string.customer_cart_remove_line))
        }
    }
}
