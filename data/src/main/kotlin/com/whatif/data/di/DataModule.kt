package com.whatif.data.di

import com.whatif.data.repository.LocalSettingsRepository
import com.whatif.data.repository.OfflineTemplateCatalogRepository
import com.whatif.domain.repository.SettingsRepository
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
}

