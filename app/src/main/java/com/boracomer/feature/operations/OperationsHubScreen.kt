package com.boracomer.feature.operations

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.boracomer.feature.operations.orders.OperationsOrdersRoute

@Composable
fun OperationsHubRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OperationsOrdersRoute(
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}
