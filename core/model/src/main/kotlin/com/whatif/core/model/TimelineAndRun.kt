package com.whatif.core.model

import kotlinx.serialization.Serializable

@Serializable
data class StopCondition(
    val id: String,
    val variableId: String,
    val operator: ComparisonOperator,
    val threshold: VariableValue,
    val label: String = "",
)

@Serializable
data class Timeline(
    val id: String,
    val scenarioId: String,
    val name: String = "Primary Timeline",
    val activeBranchId: String? = null,
    val createdAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class BranchOverrideSet(
    val variableOverrides: Map<String, VariableValue> = emptyMap(),
    val ruleEnabledOverrides: Map<String, Boolean> = emptyMap(),
    val eventEnabledOverrides: Map<String, Boolean> = emptyMap(),
    val injectedEventIds: List<String> = emptyList(),
)

@Serializable
data class ScenarioBranch(
    val id: String,
    val timelineId: String,
    val parentBranchId: String? = null,
    val name: String,
    val notes: String = "",
    val forkTick: Int = 0,
    val branchSeed: Long = 42L,
    val overrideSet: BranchOverrideSet = BranchOverrideSet(),
    val checkpointStateJson: String? = null,
    val parentModifiedFlag: Boolean = false,
    val createdAtEpochMs: Long = 0L,
)

@Serializable
enum class ResultKind {
    SINGLE_TICK_STATES,
    SINGLE_CAUSAL_TRACES,
    MONTE_CARLO_PERCENTILES,
    MONTE_CARLO_CATEGORY_DIST,
    EVENT_TRIGGER_RATES,
}

@Serializable
data class SimulationRun(
    val id: String,
    val scenarioId: String,
    val branchId: String?,
    val branchNameSnapshot: String,
    val runMode: RunMode,
    val status: RunStatus,
    val seed: Long,
    val iterationCount: Int = 1,
    val ticksCompleted: Int = 0,
    val durationMs: Long = 0L,
    val isPinned: Boolean = false,
    val engineVersion: String,
    val configSnapshotJson: String,
    val summaryMetricsJson: String = "{}",
    val executedAtEpochMs: Long = 0L,
)

@Serializable
data class SimulationResultChunk(
    val id: String,
    val runId: String,
    val resultKind: ResultKind,
    val chunkIndex: Int,
    val tickStart: Int,
    val tickEnd: Int,
    val payloadJson: String,
    val byteSize: Int,
)

/**
 * Lightweight projection for Home Dashboard and Explore cards.
 */
data class ScenarioSummary(
    val scenario: Scenario,
    val variableCount: Int,
    val ruleCount: Int,
    val eventCount: Int,
    val branchCount: Int,
    val runCount: Int,
)

/**
 * Full authored scenario aggregate used for deep duplication and template cloning.
 */
data class ScenarioBundle(
    val scenario: Scenario,
    val variables: List<VariableDef>,
    val rules: List<RuleDef>,
    val events: List<EventDef>,
    val stopConditions: List<StopCondition> = emptyList(),
)

