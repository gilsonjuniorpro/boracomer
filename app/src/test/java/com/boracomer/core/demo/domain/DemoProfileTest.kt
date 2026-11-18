package com.boracomer.core.demo.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DemoProfileTest {

    @Test
    fun fromStorageKey_mapsKnownKeys() {
        assertThat(DemoProfile.fromStorageKey("customer")).isEqualTo(DemoProfile.CUSTOMER)
        assertThat(DemoProfile.fromStorageKey("restaurant")).isEqualTo(DemoProfile.RESTAURANT)
        assertThat(DemoProfile.fromStorageKey("courier")).isEqualTo(DemoProfile.COURIER)
        assertThat(DemoProfile.fromStorageKey("operations")).isEqualTo(DemoProfile.OPERATIONS)
    }

    @Test
    fun fromStorageKey_returnsNullForUnknownOrMissingKeys() {
        assertThat(DemoProfile.fromStorageKey(null)).isNull()
        assertThat(DemoProfile.fromStorageKey("")).isNull()
        assertThat(DemoProfile.fromStorageKey("admin")).isNull()
    }

    @Test
    fun storageKeys_areStableForDemoPersistence() {
        assertThat(DemoProfile.CUSTOMER.storageKey).isEqualTo("customer")
        assertThat(DemoProfile.RESTAURANT.storageKey).isEqualTo("restaurant")
        assertThat(DemoProfile.COURIER.storageKey).isEqualTo("courier")
        assertThat(DemoProfile.OPERATIONS.storageKey).isEqualTo("operations")
    }
}
