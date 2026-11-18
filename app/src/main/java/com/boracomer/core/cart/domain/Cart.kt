package com.boracomer.core.cart.domain

import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.ModifierGroupId
import com.boracomer.core.catalog.domain.ModifierOptionId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money

data class CartLineId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

data class SelectedModifier(
    val groupId: ModifierGroupId,
    val groupName: String,
    val optionId: ModifierOptionId,
    val optionName: String,
    val priceDelta: Money,
)

data class CartLine(
    val id: CartLineId,
    val menuItemId: MenuItemId,
    val name: String,
    val unitPrice: Money,
    val quantity: Int,
    val notes: String,
    val selectedModifiers: List<SelectedModifier>,
) {
    init {
        require(quantity > 0)
        require(name.isNotBlank())
    }

    val lineTotal: Money
        get() = Money(
            amountMinor = unitPrice.amountMinor * quantity,
            currencyCode = unitPrice.currencyCode,
        )
}

data class Cart(
    val restaurantId: RestaurantId?,
    val restaurantName: String?,
    val lines: List<CartLine>,
) {
    val isEmpty: Boolean get() = lines.isEmpty()

    val itemCount: Int get() = lines.sumOf { it.quantity }

    val subtotal: Money
        get() {
            if (lines.isEmpty()) return Money.brl(0)
            val currency = lines.first().unitPrice.currencyCode
            return Money(
                amountMinor = lines.sumOf { it.lineTotal.amountMinor },
                currencyCode = currency,
            )
        }
}

data class AddCartItemRequest(
    val restaurantId: RestaurantId,
    val restaurantName: String,
    val menuItemId: MenuItemId,
    val name: String,
    val unitPrice: Money,
    val quantity: Int,
    val notes: String = "",
    val selectedModifiers: List<SelectedModifier>,
    val replaceExistingRestaurant: Boolean = false,
) {
    init {
        require(quantity > 0)
        require(restaurantName.isNotBlank())
        require(name.isNotBlank())
    }
}

sealed class CartError : Exception() {
    data object RestaurantMismatch : CartError() {
        private fun readResolve(): Any = RestaurantMismatch
    }

    data object ItemUnavailable : CartError() {
        private fun readResolve(): Any = ItemUnavailable
    }

    data object LineNotFound : CartError() {
        private fun readResolve(): Any = LineNotFound
    }

    data class InvalidModifiers(override val message: String) : CartError()
}
