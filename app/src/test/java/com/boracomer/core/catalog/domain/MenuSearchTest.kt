package com.boracomer.core.catalog.domain

import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MenuSearchTest {

    @Test
    fun filterByQuery_matchesNameOrDescription() {
        val menu = RestaurantMenu(
            restaurantId = RestaurantId("rst_1"),
            categories = listOf(
                MenuCategory(
                    id = "cat_1",
                    name = "Pratos",
                    items = listOf(
                        sampleItem("itm_1", "Burger Classic", "Com queijo"),
                        sampleItem("itm_2", "Salada", "Leaves and tomato"),
                    ),
                ),
            ),
        )

        val filtered = menu.filterByQuery("burger")
        assertThat(filtered.categories).hasSize(1)
        assertThat(filtered.categories.single().items.map { it.id.value }).containsExactly("itm_1")

        val byDescription = menu.filterByQuery("tomato")
        assertThat(byDescription.categories.single().items.map { it.id.value }).containsExactly("itm_2")
    }

    @Test
    fun filterByQuery_emptyKeepsAll() {
        val menu = RestaurantMenu(
            restaurantId = RestaurantId("rst_1"),
            categories = listOf(
                MenuCategory(
                    id = "cat_1",
                    name = "Pratos",
                    items = listOf(sampleItem("itm_1", "Burger", "")),
                ),
            ),
        )
        assertThat(menu.filterByQuery("  ").categories).hasSize(1)
    }

    private fun sampleItem(id: String, name: String, description: String) = MenuItem(
        id = MenuItemId(id),
        name = name,
        description = description,
        basePrice = Money.brl(1000),
        available = true,
        allergens = emptyList(),
        photoUrl = null,
        modifierGroups = emptyList(),
    )
}
