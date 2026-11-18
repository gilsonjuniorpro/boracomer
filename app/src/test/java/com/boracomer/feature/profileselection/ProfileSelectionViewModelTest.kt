package com.boracomer.feature.profileselection

import com.boracomer.core.demo.domain.DemoProfile
import com.boracomer.core.demo.fakes.FakeDemoSessionRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileSelectionViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_exposesPersistedProfileWhenPresent() = runTest(dispatcher) {
        val repository = FakeDemoSessionRepository(initialProfile = DemoProfile.CUSTOMER)
        val viewModel = ProfileSelectionViewModel(repository)

        advanceUntilIdle()

        assertThat(viewModel.uiState.value.isLoading).isFalse()
        assertThat(viewModel.uiState.value.selectedProfile).isEqualTo(DemoProfile.CUSTOMER)
        assertThat(viewModel.uiState.value.availableProfiles)
            .containsExactlyElementsIn(DemoProfile.entries)
            .inOrder()
    }

    @Test
    fun onProfileSelected_updatesSessionAndUiState() = runTest(dispatcher) {
        val repository = FakeDemoSessionRepository()
        val viewModel = ProfileSelectionViewModel(repository)
        advanceUntilIdle()

        viewModel.onProfileSelected(DemoProfile.RESTAURANT)
        advanceUntilIdle()

        assertThat(repository.activeProfile.value).isEqualTo(DemoProfile.RESTAURANT)
        assertThat(viewModel.uiState.value.selectedProfile).isEqualTo(DemoProfile.RESTAURANT)
    }
}
