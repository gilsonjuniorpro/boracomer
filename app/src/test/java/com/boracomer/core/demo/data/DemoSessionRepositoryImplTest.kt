package com.boracomer.core.demo.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.boracomer.core.demo.domain.DemoProfile
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DemoSessionRepositoryImplTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun selectProfile_persistsAndExposesActiveProfile() = runTest {
        val repository = createRepository()

        assertThat(repository.activeProfile.first()).isNull()

        repository.selectProfile(DemoProfile.RESTAURANT)

        assertThat(repository.activeProfile.first()).isEqualTo(DemoProfile.RESTAURANT)
    }

    @Test
    fun clearProfile_removesPersistedSelection() = runTest {
        val repository = createRepository()
        repository.selectProfile(DemoProfile.COURIER)

        repository.clearProfile()

        assertThat(repository.activeProfile.first()).isNull()
    }

    @Test
    fun selectProfile_replacesPreviousSelection() = runTest {
        val repository = createRepository()
        repository.selectProfile(DemoProfile.CUSTOMER)
        repository.selectProfile(DemoProfile.OPERATIONS)

        assertThat(repository.activeProfile.first()).isEqualTo(DemoProfile.OPERATIONS)
    }

    private fun TestScope.createRepository(): DemoSessionRepositoryImpl {
        val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = {
                temporaryFolder.newFile("demo_session_${System.nanoTime()}.preferences_pb")
            },
        )
        return DemoSessionRepositoryImpl(
            dataSource = DemoSessionPreferencesDataSource(dataStore),
        )
    }
}
