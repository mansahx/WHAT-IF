package com.whatif.core.simulation.validation

import com.whatif.core.model.ActionNode
import com.whatif.core.model.ActionOperator
import com.whatif.core.model.ComparisonOperator
import com.whatif.core.model.ConditionGroup
import com.whatif.core.model.LogicalCombinator
import com.whatif.core.model.OperandRef
import com.whatif.core.model.Predicate
import com.whatif.core.model.RuleDef
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableValue

/**
 * Generates concise, human-readable laboratory rule previews directly from typed Rule ASTs.
 */
object RuleSummaryFormatter {

    fun formatRule(rule: RuleDef, variablesById: Map<String, VariableDef>): String {
        val condPart = formatConditionGroup(rule.conditionGroup, variablesById)
        val fsmPart = rule.stateTransitionConfig?.let { fsm ->
            val targetName = variablesById[fsm.targetVariableId]?.name ?: "?"
            val dwell = if (fsm.minDwellTicks > 0) " (dwell >= ${fsm.minDwellTicks})" else ""
            "$targetName: ${fsm.fromState} -> ${fsm.toState}$dwell"
        }
        val actionsPart = rule.actions.joinToString("; ") { formatAction(it, variablesById) }

        val rhs = listOfNotNull(
            fsmPart,
            actionsPart.takeIf { it.isNotEmpty() },
        ).joinToString("; ")

        return "$condPart -> $rhs"
    }

    fun formatConditionGroup(group: ConditionGroup, variablesById: Map<String, VariableDef>): String {
        if (group.combinator == LogicalCombinator.ALWAYS || group.predicates.isEmpty()) {
            return "EVERY TICK"
        }
        val joiner = if (group.combinator == LogicalCombinator.ALL) " AND " else " OR "
        val expr = group.predicates.joinToString(joiner) { formatPredicate(it, variablesById) }
        return "IF $expr"
    }

    private fun formatPredicate(predicate: Predicate, variablesById: Map<String, VariableDef>): String =
        when (predicate) {
            is Predicate.VariableVsConstant -> {
                val name = variablesById[predicate.variableId]?.name ?: "?"
                "$name ${opSymbol(predicate.operator)} ${formatValue(predicate.value)}"
            }
            is Predicate.VariableVsVariable -> {
                val left = variablesById[predicate.leftVariableId]?.name ?: "?"
                val right = variablesById[predicate.rightVariableId]?.name ?: "?"
                "$left ${opSymbol(predicate.operator)} $right"
            }
            is Predicate.TickComparison -> "Tick ${opSymbol(predicate.operator)} ${predicate.tick}"
            is Predicate.TickModulo -> "Every ${predicate.interval} ticks"
        }

    private fun formatAction(action: ActionNode, variablesById: Map<String, VariableDef>): String {
        val target = variablesById[action.targetVariableId]?.name ?: "?"
        val operandText = formatOperand(action.operand, variablesById)
        return when (action.operator) {
            ActionOperator.SET -> "$target = $operandText"
            ActionOperator.ADD -> "$target + $operandText"
            ActionOperator.SUBTRACT -> "$target - $operandText"
            ActionOperator.MULTIPLY -> "$target * $operandText"
            ActionOperator.DIVIDE -> "$target / $operandText"
            ActionOperator.ADD_PERCENT -> "$target +$operandText%"
            ActionOperator.TOGGLE_BOOLEAN -> "Toggle $target"
            ActionOperator.SET_CATEGORY -> "$target = $operandText"
        }
    }

    private fun formatOperand(operand: OperandRef?, variablesById: Map<String, VariableDef>): String =
        when (operand) {
            null -> ""
            is OperandRef.Literal -> formatValue(operand.value)
            is OperandRef.ScaledVariable -> {
                val src = variablesById[operand.variableId]?.name ?: "?"
                if (operand.coefficient == 1.0) src else "${trimNumber(operand.coefficient)} * $src"
            }
            is OperandRef.UniformRange -> "Uniform(${trimNumber(operand.min)}, ${trimNumber(operand.max)})"
        }

    fun formatValue(value: VariableValue): String = when (value) {
        is VariableValue.DecimalValue -> trimNumber(value.value)
        is VariableValue.IntegerValue -> value.value.toString()
        is VariableValue.PercentageValue -> "${trimNumber(value.value)}%"
        is VariableValue.BooleanValue -> if (value.value) "true" else "false"
        is VariableValue.CategoryValue -> value.state
    }

    private fun opSymbol(op: ComparisonOperator): String = when (op) {
        ComparisonOperator.EQUALS -> "=="
        ComparisonOperator.NOT_EQUALS -> "!="
        ComparisonOperator.LESS_THAN -> "<"
        ComparisonOperator.LESS_OR_EQUAL -> "<="
        ComparisonOperator.GREATER_THAN -> ">"
        ComparisonOperator.GREATER_OR_EQUAL -> ">="
    }

    private fun trimNumber(d: Double): String =
        if (d % 1.0 == 0.0 && d in -1e12..1e12) d.toLong().toString() else d.toString()
}

