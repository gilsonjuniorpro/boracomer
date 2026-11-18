package com.boracomer.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.boracomer.core.address.data.AddressPreferencesDataSource
import com.boracomer.core.address.data.AddressRepositoryImpl
import com.boracomer.core.address.data.InMemoryCoverageFeesRepository
import com.boracomer.core.address.domain.AddressRepository
import com.boracomer.core.address.domain.CoverageFeesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AddressBindingsModule {
    @Binds
    @Singleton
    abstract fun bindAddressRepository(impl: AddressRepositoryImpl): AddressRepository

    @Binds
    @Singleton
    abstract fun bindCoverageFeesRepository(impl: InMemoryCoverageFeesRepository): CoverageFeesRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AddressProvidesModule {
    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @Named(AddressPreferencesDataSource.ADDRESS_DATA_STORE)
    fun provideAddressDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = {
                context.preferencesDataStoreFile(AddressPreferencesDataSource.ADDRESS_DATA_STORE)
            },
        )
}
