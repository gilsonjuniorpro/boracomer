package com.boracomer.core.address.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.boracomer.core.address.domain.DeliveryAddress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class AddressPreferencesDataSource @Inject constructor(
    @param:Named(ADDRESS_DATA_STORE) private val dataStore: DataStore<Preferences>,
    private val json: Json,
) {
    val savedAddresses: Flow<List<DeliveryAddress>> = dataStore.data.map { preferences ->
        val raw = preferences[Keys.SAVED_ADDRESSES] ?: return@map CoverageSeed.demoAddresses
        runCatching {
            json.decodeFromString<List<AddressDto>>(raw).map { it.toDomain() }
        }.getOrElse { CoverageSeed.demoAddresses }
    }

    val selectedAddressId: Flow<String?> = dataStore.data.map { preferences ->
        preferences[Keys.SELECTED_ADDRESS_ID]
    }

    suspend fun setSavedAddresses(addresses: List<DeliveryAddress>) {
        dataStore.edit { preferences ->
            preferences[Keys.SAVED_ADDRESSES] = json.encodeToString(addresses.map { it.toDto() })
        }
    }

    suspend fun setSelectedAddressId(addressId: String?) {
        dataStore.edit { preferences ->
            if (addressId == null) {
                preferences.remove(Keys.SELECTED_ADDRESS_ID)
            } else {
                preferences[Keys.SELECTED_ADDRESS_ID] = addressId
            }
        }
    }

    private object Keys {
        val SAVED_ADDRESSES = stringPreferencesKey("saved_addresses_json")
        val SELECTED_ADDRESS_ID = stringPreferencesKey("selected_address_id")
    }

    companion object {
        const val ADDRESS_DATA_STORE = "address_session"
    }
}

@Serializable
private data class AddressDto(
    val id: String,
    val label: String,
    val street: String,
    val number: String,
    val neighborhood: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val latitude: Double,
    val longitude: Double,
)

private fun DeliveryAddress.toDto() = AddressDto(
    id = id.value,
    label = label,
    street = street,
    number = number,
    neighborhood = neighborhood,
    city = city,
    state = state,
    postalCode = postalCode,
    latitude = latitude,
    longitude = longitude,
)

private fun AddressDto.toDomain() = DeliveryAddress(
    id = com.boracomer.core.address.domain.AddressId(id),
    label = label,
    street = street,
    number = number,
    neighborhood = neighborhood,
    city = city,
    state = state,
    postalCode = postalCode,
    latitude = latitude,
    longitude = longitude,
)
