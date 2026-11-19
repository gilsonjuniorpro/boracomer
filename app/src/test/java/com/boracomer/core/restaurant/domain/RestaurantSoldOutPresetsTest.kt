package com.boracomer.core.restaurant.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RestaurantSoldOutPresetsTest {

    @Test
    fun managedItems_includeBotecoDemoDishes() {
        assertThat(RestaurantSoldOutPresets.managedItems.map { it.id.value })
            .containsExactly(
                "itm_bolinho_bacalhau",
                "itm_pastel_camarao",
                "itm_feijoada",
            )
            .inOrder()
    }
}
