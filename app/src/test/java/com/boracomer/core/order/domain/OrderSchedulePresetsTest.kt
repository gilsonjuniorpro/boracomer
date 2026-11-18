package com.boracomer.core.order.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OrderSchedulePresetsTest {
    @Test
    fun asap_returnsNullSchedule() {
        assertThat(OrderSchedulePresets.scheduledForEpochMillis(1_000L, 0)).isNull()
    }

    @Test
    fun delay_offsetsFromNow() {
        assertThat(OrderSchedulePresets.scheduledForEpochMillis(1_000L, 30))
            .isEqualTo(1_000L + 30 * 60_000L)
    }
}
