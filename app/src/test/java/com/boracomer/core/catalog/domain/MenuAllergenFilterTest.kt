package com.boracomer.core.catalog.domain

import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MenuAllergenFilterTest {

    @Test
    fun filterExcludingAllergens_removesMatchingItems() {
        val menu = RestaurantMenu(
            restaurantId = RestaurantId("rst_1"),
            categories = listOf(
                MenuCategory(
                    id = "cat_1",
                    name = "Pratos",
                    items = listOf(
                        sampleItem("itm_1", "Burger", listOf("glúten", "leite")),
                        sampleItem("itm_2", "Salada", listOf("sem alérgenos declarados")),
                    ),
                ),
            ),
        )

        val filtered = menu.filterExcludingAllergens(setOf("Glúten"))
        assertThat(filtered.categories.single().items.map { it.id.value }).containsExactly("itm_2")
    }

    @Test
    fun availableAllergens_skipsUndeclaredPlaceholder() {
        val menu = RestaurantMenu(
            restaurantId = RestaurantId("rst_1"),
            categories = listOf(
                MenuCategory(
                    id = "cat_1",
                    name = "Pratos",
                    items = listOf(
                        sampleItem("itm_1", "Burger", listOf("leite", "sem alérgenos declarados")),
                        sampleItem("itm_2", "Peixe", listOf("peixe")),
                    ),
                ),
            ),
        )
        assertThat(menu.availableAllergens()).containsExactly("leite", "peixe").inOrder()
    }

    private fun sampleItem(id: String, name: String, allergens: List<String>) = MenuItem(
        id = MenuItemId(id),
        name = name,
        description = "",
        basePrice = Money.brl(1000),
        available = true,
        allergens = allergens,
        photoUrl = null,
        modifierGroups = emptyList(),
    )
}
