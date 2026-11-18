package com.boracomer.core.cart.domain

import com.boracomer.core.catalog.domain.MenuItem
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.ModifierGroup
import com.boracomer.core.catalog.domain.ModifierGroupId
import com.boracomer.core.catalog.domain.ModifierOption
import com.boracomer.core.catalog.domain.ModifierOptionId
import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MenuItemConfigurationTest {

    private val sauceGroup = ModifierGroup(
        id = ModifierGroupId("mod_sauce"),
        name = "Molho",
        required = true,
        minSelections = 1,
        maxSelections = 1,
        options = listOf(
            ModifierOption(ModifierOptionId("opt_aioli"), "Aioli", Money.brl(0)),
            ModifierOption(ModifierOptionId("opt_hot"), "Pimenta", Money.brl(100)),
        ),
    )

    private val extrasGroup = ModifierGroup(
        id = ModifierGroupId("mod_extras"),
        name = "Extras",
        required = false,
        minSelections = 0,
        maxSelections = 2,
        options = listOf(
            ModifierOption(ModifierOptionId("opt_bacon"), "Bacon", Money.brl(500)),
        ),
    )

    private val item = MenuItem(
        id = MenuItemId("itm_1"),
        name = "Bolinho",
        description = "Petisco",
        basePrice = Money.brl(2000),
        available = true,
        allergens = emptyList(),
        photoUrl = null,
        modifierGroups = listOf(sauceGroup, extrasGroup),
    )

    @Test
    fun validateSelections_requiresMandatoryGroup() {
        val error = item.validateSelections(
            mapOf(
                sauceGroup.id to emptySet(),
                extrasGroup.id to emptySet(),
            ),
        )

        assertThat(error).isInstanceOf(CartError.InvalidModifiers::class.java)
    }

    @Test
    fun unitPriceFor_sumsSelectedDeltas() {
        val price = item.unitPriceFor(
            mapOf(
                sauceGroup.id to setOf(ModifierOptionId("opt_hot")),
                extrasGroup.id to setOf(ModifierOptionId("opt_bacon")),
            ),
        )

        assertThat(price.amountMinor).isEqualTo(2600)
    }

    @Test
    fun validateSelections_rejectsUnavailableItem() {
        val unavailable = item.copy(available = false)

        assertThat(unavailable.validateSelections(emptyMap()))
            .isEqualTo(CartError.ItemUnavailable)
    }
}
