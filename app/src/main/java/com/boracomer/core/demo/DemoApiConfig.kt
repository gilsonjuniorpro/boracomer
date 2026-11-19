package com.boracomer.core.demo

/**
 * Phase 2 placeholder for remote API settings.
 *
 * Phase 1 keeps [useMockBackend] true so the presentation stays fully offline.
 * Flip this (and Hilt bindings) when swapping mock repositories for HTTP.
 */
data class DemoApiConfig(
    val baseUrl: String = DEFAULT_BASE_URL,
    val useMockBackend: Boolean = true,
) {
    init {
        require(baseUrl.isNotBlank()) { "baseUrl must not be blank" }
        require(baseUrl.startsWith("https://") || baseUrl.startsWith("http://")) {
            "baseUrl must be an absolute http(s) URL"
        }
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://api.boracomer.demo/"

        val Phase1Offline: DemoApiConfig = DemoApiConfig(
            baseUrl = DEFAULT_BASE_URL,
            useMockBackend = true,
        )
    }
}
