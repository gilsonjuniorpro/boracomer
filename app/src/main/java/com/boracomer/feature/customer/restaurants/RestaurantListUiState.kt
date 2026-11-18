package com.boracomer.feature.customer.restaurants

import com.boracomer.core.catalog.domain.RestaurantDiscoveryFilter
import com.boracomer.core.catalog.domain.RestaurantId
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
        val filter: RestaurantDiscoveryFilter = RestaurantDiscoveryFilter(),
        val availableCuisines: List<String> = emptyList(),
        val isFiltering: Boolean = false,
        val favoriteIds: Set<RestaurantId> = emptySet(),
        val favoritesOnly: Boolean = false,
    ) : RestaurantListUiState {
        val visibleRestaurants: List<RestaurantSummary>
            get() = if (favoritesOnly) {
                restaurants.filter { it.id in favoriteIds }
            } else {
                restaurants
            }
    }

    data class Error(
        val reason: RestaurantListErrorReason,
        val canRetry: Boolean = true,
    ) : RestaurantListUiState
}
