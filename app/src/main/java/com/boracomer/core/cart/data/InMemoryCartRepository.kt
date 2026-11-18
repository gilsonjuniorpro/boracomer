package com.boracomer.core.cart.data

import com.boracomer.core.cart.domain.AddCartItemRequest
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.cart.domain.CartError
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.cart.domain.CartRepository
import com.boracomer.core.demo.DemoClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryCartRepository @Inject constructor(
    private val clock: DemoClock,
) : CartRepository {
    private val mutableCart = MutableStateFlow(Cart(restaurantId = null, restaurantName = null, lines = emptyList()))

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
        mutableCart.value = updated
        return Result.success(updated)
    }

    override suspend fun removeLine(lineId: CartLineId): Result<Cart> {
        mutableCart.update { current ->
            val remaining = current.lines.filterNot { it.id == lineId }
            if (remaining.isEmpty()) {
                Cart(restaurantId = null, restaurantName = null, lines = emptyList())
            } else {
                current.copy(lines = remaining)
            }
        }
        return Result.success(mutableCart.value)
    }

    override suspend fun clear(): Result<Cart> {
        val empty = Cart(restaurantId = null, restaurantName = null, lines = emptyList())
        mutableCart.value = empty
        return Result.success(empty)
    }
}
