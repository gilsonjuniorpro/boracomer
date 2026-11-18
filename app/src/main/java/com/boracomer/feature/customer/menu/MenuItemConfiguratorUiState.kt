package com.boracomer.feature.customer.menu

import com.boracomer.core.catalog.domain.MenuItem
import com.boracomer.core.catalog.domain.ModifierGroupId
import com.boracomer.core.catalog.domain.ModifierOptionId
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.money.Money

enum class MenuItemConfiguratorErrorReason {
    NOT_FOUND,
    UNAVAILABLE,
    INVALID_MODIFIERS,
    UNKNOWN,
}

sealed interface MenuItemConfiguratorUiState {
    data object Loading : MenuItemConfiguratorUiState

    data class Ready(
        val restaurant: RestaurantSummary,
        val item: MenuItem,
        val selections: Map<ModifierGroupId, Set<ModifierOptionId>>,
        val quantity: Int,
        val notes: String,
        val unitPrice: Money,
        val showRestaurantMismatchDialog: Boolean = false,
        val isSubmitting: Boolean = false,
        val errorReason: MenuItemConfiguratorErrorReason? = null,
    ) : MenuItemConfiguratorUiState

    data class Error(
        val reason: MenuItemConfiguratorErrorReason,
        val canRetry: Boolean = true,
    ) : MenuItemConfiguratorUiState

    data object Added : MenuItemConfiguratorUiState
}
