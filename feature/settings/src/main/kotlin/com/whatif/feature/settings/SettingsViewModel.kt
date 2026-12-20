package com.whatif.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whatif.core.model.AppSettings
import com.whatif.core.model.ThemeMode
import com.whatif.domain.usecase.settings.ObserveAppSettingsUseCase
import com.whatif.domain.usecase.settings.UpdateAppSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val showResetDialog: Boolean = false,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeAppSettings: ObserveAppSettingsUseCase,
    private val updateAppSettings: UpdateAppSettingsUseCase,
) : ViewModel() {

    private val showResetDialog = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        observeAppSettings(),
        showResetDialog,
    ) { settings, dialogOpen ->
        SettingsUiState(settings = settings, showResetDialog = dialogOpen)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun onThemeModeSelected(mode: ThemeMode) {
        viewModelScope.launch { updateAppSettings.setThemeMode(mode) }
    }

    fun onDynamicColorToggled(enabled: Boolean) {
        viewModelScope.launch { updateAppSettings.setUseDynamicColor(enabled) }
    }

    fun onReduceMotionToggled(enabled: Boolean) {
        viewModelScope.launch { updateAppSettings.setReduceMotion(enabled) }
    }

    fun onAlwaysShowDataTableToggled(enabled: Boolean) {
        viewModelScope.launch { updateAppSettings.setAlwaysShowDataTableToggle(enabled) }
    }

    fun onDefaultMonteCarloRunsSelected(runs: Int) {
        viewModelScope.launch { updateAppSettings.setDefaultMonteCarloRuns(runs) }
    }

    fun onDefaultPlaybackSpeedSelected(multiplier: Int) {
        viewModelScope.launch { updateAppSettings.setDefaultPlaybackSpeedMultiplier(multiplier) }
    }

    fun onResetRequested() {
        showResetDialog.value = true
    }

    fun onResetDismissed() {
        showResetDialog.value = false
    }

    fun onResetConfirmed() {
        showResetDialog.value = false
        viewModelScope.launch { updateAppSettings.resetDefaults() }
    }
}

