package com.boracomer.feature.restaurant

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.boracomer.feature.restaurant.orders.RestaurantOrdersRoute

@Composable
fun RestaurantHubRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RestaurantOrdersRoute(
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}
