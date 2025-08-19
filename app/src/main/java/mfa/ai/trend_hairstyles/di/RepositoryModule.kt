package mfa.ai.trend_hairstyles.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import mfa.ai.trend_hairstyles.data.DataStorePreferenceSource
import mfa.ai.trend_hairstyles.data.DataStorePreferenceRepository
import mfa.ai.trend_hairstyles.data.TraditionalRepository
import mfa.ai.trend_hairstyles.data.TraditionalRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Singleton
    @Binds
    abstract fun bindTraditionalRepository(
        traditionalRepositoryImpl: TraditionalRepositoryImpl
    ): TraditionalRepository

    @Singleton
    @Binds
    abstract fun bindDataStoreRepository(
        dataStoreRepository: DataStorePreferenceSource
    ): DataStorePreferenceRepository

}