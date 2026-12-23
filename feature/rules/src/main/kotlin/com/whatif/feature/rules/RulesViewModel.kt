package com.whatif.feature.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whatif.core.model.ActionNode
import com.whatif.core.model.ActionOperator
import com.whatif.core.model.ComparisonOperator
import com.whatif.core.model.ConditionGroup
import com.whatif.core.model.LogicalCombinator
import com.whatif.core.model.OperandRef
import com.whatif.core.model.Predicate
import com.whatif.core.model.RuleDef
import com.whatif.core.model.StateTransitionConfig
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableType
import com.whatif.core.model.VariableValue
import com.whatif.core.simulation.validation.RuleSummaryFormatter
import com.whatif.domain.usecase.model.DeleteRuleUseCase
import com.whatif.domain.usecase.model.ModelEditResult
import com.whatif.domain.usecase.model.ObserveRulesUseCase
import com.whatif.domain.usecase.model.ObserveVariablesUseCase
import com.whatif.domain.usecase.model.ReorderRulePriorityUseCase
import com.whatif.domain.usecase.model.SaveRuleUseCase
import com.whatif.domain.usecase.model.ToggleRuleEnabledUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

enum class OperandKindChoice { LITERAL, SCALED_VAR, UNIFORM_RANGE }

data class RuleEditorDraft(
    val id: String? = null,
    val name: String = "",
    val description: String = "",
    val priority: Int = 10,
    val orderIndex: Int = 0,
    val isEnabled: Boolean = true,
    val isStateTransition: Boolean = false,
    // Condition (0 or 1 structured predicate in quick card editor; preserves additional predicates on edit)
    val combinator: LogicalCombinator = LogicalCombinator.ALWAYS,
    val condVarId: String = "",
    val condOp: ComparisonOperator = ComparisonOperator.GREATER_THAN,
    val condConstantInput: String = "0",
    // State Transition fields
    val fsmVarId: String = "",
    val fsmFromState: String = "",
    val fsmToState: String = "",
    val fsmMinDwellInput: String = "0",
    // Action fields
    val includeAction: Boolean = true,
    val actionTargetVarId: String = "",
    val actionOperator: ActionOperator = ActionOperator.ADD,
    val operandKind: OperandKindChoice = OperandKindChoice.LITERAL,
    val actionLiteralInput: String = "1",
    val actionSourceVarId: String = "",
    val actionCoeffInput: String = "1.0",
    val actionRangeMinInput: String = "0",
    val actionRangeMaxInput: String = "1",
    val errors: List<String> = emptyList(),
)

data class RulesUiState(
    val variables: List<VariableDef> = emptyList(),
    val rules: List<RuleDef> = emptyList(),
    val editorDraft: RuleEditorDraft? = null,
    val pendingDeleteRule: RuleDef? = null,
) {
    val variablesById: Map<String, VariableDef> get() = variables.associateBy { it.id }
    val categoryVariables: List<VariableDef> get() = variables.filter { it.type == VariableType.CATEGORY }

    fun summaryOf(rule: RuleDef): String = RuleSummaryFormatter.formatRule(rule, variablesById)
}

@HiltViewModel
class RulesViewModel @Inject constructor(
    private val observeVariables: ObserveVariablesUseCase,
    private val observeRules: ObserveRulesUseCase,
    private val saveRule: SaveRuleUseCase,
    private val toggleRuleEnabled: ToggleRuleEnabledUseCase,
    private val reorderRulePriority: ReorderRulePriorityUseCase,
    private val deleteRule: DeleteRuleUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RulesUiState())
    val uiState: StateFlow<RulesUiState> = _uiState.asStateFlow()

    private var scenarioId: String? = null

    fun load(targetScenarioId: String) {
        if (scenarioId == targetScenarioId) return
        scenarioId = targetScenarioId

        viewModelScope.launch {
            combine(
                observeVariables(targetScenarioId),
                observeRules(targetScenarioId),
            ) { vars, rules -> vars to rules }
                .collect { (vars, rules) ->
                    _uiState.update { it.copy(variables = vars, rules = rules) }
                }
        }
    }

    fun onOpenAddRule(isStateTransition: Boolean) {
        val state = _uiState.value
        val firstVar = state.variables.firstOrNull()
        val firstCat = state.categoryVariables.firstOrNull()
        val nextIndex = state.rules.size

        _uiState.update {
            it.copy(
                editorDraft = RuleEditorDraft(
                    priority = (nextIndex + 1) * 10,
                    orderIndex = nextIndex,
                    isStateTransition = isStateTransition,
                    condVarId = firstVar?.id.orEmpty(),
                    fsmVarId = firstCat?.id.orEmpty(),
                    fsmFromState = firstCat?.categoryStates?.getOrNull(0).orEmpty(),
                    fsmToState = firstCat?.categoryStates?.getOrNull(1).orEmpty(),
                    includeAction = !isStateTransition,
                    actionTargetVarId = firstVar?.id.orEmpty(),
                    actionOperator = defaultOperatorFor(firstVar?.type),
                    actionSourceVarId = firstVar?.id.orEmpty(),
                ),
            )
        }
    }

    fun onOpenEditRule(rule: RuleDef) {
        val state = _uiState.value
        val firstPred = rule.conditionGroup.predicates.firstOrNull() as? Predicate.VariableVsConstant
        val firstAction = rule.actions.firstOrNull()
        val (opKind, litStr, srcVar, coeff, rMin, rMax) = when (val op = firstAction?.operand) {
            is OperandRef.Literal -> Sextuple(OperandKindChoice.LITERAL, RuleSummaryFormatter.formatValue(op.value).removeSuffix("%"), "", "1.0", "0", "1")
            is OperandRef.ScaledVariable -> Sextuple(OperandKindChoice.SCALED_VAR, "1", op.variableId, op.coefficient.toString(), "0", "1")
            is OperandRef.UniformRange -> Sextuple(OperandKindChoice.UNIFORM_RANGE, "1", "", "1.0", op.min.toString(), op.max.toString())
            null -> Sextuple(OperandKindChoice.LITERAL, "1", "", "1.0", "0", "1")
        }

        _uiState.update {
            it.copy(
                editorDraft = RuleEditorDraft(
                    id = rule.id,
                    name = rule.name,
                    description = rule.description,
                    priority = rule.priority,
                    orderIndex = rule.orderIndex,
                    isEnabled = rule.isEnabled,
                    isStateTransition = rule.isStateTransition,
                    combinator = rule.conditionGroup.combinator,
                    condVarId = firstPred?.variableId ?: state.variables.firstOrNull()?.id.orEmpty(),
                    condOp = firstPred?.operator ?: ComparisonOperator.GREATER_THAN,
                    condConstantInput = firstPred?.let { RuleSummaryFormatter.formatValue(it.value).removeSuffix("%") } ?: "0",
                    fsmVarId = rule.stateTransitionConfig?.targetVariableId ?: state.categoryVariables.firstOrNull()?.id.orEmpty(),
                    fsmFromState = rule.stateTransitionConfig?.fromState.orEmpty(),
                    fsmToState = rule.stateTransitionConfig?.toState.orEmpty(),
                    fsmMinDwellInput = (rule.stateTransitionConfig?.minDwellTicks ?: 0).toString(),
                    includeAction = firstAction != null,
                    actionTargetVarId = firstAction?.targetVariableId ?: state.variables.firstOrNull()?.id.orEmpty(),
                    actionOperator = firstAction?.operator ?: ActionOperator.ADD,
                    operandKind = opKind,
                    actionLiteralInput = litStr,
                    actionSourceVarId = srcVar.ifBlank { state.variables.firstOrNull()?.id.orEmpty() },
                    actionCoeffInput = coeff,
                    actionRangeMinInput = rMin,
                    actionRangeMaxInput = rMax,
                ),
            )
        }
    }

    fun onDismissEditor() = _uiState.update { it.copy(editorDraft = null) }

    fun updateDraft(transform: (RuleEditorDraft) -> RuleEditorDraft) {
        _uiState.update { state ->
            val current = state.editorDraft ?: return@update state
            state.copy(editorDraft = transform(current).copy(errors = emptyList()))
        }
    }

    fun onSaveDraft() {
        val sid = scenarioId ?: return
        val state = _uiState.value
        val draft = state.editorDraft ?: return
        val varsById = state.variablesById
        val parseErrors = mutableListOf<String>()

        val conditionGroup = if (draft.combinator == LogicalCombinator.ALWAYS) {
            ConditionGroup(LogicalCombinator.ALWAYS, emptyList())
        } else {
            val condVar = varsById[draft.condVarId]
            if (condVar == null) {
                parseErrors += "Select a valid variable for the condition."
                ConditionGroup(draft.combinator, emptyList())
            } else {
                val parsedVal = parseValueForType(condVar, draft.condConstantInput)
                if (parsedVal == null) {
                    parseErrors += "Condition value is invalid for ${condVar.name} (${condVar.type})."
                    ConditionGroup(draft.combinator, emptyList())
                } else {
                    ConditionGroup(
                        combinator = draft.combinator,
                        predicates = listOf(Predicate.VariableVsConstant(condVar.id, draft.condOp, parsedVal)),
                    )
                }
            }
        }

        val fsmConfig = if (draft.isStateTransition) {
            val dwell = draft.fsmMinDwellInput.trim().toIntOrNull()
            if (dwell == null || dwell < 0) {
                parseErrors += "Minimum dwell ticks must be an integer >= 0."
                null
            } else {
                StateTransitionConfig(
                    targetVariableId = draft.fsmVarId,
                    fromState = draft.fsmFromState,
                    toState = draft.fsmToState,
                    minDwellTicks = dwell,
                )
            }
        } else {
            null
        }

        val actions = if (!draft.includeAction) {
            emptyList()
        } else {
            val targetVar = varsById[draft.actionTargetVarId]
            if (targetVar == null) {
                parseErrors += "Select a valid target variable for the action."
                emptyList()
            } else {
                val operand: OperandRef? = when (draft.actionOperator) {
                    ActionOperator.TOGGLE_BOOLEAN -> null
                    ActionOperator.SET_CATEGORY -> OperandRef.Literal(VariableValue.CategoryValue(draft.actionLiteralInput.trim()))
                    else -> when (draft.operandKind) {
                        OperandKindChoice.LITERAL -> {
                            val parsed = parseValueForType(targetVar, draft.actionLiteralInput)
                            if (parsed == null) {
                                parseErrors += "Action value is invalid for ${targetVar.name}."
                                null
                            } else {
                                OperandRef.Literal(parsed)
                            }
                        }
                        OperandKindChoice.SCALED_VAR -> {
                            val coeff = draft.actionCoeffInput.trim().toDoubleOrNull()
                            if (coeff == null) {
                                parseErrors += "Enter a valid numeric coefficient."
                                null
                            } else {
                                OperandRef.ScaledVariable(draft.actionSourceVarId, coeff)
                            }
                        }
                        OperandKindChoice.UNIFORM_RANGE -> {
                            val min = draft.actionRangeMinInput.trim().toDoubleOrNull()
                            val max = draft.actionRangeMaxInput.trim().toDoubleOrNull()
                            if (min == null || max == null) {
                                parseErrors += "Enter valid numeric min and max for Uniform range."
                                null
                            } else {
                                OperandRef.UniformRange(min, max)
                            }
                        }
                    }
                }
                listOf(ActionNode(targetVar.id, draft.actionOperator, operand))
            }
        }

        if (parseErrors.isNotEmpty()) {
            _uiState.update { it.copy(editorDraft = draft.copy(errors = parseErrors)) }
            return
        }

        val rule = RuleDef(
            id = draft.id ?: UUID.randomUUID().toString(),
            scenarioId = sid,
            name = draft.name,
            description = draft.description,
            priority = draft.priority,
            orderIndex = draft.orderIndex,
            isEnabled = draft.isEnabled,
            isStateTransition = draft.isStateTransition,
            stateTransitionConfig = fsmConfig,
            conditionGroup = conditionGroup,
            actions = actions,
        )

        viewModelScope.launch {
            when (val res = saveRule(rule)) {
                ModelEditResult.Success -> _uiState.update { it.copy(editorDraft = null) }
                is ModelEditResult.ValidationFailed -> _uiState.update {
                    it.copy(editorDraft = draft.copy(errors = res.errors))
                }
            }
        }
    }

    fun onToggleEnabled(rule: RuleDef, enabled: Boolean) {
        viewModelScope.launch { toggleRuleEnabled(rule, enabled) }
    }

    fun onMoveRuleUp(index: Int) {
        val sid = scenarioId ?: return
        if (index <= 0) return
        viewModelScope.launch {
            reorderRulePriority(sid, _uiState.value.rules, index, index - 1)
        }
    }

    fun onMoveRuleDown(index: Int) {
        val sid = scenarioId ?: return
        val rules = _uiState.value.rules
        if (index < 0 || index >= rules.lastIndex) return
        viewModelScope.launch {
            reorderRulePriority(sid, rules, index, index + 1)
        }
    }

    fun onRequestDelete(rule: RuleDef) = _uiState.update { it.copy(pendingDeleteRule = rule) }
    fun onDismissDelete() = _uiState.update { it.copy(pendingDeleteRule = null) }

    fun onConfirmDelete() {
        val sid = scenarioId ?: return
        val target = _uiState.value.pendingDeleteRule ?: return
        _uiState.update { it.copy(pendingDeleteRule = null) }
        viewModelScope.launch { deleteRule(sid, target.id) }
    }

    private fun defaultOperatorFor(type: VariableType?): ActionOperator = when (type) {
        VariableType.BOOLEAN -> ActionOperator.TOGGLE_BOOLEAN
        VariableType.CATEGORY -> ActionOperator.SET_CATEGORY
        else -> ActionOperator.ADD
    }

    private fun parseValueForType(variable: VariableDef, raw: String): VariableValue? = when (variable.type) {
        VariableType.DECIMAL -> raw.trim().toDoubleOrNull()?.let { VariableValue.DecimalValue(it) }
        VariableType.INTEGER -> raw.trim().toLongOrNull()?.let { VariableValue.IntegerValue(it) }
        VariableType.PERCENTAGE -> raw.trim().toDoubleOrNull()?.let { VariableValue.PercentageValue(it) }
        VariableType.BOOLEAN -> when (raw.trim().lowercase()) {
            "true", "1", "yes" -> VariableValue.BooleanValue(true)
            "false", "0", "no" -> VariableValue.BooleanValue(false)
            else -> null
        }
        VariableType.CATEGORY -> raw.trim().takeIf { it in variable.categoryStates }
            ?.let { VariableValue.CategoryValue(it) }
    }

    private data class Sextuple<A, B, C, D, E, F>(val a: A, val b: B, val c: C, val d: D, val e: E, val f: F)
}

