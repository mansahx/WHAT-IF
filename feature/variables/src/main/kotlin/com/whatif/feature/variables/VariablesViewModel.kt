package com.whatif.feature.variables

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whatif.core.model.InitialDistribution
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableType
import com.whatif.core.model.VariableValue
import com.whatif.core.simulation.engine.VariableDeletionImpact
import com.whatif.domain.usecase.model.DeleteVariableSafelyUseCase
import com.whatif.domain.usecase.model.InspectVariableDeletionImpactUseCase
import com.whatif.domain.usecase.model.ModelEditResult
import com.whatif.domain.usecase.model.ObserveVariableDependencyGraphUseCase
import com.whatif.domain.usecase.model.ObserveVariablesUseCase
import com.whatif.domain.usecase.model.SaveVariableUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

enum class VariableFilter { ALL, NUMERIC, LOGIC_STATE }
enum class DistributionChoice { FIXED, UNIFORM, TRIANGULAR, NORMAL }

data class VariableEditorDraft(
    val id: String? = null,
    val name: String = "",
    val description: String = "",
    val type: VariableType = VariableType.DECIMAL,
    val unit: String = "",
    val numericInitialInput: String = "0",
    val booleanInitial: Boolean = false,
    val categoryStatesInput: String = "LOW, MEDIUM, HIGH",
    val selectedCategoryInitial: String = "LOW",
    val minBoundInput: String = "",
    val maxBoundInput: String = "",
    val clampToBounds: Boolean = true,
    val isKeyMetric: Boolean = true,
    val colorToken: String = "viz_blue",
    val distributionChoice: DistributionChoice = DistributionChoice.FIXED,
    val distParamA: String = "",
    val distParamB: String = "",
    val distParamC: String = "",
    val orderIndex: Int = 0,
    val errors: List<String> = emptyList(),
)

data class VariablesUiState(
    val variables: List<VariableDef> = emptyList(),
    val filter: VariableFilter = VariableFilter.ALL,
    val feedbackVariableIds: Set<String> = emptySet(),
    val editorDraft: VariableEditorDraft? = null,
    val pendingDeleteVariable: VariableDef? = null,
    val pendingDeleteImpact: VariableDeletionImpact? = null,
) {
    val filteredVariables: List<VariableDef>
        get() = when (filter) {
            VariableFilter.ALL -> variables
            VariableFilter.NUMERIC -> variables.filter {
                it.type == VariableType.DECIMAL || it.type == VariableType.INTEGER || it.type == VariableType.PERCENTAGE
            }
            VariableFilter.LOGIC_STATE -> variables.filter {
                it.type == VariableType.BOOLEAN || it.type == VariableType.CATEGORY
            }
        }
}

@HiltViewModel
class VariablesViewModel @Inject constructor(
    private val observeVariables: ObserveVariablesUseCase,
    private val observeDependencyGraph: ObserveVariableDependencyGraphUseCase,
    private val saveVariable: SaveVariableUseCase,
    private val inspectDeletionImpact: InspectVariableDeletionImpactUseCase,
    private val deleteVariableSafely: DeleteVariableSafelyUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VariablesUiState())
    val uiState: StateFlow<VariablesUiState> = _uiState.asStateFlow()

    private var scenarioId: String? = null

    fun load(targetScenarioId: String) {
        if (scenarioId == targetScenarioId) return
        scenarioId = targetScenarioId

        viewModelScope.launch {
            combine(
                observeVariables(targetScenarioId),
                observeDependencyGraph(targetScenarioId),
            ) { vars, graph ->
                vars to graph.feedbackVariableIds
            }.collect { (vars, feedbackIds) ->
                _uiState.update {
                    it.copy(variables = vars, feedbackVariableIds = feedbackIds)
                }
            }
        }
    }

    fun onFilterSelected(filter: VariableFilter) {
        _uiState.update { it.copy(filter = filter) }
    }

    fun onOpenAddEditor() {
        val nextOrder = _uiState.value.variables.size
        val palette = listOf("viz_blue", "viz_amber", "viz_violet", "viz_teal", "viz_coral", "viz_lime")
        _uiState.update {
            it.copy(
                editorDraft = VariableEditorDraft(
                    colorToken = palette[nextOrder % palette.size],
                    orderIndex = nextOrder,
                ),
            )
        }
    }

    fun onOpenEditEditor(variable: VariableDef) {
        val (distChoice, pA, pB, pC) = when (val d = variable.initialDistribution) {
            InitialDistribution.Fixed -> Quad(DistributionChoice.FIXED, "", "", "")
            is InitialDistribution.Uniform -> Quad(DistributionChoice.UNIFORM, d.min.toString(), d.max.toString(), "")
            is InitialDistribution.Triangular -> Quad(DistributionChoice.TRIANGULAR, d.min.toString(), d.mode.toString(), d.max.toString())
            is InitialDistribution.Normal -> Quad(DistributionChoice.NORMAL, d.mean.toString(), d.stdDev.toString(), "")
        }

        val numStr = when (val v = variable.initialValue) {
            is VariableValue.DecimalValue -> v.value.toString()
            is VariableValue.IntegerValue -> v.value.toString()
            is VariableValue.PercentageValue -> v.value.toString()
            else -> "0"
        }
        val boolVal = (variable.initialValue as? VariableValue.BooleanValue)?.value ?: false
        val catInit = (variable.initialValue as? VariableValue.CategoryValue)?.state
            ?: variable.categoryStates.firstOrNull().orEmpty()

        _uiState.update {
            it.copy(
                editorDraft = VariableEditorDraft(
                    id = variable.id,
                    name = variable.name,
                    description = variable.description,
                    type = variable.type,
                    unit = variable.unit,
                    numericInitialInput = numStr,
                    booleanInitial = boolVal,
                    categoryStatesInput = variable.categoryStates.joinToString(", "),
                    selectedCategoryInitial = catInit,
                    minBoundInput = variable.minBound?.toString().orEmpty(),
                    maxBoundInput = variable.maxBound?.toString().orEmpty(),
                    clampToBounds = variable.clampToBounds,
                    isKeyMetric = variable.isKeyMetric,
                    colorToken = variable.displayColorToken,
                    distributionChoice = distChoice,
                    distParamA = pA,
                    distParamB = pB,
                    distParamC = pC,
                    orderIndex = variable.orderIndex,
                ),
            )
        }
    }

    fun onDismissEditor() = _uiState.update { it.copy(editorDraft = null) }

    fun updateDraft(transform: (VariableEditorDraft) -> VariableEditorDraft) {
        _uiState.update { state ->
            val current = state.editorDraft ?: return@update state
            state.copy(editorDraft = transform(current).copy(errors = emptyList()))
        }
    }

    fun onSaveDraft() {
        val sid = scenarioId ?: return
        val draft = _uiState.value.editorDraft ?: return
        val parseErrors = mutableListOf<String>()

        val cleanStates = draft.categoryStatesInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val initialValue: VariableValue? = when (draft.type) {
            VariableType.DECIMAL -> draft.numericInitialInput.trim().toDoubleOrNull()
                ?.let { VariableValue.DecimalValue(it) }
                ?: run { parseErrors += "Enter a valid decimal initial value."; null }
            VariableType.INTEGER -> draft.numericInitialInput.trim().toLongOrNull()
                ?.let { VariableValue.IntegerValue(it) }
                ?: run { parseErrors += "Enter a valid integer initial value."; null }
            VariableType.PERCENTAGE -> draft.numericInitialInput.trim().toDoubleOrNull()
                ?.let { VariableValue.PercentageValue(it) }
                ?: run { parseErrors += "Enter a valid percentage initial value."; null }
            VariableType.BOOLEAN -> VariableValue.BooleanValue(draft.booleanInitial)
            VariableType.CATEGORY -> {
                val chosen = draft.selectedCategoryInitial.trim().takeIf { it in cleanStates }
                    ?: cleanStates.firstOrNull().orEmpty()
                VariableValue.CategoryValue(chosen)
            }
        }

        val isNum = draft.type == VariableType.DECIMAL || draft.type == VariableType.INTEGER || draft.type == VariableType.PERCENTAGE
        val minB = if (isNum && draft.minBoundInput.isNotBlank()) {
            draft.minBoundInput.trim().toDoubleOrNull() ?: run {
                parseErrors += "Minimum bound must be a valid number."
                null
            }
        } else {
            null
        }
        val maxB = if (isNum && draft.maxBoundInput.isNotBlank()) {
            draft.maxBoundInput.trim().toDoubleOrNull() ?: run {
                parseErrors += "Maximum bound must be a valid number."
                null
            }
        } else {
            null
        }

        val distribution = if (!isNum) {
            InitialDistribution.Fixed
        } else {
            when (draft.distributionChoice) {
                DistributionChoice.FIXED -> InitialDistribution.Fixed
                DistributionChoice.UNIFORM -> {
                    val a = draft.distParamA.trim().toDoubleOrNull()
                    val b = draft.distParamB.trim().toDoubleOrNull()
                    if (a == null || b == null) {
                        parseErrors += "Uniform distribution requires numeric min and max."
                        InitialDistribution.Fixed
                    } else {
                        InitialDistribution.Uniform(a, b)
                    }
                }
                DistributionChoice.TRIANGULAR -> {
                    val a = draft.distParamA.trim().toDoubleOrNull()
                    val b = draft.distParamB.trim().toDoubleOrNull()
                    val c = draft.distParamC.trim().toDoubleOrNull()
                    if (a == null || b == null || c == null) {
                        parseErrors += "Triangular distribution requires numeric min, mode, and max."
                        InitialDistribution.Fixed
                    } else {
                        InitialDistribution.Triangular(a, b, c)
                    }
                }
                DistributionChoice.NORMAL -> {
                    val a = draft.distParamA.trim().toDoubleOrNull()
                    val b = draft.distParamB.trim().toDoubleOrNull()
                    if (a == null || b == null) {
                        parseErrors += "Normal distribution requires numeric mean and stdDev."
                        InitialDistribution.Fixed
                    } else {
                        InitialDistribution.Normal(a, b)
                    }
                }
            }
        }

        if (parseErrors.isNotEmpty() || initialValue == null) {
            _uiState.update { it.copy(editorDraft = draft.copy(errors = parseErrors)) }
            return
        }

        val def = VariableDef(
            id = draft.id ?: UUID.randomUUID().toString(),
            scenarioId = sid,
            name = draft.name,
            description = draft.description,
            type = draft.type,
            unit = if (draft.type == VariableType.PERCENTAGE && draft.unit.isBlank()) "%" else draft.unit,
            initialValue = initialValue,
            minBound = minB,
            maxBound = maxB,
            clampToBounds = isNum && draft.clampToBounds,
            categoryStates = if (draft.type == VariableType.CATEGORY) cleanStates else emptyList(),
            initialDistribution = distribution,
            isKeyMetric = draft.isKeyMetric,
            displayColorToken = draft.colorToken,
            orderIndex = draft.orderIndex,
        )

        viewModelScope.launch {
            when (val res = saveVariable(def)) {
                ModelEditResult.Success -> _uiState.update { it.copy(editorDraft = null) }
                is ModelEditResult.ValidationFailed -> _uiState.update {
                    it.copy(editorDraft = draft.copy(errors = res.errors))
                }
            }
        }
    }

    fun onRequestDelete(variable: VariableDef) {
        val sid = scenarioId ?: return
        viewModelScope.launch {
            val impact = inspectDeletionImpact(sid, variable.id)
            _uiState.update {
                it.copy(pendingDeleteVariable = variable, pendingDeleteImpact = impact)
            }
        }
    }

    fun onDismissDelete() = _uiState.update {
        it.copy(pendingDeleteVariable = null, pendingDeleteImpact = null)
    }

    fun onConfirmDelete() {
        val sid = scenarioId ?: return
        val target = _uiState.value.pendingDeleteVariable ?: return
        _uiState.update { it.copy(pendingDeleteVariable = null, pendingDeleteImpact = null) }
        viewModelScope.launch {
            deleteVariableSafely(sid, target.id)
        }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}

