package com.whatif.app.di

import com.whatif.core.simulation.random.RandomizationEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Wires pure-Kotlin :core:simulation components into the Android Hilt graph
 * without introducing any Android or Hilt dependencies into :core:simulation.
 */
@Module
@InstallIn(SingletonComponent::class)
object EngineModule {

    @Provides
    @Singleton
    fun provideRandomizationEngine(): RandomizationEngine = RandomizationEngine()
}

