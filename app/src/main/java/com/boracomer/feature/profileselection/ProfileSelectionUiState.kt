package com.boracomer.feature.profileselection

import com.boracomer.core.demo.domain.DemoProfile

data class ProfileSelectionUiState(
    val isLoading: Boolean = true,
    val selectedProfile: DemoProfile? = null,
    val availableProfiles: List<DemoProfile> = DemoProfile.entries,
)
