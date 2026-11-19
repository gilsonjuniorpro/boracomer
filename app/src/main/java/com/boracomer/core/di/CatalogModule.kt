package com.boracomer.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.boracomer.core.catalog.data.CatalogDataSource
import com.boracomer.core.catalog.data.CatalogRepositoryImpl
import com.boracomer.core.catalog.data.DataStoreFavoriteRestaurantsRepository
import com.boracomer.core.catalog.data.FavoriteRestaurantsPreferencesDataSource
import com.boracomer.core.catalog.data.mock.MockCatalogApi
import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.FavoriteRestaurantsRepository
import com.boracomer.core.demo.DemoClock
import com.boracomer.core.demo.SystemDemoClock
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
abstract class CatalogBindingsModule {
    @Binds
    @Singleton
    abstract fun bindCatalogDataSource(impl: MockCatalogApi): CatalogDataSource

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRestaurantsRepository(
        impl: DataStoreFavoriteRestaurantsRepository,
    ): FavoriteRestaurantsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object CatalogProvidesModule {
    @Provides
    @Singleton
    @Named(FavoriteRestaurantsPreferencesDataSource.FAVORITES_DATA_STORE)
    fun provideFavoritesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = {
                context.preferencesDataStoreFile(
                    FavoriteRestaurantsPreferencesDataSource.FAVORITES_DATA_STORE,
                )
            },
        )
}

@Module
@InstallIn(SingletonComponent::class)
object DemoRuntimeModule {
    @Provides
    @Singleton
    fun provideDemoClock(): DemoClock = SystemDemoClock()
}
