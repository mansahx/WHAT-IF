package com.whatif.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class VariableType {
    DECIMAL,
    INTEGER,
    PERCENTAGE,
    BOOLEAN,
    CATEGORY,
}

@Serializable
sealed interface VariableValue {
    @Serializable
    data class DecimalValue(val value: Double) : VariableValue

    @Serializable
    data class IntegerValue(val value: Long) : VariableValue

    @Serializable
    data class PercentageValue(val value: Double) : VariableValue

    @Serializable
    data class BooleanValue(val value: Boolean) : VariableValue

    @Serializable
    data class CategoryValue(val state: String) : VariableValue
}

@Serializable
sealed interface InitialDistribution {
    @Serializable
    data object Fixed : InitialDistribution

    @Serializable
    data class Uniform(val min: Double, val max: Double) : InitialDistribution

    @Serializable
    data class Triangular(val min: Double, val mode: Double, val max: Double) : InitialDistribution

    @Serializable
    data class Normal(val mean: Double, val stdDev: Double) : InitialDistribution
}

@Serializable
data class VariableDef(
    val id: String,
    val scenarioId: String,
    val name: String,
    val description: String = "",
    val type: VariableType,
    val unit: String = "",
    val initialValue: VariableValue,
    val minBound: Double? = null,
    val maxBound: Double? = null,
    val clampToBounds: Boolean = true,
    val categoryStates: List<String> = emptyList(),
    val initialDistribution: InitialDistribution = InitialDistribution.Fixed,
    val isKeyMetric: Boolean = true,
    val displayColorToken: String = "viz_blue",
    val orderIndex: Int = 0,
)

