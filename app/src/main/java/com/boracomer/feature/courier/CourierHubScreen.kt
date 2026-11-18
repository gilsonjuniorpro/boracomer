package com.boracomer.feature.courier

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.boracomer.feature.courier.offers.CourierOffersRoute

@Composable
fun CourierHubRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CourierOffersRoute(
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}
