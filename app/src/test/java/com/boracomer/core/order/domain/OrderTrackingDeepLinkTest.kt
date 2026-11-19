package com.boracomer.core.order.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OrderTrackingDeepLinkTest {

    @Test
    fun uriFor_buildsTrackingUri() {
        assertThat(OrderTrackingDeepLink.uriFor("ord_123"))
            .isEqualTo("boracomer://tracking/ord_123")
    }

    @Test
    fun orderIdFromUri_parsesValidUri() {
        assertThat(OrderTrackingDeepLink.orderIdFromUri("boracomer://tracking/ord_abc"))
            .isEqualTo("ord_abc")
    }

    @Test
    fun orderIdFromUri_stripsQueryAndFragment() {
        assertThat(OrderTrackingDeepLink.orderIdFromUri("boracomer://tracking/ord_x?ref=demo#top"))
            .isEqualTo("ord_x")
    }

    @Test
    fun orderIdFromUri_rejectsUnknownSchemes() {
        assertThat(OrderTrackingDeepLink.orderIdFromUri("https://example.com/tracking/ord_1"))
            .isNull()
        assertThat(OrderTrackingDeepLink.orderIdFromUri("boracomer://tracking/"))
            .isNull()
    }
}
