package com.boracomer.core.courier.data

import com.boracomer.core.courier.domain.CourierAvailabilityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryCourierAvailabilityRepository @Inject constructor() : CourierAvailabilityRepository {
    private val onlineState = MutableStateFlow(false)

    override val isOnline: Flow<Boolean> = onlineState.asStateFlow()

    override suspend fun setOnline(online: Boolean) {
        onlineState.value = online
    }
}
