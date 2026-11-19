package com.boracomer.core.catalog.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class FavoriteRestaurantsPreferencesDataSource @Inject constructor(
    @param:Named(FAVORITES_DATA_STORE) private val dataStore: DataStore<Preferences>,
    private val json: Json,
) {
    val favoriteIds: Flow<Set<String>> = dataStore.data.map { preferences ->
        val raw = preferences[Keys.FAVORITE_IDS] ?: return@map emptySet()
        runCatching {
            json.decodeFromString<List<String>>(raw).toSet()
        }.getOrElse { emptySet() }
    }

    suspend fun setFavoriteIds(ids: Set<String>) {
        dataStore.edit { preferences ->
            preferences[Keys.FAVORITE_IDS] = json.encodeToString(ids.toList().sorted())
        }
    }

    private object Keys {
        val FAVORITE_IDS = stringPreferencesKey("favorite_restaurant_ids_json")
    }

    companion object {
        const val FAVORITES_DATA_STORE = "favorite_restaurants"
    }
}
