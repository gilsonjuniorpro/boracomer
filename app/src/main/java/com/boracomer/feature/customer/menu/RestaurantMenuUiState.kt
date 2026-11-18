package com.boracomer.feature.customer.menu

import com.boracomer.core.catalog.domain.RestaurantMenu
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.catalog.domain.filterByQuery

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
        val query: String = "",
    ) : RestaurantMenuUiState {
        val visibleMenu: RestaurantMenu
            get() = menu.filterByQuery(query)
    }

    data class Error(
        val reason: RestaurantMenuErrorReason,
        val canRetry: Boolean = true,
    ) : RestaurantMenuUiState
}
