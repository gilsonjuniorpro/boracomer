package com.boracomer.feature.customer.restaurants

import com.boracomer.core.catalog.domain.RestaurantSummary

enum class RestaurantListErrorReason {
    UNAVAILABLE,
    UNKNOWN,
}

sealed interface RestaurantListUiState {
    data object Loading : RestaurantListUiState

    data object Empty : RestaurantListUiState

    data class Success(
        val restaurants: List<RestaurantSummary>,
    ) : RestaurantListUiState

    data class Error(
        val reason: RestaurantListErrorReason,
        val canRetry: Boolean = true,
    ) : RestaurantListUiState
}
