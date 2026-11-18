package com.boracomer.feature.customer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.feature.customer.restaurants.RestaurantListRoute

@Composable
fun CustomerHubRoute(
    onSwitchProfile: () -> Unit,
    onRestaurantClick: (RestaurantId) -> Unit,
    modifier: Modifier = Modifier,
) {
    RestaurantListRoute(
        onSwitchProfile = onSwitchProfile,
        onRestaurantClick = onRestaurantClick,
        modifier = modifier,
    )
}
