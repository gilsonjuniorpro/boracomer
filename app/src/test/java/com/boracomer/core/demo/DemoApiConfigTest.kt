package com.boracomer.core.demo

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class DemoApiConfigTest {

    @Test
    fun phase1Offline_usesMockBackend() {
        val config = DemoApiConfig.Phase1Offline
        assertThat(config.useMockBackend).isTrue()
        assertThat(config.baseUrl).isEqualTo(DemoApiConfig.DEFAULT_BASE_URL)
    }

    @Test
    fun blankBaseUrl_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            DemoApiConfig(baseUrl = " ")
        }
    }

    @Test
    fun nonHttpBaseUrl_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            DemoApiConfig(baseUrl = "ftp://api.example.com/")
        }
    }
}
