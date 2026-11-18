package com.boracomer.feature.customer.menu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.navigation.RestaurantMenuRoute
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

    private val restaurantId = RestaurantId(
        savedStateHandle.toRoute<RestaurantMenuRoute>().restaurantId,
    )

    private val _uiState = MutableStateFlow<RestaurantMenuUiState>(RestaurantMenuUiState.Loading)
    val uiState: StateFlow<RestaurantMenuUiState> = _uiState.asStateFlow()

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
                )
            }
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
