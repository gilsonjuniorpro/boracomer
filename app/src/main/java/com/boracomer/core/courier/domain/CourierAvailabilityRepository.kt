package com.boracomer.core.courier.domain

import kotlinx.coroutines.flow.Flow

interface CourierAvailabilityRepository {
    val isOnline: Flow<Boolean>

    suspend fun setOnline(online: Boolean)
}
