package com.boracomer.core.di

import com.boracomer.core.courier.data.InMemoryCourierAvailabilityRepository
import com.boracomer.core.courier.domain.CourierAvailabilityRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CourierBindingsModule {
    @Binds
    @Singleton
    abstract fun bindCourierAvailabilityRepository(
        impl: InMemoryCourierAvailabilityRepository,
    ): CourierAvailabilityRepository
}
