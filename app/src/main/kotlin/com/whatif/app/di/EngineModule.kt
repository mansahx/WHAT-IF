package com.whatif.app.di

import com.whatif.core.simulation.engine.VariableEngine
import com.whatif.core.simulation.random.RandomizationEngine
import com.whatif.core.simulation.validation.RuleValidator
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

    @Provides
    @Singleton
    fun provideVariableEngine(): VariableEngine = VariableEngine()

    @Provides
    @Singleton
    fun provideRuleValidator(): RuleValidator = RuleValidator()
}
