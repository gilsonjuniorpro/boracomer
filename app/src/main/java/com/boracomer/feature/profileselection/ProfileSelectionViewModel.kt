package com.boracomer.feature.profileselection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.demo.domain.DemoProfile
import com.boracomer.core.demo.domain.DemoSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileSelectionViewModel @Inject constructor(
    private val demoSessionRepository: DemoSessionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileSelectionUiState())
    val uiState: StateFlow<ProfileSelectionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            demoSessionRepository.activeProfile.collect { profile ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        selectedProfile = profile,
                    )
                }
            }
        }
    }

    fun onProfileSelected(profile: DemoProfile) {
        viewModelScope.launch {
            demoSessionRepository.selectProfile(profile)
        }
    }
}
