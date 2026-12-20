package com.whatif.feature.settings

import com.whatif.core.model.AppSettings
import com.whatif.core.model.ThemeMode
import com.whatif.domain.repository.SettingsRepository
import com.whatif.domain.usecase.settings.ObserveAppSettingsUseCase
import com.whatif.domain.usecase.settings.UpdateAppSettingsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `theme, monte carlo preset, and reset flow update immutable uiState`() = runTest(testDispatcher) {
        val fakeRepo = FakeSettingsRepository()
        val viewModel = SettingsViewModel(
            observeAppSettings = ObserveAppSettingsUseCase(fakeRepo),
            updateAppSettings = UpdateAppSettingsUseCase(fakeRepo),
        )

        val collectorJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onThemeModeSelected(ThemeMode.LAB_LIGHT)
        viewModel.onDefaultMonteCarloRunsSelected(500)
        viewModel.onReduceMotionToggled(true)
        advanceUntilIdle()

        assertEquals(ThemeMode.LAB_LIGHT, viewModel.uiState.value.settings.themeMode)
        assertEquals(500, viewModel.uiState.value.settings.defaultMonteCarloRuns)
        assertTrue(viewModel.uiState.value.settings.reduceMotion)

        viewModel.onResetRequested()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showResetDialog)

        viewModel.onResetConfirmed()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.showResetDialog)
        assertEquals(ThemeMode.LAB_DARK, viewModel.uiState.value.settings.themeMode)
        assertEquals(200, viewModel.uiState.value.settings.defaultMonteCarloRuns)

        collectorJob.cancel()
    }

    private class FakeSettingsRepository : SettingsRepository {
        private val state = MutableStateFlow(AppSettings())
        override val settings: Flow<AppSettings> = state.asStateFlow()

        override suspend fun setThemeMode(mode: ThemeMode) {
            state.value = state.value.copy(themeMode = mode)
        }

        override suspend fun setUseDynamicColor(enabled: Boolean) {
            state.value = state.value.copy(useDynamicColor = enabled)
        }

        override suspend fun setReduceMotion(enabled: Boolean) {
            state.value = state.value.copy(reduceMotion = enabled)
        }

        override suspend fun setAlwaysShowDataTableToggle(enabled: Boolean) {
            state.value = state.value.copy(alwaysShowDataTableToggle = enabled)
        }

        override suspend fun setDefaultMonteCarloRuns(runs: Int) {
            state.value = state.value.copy(defaultMonteCarloRuns = runs)
        }

        override suspend fun setDefaultPlaybackSpeedMultiplier(multiplier: Int) {
            state.value = state.value.copy(defaultPlaybackSpeedMultiplier = multiplier)
        }

        override suspend fun setOnboardingCompleted(completed: Boolean) {
            state.value = state.value.copy(onboardingCompleted = completed)
        }

        override suspend fun resetDefaults() {
            state.value = AppSettings(onboardingCompleted = state.value.onboardingCompleted)
        }
    }
}

