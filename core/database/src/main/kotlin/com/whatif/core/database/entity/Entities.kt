package com.whatif.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scenarios",
    indices = [
        Index(
            name = "idx_scenarios_mode_updated",
            value = ["is_archived", "mode", "updated_at"],
        ),
    ],
)
data class ScenarioEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "description")
    val description: String = "",
    @ColumnInfo(name = "mode")
    val mode: String,
    @ColumnInfo(name = "tags_json")
    val tagsJson: String = "[]",
    @ColumnInfo(name = "time_unit_label")
    val timeUnitLabel: String = "Years",
    @ColumnInfo(name = "max_ticks")
    val maxTicks: Int = 50,
    @ColumnInfo(name = "default_seed")
    val defaultSeed: Long = 42L,
    @ColumnInfo(name = "evaluation_mode")
    val evaluationMode: String = "SEQUENTIAL",
    @ColumnInfo(name = "stop_conditions_json")
    val stopConditionsJson: String = "[]",
    @ColumnInfo(name = "assumptions_notes")
    val assumptionsNotes: String = "",
    @ColumnInfo(name = "source_template_id")
    val sourceTemplateId: String? = null,
    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean = false,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)

@Entity(
    tableName = "variables",
    foreignKeys = [
        ForeignKey(
            entity = ScenarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["scenario_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(name = "idx_variables_scenario_order", value = ["scenario_id", "order_index"]),
        Index(name = "idx_variables_scenario_name_uniq", value = ["scenario_id", "name"], unique = true),
    ],
)
data class VariableEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "scenario_id")
    val scenarioId: String,
    @ColumnInfo(name = "name", collate = ColumnInfo.NOCASE)
    val name: String,
    @ColumnInfo(name = "description")
    val description: String = "",
    @ColumnInfo(name = "type")
    val type: String,
    @ColumnInfo(name = "unit")
    val unit: String = "",
    @ColumnInfo(name = "initial_value_json")
    val initialValueJson: String,
    @ColumnInfo(name = "min_bound")
    val minBound: Double? = null,
    @ColumnInfo(name = "max_bound")
    val maxBound: Double? = null,
    @ColumnInfo(name = "clamp_to_bounds")
    val clampToBounds: Boolean = true,
    @ColumnInfo(name = "category_states_json")
    val categoryStatesJson: String = "[]",
    @ColumnInfo(name = "initial_distribution_json")
    val initialDistributionJson: String? = null,
    @ColumnInfo(name = "is_key_metric")
    val isKeyMetric: Boolean = true,
    @ColumnInfo(name = "display_color_token")
    val displayColorToken: String = "viz_blue",
    @ColumnInfo(name = "order_index")
    val orderIndex: Int = 0,
)

@Entity(
    tableName = "rules",
    foreignKeys = [
        ForeignKey(
            entity = ScenarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["scenario_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(name = "idx_rules_scenario_exec", value = ["scenario_id", "priority", "order_index"]),
    ],
)
data class RuleEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "scenario_id")
    val scenarioId: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "description")
    val description: String = "",
    @ColumnInfo(name = "priority")
    val priority: Int = 100,
    @ColumnInfo(name = "order_index")
    val orderIndex: Int = 0,
    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = true,
    @ColumnInfo(name = "is_state_transition")
    val isStateTransition: Boolean = false,
    @ColumnInfo(name = "fsm_config_json")
    val fsmConfigJson: String? = null,
    @ColumnInfo(name = "condition_ast_json")
    val conditionAstJson: String,
    @ColumnInfo(name = "actions_ast_json")
    val actionsAstJson: String,
)

@Entity(
    tableName = "events",
    foreignKeys = [
        ForeignKey(
            entity = ScenarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["scenario_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(name = "idx_events_scenario_exec", value = ["scenario_id", "priority"]),
    ],
)
data class EventEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "scenario_id")
    val scenarioId: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "description")
    val description: String = "",
    @ColumnInfo(name = "trigger_type")
    val triggerType: String,
    @ColumnInfo(name = "priority")
    val priority: Int = 100,
    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = true,
    @ColumnInfo(name = "one_shot")
    val oneShot: Boolean = false,
    @ColumnInfo(name = "cooldown_ticks")
    val cooldownTicks: Int = 0,
    @ColumnInfo(name = "max_occurrences")
    val maxOccurrences: Int? = null,
    @ColumnInfo(name = "trigger_config_json")
    val triggerConfigJson: String,
    @ColumnInfo(name = "actions_ast_json")
    val actionsAstJson: String,
)

@Entity(
    tableName = "timelines",
    foreignKeys = [
        ForeignKey(
            entity = ScenarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["scenario_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(name = "idx_timelines_scenario", value = ["scenario_id"]),
    ],
)
data class TimelineEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "scenario_id")
    val scenarioId: String,
    @ColumnInfo(name = "name")
    val name: String = "Primary Timeline",
    @ColumnInfo(name = "active_branch_id")
    val activeBranchId: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)

@Entity(
    tableName = "scenario_branches",
    foreignKeys = [
        ForeignKey(
            entity = TimelineEntity::class,
            parentColumns = ["id"],
            childColumns = ["timeline_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ScenarioBranchEntity::class,
            parentColumns = ["id"],
            childColumns = ["parent_branch_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(name = "idx_branches_timeline_fork", value = ["timeline_id", "fork_tick"]),
        Index(name = "idx_branches_parent", value = ["parent_branch_id"]),
    ],
)
data class ScenarioBranchEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "timeline_id")
    val timelineId: String,
    @ColumnInfo(name = "parent_branch_id")
    val parentBranchId: String? = null,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "notes")
    val notes: String = "",
    @ColumnInfo(name = "fork_tick")
    val forkTick: Int = 0,
    @ColumnInfo(name = "branch_seed")
    val branchSeed: Long = 42L,
    @ColumnInfo(name = "override_set_json")
    val overrideSetJson: String = "{}",
    @ColumnInfo(name = "checkpoint_state_json")
    val checkpointStateJson: String? = null,
    @ColumnInfo(name = "parent_modified_flag")
    val parentModifiedFlag: Boolean = false,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
)

@Entity(
    tableName = "simulation_runs",
    foreignKeys = [
        ForeignKey(
            entity = ScenarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["scenario_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ScenarioBranchEntity::class,
            parentColumns = ["id"],
            childColumns = ["branch_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(name = "idx_runs_scenario_time", value = ["scenario_id", "executed_at"]),
        Index(name = "idx_runs_branch_time", value = ["branch_id", "executed_at"]),
        Index(name = "idx_runs_pinned_time", value = ["is_pinned", "executed_at"]),
    ],
)
data class SimulationRunEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "scenario_id")
    val scenarioId: String,
    @ColumnInfo(name = "branch_id")
    val branchId: String? = null,
    @ColumnInfo(name = "branch_name_snapshot")
    val branchNameSnapshot: String,
    @ColumnInfo(name = "run_mode")
    val runMode: String,
    @ColumnInfo(name = "status")
    val status: String,
    @ColumnInfo(name = "seed")
    val seed: Long,
    @ColumnInfo(name = "iteration_count")
    val iterationCount: Int = 1,
    @ColumnInfo(name = "ticks_completed")
    val ticksCompleted: Int = 0,
    @ColumnInfo(name = "duration_ms")
    val durationMs: Long = 0L,
    @ColumnInfo(name = "is_pinned")
    val isPinned: Boolean = false,
    @ColumnInfo(name = "engine_version")
    val engineVersion: String,
    @ColumnInfo(name = "config_snapshot_json")
    val configSnapshotJson: String,
    @ColumnInfo(name = "summary_metrics_json")
    val summaryMetricsJson: String = "{}",
    @ColumnInfo(name = "executed_at")
    val executedAt: Long,
)

@Entity(
    tableName = "simulation_results",
    foreignKeys = [
        ForeignKey(
            entity = SimulationRunEntity::class,
            parentColumns = ["id"],
            childColumns = ["run_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(
            name = "idx_results_run_kind_chunk",
            value = ["run_id", "result_kind", "chunk_index"],
            unique = true,
        ),
    ],
)
data class SimulationResultEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "run_id")
    val runId: String,
    @ColumnInfo(name = "result_kind")
    val resultKind: String,
    @ColumnInfo(name = "chunk_index")
    val chunkIndex: Int = 0,
    @ColumnInfo(name = "tick_start")
    val tickStart: Int,
    @ColumnInfo(name = "tick_end")
    val tickEnd: Int,
    @ColumnInfo(name = "payload_json")
    val payloadJson: String,
    @ColumnInfo(name = "byte_size")
    val byteSize: Int,
)

