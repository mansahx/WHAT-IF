package com.whatif.core.simulation.engine

import com.whatif.core.model.ActionNode
import com.whatif.core.model.ConditionGroup
import com.whatif.core.model.EventDef
import com.whatif.core.model.EventTriggerConfig
import com.whatif.core.model.InitialDistribution
import com.whatif.core.model.OperandRef
import com.whatif.core.model.Predicate
import com.whatif.core.model.RuleDef
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableType
import com.whatif.core.model.VariableValue
import com.whatif.core.simulation.validation.MathSafetyGuard
import com.whatif.core.simulation.validation.MathWarningCode
import kotlin.math.roundToLong

data class VariableDependencyGraph(
    val edges: Map<String, Set<String>>,
    val feedbackVariableIds: Set<String>,
)

data class VariableDeletionImpact(
    val variableId: String,
    val dependentRules: List<RuleDef>,
    val dependentEvents: List<EventDef>,
) {
    val hasDependents: Boolean get() = dependentRules.isNotEmpty() || dependentEvents.isNotEmpty()
}

data class VariableValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList(),
)

data class CoercedVariableWrite(
    val value: VariableValue,
    val warning: MathWarningCode? = null,
)

/**
 * Pure-Kotlin Variable Engine owning type validation, clamping/coercion,
 * static dependency graph analysis (Tarjan SCC feedback-loop detection),
 * and deletion dependency scanning.
 */
class VariableEngine {

    fun isNumeric(type: VariableType): Boolean = when (type) {
        VariableType.DECIMAL, VariableType.INTEGER, VariableType.PERCENTAGE -> true
        VariableType.BOOLEAN, VariableType.CATEGORY -> false
    }

    fun extractNumeric(value: VariableValue): Double? = when (value) {
        is VariableValue.DecimalValue -> value.value
        is VariableValue.IntegerValue -> value.value.toDouble()
        is VariableValue.PercentageValue -> value.value
        is VariableValue.BooleanValue, is VariableValue.CategoryValue -> null
    }

    fun coerceNumericWrite(
        variable: VariableDef,
        candidate: Double,
        previousNumeric: Double,
    ): CoercedVariableWrite {
        val safe = MathSafetyGuard.clampIfEnabled(
            candidate = candidate,
            minBound = variable.minBound,
            maxBound = variable.maxBound,
            clampToBounds = variable.clampToBounds,
            fallback = previousNumeric,
        )
        val typedValue = when (variable.type) {
            VariableType.DECIMAL -> VariableValue.DecimalValue(safe.value)
            VariableType.INTEGER -> VariableValue.IntegerValue(safe.value.roundToLong())
            VariableType.PERCENTAGE -> VariableValue.PercentageValue(safe.value)
            VariableType.BOOLEAN, VariableType.CATEGORY -> variable.initialValue
        }
        return CoercedVariableWrite(value = typedValue, warning = safe.warning)
    }

    fun validateDefinition(
        candidate: VariableDef,
        existingVariables: List<VariableDef>,
    ): VariableValidationResult {
        val errors = mutableListOf<String>()
        val trimmedName = candidate.name.trim()
        if (trimmedName.isEmpty()) {
            errors += "Variable name is required."
        } else if (trimmedName.length > 64) {
            errors += "Variable name cannot exceed 64 characters."
        }

        val duplicate = existingVariables.any {
            it.id != candidate.id && it.name.trim().equals(trimmedName, ignoreCase = true)
        }
        if (duplicate) {
            errors += "A variable named \"$trimmedName\" already exists in this scenario."
        }

        if (isNumeric(candidate.type)) {
            val initVal = extractNumeric(candidate.initialValue)
            if (initVal == null || !initVal.isFinite()) {
                errors += "Initial value must be a finite number."
            }
            val min = candidate.minBound
            val max = candidate.maxBound
            if (min != null && max != null && min > max) {
                errors += "Minimum bound cannot exceed maximum bound."
            }
            if (initVal != null && candidate.clampToBounds) {
                if (min != null && initVal < min) {
                    errors += "Initial value ($initVal) is below minimum bound ($min)."
                }
                if (max != null && initVal > max) {
                    errors += "Initial value ($initVal) exceeds maximum bound ($max)."
                }
            }
            when (val dist = candidate.initialDistribution) {
                InitialDistribution.Fixed -> Unit
                is InitialDistribution.Uniform -> {
                    if (!dist.min.isFinite() || !dist.max.isFinite() || dist.min > dist.max) {
                        errors += "Uniform distribution requires min <= max."
                    }
                }
                is InitialDistribution.Triangular -> {
                    if (!dist.min.isFinite() || !dist.mode.isFinite() || !dist.max.isFinite() ||
                        dist.min > dist.mode || dist.mode > dist.max
                    ) {
                        errors += "Triangular distribution requires min <= mode <= max."
                    }
                }
                is InitialDistribution.Normal -> {
                    if (!dist.mean.isFinite() || !dist.stdDev.isFinite() || dist.stdDev < 0.0) {
                        errors += "Normal distribution requires finite mean and stdDev >= 0."
                    }
                }
            }
        } else if (candidate.type == VariableType.BOOLEAN) {
            if (candidate.initialValue !is VariableValue.BooleanValue) {
                errors += "Boolean variable requires a true/false initial value."
            }
        } else if (candidate.type == VariableType.CATEGORY) {
            val cleanStates = candidate.categoryStates.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            if (cleanStates.size < 2) {
                errors += "Category variable requires at least 2 distinct states."
            }
            val initState = (candidate.initialValue as? VariableValue.CategoryValue)?.state
            if (initState == null || initState !in cleanStates) {
                errors += "Initial state must match one of the defined category states."
            }
        }

        return VariableValidationResult(isValid = errors.isEmpty(), errors = errors)
    }

    fun findDeletionImpact(
        variableId: String,
        rules: List<RuleDef>,
        events: List<EventDef>,
    ): VariableDeletionImpact {
        val depRules = rules.filter { rule ->
            variableId in collectRuleVariableRefs(rule)
        }
        val depEvents = events.filter { event ->
            variableId in collectEventVariableRefs(event)
        }
        return VariableDeletionImpact(
            variableId = variableId,
            dependentRules = depRules,
            dependentEvents = depEvents,
        )
    }

    fun buildDependencyGraph(
        variables: List<VariableDef>,
        rules: List<RuleDef>,
        events: List<EventDef>,
    ): VariableDependencyGraph {
        val adj = linkedMapOf<String, MutableSet<String>>()
        variables.forEach { adj[it.id] = linkedSetOf() }

        fun recordRuleEdges(readers: Set<String>, writers: Set<String>) {
            for (r in readers) {
                val targetSet = adj.getOrPut(r) { linkedSetOf() }
                for (w in writers) {
                    targetSet.add(w)
                }
            }
        }

        for (rule in rules.filter { it.isEnabled }) {
            val readers = linkedSetOf<String>()
            val writers = linkedSetOf<String>()
            collectConditionReads(rule.conditionGroup, readers)
            rule.stateTransitionConfig?.let { fsm ->
                readers.add(fsm.targetVariableId)
                writers.add(fsm.targetVariableId)
            }
            collectActionRefs(rule.actions, readers, writers)
            recordRuleEdges(readers, writers)
        }

        for (event in events.filter { it.isEnabled }) {
            val readers = linkedSetOf<String>()
            val writers = linkedSetOf<String>()
            when (val trig = event.triggerConfig) {
                is EventTriggerConfig.Conditional -> collectConditionReads(trig.conditionGroup, readers)
                is EventTriggerConfig.Probabilistic -> collectConditionReads(trig.precondition, readers)
                is EventTriggerConfig.Scheduled -> Unit
            }
            collectActionRefs(event.actions, readers, writers)
            recordRuleEdges(readers, writers)
        }

        val feedbackNodes = findCycleMembersTarjan(adj)
        return VariableDependencyGraph(
            edges = adj.mapValues { it.value.toSet() },
            feedbackVariableIds = feedbackNodes,
        )
    }

    private fun collectRuleVariableRefs(rule: RuleDef): Set<String> {
        val refs = linkedSetOf<String>()
        collectConditionReads(rule.conditionGroup, refs)
        rule.stateTransitionConfig?.let { refs.add(it.targetVariableId) }
        collectActionRefs(rule.actions, refs, refs)
        return refs
    }

    private fun collectEventVariableRefs(event: EventDef): Set<String> {
        val refs = linkedSetOf<String>()
        when (val trig = event.triggerConfig) {
            is EventTriggerConfig.Conditional -> collectConditionReads(trig.conditionGroup, refs)
            is EventTriggerConfig.Probabilistic -> collectConditionReads(trig.precondition, refs)
            is EventTriggerConfig.Scheduled -> Unit
        }
        collectActionRefs(event.actions, refs, refs)
        return refs
    }

    private fun collectConditionReads(group: ConditionGroup, sink: MutableSet<String>) {
        for (pred in group.predicates) {
            when (pred) {
                is Predicate.VariableVsConstant -> sink.add(pred.variableId)
                is Predicate.VariableVsVariable -> {
                    sink.add(pred.leftVariableId)
                    sink.add(pred.rightVariableId)
                }
                is Predicate.TickComparison, is Predicate.TickModulo -> Unit
            }
        }
    }

    private fun collectActionRefs(
        actions: List<ActionNode>,
        readers: MutableSet<String>,
        writers: MutableSet<String>,
    ) {
        for (action in actions) {
            writers.add(action.targetVariableId)
            when (val op = action.operand) {
                is OperandRef.ScaledVariable -> readers.add(op.variableId)
                else -> Unit
            }
        }
    }

    private fun findCycleMembersTarjan(adj: Map<String, Set<String>>): Set<String> {
        var index = 0
        val indices = mutableMapOf<String, Int>()
        val lowlink = mutableMapOf<String, Int>()
        val onStack = mutableSetOf<String>()
        val stack = ArrayDeque<String>()
        val cycleMembers = linkedSetOf<String>()

        fun strongConnect(v: String) {
            indices[v] = index
            lowlink[v] = index
            index++
            stack.addLast(v)
            onStack.add(v)

            for (w in adj[v].orEmpty()) {
                if (w !in indices) {
                    strongConnect(w)
                    lowlink[v] = minOf(lowlink.getValue(v), lowlink.getValue(w))
                } else if (w in onStack) {
                    lowlink[v] = minOf(lowlink.getValue(v), indices.getValue(w))
                }
            }

            if (lowlink[v] == indices[v]) {
                val component = mutableListOf<String>()
                while (true) {
                    val w = stack.removeLast()
                    onStack.remove(w)
                    component.add(w)
                    if (w == v) break
                }
                if (component.size > 1) {
                    cycleMembers.addAll(component)
                } else if (component.size == 1) {
                    val single = component.first()
                    if (single in adj[single].orEmpty()) {
                        cycleMembers.add(single)
                    }
                }
            }
        }

        for (node in adj.keys.sorted()) {
            if (node !in indices) {
                strongConnect(node)
            }
        }
        return cycleMembers
    }
}

