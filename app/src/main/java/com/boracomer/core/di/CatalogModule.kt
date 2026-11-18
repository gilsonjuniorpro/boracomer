package com.boracomer.core.di

import com.boracomer.core.catalog.data.CatalogDataSource
import com.boracomer.core.catalog.data.CatalogRepositoryImpl
import com.boracomer.core.catalog.data.InMemoryFavoriteRestaurantsRepository
import com.boracomer.core.catalog.data.mock.MockCatalogApi
import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.FavoriteRestaurantsRepository
import com.boracomer.core.demo.DemoClock
import com.boracomer.core.demo.SystemDemoClock
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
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
        impl: InMemoryFavoriteRestaurantsRepository,
    ): FavoriteRestaurantsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DemoRuntimeModule {
    @Provides
    @Singleton
    fun provideDemoClock(): DemoClock = SystemDemoClock()
}
