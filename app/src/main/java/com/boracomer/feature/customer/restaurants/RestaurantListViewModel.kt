package com.boracomer.feature.customer.restaurants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.RestaurantDiscoveryFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RestaurantListViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RestaurantListUiState>(RestaurantListUiState.Loading)
    val uiState: StateFlow<RestaurantListUiState> = _uiState.asStateFlow()

    private var filter: RestaurantDiscoveryFilter = RestaurantDiscoveryFilter()
    private var discoverJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        discover(showFullLoading = true)
    }

    fun onQueryChange(query: String) {
        filter = filter.copy(query = query)
        discover(showFullLoading = false)
    }

    fun onCuisineSelected(cuisine: String?) {
        filter = filter.copy(cuisine = cuisine)
        discover(showFullLoading = false)
    }

    fun onMaxPriceTierSelected(maxPriceTier: Int?) {
        filter = filter.copy(maxPriceTier = maxPriceTier)
        discover(showFullLoading = false)
    }

    fun onMaxEtaMinutesSelected(maxEtaMinutes: Int?) {
        filter = filter.copy(maxEtaMinutes = maxEtaMinutes)
        discover(showFullLoading = false)
    }

    fun clearFilters() {
        filter = RestaurantDiscoveryFilter()
        discover(showFullLoading = false)
    }

    private fun discover(showFullLoading: Boolean) {
        discoverJob?.cancel()
        discoverJob = viewModelScope.launch {
            if (showFullLoading) {
                _uiState.value = RestaurantListUiState.Loading
            } else {
                _uiState.update { current ->
                    (current as? RestaurantListUiState.Success)?.copy(
                        filter = filter,
                        isFiltering = true,
                    ) ?: current
                }
            }

            val result = catalogRepository.discoverRestaurants(filter)
            _uiState.value = result.fold(
                onSuccess = { discovery ->
                    if (discovery.restaurants.isEmpty() && !filter.hasActiveConstraints) {
                        RestaurantListUiState.Empty
                    } else {
                        RestaurantListUiState.Success(
                            restaurants = discovery.restaurants,
                            filter = filter,
                            availableCuisines = discovery.availableCuisines,
                            isFiltering = false,
                        )
                    }
                },
                onFailure = { error ->
                    RestaurantListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                },
            )
        }
    }
}

private fun Throwable.toReason(): RestaurantListErrorReason =
    when (this) {
        is CatalogError.Unavailable -> RestaurantListErrorReason.UNAVAILABLE
        else -> RestaurantListErrorReason.UNKNOWN
    }
