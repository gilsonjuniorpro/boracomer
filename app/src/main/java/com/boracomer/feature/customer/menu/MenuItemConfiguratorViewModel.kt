package com.boracomer.feature.customer.menu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.cart.domain.AddCartItemRequest
import com.boracomer.core.cart.domain.CartError
import com.boracomer.core.cart.domain.CartRepository
import com.boracomer.core.cart.domain.selectedModifiers
import com.boracomer.core.cart.domain.unitPriceFor
import com.boracomer.core.cart.domain.validateSelections
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.ModifierGroupId
import com.boracomer.core.catalog.domain.ModifierOptionId
import com.boracomer.core.catalog.domain.RestaurantId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MenuItemConfiguratorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository,
) : ViewModel() {

    private val restaurantId = RestaurantId(
        checkNotNull(savedStateHandle.get<String>("restaurantId")) { "restaurantId required" },
    )
    private val menuItemId = MenuItemId(
        checkNotNull(savedStateHandle.get<String>("menuItemId")) { "menuItemId required" },
    )

    private val _uiState =
        MutableStateFlow<MenuItemConfiguratorUiState>(MenuItemConfiguratorUiState.Loading)
    val uiState: StateFlow<MenuItemConfiguratorUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = MenuItemConfiguratorUiState.Loading
            val restaurantDeferred = async { catalogRepository.getRestaurant(restaurantId) }
            val menuDeferred = async { catalogRepository.getMenu(restaurantId) }
            val restaurantResult = restaurantDeferred.await()
            val menuResult = menuDeferred.await()
            val restaurant = restaurantResult.getOrElse {
                _uiState.value = MenuItemConfiguratorUiState.Error(it.toConfiguratorReason())
                return@launch
            }
            val menu = menuResult.getOrElse {
                _uiState.value = MenuItemConfiguratorUiState.Error(it.toConfiguratorReason())
                return@launch
            }
            val item = menu.categories.flatMap { it.items }.firstOrNull { it.id == menuItemId }
            if (item == null) {
                _uiState.value = MenuItemConfiguratorUiState.Error(
                    MenuItemConfiguratorErrorReason.NOT_FOUND,
                )
                return@launch
            }
            if (!item.available) {
                _uiState.value = MenuItemConfiguratorUiState.Error(
                    MenuItemConfiguratorErrorReason.UNAVAILABLE,
                    canRetry = false,
                )
                return@launch
            }
            val initialSelections = item.modifierGroups.associate { group ->
                group.id to emptySet<ModifierOptionId>()
            }
            _uiState.value = MenuItemConfiguratorUiState.Ready(
                restaurant = restaurant,
                item = item,
                selections = initialSelections,
                quantity = 1,
                notes = "",
                unitPrice = item.unitPriceFor(initialSelections),
            )
        }
    }

    fun onOptionToggled(groupId: ModifierGroupId, optionId: ModifierOptionId) {
        val current = _uiState.value as? MenuItemConfiguratorUiState.Ready ?: return
        val group = current.item.modifierGroups.first { it.id == groupId }
        val selected = current.selections[groupId].orEmpty().toMutableSet()
        if (optionId in selected) {
            selected.remove(optionId)
        } else {
            if (group.maxSelections == 1) {
                selected.clear()
            }
            if (selected.size < group.maxSelections) {
                selected.add(optionId)
            }
        }
        val selections = current.selections + (groupId to selected)
        _uiState.value = current.copy(
            selections = selections,
            unitPrice = current.item.unitPriceFor(selections),
            errorReason = null,
        )
    }

    fun onQuantityChange(quantity: Int) {
        val current = _uiState.value as? MenuItemConfiguratorUiState.Ready ?: return
        if (quantity < 1) return
        _uiState.value = current.copy(quantity = quantity)
    }

    fun onNotesChange(notes: String) {
        val current = _uiState.value as? MenuItemConfiguratorUiState.Ready ?: return
        _uiState.value = current.copy(notes = notes)
    }

    fun onDismissRestaurantMismatch() {
        _uiState.update { state ->
            (state as? MenuItemConfiguratorUiState.Ready)?.copy(showRestaurantMismatchDialog = false)
                ?: state
        }
    }

    fun onConfirmReplaceRestaurant() {
        addToCart(replaceExistingRestaurant = true)
    }

    fun onAddToCart() {
        addToCart(replaceExistingRestaurant = false)
    }

    private fun addToCart(replaceExistingRestaurant: Boolean) {
        val current = _uiState.value as? MenuItemConfiguratorUiState.Ready ?: return
        val validationError = current.item.validateSelections(current.selections)
        if (validationError != null) {
            _uiState.value = current.copy(
                errorReason = validationError.toConfiguratorReason(),
            )
            return
        }
        viewModelScope.launch {
            _uiState.value = current.copy(isSubmitting = true, errorReason = null)
            val result = cartRepository.addItem(
                AddCartItemRequest(
                    restaurantId = current.restaurant.id,
                    restaurantName = current.restaurant.name,
                    menuItemId = current.item.id,
                    name = current.item.name,
                    unitPrice = current.item.unitPriceFor(current.selections),
                    quantity = current.quantity,
                    notes = current.notes,
                    selectedModifiers = current.item.selectedModifiers(current.selections),
                    replaceExistingRestaurant = replaceExistingRestaurant,
                ),
            )
            result.fold(
                onSuccess = { _uiState.value = MenuItemConfiguratorUiState.Added },
                onFailure = { error ->
                    when (error) {
                        is CartError.RestaurantMismatch -> {
                            _uiState.value = current.copy(
                                isSubmitting = false,
                                showRestaurantMismatchDialog = true,
                            )
                        }
                        else -> {
                            _uiState.value = current.copy(
                                isSubmitting = false,
                                errorReason = error.toConfiguratorReason(),
                            )
                        }
                    }
                },
            )
        }
    }
}

private fun Throwable.toConfiguratorReason(): MenuItemConfiguratorErrorReason =
    when (this) {
        is CatalogError.NotFound -> MenuItemConfiguratorErrorReason.NOT_FOUND
        is CartError.ItemUnavailable -> MenuItemConfiguratorErrorReason.UNAVAILABLE
        is CartError.InvalidModifiers -> MenuItemConfiguratorErrorReason.INVALID_MODIFIERS
        else -> MenuItemConfiguratorErrorReason.UNKNOWN
    }
