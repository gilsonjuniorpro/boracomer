package com.boracomer.core.address.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.boracomer.core.address.domain.AddressId
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress
import com.boracomer.core.demo.DemoNetworkSimulator
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class AddressRepositoryImplTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }

    @Test
    fun savedAddresses_defaultsToDemoSeed() = runTest {
        val repository = createRepository()

        assertThat(repository.savedAddresses.first()).isEqualTo(CoverageSeed.demoAddresses)
    }

    @Test
    fun saveAddress_persistsAndSelectAddress_resolvesSelection() = runTest {
        val repository = createRepository()
        val address = DeliveryAddress(
            id = AddressId("addr_new"),
            label = "Trabalho",
            street = "Av Paulista",
            number = "1000",
            neighborhood = "Bela Vista",
            city = "São Paulo",
            state = "SP",
            postalCode = "01310-100",
            latitude = -23.56,
            longitude = -46.65,
        )

        assertThat(repository.saveAddress(address).getOrThrow()).isEqualTo(address)
        assertThat(repository.savedAddresses.first()).contains(address)

        assertThat(repository.selectAddress(address.id).getOrThrow()).isEqualTo(address)
        assertThat(repository.selectedAddress.first()).isEqualTo(address)
    }

    @Test
    fun saveAddress_updatesExistingId() = runTest {
        val repository = createRepository()
        val original = CoverageSeed.demoAddresses.first()
        val updated = original.copy(label = "Casa atualizada")

        repository.saveAddress(updated).getOrThrow()

        assertThat(repository.savedAddresses.first().first { it.id == original.id }.label)
            .isEqualTo("Casa atualizada")
    }

    @Test
    fun selectAddress_unknownId_fails() = runTest {
        val repository = createRepository()

        val result = repository.selectAddress(AddressId("missing"))

        assertThat(result.isFailure).isTrue()
    }

    @Test
    fun clearSelectedAddress_clearsSelection() = runTest {
        val repository = createRepository()
        val address = CoverageSeed.demoAddresses.first()
        repository.selectAddress(address.id).getOrThrow()

        repository.clearSelectedAddress()

        assertThat(repository.selectedAddress.first()).isNull()
    }

    @Test
    fun checkCoverage_usesSeedAndNetwork() = runTest {
        val repository = createRepository()
        val address = CoverageSeed.demoAddresses.first { it.id.value == "addr_centro_demo" }

        val status = repository.checkCoverage(address).getOrThrow()

        assertThat(status).isInstanceOf(CoverageStatus.InCoverage::class.java)
    }

    @Test
    fun savedAddresses_recoversFromCorruptJson() = runTest {
        val dataStore = createDataStore()
        val json = Json { ignoreUnknownKeys = true }
        dataStore.edit { preferences ->
            preferences[stringPreferencesKey("saved_addresses_json")] = "{not-json"
        }
        val repository = AddressRepositoryImpl(
            dataSource = AddressPreferencesDataSource(dataStore, json),
            networkSimulator = network,
        )

        assertThat(repository.savedAddresses.first()).isEqualTo(CoverageSeed.demoAddresses)
    }

    private fun TestScope.createRepository(): AddressRepositoryImpl {
        val dataStore = createDataStore()
        return AddressRepositoryImpl(
            dataSource = AddressPreferencesDataSource(
                dataStore = dataStore,
                json = Json { ignoreUnknownKeys = true },
            ),
            networkSimulator = network,
        )
    }

    private fun TestScope.createDataStore(): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = {
                temporaryFolder.newFile("address_${System.nanoTime()}.preferences_pb")
            },
        )
}
