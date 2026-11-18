package com.boracomer.feature.customer.menu

import com.boracomer.core.catalog.domain.RestaurantMenu
import com.boracomer.core.catalog.domain.RestaurantSummary

enum class RestaurantMenuErrorReason {
    NOT_FOUND,
    UNAVAILABLE,
    UNKNOWN,
}

sealed interface RestaurantMenuUiState {
    data object Loading : RestaurantMenuUiState

    data class Success(
        val restaurant: RestaurantSummary,
        val menu: RestaurantMenu,
    ) : RestaurantMenuUiState

    data class Error(
        val reason: RestaurantMenuErrorReason,
        val canRetry: Boolean = true,
    ) : RestaurantMenuUiState
}
