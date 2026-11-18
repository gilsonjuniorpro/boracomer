package com.boracomer.core.demo.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoSessionPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    val activeProfileKey: Flow<String?> = dataStore.data.map { preferences ->
        preferences[Keys.ACTIVE_PROFILE]
    }

    suspend fun setActiveProfileKey(key: String) {
        dataStore.edit { preferences ->
            preferences[Keys.ACTIVE_PROFILE] = key
        }
    }

    suspend fun clearActiveProfileKey() {
        dataStore.edit { preferences ->
            preferences.remove(Keys.ACTIVE_PROFILE)
        }
    }

    private object Keys {
        val ACTIVE_PROFILE = stringPreferencesKey("demo_active_profile")
    }
}
