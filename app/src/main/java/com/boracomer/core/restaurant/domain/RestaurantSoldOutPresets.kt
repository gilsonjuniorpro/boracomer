package com.boracomer.core.restaurant.domain

import com.boracomer.core.catalog.domain.MenuItemId

object RestaurantSoldOutPresets {
    data class Item(
        val id: MenuItemId,
        val name: String,
    )

    val managedItems: List<Item> = listOf(
        Item(MenuItemId("itm_bolinho_bacalhau"), "Bolinho de bacalhau"),
        Item(MenuItemId("itm_pastel_camarao"), "Pastel de camarão"),
        Item(MenuItemId("itm_feijoada"), "Feijoada completa"),
    )
}
