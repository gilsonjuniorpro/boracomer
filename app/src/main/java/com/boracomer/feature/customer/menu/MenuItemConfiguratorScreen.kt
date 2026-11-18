package com.boracomer.feature.customer.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boracomer.R
import com.boracomer.core.catalog.domain.ModifierGroup
import com.boracomer.core.catalog.domain.ModifierGroupId
import com.boracomer.core.catalog.domain.ModifierOptionId
import com.boracomer.core.money.formatBrl

@Composable
fun MenuItemConfiguratorRoute(
    onBack: () -> Unit,
    onAdded: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MenuItemConfiguratorViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState) {
        if (uiState is MenuItemConfiguratorUiState.Added) {
            onAdded()
        }
    }
    MenuItemConfiguratorScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::refresh,
        onOptionToggled = viewModel::onOptionToggled,
        onQuantityDecrease = {
            val ready = uiState as? MenuItemConfiguratorUiState.Ready ?: return@MenuItemConfiguratorScreen
            viewModel.onQuantityChange(ready.quantity - 1)
        },
        onQuantityIncrease = {
            val ready = uiState as? MenuItemConfiguratorUiState.Ready ?: return@MenuItemConfiguratorScreen
            viewModel.onQuantityChange(ready.quantity + 1)
        },
        onNotesChange = viewModel::onNotesChange,
        onAddToCart = viewModel::onAddToCart,
        onDismissMismatch = viewModel::onDismissRestaurantMismatch,
        onConfirmReplace = viewModel::onConfirmReplaceRestaurant,
        modifier = modifier,
    )
}

@Composable
fun MenuItemConfiguratorScreen(
    uiState: MenuItemConfiguratorUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOptionToggled: (ModifierGroupId, ModifierOptionId) -> Unit,
    onQuantityDecrease: () -> Unit,
    onQuantityIncrease: () -> Unit,
    onNotesChange: (String) -> Unit,
    onAddToCart: () -> Unit,
    onDismissMismatch: () -> Unit,
    onConfirmReplace: () -> Unit,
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

        when (uiState) {
            MenuItemConfiguratorUiState.Loading,
            MenuItemConfiguratorUiState.Added,
            -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            is MenuItemConfiguratorUiState.Error -> {
                Text(
                    text = stringResource(uiState.reason.messageRes()),
                    color = MaterialTheme.colorScheme.error,
                )
                if (uiState.canRetry) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onRetry) {
                        Text(text = stringResource(R.string.action_retry))
                    }
                }
            }

            is MenuItemConfiguratorUiState.Ready -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(text = uiState.item.name, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = uiState.item.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = uiState.unitPrice.formatBrl(),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    uiState.item.modifierGroups.forEach { group ->
                        ModifierGroupSelector(
                            group = group,
                            selected = uiState.selections[group.id].orEmpty(),
                            onToggle = { optionId -> onOptionToggled(group.id, optionId) },
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(text = stringResource(R.string.customer_cart_quantity))
                        OutlinedButton(onClick = onQuantityDecrease) { Text(text = "-") }
                        Text(text = uiState.quantity.toString())
                        OutlinedButton(onClick = onQuantityIncrease) { Text(text = "+") }
                    }
                    OutlinedTextField(
                        value = uiState.notes,
                        onValueChange = onNotesChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = stringResource(R.string.customer_cart_notes)) },
                    )
                    uiState.errorReason?.let { reason ->
                        Text(
                            text = stringResource(reason.messageRes()),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                Button(
                    onClick = onAddToCart,
                    enabled = !uiState.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.customer_cart_add_item))
                }
                if (uiState.showRestaurantMismatchDialog) {
                    AlertDialog(
                        onDismissRequest = onDismissMismatch,
                        title = { Text(text = stringResource(R.string.customer_cart_replace_title)) },
                        text = { Text(text = stringResource(R.string.customer_cart_replace_body)) },
                        confirmButton = {
                            TextButton(onClick = onConfirmReplace) {
                                Text(text = stringResource(R.string.customer_cart_replace_confirm))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = onDismissMismatch) {
                                Text(text = stringResource(R.string.action_cancel))
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ModifierGroupSelector(
    group: ModifierGroup,
    selected: Set<ModifierOptionId>,
    onToggle: (ModifierOptionId) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(
                if (group.required) {
                    R.string.customer_menu_modifier_required
                } else {
                    R.string.customer_menu_modifier_optional
                },
                group.name,
                group.minSelections,
                group.maxSelections,
            ),
            style = MaterialTheme.typography.titleSmall,
        )
        group.options.forEach { option ->
            val isSelected = option.id in selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = isSelected,
                        onValueChange = { onToggle(option.id) },
                        role = if (group.maxSelections == 1) Role.RadioButton else Role.Checkbox,
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (group.maxSelections == 1) {
                    RadioButton(selected = isSelected, onClick = null)
                } else {
                    Checkbox(checked = isSelected, onCheckedChange = null)
                }
                Text(
                    text = stringResource(
                        R.string.customer_menu_modifier_option,
                        option.name,
                        option.priceDelta.formatBrl(),
                    ),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

private fun MenuItemConfiguratorErrorReason.messageRes(): Int = when (this) {
    MenuItemConfiguratorErrorReason.NOT_FOUND -> R.string.customer_menu_error_not_found
    MenuItemConfiguratorErrorReason.UNAVAILABLE -> R.string.customer_menu_item_unavailable
    MenuItemConfiguratorErrorReason.INVALID_MODIFIERS -> R.string.customer_cart_invalid_modifiers
    MenuItemConfiguratorErrorReason.UNKNOWN -> R.string.customer_cart_add_error
}
