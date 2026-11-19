package com.boracomer.androidtest

import com.boracomer.core.catalog.domain.FulfillmentMode
import com.boracomer.core.catalog.domain.MenuItem
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.ModifierGroup
import com.boracomer.core.catalog.domain.ModifierGroupId
import com.boracomer.core.catalog.domain.ModifierOption
import com.boracomer.core.catalog.domain.ModifierOptionId
import com.boracomer.core.catalog.domain.RestaurantAvailability
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.money.Money

fun sampleRestaurantSummary(
    id: String = "rst_demo",
    name: String = "Boteco Demo",
) = RestaurantSummary(
    id = RestaurantId(id),
    name = name,
    cuisine = "Brasileira",
    availability = RestaurantAvailability.OPEN,
    fulfillmentMode = FulfillmentMode.DELIVERY,
    etaMinutesMin = 25,
    etaMinutesMax = 45,
    deliveryFee = Money.brl(500),
    priceTier = 2,
)

fun sampleMenuItem(
    name: String = "Bolinho",
    withModifiers: Boolean = false,
): MenuItem {
    val modifiers = if (withModifiers) {
        listOf(
            ModifierGroup(
                id = ModifierGroupId("mod_sauce"),
                name = "Molho",
                required = true,
                minSelections = 1,
                maxSelections = 1,
                options = listOf(
                    ModifierOption(ModifierOptionId("opt_aioli"), "Aioli", Money.brl(0)),
                    ModifierOption(ModifierOptionId("opt_hot"), "Pimenta", Money.brl(100)),
                ),
            ),
        )
    } else {
        emptyList()
    }
    return MenuItem(
        id = MenuItemId("itm_demo"),
        name = name,
        description = "Petisco da casa",
        basePrice = Money.brl(2_000),
        available = true,
        allergens = emptyList(),
        photoUrl = null,
        modifierGroups = modifiers,
    )
}
