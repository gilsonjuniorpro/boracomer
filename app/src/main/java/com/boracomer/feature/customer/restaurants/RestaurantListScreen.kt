package com.boracomer.feature.customer.restaurants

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
import androidx.compose.material3.TextButton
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
import com.boracomer.core.catalog.domain.FulfillmentMode
import com.boracomer.core.catalog.domain.RestaurantAvailability
import com.boracomer.core.catalog.domain.RestaurantDiscoveryFilter
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.money.Money
import com.boracomer.core.money.formatBrl
import com.boracomer.core.ui.DemoAvatar

@Composable
fun RestaurantListRoute(
    onSwitchProfile: () -> Unit,
    onRestaurantClick: (RestaurantId) -> Unit,
    onChangeAddress: () -> Unit,
    onOpenOrderHistory: () -> Unit,
    selectedAddressLabel: String?,
    latestNotificationText: String? = null,
    onClearNotifications: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: RestaurantListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RestaurantListScreen(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onSwitchProfile = onSwitchProfile,
        onRestaurantClick = onRestaurantClick,
        onChangeAddress = onChangeAddress,
        onOpenOrderHistory = onOpenOrderHistory,
        selectedAddressLabel = selectedAddressLabel,
        latestNotificationText = latestNotificationText,
        onClearNotifications = onClearNotifications,
        onQueryChange = viewModel::onQueryChange,
        onCuisineSelected = viewModel::onCuisineSelected,
        onMaxPriceTierSelected = viewModel::onMaxPriceTierSelected,
        onMaxEtaMinutesSelected = viewModel::onMaxEtaMinutesSelected,
        onClearFilters = viewModel::clearFilters,
        onFavoritesOnlyChanged = viewModel::onFavoritesOnlyChanged,
        onToggleFavorite = viewModel::onToggleFavorite,
        modifier = modifier,
    )
}

@Composable
fun RestaurantListScreen(
    uiState: RestaurantListUiState,
    onRetry: () -> Unit,
    onSwitchProfile: () -> Unit,
    onRestaurantClick: (RestaurantId) -> Unit,
    onChangeAddress: () -> Unit,
    onOpenOrderHistory: () -> Unit,
    selectedAddressLabel: String?,
    latestNotificationText: String? = null,
    onClearNotifications: () -> Unit = {},
    onQueryChange: (String) -> Unit,
    onCuisineSelected: (String?) -> Unit,
    onMaxPriceTierSelected: (Int?) -> Unit,
    onMaxEtaMinutesSelected: (Int?) -> Unit,
    onClearFilters: () -> Unit,
    onFavoritesOnlyChanged: (Boolean) -> Unit,
    onToggleFavorite: (RestaurantId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.customer_restaurants_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.customer_restaurants_supporting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!latestNotificationText.isNullOrBlank()) {
            Text(
                text = stringResource(R.string.customer_notification_banner, latestNotificationText),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
            TextButton(onClick = onClearNotifications) {
                Text(text = stringResource(R.string.customer_notification_clear))
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        if (!selectedAddressLabel.isNullOrBlank()) {
            Text(
                text = stringResource(R.string.customer_address_serving, selectedAddressLabel),
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = onChangeAddress) {
                Text(text = stringResource(R.string.customer_address_change))
            }
        }
        TextButton(onClick = onOpenOrderHistory) {
            Text(text = stringResource(R.string.customer_order_history_open))
        }
        Spacer(modifier = Modifier.height(16.dp))

        when (uiState) {
            RestaurantListUiState.Loading -> {
                val loadingDescription = stringResource(R.string.customer_restaurants_loading)
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .semantics { contentDescription = loadingDescription },
                )
            }

            RestaurantListUiState.Empty -> {
                val emptyDescription = stringResource(R.string.customer_restaurants_empty_a11y)
                Column(
                    modifier = Modifier.semantics { contentDescription = emptyDescription },
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.customer_restaurants_empty),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.customer_restaurants_empty_supporting),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(onClick = onRetry) {
                        Text(text = stringResource(R.string.action_retry))
                    }
                }
            }

            is RestaurantListUiState.Error -> {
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

            is RestaurantListUiState.Success -> {
                DiscoveryControls(
                    filter = uiState.filter,
                    availableCuisines = uiState.availableCuisines,
                    favoritesOnly = uiState.favoritesOnly,
                    onQueryChange = onQueryChange,
                    onCuisineSelected = onCuisineSelected,
                    onMaxPriceTierSelected = onMaxPriceTierSelected,
                    onMaxEtaMinutesSelected = onMaxEtaMinutesSelected,
                    onClearFilters = onClearFilters,
                    onFavoritesOnlyChanged = onFavoritesOnlyChanged,
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (uiState.visibleRestaurants.isEmpty()) {
                    Text(
                        text = stringResource(
                            if (uiState.favoritesOnly) {
                                R.string.customer_restaurants_favorites_empty
                            } else {
                                R.string.customer_restaurants_no_matches
                            },
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        items(
                            items = uiState.visibleRestaurants,
                            key = { it.id.value },
                        ) { restaurant ->
                            RestaurantRow(
                                restaurant = restaurant,
                                isFavorite = restaurant.id in uiState.favoriteIds,
                                onClick = { onRestaurantClick(restaurant.id) },
                                onToggleFavorite = { onToggleFavorite(restaurant.id) },
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onSwitchProfile,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(text = stringResource(R.string.action_switch_demo_profile))
        }
    }
}

@Composable
private fun DiscoveryControls(
    filter: RestaurantDiscoveryFilter,
    availableCuisines: List<String>,
    favoritesOnly: Boolean,
    onQueryChange: (String) -> Unit,
    onCuisineSelected: (String?) -> Unit,
    onMaxPriceTierSelected: (Int?) -> Unit,
    onMaxEtaMinutesSelected: (Int?) -> Unit,
    onClearFilters: () -> Unit,
    onFavoritesOnlyChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val searchDescription = stringResource(R.string.customer_restaurants_search_a11y)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = filter.query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = searchDescription },
            singleLine = true,
            label = { Text(text = stringResource(R.string.customer_restaurants_search_label)) },
            placeholder = { Text(text = stringResource(R.string.customer_restaurants_search_hint)) },
        )

        Text(
            text = stringResource(R.string.customer_restaurants_filter_cuisine),
            style = MaterialTheme.typography.labelLarge,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = filter.cuisine == null,
                onClick = { onCuisineSelected(null) },
                label = { Text(text = stringResource(R.string.customer_restaurants_filter_all)) },
            )
            availableCuisines.forEach { cuisine ->
                FilterChip(
                    selected = filter.cuisine == cuisine,
                    onClick = {
                        onCuisineSelected(if (filter.cuisine == cuisine) null else cuisine)
                    },
                    label = { Text(text = cuisine) },
                )
            }
        }

        Text(
            text = stringResource(R.string.customer_restaurants_filter_price),
            style = MaterialTheme.typography.labelLarge,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(null, 1, 2, 3, 4).forEach { tier ->
                FilterChip(
                    selected = filter.maxPriceTier == tier,
                    onClick = { onMaxPriceTierSelected(tier) },
                    label = {
                        Text(
                            text = if (tier == null) {
                                stringResource(R.string.customer_restaurants_filter_all)
                            } else {
                                stringResource(
                                    R.string.customer_restaurants_filter_price_tier,
                                    "R$".repeat(tier),
                                )
                            },
                        )
                    },
                )
            }
        }

        Text(
            text = stringResource(R.string.customer_restaurants_filter_eta),
            style = MaterialTheme.typography.labelLarge,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(null, 30, 45, 60).forEach { eta ->
                FilterChip(
                    selected = filter.maxEtaMinutes == eta,
                    onClick = { onMaxEtaMinutesSelected(eta) },
                    label = {
                        Text(
                            text = if (eta == null) {
                                stringResource(R.string.customer_restaurants_filter_all)
                            } else {
                                stringResource(R.string.customer_restaurants_filter_eta_value, eta)
                            },
                        )
                    },
                )
            }
        }

        FilterChip(
            selected = favoritesOnly,
            onClick = { onFavoritesOnlyChanged(!favoritesOnly) },
            label = { Text(text = stringResource(R.string.customer_restaurants_favorites_only)) },
        )

        if (filter.hasActiveConstraints || favoritesOnly) {
            TextButton(onClick = onClearFilters) {
                Text(text = stringResource(R.string.customer_restaurants_clear_filters))
            }
        }
    }
}

@Composable
private fun RestaurantRow(
    restaurant: RestaurantSummary,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowDescription = stringResource(
        R.string.customer_restaurant_row_a11y,
        restaurant.name,
        restaurant.cuisine,
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .semantics { contentDescription = rowDescription }
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DemoAvatar(
                label = restaurant.name,
                contentDescription = stringResource(
                    R.string.customer_restaurant_avatar_a11y,
                    restaurant.name,
                ),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = restaurant.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = restaurant.cuisine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(restaurant.availability.labelRes()),
                style = MaterialTheme.typography.labelLarge,
                color = when (restaurant.availability) {
                    RestaurantAvailability.OPEN -> MaterialTheme.colorScheme.secondary
                    RestaurantAvailability.PAUSED,
                    RestaurantAvailability.CLOSED,
                    -> MaterialTheme.colorScheme.error
                },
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(restaurant.fulfillmentMode.labelRes()),
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = formatDeliveryFeeLabel(restaurant.deliveryFee),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Text(
            text = stringResource(
                R.string.customer_restaurant_price_tier,
                "R$".repeat(restaurant.priceTier),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = onToggleFavorite) {
            Text(
                text = stringResource(
                    if (isFavorite) {
                        R.string.customer_restaurants_unfavorite
                    } else {
                        R.string.customer_restaurants_favorite
                    },
                ),
            )
        }
    }
}

@Composable
private fun formatDeliveryFeeLabel(money: Money): String {
    if (money.amountMinor == 0L) {
        return stringResource(R.string.customer_restaurant_delivery_free)
    }
    return money.formatBrl()
}

private fun RestaurantListErrorReason.messageRes(): Int = when (this) {
    RestaurantListErrorReason.UNAVAILABLE -> R.string.customer_restaurants_error_unavailable
    RestaurantListErrorReason.UNKNOWN -> R.string.customer_restaurants_error_unknown
}

private fun RestaurantAvailability.labelRes(): Int = when (this) {
    RestaurantAvailability.OPEN -> R.string.restaurant_availability_open
    RestaurantAvailability.CLOSED -> R.string.restaurant_availability_closed
    RestaurantAvailability.PAUSED -> R.string.restaurant_availability_paused
}

private fun FulfillmentMode.labelRes(): Int = when (this) {
    FulfillmentMode.DELIVERY -> R.string.fulfillment_delivery
    FulfillmentMode.PICKUP -> R.string.fulfillment_pickup
    FulfillmentMode.DELIVERY_AND_PICKUP -> R.string.fulfillment_delivery_and_pickup
}
