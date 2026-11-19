package com.boracomer.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.boracomer.core.demo.DemoApiConfig
import com.boracomer.core.demo.DemoResetInteractor
import com.boracomer.core.demo.data.DemoSessionRepositoryImpl
import com.boracomer.core.demo.domain.DemoResetGateway
import com.boracomer.core.demo.domain.DemoSessionRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DemoSessionBindingsModule {
    @Binds
    @Singleton
    abstract fun bindDemoSessionRepository(
        impl: DemoSessionRepositoryImpl,
    ): DemoSessionRepository

    @Binds
    @Singleton
    abstract fun bindDemoResetGateway(
        impl: DemoResetInteractor,
    ): DemoResetGateway
}

@Module
@InstallIn(SingletonComponent::class)
object DemoSessionProvidesModule {
    @Provides
    @Singleton
    fun provideDemoSessionDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile(DEMO_SESSION_DATA_STORE) },
        )

    @Provides
    @Singleton
    fun provideDemoApiConfig(): DemoApiConfig = DemoApiConfig.Phase1Offline

    private const val DEMO_SESSION_DATA_STORE = "demo_session"
}
