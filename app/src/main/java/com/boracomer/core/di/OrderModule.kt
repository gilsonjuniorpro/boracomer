package com.boracomer.core.di

import com.boracomer.core.order.data.InMemoryOrderRepository
import com.boracomer.core.order.domain.OrderRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class OrderBindingsModule {
    @Binds
    @Singleton
    abstract fun bindOrderRepository(impl: InMemoryOrderRepository): OrderRepository
}
