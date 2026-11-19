package com.boracomer.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.boracomer.core.cart.data.CartPreferencesDataSource
import com.boracomer.core.cart.data.CartSnapshotStore
import com.boracomer.core.cart.data.InMemoryCartRepository
import com.boracomer.core.cart.domain.CartRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CartBindingsModule {
    @Binds
    @Singleton
    abstract fun bindCartRepository(impl: InMemoryCartRepository): CartRepository

    @Binds
    @Singleton
    abstract fun bindCartSnapshotStore(impl: CartPreferencesDataSource): CartSnapshotStore
}

@Module
@InstallIn(SingletonComponent::class)
object CartProvidesModule {
    @Provides
    @Singleton
    @Named(CartPreferencesDataSource.CART_DATA_STORE)
    fun provideCartDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = {
                context.preferencesDataStoreFile(CartPreferencesDataSource.CART_DATA_STORE)
            },
        )
}
