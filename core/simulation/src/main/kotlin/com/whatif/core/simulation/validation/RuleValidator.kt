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
import com.whatif.core.model.VariableType
import com.whatif.core.model.VariableValue

data class RuleValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList(),
)

/**
 * Pure-Kotlin structural & type validator for RuleDef ASTs and State Transition rules.
 * Rejects dangling variable references, invalid operators, and type mismatches cleanly.
 */
class RuleValidator {

    fun validate(rule: RuleDef, variables: List<VariableDef>): RuleValidationResult {
        val errors = mutableListOf<String>()
        val varMap = variables.associateBy { it.id }

        if (rule.name.trim().isEmpty()) {
            errors += "Rule name is required."
        } else if (rule.name.trim().length > 80) {
            errors += "Rule name cannot exceed 80 characters."
        }

        if (rule.priority < 0) {
            errors += "Rule priority must be >= 0."
        }

        // Validate conditions
        if (rule.conditionGroup.combinator != LogicalCombinator.ALWAYS &&
            rule.conditionGroup.predicates.isEmpty()
        ) {
            errors += "Conditional rule requires at least one predicate or 'Always' trigger."
        }
        validateConditionGroup(rule.conditionGroup, varMap, errors)

        // Validate State Transition configuration if enabled
        if (rule.isStateTransition) {
            val fsm = rule.stateTransitionConfig
            if (fsm == null) {
                errors += "State Transition rule requires transition configuration."
            } else {
                val targetVar = varMap[fsm.targetVariableId]
                if (targetVar == null) {
                    errors += "State Transition target variable no longer exists."
                } else if (targetVar.type != VariableType.CATEGORY) {
                    errors += "State Transition target '${targetVar.name}' must be a Category variable."
                } else {
                    if (fsm.fromState !in targetVar.categoryStates) {
                        errors += "From-state '${fsm.fromState}' is not valid for '${targetVar.name}'."
                    }
                    if (fsm.toState !in targetVar.categoryStates) {
                        errors += "To-state '${fsm.toState}' is not valid for '${targetVar.name}'."
                    }
                    if (fsm.fromState == fsm.toState) {
                        errors += "From-state and To-state must be different."
                    }
                }
                if (fsm.minDwellTicks < 0) {
                    errors += "Minimum dwell ticks cannot be negative."
                }
            }
        } else if (rule.actions.isEmpty()) {
            errors += "Rule must define at least one action."
        }

        // Validate actions
        rule.actions.forEachIndexed { idx, action ->
            validateAction(action, idx, varMap, errors)
        }

        return RuleValidationResult(isValid = errors.isEmpty(), errors = errors)
    }

    private fun validateConditionGroup(
        group: ConditionGroup,
        varMap: Map<String, VariableDef>,
        errors: MutableList<String>,
    ) {
        for (pred in group.predicates) {
            when (pred) {
                is Predicate.VariableVsConstant -> {
                    val v = varMap[pred.variableId]
                    if (v == null) {
                        errors += "Condition references missing variable."
                    } else {
                        validateComparisonTypes(v, pred.operator, pred.value, errors)
                    }
                }

                is Predicate.VariableVsVariable -> {
                    val left = varMap[pred.leftVariableId]
                    val right = varMap[pred.rightVariableId]
                    if (left == null || right == null) {
                        errors += "Condition references missing variable."
                    } else if (!areComparableTypes(left.type, right.type)) {
                        errors += "Cannot compare '${left.name}' (${left.type}) with '${right.name}' (${right.type})."
                    } else if (!isNumeric(left.type) && isOrderingOperator(pred.operator)) {
                        errors += "Ordering operator ${pred.operator} only supports numeric variables."
                    }
                }

                is Predicate.TickComparison -> {
                    if (pred.tick < 0) errors += "Tick comparison must be >= 0."
                }

                is Predicate.TickModulo -> {
                    if (pred.interval <= 0) errors += "Tick interval must be > 0."
                    if (pred.offset < 0) errors += "Tick modulo offset must be >= 0."
                }
            }
        }
    }

    private fun validateComparisonTypes(
        v: VariableDef,
        op: ComparisonOperator,
        constant: VariableValue,
        errors: MutableList<String>,
    ) {
        if (!isNumeric(v.type) && isOrderingOperator(op)) {
            errors += "Operator $op cannot be applied to ${v.type} variable '${v.name}'."
        }
        val compatible = when (v.type) {
            VariableType.DECIMAL, VariableType.INTEGER, VariableType.PERCENTAGE ->
                constant is VariableValue.DecimalValue ||
                    constant is VariableValue.IntegerValue ||
                    constant is VariableValue.PercentageValue
            VariableType.BOOLEAN -> constant is VariableValue.BooleanValue
            VariableType.CATEGORY -> constant is VariableValue.CategoryValue &&
                constant.state in v.categoryStates
        }
        if (!compatible) {
            errors += "Condition value is incompatible with '${v.name}' (${v.type})."
        }
    }

    private fun validateAction(
        action: ActionNode,
        idx: Int,
        varMap: Map<String, VariableDef>,
        errors: MutableList<String>,
    ) {
        val target = varMap[action.targetVariableId]
        if (target == null) {
            errors += "Action #${idx + 1} references missing target variable."
            return
        }

        when (action.operator) {
            ActionOperator.ADD,
            ActionOperator.SUBTRACT,
            ActionOperator.MULTIPLY,
            ActionOperator.DIVIDE,
            ActionOperator.ADD_PERCENT,
            -> {
                if (!isNumeric(target.type)) {
                    errors += "Action #${idx + 1}: ${action.operator} requires a numeric target variable."
                }
                validateNumericOperand(action.operand, idx, varMap, errors)
            }

            ActionOperator.TOGGLE_BOOLEAN -> {
                if (target.type != VariableType.BOOLEAN) {
                    errors += "Action #${idx + 1}: TOGGLE_BOOLEAN only applies to Boolean variables."
                }
            }

            ActionOperator.SET_CATEGORY -> {
                if (target.type != VariableType.CATEGORY) {
                    errors += "Action #${idx + 1}: SET_CATEGORY only applies to Category variables."
                } else {
                    val lit = (action.operand as? OperandRef.Literal)?.value as? VariableValue.CategoryValue
                    if (lit == null || lit.state !in target.categoryStates) {
                        errors += "Action #${idx + 1}: Selected state is not valid for '${target.name}'."
                    }
                }
            }

            ActionOperator.SET -> {
                when (target.type) {
                    VariableType.DECIMAL, VariableType.INTEGER, VariableType.PERCENTAGE ->
                        validateNumericOperand(action.operand, idx, varMap, errors)
                    VariableType.BOOLEAN -> {
                        val lit = (action.operand as? OperandRef.Literal)?.value
                        if (lit !is VariableValue.BooleanValue) {
                            errors += "Action #${idx + 1}: SET on Boolean '${target.name}' requires true/false."
                        }
                    }
                    VariableType.CATEGORY -> {
                        val lit = (action.operand as? OperandRef.Literal)?.value as? VariableValue.CategoryValue
                        if (lit == null || lit.state !in target.categoryStates) {
                            errors += "Action #${idx + 1}: SET on Category '${target.name}' requires a valid state."
                        }
                    }
                }
            }
        }
    }

    private fun validateNumericOperand(
        operand: OperandRef?,
        idx: Int,
        varMap: Map<String, VariableDef>,
        errors: MutableList<String>,
    ) {
        when (operand) {
            null -> errors += "Action #${idx + 1} requires a numeric operand."
            is OperandRef.Literal -> {
                val n = when (val v = operand.value) {
                    is VariableValue.DecimalValue -> v.value
                    is VariableValue.IntegerValue -> v.value.toDouble()
                    is VariableValue.PercentageValue -> v.value
                    else -> null
                }
                if (n == null || !n.isFinite()) {
                    errors += "Action #${idx + 1} requires a finite numeric constant."
                }
            }
            is OperandRef.ScaledVariable -> {
                val src = varMap[operand.variableId]
                if (src == null) {
                    errors += "Action #${idx + 1} references missing source variable."
                } else if (!isNumeric(src.type)) {
                    errors += "Action #${idx + 1} source variable '${src.name}' must be numeric."
                }
                if (!operand.coefficient.isFinite()) {
                    errors += "Action #${idx + 1} multiplier coefficient must be finite."
                }
            }
            is OperandRef.UniformRange -> {
                if (!operand.min.isFinite() || !operand.max.isFinite() || operand.min > operand.max) {
                    errors += "Action #${idx + 1} Uniform range requires min <= max."
                }
            }
        }
    }

    private fun isNumeric(type: VariableType): Boolean = when (type) {
        VariableType.DECIMAL, VariableType.INTEGER, VariableType.PERCENTAGE -> true
        VariableType.BOOLEAN, VariableType.CATEGORY -> false
    }

    private fun areComparableTypes(a: VariableType, b: VariableType): Boolean =
        (isNumeric(a) && isNumeric(b)) || a == b

    private fun isOrderingOperator(op: ComparisonOperator): Boolean = when (op) {
        ComparisonOperator.LESS_THAN,
        ComparisonOperator.LESS_OR_EQUAL,
        ComparisonOperator.GREATER_THAN,
        ComparisonOperator.GREATER_OR_EQUAL,
        -> true
        ComparisonOperator.EQUALS, ComparisonOperator.NOT_EQUALS -> false
    }
}

