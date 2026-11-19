package com.boracomer.feature.customer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.feature.customer.address.AddressSelectionRoute
import com.boracomer.feature.customer.restaurants.RestaurantListRoute

@Composable
fun CustomerHubRoute(
    onSwitchProfile: () -> Unit,
    onRestaurantClick: (RestaurantId) -> Unit,
    onOpenOrderHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CustomerHomeViewModel = hiltViewModel(),
) {
    val homeState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddressPicker by rememberSaveable { mutableStateOf(false) }

    val canBrowseRestaurants = !showAddressPicker &&
        homeState.selectedAddress != null &&
        homeState.coverageStatus is CoverageStatus.InCoverage

    if (canBrowseRestaurants) {
        RestaurantListRoute(
            onSwitchProfile = onSwitchProfile,
            onRestaurantClick = onRestaurantClick,
            onChangeAddress = { showAddressPicker = true },
            onOpenOrderHistory = onOpenOrderHistory,
            selectedAddressLabel = homeState.selectedAddress?.shortLine,
            latestNotificationText = homeState.latestNotification?.let { "${it.title}: ${it.body}" },
            onClearNotifications = viewModel::onClearNotifications,
            modifier = modifier,
        )
    } else {
        AddressSelectionRoute(
            onContinue = { showAddressPicker = false },
            modifier = modifier,
        )
    }
}
