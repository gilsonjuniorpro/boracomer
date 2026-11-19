package com.boracomer.core.cart.data

import com.boracomer.core.cart.domain.AddCartItemRequest
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.cart.domain.CartError
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.cart.domain.CartRepository
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.demo.DemoClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryCartRepository @Inject constructor(
    private val clock: DemoClock,
    private val snapshotStore: CartSnapshotStore,
) : CartRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutableCart = MutableStateFlow(Cart(restaurantId = null, restaurantName = null, lines = emptyList()))

    init {
        scope.launch {
            snapshotStore.read()?.let { restored ->
                mutableCart.value = restored
            }
        }
    }

    override val cart: StateFlow<Cart> = mutableCart.asStateFlow()

    override suspend fun addItem(request: AddCartItemRequest): Result<Cart> {
        val current = mutableCart.value
        val hasOtherRestaurant = current.restaurantId != null &&
            current.restaurantId != request.restaurantId &&
            current.lines.isNotEmpty()
        if (hasOtherRestaurant && !request.replaceExistingRestaurant) {
            return Result.failure(CartError.RestaurantMismatch)
        }

        val baseCart = if (hasOtherRestaurant && request.replaceExistingRestaurant) {
            Cart(restaurantId = null, restaurantName = null, lines = emptyList())
        } else {
            current
        }

        val line = CartLine(
            id = CartLineId("line_${clock.nowEpochMillis()}"),
            menuItemId = request.menuItemId,
            name = request.name,
            unitPrice = request.unitPrice,
            quantity = request.quantity,
            notes = request.notes,
            selectedModifiers = request.selectedModifiers,
        )
        val updated = Cart(
            restaurantId = request.restaurantId,
            restaurantName = request.restaurantName,
            lines = baseCart.lines + line,
        )
        return persist(updated)
    }

    override suspend fun updateLineQuantity(lineId: CartLineId, quantity: Int): Result<Cart> =
        if (quantity < 1) {
            removeLine(lineId)
        } else {
            updateLine(lineId) { line -> line.copy(quantity = quantity) }
        }

    override suspend fun updateLineNotes(lineId: CartLineId, notes: String): Result<Cart> =
        updateLine(lineId) { line -> line.copy(notes = notes) }

    override suspend fun removeLine(lineId: CartLineId): Result<Cart> {
        val current = mutableCart.value
        if (current.lines.none { it.id == lineId }) {
            return Result.failure(CartError.LineNotFound)
        }
        val remaining = current.lines.filterNot { it.id == lineId }
        val updated = if (remaining.isEmpty()) {
            Cart(restaurantId = null, restaurantName = null, lines = emptyList())
        } else {
            current.copy(lines = remaining)
        }
        return persist(updated)
    }

    override suspend fun clear(): Result<Cart> {
        val empty = Cart(restaurantId = null, restaurantName = null, lines = emptyList())
        return persist(empty)
    }

    override suspend fun replaceWith(
        restaurantId: RestaurantId,
        restaurantName: String,
        lines: List<AddCartItemRequest>,
    ): Result<Cart> {
        require(restaurantName.isNotBlank())
        require(lines.isNotEmpty())
        val restored = Cart(
            restaurantId = restaurantId,
            restaurantName = restaurantName,
            lines = lines.mapIndexed { index, request ->
                CartLine(
                    id = CartLineId("line_${clock.nowEpochMillis()}_$index"),
                    menuItemId = request.menuItemId,
                    name = request.name,
                    unitPrice = request.unitPrice,
                    quantity = request.quantity,
                    notes = request.notes,
                    selectedModifiers = request.selectedModifiers,
                )
            },
        )
        return persist(restored)
    }

    private suspend fun updateLine(
        lineId: CartLineId,
        transform: (CartLine) -> CartLine,
    ): Result<Cart> {
        val current = mutableCart.value
        val index = current.lines.indexOfFirst { it.id == lineId }
        if (index < 0) {
            return Result.failure(CartError.LineNotFound)
        }
        val updatedLines = current.lines.toMutableList()
        updatedLines[index] = transform(updatedLines[index])
        return persist(current.copy(lines = updatedLines))
    }

    private suspend fun persist(cart: Cart): Result<Cart> {
        mutableCart.value = cart
        snapshotStore.write(cart)
        return Result.success(cart)
    }
}
