package com.whatif.data.di

import com.whatif.data.repository.CuratedTemplateBundleProvider
import com.whatif.data.repository.LocalSettingsRepository
import com.whatif.data.repository.OfflineTemplateCatalogRepository
import com.whatif.data.repository.RoomScenarioRepository
import com.whatif.domain.repository.ScenarioRepository
import com.whatif.domain.repository.SettingsRepository
import com.whatif.domain.repository.TemplateBundleProvider
import com.whatif.domain.repository.TemplateCatalogRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: LocalSettingsRepository): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindTemplateCatalogRepository(
        impl: OfflineTemplateCatalogRepository,
    ): TemplateCatalogRepository

    @Binds
    @Singleton
    abstract fun bindScenarioRepository(
        impl: RoomScenarioRepository,
    ): ScenarioRepository

    @Binds
    @Singleton
    abstract fun bindTemplateBundleProvider(
        impl: CuratedTemplateBundleProvider,
    ): TemplateBundleProvider
}
