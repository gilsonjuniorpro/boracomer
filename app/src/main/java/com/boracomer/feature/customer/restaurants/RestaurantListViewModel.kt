package com.boracomer.feature.customer.restaurants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.FavoriteRestaurantsRepository
import com.boracomer.core.catalog.domain.RestaurantDiscoveryFilter
import com.boracomer.core.catalog.domain.RestaurantDiscoveryResult
import com.boracomer.core.catalog.domain.RestaurantId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RestaurantListViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
    private val favoriteRestaurantsRepository: FavoriteRestaurantsRepository,
) : ViewModel() {

    private val filterState = MutableStateFlow(RestaurantDiscoveryFilter())
    private val discoveryState = MutableStateFlow<DiscoveryLoadState>(DiscoveryLoadState.Loading)
    private val favoritesOnly = MutableStateFlow(false)
    private var discoverJob: Job? = null

    val uiState: StateFlow<RestaurantListUiState> = combine(
        discoveryState,
        filterState,
        favoriteRestaurantsRepository.favoriteIds,
        favoritesOnly,
    ) { discovery, filter, favoriteIds, onlyFavorites ->
        when (discovery) {
            DiscoveryLoadState.Loading -> RestaurantListUiState.Loading
            is DiscoveryLoadState.Error -> RestaurantListUiState.Error(
                reason = discovery.reason,
                canRetry = true,
            )
            is DiscoveryLoadState.Ready -> {
                if (discovery.result.restaurants.isEmpty() && !filter.hasActiveConstraints) {
                    RestaurantListUiState.Empty
                } else {
                    RestaurantListUiState.Success(
                        restaurants = discovery.result.restaurants,
                        filter = filter,
                        availableCuisines = discovery.result.availableCuisines,
                        isFiltering = discovery.isFiltering,
                        favoriteIds = favoriteIds,
                        favoritesOnly = onlyFavorites,
                    )
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = RestaurantListUiState.Loading,
    )

    init {
        refresh()
    }

    fun refresh() {
        discover(showFullLoading = true)
    }

    fun onQueryChange(query: String) {
        filterState.value = filterState.value.copy(query = query)
        discover(showFullLoading = false)
    }

    fun onCuisineSelected(cuisine: String?) {
        filterState.value = filterState.value.copy(cuisine = cuisine)
        discover(showFullLoading = false)
    }

    fun onMaxPriceTierSelected(maxPriceTier: Int?) {
        filterState.value = filterState.value.copy(maxPriceTier = maxPriceTier)
        discover(showFullLoading = false)
    }

    fun onMaxEtaMinutesSelected(maxEtaMinutes: Int?) {
        filterState.value = filterState.value.copy(maxEtaMinutes = maxEtaMinutes)
        discover(showFullLoading = false)
    }

    fun clearFilters() {
        filterState.value = RestaurantDiscoveryFilter()
        favoritesOnly.value = false
        discover(showFullLoading = false)
    }

    fun onFavoritesOnlyChanged(enabled: Boolean) {
        favoritesOnly.value = enabled
    }

    fun onToggleFavorite(restaurantId: RestaurantId) {
        viewModelScope.launch {
            favoriteRestaurantsRepository.toggleFavorite(restaurantId)
        }
    }

    private fun discover(showFullLoading: Boolean) {
        discoverJob?.cancel()
        discoverJob = viewModelScope.launch {
            val filter = filterState.value
            if (showFullLoading) {
                discoveryState.value = DiscoveryLoadState.Loading
            } else {
                val current = discoveryState.value
                if (current is DiscoveryLoadState.Ready) {
                    discoveryState.value = current.copy(isFiltering = true)
                }
            }

            val result = catalogRepository.discoverRestaurants(filter)
            discoveryState.value = result.fold(
                onSuccess = { discovery ->
                    DiscoveryLoadState.Ready(result = discovery, isFiltering = false)
                },
                onFailure = { error ->
                    DiscoveryLoadState.Error(reason = error.toReason())
                },
            )
        }
    }
}

private sealed interface DiscoveryLoadState {
    data object Loading : DiscoveryLoadState

    data class Ready(
        val result: RestaurantDiscoveryResult,
        val isFiltering: Boolean,
    ) : DiscoveryLoadState

    data class Error(
        val reason: RestaurantListErrorReason,
    ) : DiscoveryLoadState
}

private fun Throwable.toReason(): RestaurantListErrorReason =
    when (this) {
        is CatalogError.Unavailable -> RestaurantListErrorReason.UNAVAILABLE
        else -> RestaurantListErrorReason.UNKNOWN
    }
