package com.boracomer.core.catalog.data.mapper

import com.boracomer.core.catalog.data.mock.CatalogSeed
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MenuMappersTest {

    @Test
    fun toDomain_mapsBotecoMenuWithRequiredModifiers() {
        val menu = CatalogSeed.menuByRestaurantId("rst_boteco_do_centro")!!.toDomain()

        assertThat(menu.restaurantId.value).isEqualTo("rst_boteco_do_centro")
        assertThat(menu.categories).hasSize(2)

        val bolinho = menu.categories.first().items.first()
        assertThat(bolinho.name).isEqualTo("Bolinho de bacalhau")
        assertThat(bolinho.allergens).contains("peixe")
        assertThat(bolinho.modifierGroups).hasSize(1)
        assertThat(bolinho.modifierGroups.first().required).isTrue()
        assertThat(bolinho.modifierGroups.first().options).hasSize(2)
    }
}
