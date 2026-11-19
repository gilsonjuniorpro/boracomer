package com.boracomer.core.order.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RestaurantOpsPresetsTest {

    @Test
    fun rejectReasons_presetsAreStable() {
        assertThat(RestaurantRejectReasons.presets).containsExactly(
            RestaurantRejectReasons.OUT_OF_STOCK,
            RestaurantRejectReasons.CLOSING_SOON,
            RestaurantRejectReasons.INVALID_ORDER,
        ).inOrder()
    }

    @Test
    fun etaPresets_includeTenAndTwentyMinutes() {
        assertThat(RestaurantEtaPresets.bumpMinutes).containsExactly(10, 20).inOrder()
    }
}
