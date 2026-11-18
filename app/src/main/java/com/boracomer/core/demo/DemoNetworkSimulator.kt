package com.boracomer.core.demo

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Controllable latency / failure knobs for the in-app mock backend.
 */
@Singleton
class DemoNetworkSimulator @Inject constructor() {
    private val _latencyMillis = MutableStateFlow(DEFAULT_LATENCY_MILLIS)
    val latencyMillisFlow: StateFlow<Long> = _latencyMillis.asStateFlow()

    private val _forceFailure = MutableStateFlow(false)
    val forceFailureFlow: StateFlow<Boolean> = _forceFailure.asStateFlow()

    var latencyMillis: Long
        get() = _latencyMillis.value
        set(value) {
            _latencyMillis.value = value.coerceAtLeast(0L)
        }

    var forceFailure: Boolean
        get() = _forceFailure.value
        set(value) {
            _forceFailure.value = value
        }

    suspend fun <T> run(block: suspend () -> T): T {
        val latency = latencyMillis
        if (latency > 0) {
            delay(latency)
        }
        if (forceFailure) {
            error(FORCED_FAILURE_MESSAGE)
        }
        return block()
    }

    companion object {
        const val DEFAULT_LATENCY_MILLIS = 250L
        const val FORCED_FAILURE_MESSAGE = "Demo network failure"
        val LATENCY_PRESETS_MILLIS: List<Long> = listOf(0L, 250L, 1_000L, 3_000L)
    }
}
