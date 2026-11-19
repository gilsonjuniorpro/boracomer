package com.boracomer.core.order.domain

/**
 * App-link helpers for jumping into customer order tracking during a live demo.
 *
 * Example: `boracomer://tracking/ord_demo_1`
 */
object OrderTrackingDeepLink {
    const val SCHEME = "boracomer"
    const val HOST = "tracking"
    const val URI_PATTERN = "$SCHEME://$HOST/{orderId}"

    fun uriFor(orderId: String): String = "$SCHEME://$HOST/${orderId.trim()}"

    fun orderIdFromUri(uri: String): String? {
        val trimmed = uri.trim()
        val prefix = "$SCHEME://$HOST/"
        if (!trimmed.startsWith(prefix)) return null
        val orderId = trimmed.removePrefix(prefix).substringBefore('?').substringBefore('#')
        return orderId.takeIf { it.isNotBlank() }
    }
}
