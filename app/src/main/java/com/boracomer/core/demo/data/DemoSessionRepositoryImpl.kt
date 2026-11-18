package com.boracomer.core.demo.data

import com.boracomer.core.demo.domain.DemoProfile
import com.boracomer.core.demo.domain.DemoSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoSessionRepositoryImpl @Inject constructor(
    private val dataSource: DemoSessionPreferencesDataSource,
) : DemoSessionRepository {
    override val activeProfile: Flow<DemoProfile?> =
        dataSource.activeProfileKey.map(DemoProfile::fromStorageKey)

    override suspend fun selectProfile(profile: DemoProfile) {
        dataSource.setActiveProfileKey(profile.storageKey)
    }

    override suspend fun clearProfile() {
        dataSource.clearActiveProfileKey()
    }
}
