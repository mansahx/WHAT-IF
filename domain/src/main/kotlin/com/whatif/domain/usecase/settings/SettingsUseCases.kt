package com.whatif.domain.usecase.settings

import com.whatif.core.model.AppSettings
import com.whatif.core.model.ScenarioTemplateOverview
import com.whatif.core.model.ThemeMode
import com.whatif.domain.repository.SettingsRepository
import com.whatif.domain.repository.TemplateCatalogRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAppSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<AppSettings> = settingsRepository.settings
}

class UpdateAppSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend fun setThemeMode(mode: ThemeMode) = settingsRepository.setThemeMode(mode)
    suspend fun setUseDynamicColor(enabled: Boolean) = settingsRepository.setUseDynamicColor(enabled)
    suspend fun setReduceMotion(enabled: Boolean) = settingsRepository.setReduceMotion(enabled)
    suspend fun setAlwaysShowDataTableToggle(enabled: Boolean) =
        settingsRepository.setAlwaysShowDataTableToggle(enabled)

    suspend fun setDefaultMonteCarloRuns(runs: Int) {
        val clamped = runs.coerceIn(10, 500)
        settingsRepository.setDefaultMonteCarloRuns(clamped)
    }

    suspend fun setDefaultPlaybackSpeedMultiplier(multiplier: Int) {
        val valid = when (multiplier) {
            1, 2, 5 -> multiplier
            else -> 1
        }
        settingsRepository.setDefaultPlaybackSpeedMultiplier(valid)
    }

    suspend fun completeOnboarding() = settingsRepository.setOnboardingCompleted(true)
    suspend fun resetDefaults() = settingsRepository.resetDefaults()
}

class ObserveTemplateOverviewsUseCase @Inject constructor(
    private val templateCatalogRepository: TemplateCatalogRepository,
) {
    operator fun invoke(): Flow<List<ScenarioTemplateOverview>> =
        templateCatalogRepository.observeTemplateOverviews()
}

