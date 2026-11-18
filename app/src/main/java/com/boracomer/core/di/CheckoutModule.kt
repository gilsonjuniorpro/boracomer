package com.boracomer.core.di

import com.boracomer.core.checkout.data.CheckoutRepositoryImpl
import com.boracomer.core.checkout.domain.CheckoutRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CheckoutBindingsModule {
    @Binds
    @Singleton
    abstract fun bindCheckoutRepository(impl: CheckoutRepositoryImpl): CheckoutRepository
}
