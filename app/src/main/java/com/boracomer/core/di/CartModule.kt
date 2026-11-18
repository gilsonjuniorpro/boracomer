package com.boracomer.core.di

import com.boracomer.core.cart.data.InMemoryCartRepository
import com.boracomer.core.cart.domain.CartRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CartBindingsModule {
    @Binds
    @Singleton
    abstract fun bindCartRepository(impl: InMemoryCartRepository): CartRepository
}
