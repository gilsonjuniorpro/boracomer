package com.boracomer.feature.customer.menu

import com.boracomer.core.catalog.domain.RestaurantMenu
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.catalog.domain.availableAllergens
import com.boracomer.core.catalog.domain.filterByQuery
import com.boracomer.core.catalog.domain.filterExcludingAllergens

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
        val excludedAllergens: Set<String> = emptySet(),
    ) : RestaurantMenuUiState {
        val availableAllergens: List<String>
            get() = menu.availableAllergens()

        val visibleMenu: RestaurantMenu
            get() = menu
                .filterByQuery(query)
                .filterExcludingAllergens(excludedAllergens)
    }

    data class Error(
        val reason: RestaurantMenuErrorReason,
        val canRetry: Boolean = true,
    ) : RestaurantMenuUiState
}
