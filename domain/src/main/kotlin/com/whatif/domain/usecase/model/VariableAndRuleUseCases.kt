package com.whatif.domain.usecase.model

import com.whatif.core.model.RuleDef
import com.whatif.core.model.VariableDef
import com.whatif.core.simulation.engine.VariableDeletionImpact
import com.whatif.core.simulation.engine.VariableDependencyGraph
import com.whatif.core.simulation.engine.VariableEngine
import com.whatif.core.simulation.validation.RuleValidator
import com.whatif.domain.repository.EventRepository
import com.whatif.domain.repository.RuleRepository
import com.whatif.domain.repository.VariableRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

sealed interface ModelEditResult {
    data object Success : ModelEditResult
    data class ValidationFailed(val errors: List<String>) : ModelEditResult
}

class ObserveVariablesUseCase @Inject constructor(
    private val variableRepository: VariableRepository,
) {
    operator fun invoke(scenarioId: String): Flow<List<VariableDef>> =
        variableRepository.observeVariables(scenarioId)
}

class ObserveVariableDependencyGraphUseCase @Inject constructor(
    private val variableRepository: VariableRepository,
    private val ruleRepository: RuleRepository,
    private val eventRepository: EventRepository,
    private val variableEngine: VariableEngine,
) {
    operator fun invoke(scenarioId: String): Flow<VariableDependencyGraph> = combine(
        variableRepository.observeVariables(scenarioId),
        ruleRepository.observeRules(scenarioId),
        eventRepository.observeEvents(scenarioId),
    ) { vars, rules, events ->
        variableEngine.buildDependencyGraph(vars, rules, events)
    }
}

class SaveVariableUseCase @Inject constructor(
    private val variableRepository: VariableRepository,
    private val variableEngine: VariableEngine,
) {
    suspend operator fun invoke(candidate: VariableDef): ModelEditResult {
        val existing = variableRepository.getVariables(candidate.scenarioId)
        val sanitized = candidate.copy(
            name = candidate.name.trim(),
            description = candidate.description.trim(),
            unit = candidate.unit.trim(),
            categoryStates = candidate.categoryStates.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
        )
        val validation = variableEngine.validateDefinition(sanitized, existing)
        if (!validation.isValid) {
            return ModelEditResult.ValidationFailed(validation.errors)
        }
        variableRepository.upsertVariable(sanitized)
        return ModelEditResult.Success
    }
}

class InspectVariableDeletionImpactUseCase @Inject constructor(
    private val ruleRepository: RuleRepository,
    private val eventRepository: EventRepository,
    private val variableEngine: VariableEngine,
) {
    suspend operator fun invoke(scenarioId: String, variableId: String): VariableDeletionImpact {
        val rules = ruleRepository.getRules(scenarioId)
        val events = eventRepository.getEvents(scenarioId)
        return variableEngine.findDeletionImpact(variableId, rules, events)
    }
}

class DeleteVariableSafelyUseCase @Inject constructor(
    private val variableRepository: VariableRepository,
    private val inspectImpact: InspectVariableDeletionImpactUseCase,
) {
    suspend operator fun invoke(scenarioId: String, variableId: String): VariableDeletionImpact {
        val impact = inspectImpact(scenarioId, variableId)
        variableRepository.deleteVariableAndDisableDependents(
            scenarioId = scenarioId,
            variableId = variableId,
            dependentRuleIds = impact.dependentRules.map { it.id },
            dependentEventIds = impact.dependentEvents.map { it.id },
        )
        return impact
    }
}

class ObserveRulesUseCase @Inject constructor(
    private val ruleRepository: RuleRepository,
) {
    operator fun invoke(scenarioId: String): Flow<List<RuleDef>> =
        ruleRepository.observeRules(scenarioId)
}

class SaveRuleUseCase @Inject constructor(
    private val ruleRepository: RuleRepository,
    private val variableRepository: VariableRepository,
    private val ruleValidator: RuleValidator,
) {
    suspend operator fun invoke(candidate: RuleDef): ModelEditResult {
        val variables = variableRepository.getVariables(candidate.scenarioId)
        val sanitized = candidate.copy(
            name = candidate.name.trim(),
            description = candidate.description.trim(),
        )
        val validation = ruleValidator.validate(sanitized, variables)
        if (!validation.isValid) {
            return ModelEditResult.ValidationFailed(validation.errors)
        }
        ruleRepository.upsertRule(sanitized)
        return ModelEditResult.Success
    }
}

class ToggleRuleEnabledUseCase @Inject constructor(
    private val ruleRepository: RuleRepository,
) {
    suspend operator fun invoke(rule: RuleDef, enabled: Boolean) {
        ruleRepository.upsertRule(rule.copy(isEnabled = enabled))
    }
}

class ReorderRulePriorityUseCase @Inject constructor(
    private val ruleRepository: RuleRepository,
) {
    suspend operator fun invoke(scenarioId: String, currentOrderedRules: List<RuleDef>, fromIndex: Int, toIndex: Int) {
        if (fromIndex !in currentOrderedRules.indices || toIndex !in currentOrderedRules.indices || fromIndex == toIndex) {
            return
        }
        val mutable = currentOrderedRules.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        val reprioritized = mutable.mapIndexed { idx, rule ->
            rule.copy(priority = (idx + 1) * 10, orderIndex = idx)
        }
        ruleRepository.updateRulesOrder(scenarioId, reprioritized)
    }
}

class DeleteRuleUseCase @Inject constructor(
    private val ruleRepository: RuleRepository,
) {
    suspend operator fun invoke(scenarioId: String, ruleId: String) {
        ruleRepository.deleteRule(scenarioId, ruleId)
    }
}

