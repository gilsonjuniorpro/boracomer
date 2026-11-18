package com.boracomer.core.di

import com.boracomer.core.restaurant.data.InMemoryRestaurantStoreRepository
import com.boracomer.core.restaurant.domain.RestaurantStoreRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RestaurantBindingsModule {
    @Binds
    @Singleton
    abstract fun bindRestaurantStoreRepository(
        impl: InMemoryRestaurantStoreRepository,
    ): RestaurantStoreRepository
}
