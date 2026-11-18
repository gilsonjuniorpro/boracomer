package com.boracomer.core.cart.domain

import com.boracomer.core.catalog.domain.RestaurantId
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    val cart: Flow<Cart>

    suspend fun addItem(request: AddCartItemRequest): Result<Cart>

    suspend fun updateLineQuantity(lineId: CartLineId, quantity: Int): Result<Cart>

    suspend fun updateLineNotes(lineId: CartLineId, notes: String): Result<Cart>

    suspend fun removeLine(lineId: CartLineId): Result<Cart>

    suspend fun clear(): Result<Cart>

    suspend fun replaceWith(
        restaurantId: RestaurantId,
        restaurantName: String,
        lines: List<AddCartItemRequest>,
    ): Result<Cart>
}
