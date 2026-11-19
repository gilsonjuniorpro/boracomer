package com.boracomer.core.catalog.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.boracomer.core.catalog.domain.RestaurantId
import com.google.common.truth.Truth.assertThat
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreFavoriteRestaurantsRepositoryTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun toggleFavorite_persistsAndCanBeCleared() = runTest {
        val file = File(temporaryFolder.root, "favorites.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { file },
        )
        val preferences = FavoriteRestaurantsPreferencesDataSource(
            dataStore = dataStore,
            json = Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            },
        )
        val repository = DataStoreFavoriteRestaurantsRepository(preferences)
        val id = RestaurantId("rst_boteco_do_centro")

        assertThat(repository.favoriteIds.first()).isEmpty()
        repository.toggleFavorite(id)
        assertThat(repository.favoriteIds.first()).containsExactly(id)
        repository.toggleFavorite(id)
        assertThat(repository.favoriteIds.first()).isEmpty()
    }
}
