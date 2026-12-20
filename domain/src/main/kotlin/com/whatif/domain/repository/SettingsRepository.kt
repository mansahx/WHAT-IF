package com.whatif.domain.repository

import com.whatif.core.model.AppSettings
import com.whatif.core.model.ScenarioTemplateOverview
import com.whatif.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setUseDynamicColor(enabled: Boolean)
    suspend fun setReduceMotion(enabled: Boolean)
    suspend fun setAlwaysShowDataTableToggle(enabled: Boolean)
    suspend fun setDefaultMonteCarloRuns(runs: Int)
    suspend fun setDefaultPlaybackSpeedMultiplier(multiplier: Int)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun resetDefaults()
}

interface TemplateCatalogRepository {
    fun observeTemplateOverviews(): Flow<List<ScenarioTemplateOverview>>
}

