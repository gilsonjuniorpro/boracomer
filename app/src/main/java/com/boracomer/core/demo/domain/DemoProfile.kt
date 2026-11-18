package com.boracomer.core.demo.domain

/**
 * Demo access profiles that share the same in-app mock backend.
 * Each profile unlocks a different operational experience.
 */
enum class DemoProfile(val storageKey: String) {
    CUSTOMER("customer"),
    RESTAURANT("restaurant"),
    COURIER("courier"),
    OPERATIONS("operations");

    companion object {
        fun fromStorageKey(key: String?): DemoProfile? =
            entries.firstOrNull { it.storageKey == key }
    }
}
