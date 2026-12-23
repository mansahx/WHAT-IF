package com.whatif.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whatif.core.model.ScenarioMode
import com.whatif.core.model.ScenarioSummary
import com.whatif.core.model.ScenarioTemplateOverview
import com.whatif.core.model.TemplateDifficulty
import com.whatif.domain.usecase.scenario.CloneTemplateUseCase
import com.whatif.domain.usecase.scenario.DeleteScenarioUseCase
import com.whatif.domain.usecase.scenario.DuplicateScenarioUseCase
import com.whatif.domain.usecase.scenario.ObserveScenarioSummariesUseCase
import com.whatif.domain.usecase.scenario.ScenarioActionResult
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
    val scenarios: List<ScenarioSummary> = emptyList(),
    val totalScenarioCount: Int = 0,
    val totalTemplateCount: Int = 0,
    val pendingDelete: ScenarioSummary? = null,
)

data class ExploreUiState(
    val searchQuery: String = "",
    val selectedMode: ScenarioMode? = null,
    val selectedDifficulty: TemplateDifficulty? = null,
    val localScenarios: List<ScenarioSummary> = emptyList(),
    val templates: List<ScenarioTemplateOverview> = emptyList(),
    val inspectedTemplate: ScenarioTemplateOverview? = null,
    val isCloning: Boolean = false,
)

data class TemplatesUiState(
    val selectedMode: ScenarioMode? = null,
    val templates: List<ScenarioTemplateOverview> = emptyList(),
    val inspectedTemplate: ScenarioTemplateOverview? = null,
    val isCloning: Boolean = false,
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
    observeScenarioSummaries: ObserveScenarioSummariesUseCase,
    observeTemplates: ObserveTemplateOverviewsUseCase,
    private val duplicateScenario: DuplicateScenarioUseCase,
    private val deleteScenario: DeleteScenarioUseCase,
) : ViewModel() {

    private val modeFilter = MutableStateFlow<ScenarioMode?>(null)
    private val pendingDelete = MutableStateFlow<ScenarioSummary?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        observeScenarioSummaries(includeArchived = false),
        observeTemplates(),
        modeFilter,
        pendingDelete,
    ) { scenarios, templates, filter, deleteCandidate ->
        val filtered = if (filter == null) scenarios else scenarios.filter { it.scenario.mode == filter }
        HomeUiState(
            selectedModeFilter = filter,
            scenarios = filtered,
            totalScenarioCount = scenarios.size,
            totalTemplateCount = templates.size,
            pendingDelete = deleteCandidate,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun onModeFilterSelected(mode: ScenarioMode?) {
        modeFilter.value = mode
    }

    fun onDuplicateScenario(scenarioId: String) {
        viewModelScope.launch { duplicateScenario(scenarioId) }
    }

    fun onRequestDelete(summary: ScenarioSummary) {
        pendingDelete.value = summary
    }

    fun onDismissDelete() {
        pendingDelete.value = null
    }

    fun onConfirmDelete() {
        val target = pendingDelete.value ?: return
        pendingDelete.value = null
        viewModelScope.launch { deleteScenario(target.scenario.id) }
    }
}

@HiltViewModel
class ExploreViewModel @Inject constructor(
    observeScenarioSummaries: ObserveScenarioSummariesUseCase,
    observeTemplates: ObserveTemplateOverviewsUseCase,
    private val cloneTemplate: CloneTemplateUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val modeFilter = MutableStateFlow<ScenarioMode?>(null)
    private val difficultyFilter = MutableStateFlow<TemplateDifficulty?>(null)
    private val inspected = MutableStateFlow<ScenarioTemplateOverview?>(null)
    private val isCloning = MutableStateFlow(false)

    val uiState: StateFlow<ExploreUiState> = combine(
        observeScenarioSummaries(includeArchived = false),
        observeTemplates(),
        combine(query, modeFilter, difficultyFilter, inspected, isCloning) { q, m, d, i, c ->
            FilterParams(q, m, d, i, c)
        },
    ) { localList, templates, params ->
        val trimmed = params.query.trim()
        val matchingLocal = localList.filter { item ->
            val modeOk = params.mode == null || item.scenario.mode == params.mode
            val queryOk = trimmed.isEmpty() ||
                item.scenario.title.contains(trimmed, ignoreCase = true) ||
                item.scenario.description.contains(trimmed, ignoreCase = true) ||
                item.scenario.tags.any { it.contains(trimmed, ignoreCase = true) }
            modeOk && queryOk && params.difficulty == null
        }
        val matchingTemplates = templates.filter { tpl ->
            val modeOk = params.mode == null || tpl.mode == params.mode
            val diffOk = params.difficulty == null || tpl.difficulty == params.difficulty
            val queryOk = trimmed.isEmpty() ||
                tpl.title.contains(trimmed, ignoreCase = true) ||
                tpl.premise.contains(trimmed, ignoreCase = true) ||
                tpl.sampleVariables.any { it.contains(trimmed, ignoreCase = true) }
            modeOk && diffOk && queryOk
        }
        ExploreUiState(
            searchQuery = params.query,
            selectedMode = params.mode,
            selectedDifficulty = params.difficulty,
            localScenarios = matchingLocal,
            templates = matchingTemplates,
            inspectedTemplate = params.inspected,
            isCloning = params.isCloning,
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

    fun onCloneInspectedTemplate(onCloned: (String) -> Unit) {
        val target = inspected.value ?: return
        viewModelScope.launch {
            isCloning.value = true
            val res = cloneTemplate(target.id)
            isCloning.value = false
            inspected.value = null
            if (res is ScenarioActionResult.Success) {
                onCloned(res.value.id)
            }
        }
    }

    fun onResetFilters() {
        query.value = ""
        modeFilter.value = null
        difficultyFilter.value = null
    }

    private data class FilterParams(
        val query: String,
        val mode: ScenarioMode?,
        val difficulty: TemplateDifficulty?,
        val inspected: ScenarioTemplateOverview?,
        val isCloning: Boolean,
    )
}

@HiltViewModel
class TemplatesViewModel @Inject constructor(
    observeTemplates: ObserveTemplateOverviewsUseCase,
    private val cloneTemplate: CloneTemplateUseCase,
) : ViewModel() {

    private val modeFilter = MutableStateFlow<ScenarioMode?>(null)
    private val inspected = MutableStateFlow<ScenarioTemplateOverview?>(null)
    private val isCloning = MutableStateFlow(false)

    val uiState: StateFlow<TemplatesUiState> = combine(
        observeTemplates(),
        modeFilter,
        inspected,
        isCloning,
    ) { templates, mode, selected, cloning ->
        val filtered = if (mode == null) templates else templates.filter { it.mode == mode }
        TemplatesUiState(
            selectedMode = mode,
            templates = filtered,
            inspectedTemplate = selected,
            isCloning = cloning,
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

    fun onCloneInspectedTemplate(onCloned: (String) -> Unit) {
        val target = inspected.value ?: return
        viewModelScope.launch {
            isCloning.value = true
            val res = cloneTemplate(target.id)
            isCloning.value = false
            inspected.value = null
            if (res is ScenarioActionResult.Success) {
                onCloned(res.value.id)
            }
        }
    }
}
