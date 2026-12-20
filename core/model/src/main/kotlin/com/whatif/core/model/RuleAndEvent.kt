package com.whatif.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class LogicalCombinator {
    ALWAYS,
    ALL,
    ANY,
}

@Serializable
enum class ComparisonOperator {
    EQUALS,
    NOT_EQUALS,
    LESS_THAN,
    LESS_OR_EQUAL,
    GREATER_THAN,
    GREATER_OR_EQUAL,
}

@Serializable
sealed interface Predicate {
    @Serializable
    data class VariableVsConstant(
        val variableId: String,
        val operator: ComparisonOperator,
        val value: VariableValue,
    ) : Predicate

    @Serializable
    data class VariableVsVariable(
        val leftVariableId: String,
        val operator: ComparisonOperator,
        val rightVariableId: String,
    ) : Predicate

    @Serializable
    data class TickComparison(
        val operator: ComparisonOperator,
        val tick: Int,
    ) : Predicate

    @Serializable
    data class TickModulo(
        val interval: Int,
        val offset: Int = 0,
    ) : Predicate
}

@Serializable
data class ConditionGroup(
    val combinator: LogicalCombinator = LogicalCombinator.ALWAYS,
    val predicates: List<Predicate> = emptyList(),
)

@Serializable
enum class ActionOperator {
    SET,
    ADD,
    SUBTRACT,
    MULTIPLY,
    DIVIDE,
    ADD_PERCENT,
    TOGGLE_BOOLEAN,
    SET_CATEGORY,
}

@Serializable
sealed interface OperandRef {
    @Serializable
    data class Literal(val value: VariableValue) : OperandRef

    @Serializable
    data class ScaledVariable(
        val variableId: String,
        val coefficient: Double = 1.0,
    ) : OperandRef

    @Serializable
    data class UniformRange(
        val min: Double,
        val max: Double,
    ) : OperandRef
}

@Serializable
data class ActionNode(
    val targetVariableId: String,
    val operator: ActionOperator,
    val operand: OperandRef? = null,
)

@Serializable
data class StateTransitionConfig(
    val targetVariableId: String,
    val fromState: String,
    val toState: String,
    val minDwellTicks: Int = 0,
)

@Serializable
data class RuleDef(
    val id: String,
    val scenarioId: String,
    val name: String,
    val description: String = "",
    val priority: Int = 100,
    val orderIndex: Int = 0,
    val isEnabled: Boolean = true,
    val isStateTransition: Boolean = false,
    val stateTransitionConfig: StateTransitionConfig? = null,
    val conditionGroup: ConditionGroup = ConditionGroup(),
    val actions: List<ActionNode> = emptyList(),
)

@Serializable
enum class EventTriggerType {
    SCHEDULED,
    CONDITIONAL,
    PROBABILISTIC,
}

@Serializable
sealed interface EventTriggerConfig {
    @Serializable
    data class Scheduled(
        val triggerTick: Int,
        val repeatInterval: Int? = null,
    ) : EventTriggerConfig

    @Serializable
    data class Conditional(
        val conditionGroup: ConditionGroup,
        val risingEdgeOnly: Boolean = false,
    ) : EventTriggerConfig

    @Serializable
    data class Probabilistic(
        val probabilityPerTick: Double,
        val precondition: ConditionGroup = ConditionGroup(),
    ) : EventTriggerConfig
}

@Serializable
data class EventDef(
    val id: String,
    val scenarioId: String,
    val name: String,
    val description: String = "",
    val triggerType: EventTriggerType,
    val priority: Int = 100,
    val isEnabled: Boolean = true,
    val oneShot: Boolean = false,
    val cooldownTicks: Int = 0,
    val maxOccurrences: Int? = null,
    val triggerConfig: EventTriggerConfig,
    val actions: List<ActionNode> = emptyList(),
)

@Serializable
enum class RunMode {
    SINGLE_DETERMINISTIC,
    MONTE_CARLO,
}

@Serializable
enum class RunStatus {
    COMPLETED,
    STOPPED_EARLY,
    CANCELLED,
    ERROR,
}

