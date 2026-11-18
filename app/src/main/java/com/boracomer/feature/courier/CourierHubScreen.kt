package com.boracomer.feature.courier

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.boracomer.R
import com.boracomer.core.ui.DemoHubScaffold

@Composable
fun CourierHubRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DemoHubScaffold(
        title = stringResource(R.string.courier_hub_title),
        supporting = stringResource(R.string.courier_hub_supporting),
        switchProfileLabel = stringResource(R.string.action_switch_demo_profile),
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}
