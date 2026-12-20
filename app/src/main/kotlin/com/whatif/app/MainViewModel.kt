package com.whatif.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whatif.core.model.AppSettings
import com.whatif.domain.usecase.settings.ObserveAppSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MainUiState(
    val settings: AppSettings = AppSettings(),
    val isReady: Boolean = false,
)

@HiltViewModel
class MainViewModel @Inject constructor(
    observeAppSettings: ObserveAppSettingsUseCase,
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = observeAppSettings()
        .map { MainUiState(settings = it, isReady = true) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState(),
        )
}

