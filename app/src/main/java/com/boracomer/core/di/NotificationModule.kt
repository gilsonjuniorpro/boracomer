package com.boracomer.core.di

import com.boracomer.core.notification.data.InMemoryDemoNotificationRepository
import com.boracomer.core.notification.domain.DemoNotificationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationBindingsModule {
    @Binds
    @Singleton
    abstract fun bindDemoNotificationRepository(
        impl: InMemoryDemoNotificationRepository,
    ): DemoNotificationRepository
}
