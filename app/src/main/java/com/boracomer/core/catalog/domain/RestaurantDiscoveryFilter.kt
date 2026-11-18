package com.boracomer.core.catalog.domain

/**
 * Customer discovery query for restaurant and dish search plus cuisine / price / ETA filters.
 */
data class RestaurantDiscoveryFilter(
    val query: String = "",
    val cuisine: String? = null,
    val maxPriceTier: Int? = null,
    val maxEtaMinutes: Int? = null,
) {
    init {
        maxPriceTier?.let { require(it in 1..4) }
        maxEtaMinutes?.let { require(it > 0) }
    }

    val normalizedQuery: String = query.trim().lowercase()

    val hasActiveConstraints: Boolean =
        normalizedQuery.isNotEmpty() ||
            cuisine != null ||
            maxPriceTier != null ||
            maxEtaMinutes != null
}

data class RestaurantDiscoveryResult(
    val restaurants: List<RestaurantSummary>,
    val availableCuisines: List<String>,
)

fun List<RestaurantSummary>.applyDiscoveryFilter(
    filter: RestaurantDiscoveryFilter,
    restaurantIdsMatchingDishQuery: Set<RestaurantId> = emptySet(),
): List<RestaurantSummary> {
    val query = filter.normalizedQuery
    return filter { restaurant ->
        val matchesQuery = query.isEmpty() ||
            restaurant.name.lowercase().contains(query) ||
            restaurant.cuisine.lowercase().contains(query) ||
            restaurant.id in restaurantIdsMatchingDishQuery
        val matchesCuisine = filter.cuisine == null || restaurant.cuisine == filter.cuisine
        val matchesPrice = filter.maxPriceTier == null || restaurant.priceTier <= filter.maxPriceTier
        val matchesEta = filter.maxEtaMinutes == null || restaurant.etaMinutesMin <= filter.maxEtaMinutes
        matchesQuery && matchesCuisine && matchesPrice && matchesEta
    }
}
