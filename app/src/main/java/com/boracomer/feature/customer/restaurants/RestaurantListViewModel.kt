package com.boracomer.feature.customer.restaurants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.CatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RestaurantListViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RestaurantListUiState>(RestaurantListUiState.Loading)
    val uiState: StateFlow<RestaurantListUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = RestaurantListUiState.Loading
            val result = catalogRepository.listRestaurants()
            _uiState.value = result.fold(
                onSuccess = { restaurants ->
                    if (restaurants.isEmpty()) {
                        RestaurantListUiState.Empty
                    } else {
                        RestaurantListUiState.Success(restaurants)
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
