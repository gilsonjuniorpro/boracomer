package com.boracomer.core.demo.domain

import kotlinx.coroutines.flow.Flow

/**
 * Persists the active demo profile so the app can restore the last experience
 * after process death without requiring network or credentials.
 */
interface DemoSessionRepository {
    val activeProfile: Flow<DemoProfile?>

    suspend fun selectProfile(profile: DemoProfile)

    suspend fun clearProfile()
}
