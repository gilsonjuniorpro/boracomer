package com.boracomer.core.catalog.domain

import com.boracomer.core.money.Money

data class MenuItemId(val value: String) {
    init {
        require(value.isNotBlank()) { "MenuItemId must not be blank" }
    }
}

data class ModifierGroupId(val value: String) {
    init {
        require(value.isNotBlank()) { "ModifierGroupId must not be blank" }
    }
}

data class ModifierOptionId(val value: String) {
    init {
        require(value.isNotBlank()) { "ModifierOptionId must not be blank" }
    }
}

data class ModifierOption(
    val id: ModifierOptionId,
    val name: String,
    val priceDelta: Money,
) {
    init {
        require(name.isNotBlank())
    }
}

data class ModifierGroup(
    val id: ModifierGroupId,
    val name: String,
    val required: Boolean,
    val minSelections: Int,
    val maxSelections: Int,
    val options: List<ModifierOption>,
) {
    init {
        require(name.isNotBlank())
        require(minSelections >= 0)
        require(maxSelections >= minSelections)
        require(options.isNotEmpty())
        if (required) require(minSelections >= 1)
    }
}

data class MenuItem(
    val id: MenuItemId,
    val name: String,
    val description: String,
    val basePrice: Money,
    val available: Boolean,
    val allergens: List<String>,
    val photoUrl: String?,
    val modifierGroups: List<ModifierGroup>,
) {
    init {
        require(name.isNotBlank())
    }
}

data class MenuCategory(
    val id: String,
    val name: String,
    val items: List<MenuItem>,
) {
    init {
        require(id.isNotBlank())
        require(name.isNotBlank())
    }
}

data class RestaurantMenu(
    val restaurantId: RestaurantId,
    val categories: List<MenuCategory>,
)
