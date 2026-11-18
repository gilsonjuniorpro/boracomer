package com.boracomer.core.demo

import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Controllable latency / failure knobs for the in-app mock backend.
 */
@Singleton
class DemoNetworkSimulator @Inject constructor() {
    @Volatile
    var latencyMillis: Long = DEFAULT_LATENCY_MILLIS

    @Volatile
    var forceFailure: Boolean = false

    suspend fun <T> run(block: suspend () -> T): T {
        if (latencyMillis > 0) {
            delay(latencyMillis)
        }
        if (forceFailure) {
            error(FORCED_FAILURE_MESSAGE)
        }
        return block()
    }

    companion object {
        const val DEFAULT_LATENCY_MILLIS = 250L
        const val FORCED_FAILURE_MESSAGE = "Demo network failure"
    }
}
