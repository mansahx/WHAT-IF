package com.whatif.feature.scenario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whatif.core.model.ScenarioMode
import com.whatif.core.model.ScenarioSummary
import com.whatif.domain.repository.CreateScenarioRequest
import com.whatif.domain.repository.UpdateScenarioRequest
import com.whatif.domain.usecase.scenario.CreateScenarioUseCase
import com.whatif.domain.usecase.scenario.DeleteScenarioUseCase
import com.whatif.domain.usecase.scenario.DuplicateScenarioUseCase
import com.whatif.domain.usecase.scenario.ObserveScenarioSummaryUseCase
import com.whatif.domain.usecase.scenario.ScenarioActionResult
import com.whatif.domain.usecase.scenario.UpdateScenarioUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

data class CreateScenarioUiState(
    val mode: ScenarioMode = ScenarioMode.INFINITE_WORLDS,
    val title: String = "",
    val description: String = "",
    val tagsInput: String = "",
    val timeUnitLabel: String = "Years",
    val maxTicksInput: String = "50",
    val seedInput: String = "42",
    val assumptionsNotes: String = "",
    val titleError: String? = null,
    val descriptionError: String? = null,
    val timeUnitError: String? = null,
    val maxTicksError: String? = null,
    val seedError: String? = null,
    val isSubmitting: Boolean = false,
)

@HiltViewModel
class CreateScenarioViewModel @Inject constructor(
    private val createScenario: CreateScenarioUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateScenarioUiState())
    val uiState: StateFlow<CreateScenarioUiState> = _uiState.asStateFlow()

    fun onModeSelected(mode: ScenarioMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun onTitleChanged(value: String) {
        _uiState.update { it.copy(title = value, titleError = null) }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(description = value, descriptionError = null) }
    }

    fun onTagsChanged(value: String) {
        _uiState.update { it.copy(tagsInput = value) }
    }

    fun onTimeUnitSelected(unit: String) {
        _uiState.update { it.copy(timeUnitLabel = unit, timeUnitError = null) }
    }

    fun onMaxTicksChanged(value: String) {
        _uiState.update { it.copy(maxTicksInput = value, maxTicksError = null) }
    }

    fun onSeedChanged(value: String) {
        _uiState.update { it.copy(seedInput = value, seedError = null) }
    }

    fun onRerollSeed() {
        val nextSeed = Random.nextLong(1L, 999_999_999L)
        _uiState.update { it.copy(seedInput = nextSeed.toString(), seedError = null) }
    }

    fun onAssumptionsNotesChanged(value: String) {
        _uiState.update { it.copy(assumptionsNotes = value) }
    }

    fun submit(onCreated: (String) -> Unit) {
        val current = _uiState.value
        val parsedTicks = current.maxTicksInput.trim().toIntOrNull()
        val parsedSeed = current.seedInput.trim().toLongOrNull()

        if (parsedTicks == null || parsedSeed == null) {
            _uiState.update {
                it.copy(
                    maxTicksError = if (parsedTicks == null) "Enter a valid whole number (1–1000)." else null,
                    seedError = if (parsedSeed == null) "Enter a valid 64-bit integer seed." else null,
                )
            }
            return
        }

        val parsedTags = current.tagsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = createScenario(
                CreateScenarioRequest(
                    title = current.title,
                    description = current.description,
                    mode = current.mode,
                    tags = parsedTags,
                    timeUnitLabel = current.timeUnitLabel,
                    maxTicks = parsedTicks,
                    defaultSeed = parsedSeed,
                    assumptionsNotes = current.assumptionsNotes,
                ),
            )
            when (result) {
                is ScenarioActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onCreated(result.value.id)
                }

                is ScenarioActionResult.ValidationError -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            titleError = result.titleError,
                            descriptionError = result.descriptionError,
                            timeUnitError = result.timeUnitError,
                            maxTicksError = result.maxTicksError,
                        )
                    }
                }
            }
        }
    }
}

data class ScenarioConfigUiState(
    val isLoading: Boolean = true,
    val notFound: Boolean = false,
    val summary: ScenarioSummary? = null,
    val title: String = "",
    val description: String = "",
    val tagsInput: String = "",
    val timeUnitLabel: String = "Years",
    val maxTicksInput: String = "50",
    val seedInput: String = "42",
    val assumptionsNotes: String = "",
    val titleError: String? = null,
    val descriptionError: String? = null,
    val timeUnitError: String? = null,
    val maxTicksError: String? = null,
    val seedError: String? = null,
    val hasUnsavedChanges: Boolean = false,
    val statusMessage: String? = null,
    val showDeleteDialog: Boolean = false,
)

@HiltViewModel
class ScenarioConfigViewModel @Inject constructor(
    private val observeScenarioSummary: ObserveScenarioSummaryUseCase,
    private val updateScenario: UpdateScenarioUseCase,
    private val duplicateScenario: DuplicateScenarioUseCase,
    private val deleteScenario: DeleteScenarioUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScenarioConfigUiState())
    val uiState: StateFlow<ScenarioConfigUiState> = _uiState.asStateFlow()

    private var boundScenarioId: String? = null
    private var initialHydrated = false

    fun load(scenarioId: String) {
        if (boundScenarioId == scenarioId) return
        boundScenarioId = scenarioId
        initialHydrated = false

        viewModelScope.launch {
            observeScenarioSummary(scenarioId).collect { summary ->
                if (summary == null) {
                    _uiState.update { it.copy(isLoading = false, notFound = true, summary = null) }
                } else {
                    val s = summary.scenario
                    _uiState.update { current ->
                        if (!initialHydrated) {
                            initialHydrated = true
                            current.copy(
                                isLoading = false,
                                notFound = false,
                                summary = summary,
                                title = s.title,
                                description = s.description,
                                tagsInput = s.tags.joinToString(", "),
                                timeUnitLabel = s.timeUnitLabel,
                                maxTicksInput = s.maxTicks.toString(),
                                seedInput = s.defaultSeed.toString(),
                                assumptionsNotes = s.assumptionsNotes,
                                hasUnsavedChanges = false,
                            )
                        } else {
                            current.copy(
                                isLoading = false,
                                notFound = false,
                                summary = summary,
                            )
                        }
                    }
                }
            }
        }
    }

    fun onTitleChanged(value: String) = edit { it.copy(title = value, titleError = null) }
    fun onDescriptionChanged(value: String) = edit { it.copy(description = value, descriptionError = null) }
    fun onTagsChanged(value: String) = edit { it.copy(tagsInput = value) }
    fun onTimeUnitChanged(value: String) = edit { it.copy(timeUnitLabel = value, timeUnitError = null) }
    fun onMaxTicksChanged(value: String) = edit { it.copy(maxTicksInput = value, maxTicksError = null) }
    fun onSeedChanged(value: String) = edit { it.copy(seedInput = value, seedError = null) }
    fun onAssumptionsNotesChanged(value: String) = edit { it.copy(assumptionsNotes = value) }

    fun onRerollSeed() {
        edit { it.copy(seedInput = Random.nextLong(1L, 999_999_999L).toString(), seedError = null) }
    }

    fun saveChanges() {
        val scenarioId = boundScenarioId ?: return
        val current = _uiState.value
        val parsedTicks = current.maxTicksInput.trim().toIntOrNull()
        val parsedSeed = current.seedInput.trim().toLongOrNull()

        if (parsedTicks == null || parsedSeed == null) {
            _uiState.update {
                it.copy(
                    maxTicksError = if (parsedTicks == null) "Enter a valid whole number (1–1000)." else null,
                    seedError = if (parsedSeed == null) "Enter a valid 64-bit integer seed." else null,
                )
            }
            return
        }

        val parsedTags = current.tagsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        viewModelScope.launch {
            when (
                val result = updateScenario(
                    UpdateScenarioRequest(
                        id = scenarioId,
                        title = current.title,
                        description = current.description,
                        tags = parsedTags,
                        timeUnitLabel = current.timeUnitLabel,
                        maxTicks = parsedTicks,
                        defaultSeed = parsedSeed,
                        assumptionsNotes = current.assumptionsNotes,
                    ),
                )
            ) {
                is ScenarioActionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            hasUnsavedChanges = false,
                            statusMessage = "Saved locally to Room",
                        )
                    }
                }

                is ScenarioActionResult.ValidationError -> {
                    _uiState.update {
                        it.copy(
                            titleError = result.titleError,
                            descriptionError = result.descriptionError,
                            timeUnitError = result.timeUnitError,
                            maxTicksError = result.maxTicksError,
                            statusMessage = result.generalError,
                        )
                    }
                }
            }
        }
    }

    fun onDuplicate(onDuplicated: (String) -> Unit) {
        val scenarioId = boundScenarioId ?: return
        viewModelScope.launch {
            val copy = duplicateScenario(scenarioId)
            if (copy != null) {
                onDuplicated(copy.id)
            }
        }
    }

    fun onDeleteRequested() = _uiState.update { it.copy(showDeleteDialog = true) }
    fun onDeleteDismissed() = _uiState.update { it.copy(showDeleteDialog = false) }

    fun onDeleteConfirmed(onDeleted: () -> Unit) {
        val scenarioId = boundScenarioId ?: return
        _uiState.update { it.copy(showDeleteDialog = false) }
        viewModelScope.launch {
            deleteScenario(scenarioId)
            onDeleted()
        }
    }

    private fun edit(transform: (ScenarioConfigUiState) -> ScenarioConfigUiState) {
        _uiState.update { transform(it).copy(hasUnsavedChanges = true, statusMessage = null) }
    }
}

