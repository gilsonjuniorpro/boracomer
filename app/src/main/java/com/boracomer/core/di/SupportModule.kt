package com.boracomer.core.di

import com.boracomer.core.support.data.InMemorySupportRepository
import com.boracomer.core.support.domain.SupportRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SupportBindingsModule {
    @Binds
    @Singleton
    abstract fun bindSupportRepository(impl: InMemorySupportRepository): SupportRepository
}
