package com.boracomer.core.demo

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SystemDemoClockTest {

    @Test
    fun nowEpochMillis_returnsPositiveTimestamp() {
        val before = System.currentTimeMillis()
        val now = SystemDemoClock().nowEpochMillis()
        val after = System.currentTimeMillis()

        assertThat(now).isAtLeast(before)
        assertThat(now).isAtMost(after)
    }
}
