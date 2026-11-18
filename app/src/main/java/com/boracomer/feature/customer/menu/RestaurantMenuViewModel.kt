package com.boracomer.feature.customer.menu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.RestaurantId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RestaurantMenuViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val catalogRepository: CatalogRepository,
) : ViewModel() {

    // Read the typed-nav argument directly so JVM unit tests can supply SavedStateHandle
    // without Android Bundle APIs required by SavedStateHandle.toRoute().
    private val restaurantId = RestaurantId(
        checkNotNull(savedStateHandle.get<String>("restaurantId")) {
            "restaurantId is required"
        },
    )

    private val _uiState = MutableStateFlow<RestaurantMenuUiState>(RestaurantMenuUiState.Loading)
    val uiState: StateFlow<RestaurantMenuUiState> = _uiState.asStateFlow()

    private var query: String = ""
    private var excludedAllergens: Set<String> = emptySet()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = RestaurantMenuUiState.Loading
            val restaurantDeferred = async { catalogRepository.getRestaurant(restaurantId) }
            val menuDeferred = async { catalogRepository.getMenu(restaurantId) }
            val restaurantResult = restaurantDeferred.await()
            val menuResult = menuDeferred.await()

            _uiState.value = when {
                restaurantResult.isFailure -> restaurantResult.exceptionOrNull().toErrorState()
                menuResult.isFailure -> menuResult.exceptionOrNull().toErrorState()
                else -> RestaurantMenuUiState.Success(
                    restaurant = restaurantResult.getOrThrow(),
                    menu = menuResult.getOrThrow(),
                    query = query,
                    excludedAllergens = excludedAllergens,
                )
            }
        }
    }

    fun onQueryChange(value: String) {
        query = value
        val current = _uiState.value
        if (current is RestaurantMenuUiState.Success) {
            _uiState.value = current.copy(query = value)
        }
    }

    fun onToggleExcludedAllergen(allergen: String) {
        excludedAllergens = if (allergen in excludedAllergens) {
            excludedAllergens - allergen
        } else {
            excludedAllergens + allergen
        }
        val current = _uiState.value
        if (current is RestaurantMenuUiState.Success) {
            _uiState.value = current.copy(excludedAllergens = excludedAllergens)
        }
    }
}

private fun Throwable?.toErrorState(): RestaurantMenuUiState.Error =
    RestaurantMenuUiState.Error(
        reason = when (this) {
            is CatalogError.NotFound -> RestaurantMenuErrorReason.NOT_FOUND
            is CatalogError.Unavailable -> RestaurantMenuErrorReason.UNAVAILABLE
            else -> RestaurantMenuErrorReason.UNKNOWN
        },
    )
