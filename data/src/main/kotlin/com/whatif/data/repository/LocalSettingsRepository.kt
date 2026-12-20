package com.whatif.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.whatif.core.common.dispatchers.IoDispatcher
import com.whatif.core.model.AppSettings
import com.whatif.core.model.ThemeMode
import com.whatif.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalSettingsRepository @Inject constructor(
    @ApplicationContext context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : SettingsRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    override val settings: Flow<AppSettings> = _settings.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) = update {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        it.copy(themeMode = mode)
    }

    override suspend fun setUseDynamicColor(enabled: Boolean) = update {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
        it.copy(useDynamicColor = enabled)
    }

    override suspend fun setReduceMotion(enabled: Boolean) = update {
        prefs.edit().putBoolean(KEY_REDUCE_MOTION, enabled).apply()
        it.copy(reduceMotion = enabled)
    }

    override suspend fun setAlwaysShowDataTableToggle(enabled: Boolean) = update {
        prefs.edit().putBoolean(KEY_DATA_TABLE, enabled).apply()
        it.copy(alwaysShowDataTableToggle = enabled)
    }

    override suspend fun setDefaultMonteCarloRuns(runs: Int) = update {
        val valid = runs.coerceIn(10, 500)
        prefs.edit().putInt(KEY_MC_RUNS, valid).apply()
        it.copy(defaultMonteCarloRuns = valid)
    }

    override suspend fun setDefaultPlaybackSpeedMultiplier(multiplier: Int) = update {
        prefs.edit().putInt(KEY_PLAYBACK_SPEED, multiplier).apply()
        it.copy(defaultPlaybackSpeedMultiplier = multiplier)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) = update {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, completed).apply()
        it.copy(onboardingCompleted = completed)
    }

    override suspend fun resetDefaults() = update { current ->
        val keepOnboarding = current.onboardingCompleted
        prefs.edit().clear().putBoolean(KEY_ONBOARDING_DONE, keepOnboarding).apply()
        AppSettings(onboardingCompleted = keepOnboarding)
    }

    private suspend fun update(block: (AppSettings) -> AppSettings) {
        withContext(ioDispatcher) {
            _settings.value = block(_settings.value)
        }
    }

    private fun readSettings(): AppSettings {
        val themeName = prefs.getString(KEY_THEME_MODE, ThemeMode.LAB_DARK.name)
        val themeMode = runCatching { ThemeMode.valueOf(themeName ?: ThemeMode.LAB_DARK.name) }
            .getOrDefault(ThemeMode.LAB_DARK)
        return AppSettings(
            themeMode = themeMode,
            useDynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, false),
            reduceMotion = prefs.getBoolean(KEY_REDUCE_MOTION, false),
            alwaysShowDataTableToggle = prefs.getBoolean(KEY_DATA_TABLE, false),
            defaultMonteCarloRuns = prefs.getInt(KEY_MC_RUNS, 200).coerceIn(10, 500),
            defaultPlaybackSpeedMultiplier = prefs.getInt(KEY_PLAYBACK_SPEED, 1),
            onboardingCompleted = prefs.getBoolean(KEY_ONBOARDING_DONE, false),
        )
    }

    companion object {
        private const val PREFS_NAME = "whatif_lab_settings"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DYNAMIC_COLOR = "use_dynamic_color"
        private const val KEY_REDUCE_MOTION = "reduce_motion"
        private const val KEY_DATA_TABLE = "always_show_data_table"
        private const val KEY_MC_RUNS = "default_mc_runs"
        private const val KEY_PLAYBACK_SPEED = "default_playback_speed"
        private const val KEY_ONBOARDING_DONE = "onboarding_completed"
    }
}

