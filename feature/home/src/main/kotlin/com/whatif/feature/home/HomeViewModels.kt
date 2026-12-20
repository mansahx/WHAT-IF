package com.whatif.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whatif.core.model.ScenarioMode
import com.whatif.core.model.ScenarioTemplateOverview
import com.whatif.core.model.TemplateDifficulty
import com.whatif.domain.usecase.settings.ObserveTemplateOverviewsUseCase
import com.whatif.domain.usecase.settings.UpdateAppSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val selectedModeFilter: ScenarioMode? = null,
    val featuredTemplates: List<ScenarioTemplateOverview> = emptyList(),
    val totalTemplateCount: Int = 0,
)

data class ExploreUiState(
    val searchQuery: String = "",
    val selectedMode: ScenarioMode? = null,
    val selectedDifficulty: TemplateDifficulty? = null,
    val results: List<ScenarioTemplateOverview> = emptyList(),
    val inspectedTemplate: ScenarioTemplateOverview? = null,
)

data class TemplatesUiState(
    val selectedMode: ScenarioMode? = null,
    val templates: List<ScenarioTemplateOverview> = emptyList(),
    val inspectedTemplate: ScenarioTemplateOverview? = null,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val updateAppSettings: UpdateAppSettingsUseCase,
) : ViewModel() {
    fun completeOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            updateAppSettings.completeOnboarding()
            onDone()
        }
    }
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeTemplates: ObserveTemplateOverviewsUseCase,
) : ViewModel() {

    private val modeFilter = MutableStateFlow<ScenarioMode?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        observeTemplates(),
        modeFilter,
    ) { templates, filter ->
        val filtered = if (filter == null) templates else templates.filter { it.mode == filter }
        HomeUiState(
            selectedModeFilter = filter,
            featuredTemplates = filtered.take(4),
            totalTemplateCount = templates.size,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun onModeFilterSelected(mode: ScenarioMode?) {
        modeFilter.value = mode
    }
}

@HiltViewModel
class ExploreViewModel @Inject constructor(
    observeTemplates: ObserveTemplateOverviewsUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val modeFilter = MutableStateFlow<ScenarioMode?>(null)
    private val difficultyFilter = MutableStateFlow<TemplateDifficulty?>(null)
    private val inspected = MutableStateFlow<ScenarioTemplateOverview?>(null)

    val uiState: StateFlow<ExploreUiState> = combine(
        observeTemplates(),
        query,
        modeFilter,
        difficultyFilter,
        inspected,
    ) { templates, q, mode, diff, selected ->
        val trimmed = q.trim()
        val filtered = templates.filter { tpl ->
            val modeOk = mode == null || tpl.mode == mode
            val diffOk = diff == null || tpl.difficulty == diff
            val queryOk = trimmed.isEmpty() ||
                tpl.title.contains(trimmed, ignoreCase = true) ||
                tpl.premise.contains(trimmed, ignoreCase = true) ||
                tpl.sampleVariables.any { it.contains(trimmed, ignoreCase = true) }
            modeOk && diffOk && queryOk
        }
        ExploreUiState(
            searchQuery = q,
            selectedMode = mode,
            selectedDifficulty = diff,
            results = filtered,
            inspectedTemplate = selected,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExploreUiState(),
    )

    fun onQueryChanged(value: String) {
        query.value = value
    }

    fun onModeSelected(mode: ScenarioMode?) {
        modeFilter.value = mode
    }

    fun onDifficultySelected(difficulty: TemplateDifficulty?) {
        difficultyFilter.value = difficulty
    }

    fun onInspectTemplate(template: ScenarioTemplateOverview) {
        inspected.value = template
    }

    fun onDismissTemplateSheet() {
        inspected.value = null
    }

    fun onResetFilters() {
        query.value = ""
        modeFilter.value = null
        difficultyFilter.value = null
    }
}

@HiltViewModel
class TemplatesViewModel @Inject constructor(
    observeTemplates: ObserveTemplateOverviewsUseCase,
) : ViewModel() {

    private val modeFilter = MutableStateFlow<ScenarioMode?>(null)
    private val inspected = MutableStateFlow<ScenarioTemplateOverview?>(null)

    val uiState: StateFlow<TemplatesUiState> = combine(
        observeTemplates(),
        modeFilter,
        inspected,
    ) { templates, mode, selected ->
        val filtered = if (mode == null) templates else templates.filter { it.mode == mode }
        TemplatesUiState(
            selectedMode = mode,
            templates = filtered,
            inspectedTemplate = selected,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TemplatesUiState(),
    )

    fun onModeSelected(mode: ScenarioMode?) {
        modeFilter.value = mode
    }

    fun onInspectTemplate(template: ScenarioTemplateOverview) {
        inspected.value = template
    }

    fun onDismissTemplateSheet() {
        inspected.value = null
    }
}

