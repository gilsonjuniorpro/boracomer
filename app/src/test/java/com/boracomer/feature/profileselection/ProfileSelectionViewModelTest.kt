package com.boracomer.feature.profileselection

import com.boracomer.core.demo.domain.DemoProfile
import com.boracomer.core.demo.domain.DemoResetGateway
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
        val viewModel = ProfileSelectionViewModel(repository, RecordingDemoReset())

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
        val viewModel = ProfileSelectionViewModel(repository, RecordingDemoReset())
        advanceUntilIdle()

        viewModel.onProfileSelected(DemoProfile.RESTAURANT)
        advanceUntilIdle()

        assertThat(repository.activeProfile.value).isEqualTo(DemoProfile.RESTAURANT)
        assertThat(viewModel.uiState.value.selectedProfile).isEqualTo(DemoProfile.RESTAURANT)
    }

    @Test
    fun onResetDemo_clearsSessionAndShowsMessage() = runTest(dispatcher) {
        val repository = FakeDemoSessionRepository(initialProfile = DemoProfile.CUSTOMER)
        val reset = RecordingDemoReset()
        val viewModel = ProfileSelectionViewModel(repository, reset)
        advanceUntilIdle()

        viewModel.onResetDemo()
        advanceUntilIdle()

        assertThat(reset.resetCount).isEqualTo(1)
        assertThat(viewModel.uiState.value.selectedProfile).isNull()
        assertThat(viewModel.uiState.value.resetMessageVisible).isTrue()
        assertThat(viewModel.uiState.value.isResetting).isFalse()
    }

    private class RecordingDemoReset : DemoResetGateway {
        var resetCount: Int = 0
        override suspend fun reset() {
            resetCount += 1
        }
    }
}
