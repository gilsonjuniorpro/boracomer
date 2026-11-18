package com.boracomer.core.demo.fakes

import com.boracomer.core.demo.domain.DemoProfile
import com.boracomer.core.demo.domain.DemoSessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeDemoSessionRepository(
    initialProfile: DemoProfile? = null,
) : DemoSessionRepository {
    private val profile = MutableStateFlow(initialProfile)

    override val activeProfile = profile.asStateFlow()

    override suspend fun selectProfile(profile: DemoProfile) {
        this.profile.value = profile
    }

    override suspend fun clearProfile() {
        profile.value = null
    }
}
