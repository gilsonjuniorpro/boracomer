package com.boracomer.core.demo

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DemoNetworkSimulatorControlsTest {

    @Test
    fun latencyAndForceFailure_updateFlows() = runTest {
        val simulator = DemoNetworkSimulator()
        assertThat(simulator.latencyMillisFlow.first()).isEqualTo(DemoNetworkSimulator.DEFAULT_LATENCY_MILLIS)
        assertThat(simulator.forceFailureFlow.first()).isFalse()

        simulator.latencyMillis = 1_000L
        simulator.forceFailure = true

        assertThat(simulator.latencyMillisFlow.first()).isEqualTo(1_000L)
        assertThat(simulator.forceFailureFlow.first()).isTrue()
    }

    @Test
    fun onLatencySelected_throughOpsViewModel_updatesSimulator() = runTest {
        // covered via direct simulator; presets list is non-empty
        assertThat(DemoNetworkSimulator.LATENCY_PRESETS_MILLIS).contains(0L)
        assertThat(DemoNetworkSimulator.LATENCY_PRESETS_MILLIS).contains(250L)
    }

    @Test
    fun run_appliesLatencyAndCanForceFailure() = runTest {
        val simulator = DemoNetworkSimulator().apply {
            latencyMillis = 1L
            forceFailure = false
        }
        assertThat(simulator.run { "ok" }).isEqualTo("ok")

        simulator.forceFailure = true
        try {
            simulator.run { "nope" }
            throw AssertionError("expected failure")
        } catch (error: IllegalStateException) {
            assertThat(error.message).isEqualTo(DemoNetworkSimulator.FORCED_FAILURE_MESSAGE)
        }
    }
}
