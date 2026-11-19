package com.boracomer.feature.customer.menu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import com.boracomer.core.ui.DemoAvatar
import com.boracomer.core.catalog.domain.MenuItem
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.ModifierGroup
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.money.formatBrl

@Composable
fun RestaurantMenuRoute(
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    onMenuItemClick: (MenuItemId) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RestaurantMenuViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RestaurantMenuScreen(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onBack = onBack,
        onOpenCart = onOpenCart,
        onMenuItemClick = onMenuItemClick,
        onQueryChange = viewModel::onQueryChange,
        onToggleExcludedAllergen = viewModel::onToggleExcludedAllergen,
        modifier = modifier,
    )
}

@Composable
fun RestaurantMenuScreen(
    uiState: RestaurantMenuUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    onMenuItemClick: (MenuItemId) -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleExcludedAllergen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OutlinedButton(onClick = onBack) {
                Text(text = stringResource(R.string.action_back))
            }
            OutlinedButton(onClick = onOpenCart) {
                Text(text = stringResource(R.string.customer_cart_open))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        when (uiState) {
            RestaurantMenuUiState.Loading -> {
                val loadingDescription = stringResource(R.string.customer_menu_loading)
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .semantics { contentDescription = loadingDescription },
                )
            }

            is RestaurantMenuUiState.Error -> {
                Text(
                    text = stringResource(uiState.reason.messageRes()),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                )
                if (uiState.canRetry) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onRetry) {
                        Text(text = stringResource(R.string.action_retry))
                    }
                }
            }

            is RestaurantMenuUiState.Success -> {
                RestaurantHeader(restaurant = uiState.restaurant)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.customer_menu_search_label)) },
                    placeholder = { Text(text = stringResource(R.string.customer_menu_search_hint)) },
                    singleLine = true,
                )
                if (uiState.availableAllergens.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.customer_menu_allergens_filter_label),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = stringResource(R.string.customer_menu_allergens_filter_supporting),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        uiState.availableAllergens.forEach { allergen ->
                            FilterChip(
                                selected = allergen in uiState.excludedAllergens,
                                onClick = { onToggleExcludedAllergen(allergen) },
                                label = { Text(text = allergen) },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                val visibleMenu = uiState.visibleMenu
                if (visibleMenu.categories.isEmpty()) {
                    Text(text = stringResource(R.string.customer_menu_search_empty))
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        visibleMenu.categories.forEach { category ->
                            item(key = "cat_${category.id}") {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                                )
                            }
                            items(
                                items = category.items,
                                key = { it.id.value },
                            ) { item ->
                                MenuItemRow(
                                    item = item,
                                    onClick = {
                                        if (item.available) {
                                            onMenuItemClick(item.id)
                                        }
                                    },
                                )
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RestaurantHeader(
    restaurant: RestaurantSummary,
    modifier: Modifier = Modifier,
) {
    val avatarDescription = stringResource(R.string.customer_restaurant_avatar_a11y, restaurant.name)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DemoAvatar(
            label = restaurant.name,
            contentDescription = avatarDescription,
            size = 56.dp,
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = restaurant.name,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = restaurant.cuisine,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(
                    R.string.customer_restaurant_eta,
                    restaurant.etaMinutesMin,
                    restaurant.etaMinutesMax,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun MenuItemRow(
    item: MenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowDescription = stringResource(R.string.customer_menu_item_a11y, item.name)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = item.available, onClick = onClick)
            .semantics { contentDescription = rowDescription }
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DemoAvatar(
                label = item.name,
                contentDescription = stringResource(R.string.customer_menu_item_avatar_a11y, item.name),
                size = 44.dp,
            )
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = item.basePrice.formatBrl(),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (item.description.isNotBlank()) {
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(
                if (item.available) {
                    R.string.customer_menu_item_available
                } else {
                    R.string.customer_menu_item_unavailable
                },
            ),
            style = MaterialTheme.typography.labelLarge,
            color = if (item.available) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.error
            },
        )
        if (item.allergens.isNotEmpty()) {
            Text(
                text = stringResource(
                    R.string.customer_menu_item_allergens,
                    item.allergens.joinToString(),
                ),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        item.modifierGroups.forEach { group ->
            ModifierGroupBlock(group = group)
        }
    }
}

@Composable
private fun ModifierGroupBlock(
    group: ModifierGroup,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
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
            style = MaterialTheme.typography.labelMedium,
        )
        group.options.forEach { option ->
            Text(
                text = stringResource(
                    R.string.customer_menu_modifier_option,
                    option.name,
                    option.priceDelta.formatBrl(),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun RestaurantMenuErrorReason.messageRes(): Int = when (this) {
    RestaurantMenuErrorReason.NOT_FOUND -> R.string.customer_menu_error_not_found
    RestaurantMenuErrorReason.UNAVAILABLE -> R.string.customer_menu_error_unavailable
    RestaurantMenuErrorReason.UNKNOWN -> R.string.customer_menu_error_unknown
}
