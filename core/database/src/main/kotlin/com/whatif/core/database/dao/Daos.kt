package com.whatif.core.database.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.whatif.core.database.entity.EventEntity
import com.whatif.core.database.entity.RuleEntity
import com.whatif.core.database.entity.ScenarioBranchEntity
import com.whatif.core.database.entity.ScenarioEntity
import com.whatif.core.database.entity.SimulationResultEntity
import com.whatif.core.database.entity.SimulationRunEntity
import com.whatif.core.database.entity.TimelineEntity
import com.whatif.core.database.entity.VariableEntity
import kotlinx.coroutines.flow.Flow

data class ScenarioWithCountsRow(
    @Embedded val scenario: ScenarioEntity,
    @ColumnInfo(name = "variable_count") val variableCount: Int,
    @ColumnInfo(name = "rule_count") val ruleCount: Int,
    @ColumnInfo(name = "event_count") val eventCount: Int,
    @ColumnInfo(name = "branch_count") val branchCount: Int,
    @ColumnInfo(name = "run_count") val runCount: Int,
)

@Dao
interface ScenarioDao {

    @Query(
        """
        SELECT s.*,
               (SELECT COUNT(*) FROM variables v WHERE v.scenario_id = s.id) AS variable_count,
               (SELECT COUNT(*) FROM rules r WHERE r.scenario_id = s.id) AS rule_count,
               (SELECT COUNT(*) FROM events e WHERE e.scenario_id = s.id) AS event_count,
               (SELECT COUNT(*) FROM scenario_branches b
                    INNER JOIN timelines t ON b.timeline_id = t.id
                    WHERE t.scenario_id = s.id) AS branch_count,
               (SELECT COUNT(*) FROM simulation_runs sr WHERE sr.scenario_id = s.id) AS run_count
        FROM scenarios s
        WHERE s.is_archived = :archived
        ORDER BY s.updated_at DESC
        """,
    )
    fun observeScenarioSummaries(archived: Boolean = false): Flow<List<ScenarioWithCountsRow>>

    @Query(
        """
        SELECT s.*,
               (SELECT COUNT(*) FROM variables v WHERE v.scenario_id = s.id) AS variable_count,
               (SELECT COUNT(*) FROM rules r WHERE r.scenario_id = s.id) AS rule_count,
               (SELECT COUNT(*) FROM events e WHERE e.scenario_id = s.id) AS event_count,
               (SELECT COUNT(*) FROM scenario_branches b
                    INNER JOIN timelines t ON b.timeline_id = t.id
                    WHERE t.scenario_id = s.id) AS branch_count,
               (SELECT COUNT(*) FROM simulation_runs sr WHERE sr.scenario_id = s.id) AS run_count
        FROM scenarios s
        WHERE s.id = :scenarioId
        LIMIT 1
        """,
    )
    fun observeScenarioSummary(scenarioId: String): Flow<ScenarioWithCountsRow?>

    @Query("SELECT * FROM scenarios WHERE id = :scenarioId LIMIT 1")
    suspend fun getById(scenarioId: String): ScenarioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(scenario: ScenarioEntity)

    @Update
    suspend fun update(scenario: ScenarioEntity)

    @Query("UPDATE scenarios SET is_archived = :archived, updated_at = :updatedAt WHERE id = :scenarioId")
    suspend fun setArchived(scenarioId: String, archived: Boolean, updatedAt: Long)

    @Query("UPDATE scenarios SET updated_at = :updatedAt WHERE id = :scenarioId")
    suspend fun touchUpdatedAt(scenarioId: String, updatedAt: Long)

    @Query("DELETE FROM scenarios WHERE id = :scenarioId")
    suspend fun deleteById(scenarioId: String)
}

@Dao
interface VariableDao {
    @Query("SELECT * FROM variables WHERE scenario_id = :scenarioId ORDER BY order_index ASC, name ASC")
    fun observeByScenario(scenarioId: String): Flow<List<VariableEntity>>

    @Query("SELECT * FROM variables WHERE scenario_id = :scenarioId ORDER BY order_index ASC, name ASC")
    suspend fun getByScenario(scenarioId: String): List<VariableEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(variables: List<VariableEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(variable: VariableEntity)

    @Query("DELETE FROM variables WHERE id = :variableId")
    suspend fun deleteById(variableId: String)
}

@Dao
interface RuleDao {
    @Query("SELECT * FROM rules WHERE scenario_id = :scenarioId ORDER BY priority ASC, order_index ASC, id ASC")
    fun observeByScenario(scenarioId: String): Flow<List<RuleEntity>>

    @Query("SELECT * FROM rules WHERE scenario_id = :scenarioId ORDER BY priority ASC, order_index ASC, id ASC")
    suspend fun getByScenario(scenarioId: String): List<RuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<RuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rule: RuleEntity)

    @Query("UPDATE rules SET is_enabled = 0 WHERE id IN (:ruleIds)")
    suspend fun disableByIds(ruleIds: List<String>)

    @Query("DELETE FROM rules WHERE id = :ruleId")
    suspend fun deleteById(ruleId: String)
}

@Dao
interface EventDao {
    @Query("SELECT * FROM events WHERE scenario_id = :scenarioId ORDER BY priority ASC, id ASC")
    fun observeByScenario(scenarioId: String): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE scenario_id = :scenarioId ORDER BY priority ASC, id ASC")
    suspend fun getByScenario(scenarioId: String): List<EventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<EventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(event: EventEntity)

    @Query("UPDATE events SET is_enabled = 0 WHERE id IN (:eventIds)")
    suspend fun disableByIds(eventIds: List<String>)

    @Query("DELETE FROM events WHERE id = :eventId")
    suspend fun deleteById(eventId: String)
}

@Dao
interface TimelineBranchDao {
    @Query("SELECT * FROM timelines WHERE scenario_id = :scenarioId ORDER BY created_at ASC")
    fun observeTimelines(scenarioId: String): Flow<List<TimelineEntity>>

    @Query("SELECT * FROM timelines WHERE scenario_id = :scenarioId ORDER BY created_at ASC LIMIT 1")
    suspend fun getPrimaryTimeline(scenarioId: String): TimelineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimeline(timeline: TimelineEntity)

    @Query("SELECT * FROM scenario_branches WHERE timeline_id = :timelineId ORDER BY fork_tick ASC, created_at ASC")
    fun observeBranches(timelineId: String): Flow<List<ScenarioBranchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBranch(branch: ScenarioBranchEntity)

    @Query("DELETE FROM scenario_branches WHERE id = :branchId")
    suspend fun deleteBranchById(branchId: String)
}

@Dao
interface SimulationRunDao {
    @Query("SELECT * FROM simulation_runs WHERE scenario_id = :scenarioId ORDER BY executed_at DESC")
    fun observeRunsByScenario(scenarioId: String): Flow<List<SimulationRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRun(run: SimulationRunEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResultChunks(chunks: List<SimulationResultEntity>)

    @Query("SELECT * FROM simulation_results WHERE run_id = :runId AND result_kind = :kind ORDER BY chunk_index ASC")
    suspend fun getResultChunks(runId: String, kind: String): List<SimulationResultEntity>

    @Query("SELECT COALESCE(SUM(byte_size), 0) FROM simulation_results")
    fun observeTotalResultBytes(): Flow<Long>

    @Query("DELETE FROM simulation_runs WHERE id = :runId")
    suspend fun deleteRunById(runId: String)
}

