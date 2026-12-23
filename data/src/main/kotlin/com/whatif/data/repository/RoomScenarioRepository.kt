package com.whatif.data.repository

import androidx.room.withTransaction
import com.whatif.core.common.dispatchers.IoDispatcher
import com.whatif.core.database.WhatIfDatabase
import com.whatif.core.database.dao.EventDao
import com.whatif.core.database.dao.RuleDao
import com.whatif.core.database.dao.ScenarioDao
import com.whatif.core.database.dao.TimelineBranchDao
import com.whatif.core.database.dao.VariableDao
import com.whatif.core.database.entity.ScenarioBranchEntity
import com.whatif.core.database.entity.TimelineEntity
import com.whatif.core.model.ActionNode
import com.whatif.core.model.ConditionGroup
import com.whatif.core.model.EventTriggerConfig
import com.whatif.core.model.OperandRef
import com.whatif.core.model.Predicate
import com.whatif.core.model.Scenario
import com.whatif.core.model.ScenarioBundle
import com.whatif.core.model.ScenarioSummary
import com.whatif.data.mapper.toEntity
import com.whatif.data.mapper.toModel
import com.whatif.data.mapper.toSummary
import com.whatif.domain.repository.CreateScenarioRequest
import com.whatif.domain.repository.ScenarioRepository
import com.whatif.domain.repository.UpdateScenarioRequest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomScenarioRepository @Inject constructor(
    private val database: WhatIfDatabase,
    private val scenarioDao: ScenarioDao,
    private val variableDao: VariableDao,
    private val ruleDao: RuleDao,
    private val eventDao: EventDao,
    private val timelineBranchDao: TimelineBranchDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ScenarioRepository {

    override fun observeScenarioSummaries(includeArchived: Boolean): Flow<List<ScenarioSummary>> =
        scenarioDao.observeScenarioSummaries(archived = includeArchived)
            .map { rows -> rows.map { it.toSummary() } }
            .flowOn(ioDispatcher)

    override fun observeScenarioSummary(scenarioId: String): Flow<ScenarioSummary?> =
        scenarioDao.observeScenarioSummary(scenarioId)
            .map { it?.toSummary() }
            .flowOn(ioDispatcher)

    override suspend fun getScenario(scenarioId: String): Scenario? = withContext(ioDispatcher) {
        scenarioDao.getById(scenarioId)?.toModel()
    }

    override suspend fun createScenario(request: CreateScenarioRequest): Scenario =
        withContext(ioDispatcher) {
            val now = System.currentTimeMillis()
            val scenarioId = UUID.randomUUID().toString()
            val timelineId = UUID.randomUUID().toString()
            val rootBranchId = UUID.randomUUID().toString()

            val scenario = Scenario(
                id = scenarioId,
                title = request.title,
                description = request.description,
                mode = request.mode,
                tags = request.tags,
                timeUnitLabel = request.timeUnitLabel,
                maxTicks = request.maxTicks,
                defaultSeed = request.defaultSeed,
                assumptionsNotes = request.assumptionsNotes,
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            )

            database.withTransaction {
                scenarioDao.upsert(scenario.toEntity())
                timelineBranchDao.upsertTimeline(
                    TimelineEntity(
                        id = timelineId,
                        scenarioId = scenarioId,
                        name = "Primary Timeline",
                        activeBranchId = rootBranchId,
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
                timelineBranchDao.upsertBranch(
                    ScenarioBranchEntity(
                        id = rootBranchId,
                        timelineId = timelineId,
                        parentBranchId = null,
                        name = "Main Timeline",
                        forkTick = 0,
                        branchSeed = request.defaultSeed,
                        createdAt = now,
                    ),
                )
            }
            scenario
        }

    override suspend fun updateScenario(request: UpdateScenarioRequest): Scenario? =
        withContext(ioDispatcher) {
            val existing = scenarioDao.getById(request.id)?.toModel() ?: return@withContext null
            val updated = existing.copy(
                title = request.title,
                description = request.description,
                tags = request.tags,
                timeUnitLabel = request.timeUnitLabel,
                maxTicks = request.maxTicks,
                defaultSeed = request.defaultSeed,
                assumptionsNotes = request.assumptionsNotes,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            scenarioDao.update(updated.toEntity())
            updated
        }

    override suspend fun duplicateScenario(scenarioId: String): Scenario? =
        withContext(ioDispatcher) {
            val original = scenarioDao.getById(scenarioId)?.toModel() ?: return@withContext null
            val originalVars = variableDao.getByScenario(scenarioId).map { it.toModel() }
            val originalRules = ruleDao.getByScenario(scenarioId).map { it.toModel() }
            val originalEvents = eventDao.getByScenario(scenarioId).map { it.toModel() }

            val now = System.currentTimeMillis()
            val newScenarioId = UUID.randomUUID().toString()
            val varIdMap = originalVars.associate { it.id to UUID.randomUUID().toString() }

            val copiedScenario = original.copy(
                id = newScenarioId,
                title = "${original.title} (Copy)".take(100),
                isArchived = false,
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            )

            val copiedVars = originalVars.map { v ->
                v.copy(id = varIdMap.getValue(v.id), scenarioId = newScenarioId)
            }
            val copiedRules = originalRules.map { r ->
                r.copy(
                    id = UUID.randomUUID().toString(),
                    scenarioId = newScenarioId,
                    stateTransitionConfig = r.stateTransitionConfig?.let { fsm ->
                        fsm.copy(targetVariableId = varIdMap[fsm.targetVariableId] ?: fsm.targetVariableId)
                    },
                    conditionGroup = remapConditionGroup(r.conditionGroup, varIdMap),
                    actions = r.actions.map { remapAction(it, varIdMap) },
                )
            }
            val copiedEvents = originalEvents.map { e ->
                e.copy(
                    id = UUID.randomUUID().toString(),
                    scenarioId = newScenarioId,
                    triggerConfig = remapEventTrigger(e.triggerConfig, varIdMap),
                    actions = e.actions.map { remapAction(it, varIdMap) },
                )
            }

            insertScenarioBundle(
                ScenarioBundle(
                    scenario = copiedScenario,
                    variables = copiedVars,
                    rules = copiedRules,
                    events = copiedEvents,
                ),
            )
        }

    override suspend fun setScenarioArchived(scenarioId: String, archived: Boolean) =
        withContext(ioDispatcher) {
            scenarioDao.setArchived(scenarioId, archived, System.currentTimeMillis())
        }

    override suspend fun deleteScenario(scenarioId: String) = withContext(ioDispatcher) {
        scenarioDao.deleteById(scenarioId)
    }

    override suspend fun insertScenarioBundle(bundle: ScenarioBundle): Scenario =
        withContext(ioDispatcher) {
            val now = bundle.scenario.createdAtEpochMs.takeIf { it > 0L } ?: System.currentTimeMillis()
            val timelineId = UUID.randomUUID().toString()
            val rootBranchId = UUID.randomUUID().toString()

            database.withTransaction {
                scenarioDao.upsert(bundle.scenario.toEntity(bundle.stopConditions))
                if (bundle.variables.isNotEmpty()) {
                    variableDao.insertAll(bundle.variables.map { it.toEntity() })
                }
                if (bundle.rules.isNotEmpty()) {
                    ruleDao.insertAll(bundle.rules.map { it.toEntity() })
                }
                if (bundle.events.isNotEmpty()) {
                    eventDao.insertAll(bundle.events.map { it.toEntity() })
                }
                timelineBranchDao.upsertTimeline(
                    TimelineEntity(
                        id = timelineId,
                        scenarioId = bundle.scenario.id,
                        name = "Primary Timeline",
                        activeBranchId = rootBranchId,
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
                timelineBranchDao.upsertBranch(
                    ScenarioBranchEntity(
                        id = rootBranchId,
                        timelineId = timelineId,
                        parentBranchId = null,
                        name = "Main Timeline",
                        forkTick = 0,
                        branchSeed = bundle.scenario.defaultSeed,
                        createdAt = now,
                    ),
                )
            }
            bundle.scenario
        }

    private fun remapConditionGroup(group: ConditionGroup, varIdMap: Map<String, String>): ConditionGroup =
        group.copy(
            predicates = group.predicates.map { pred ->
                when (pred) {
                    is Predicate.VariableVsConstant -> pred.copy(
                        variableId = varIdMap[pred.variableId] ?: pred.variableId,
                    )
                    is Predicate.VariableVsVariable -> pred.copy(
                        leftVariableId = varIdMap[pred.leftVariableId] ?: pred.leftVariableId,
                        rightVariableId = varIdMap[pred.rightVariableId] ?: pred.rightVariableId,
                    )
                    is Predicate.TickComparison -> pred
                    is Predicate.TickModulo -> pred
                }
            },
        )

    private fun remapAction(action: ActionNode, varIdMap: Map<String, String>): ActionNode =
        action.copy(
            targetVariableId = varIdMap[action.targetVariableId] ?: action.targetVariableId,
            operand = when (val op = action.operand) {
                is OperandRef.ScaledVariable -> op.copy(
                    variableId = varIdMap[op.variableId] ?: op.variableId,
                )
                else -> op
            },
        )

    private fun remapEventTrigger(
        trigger: EventTriggerConfig,
        varIdMap: Map<String, String>,
    ): EventTriggerConfig = when (trigger) {
        is EventTriggerConfig.Scheduled -> trigger
        is EventTriggerConfig.Conditional -> trigger.copy(
            conditionGroup = remapConditionGroup(trigger.conditionGroup, varIdMap),
        )
        is EventTriggerConfig.Probabilistic -> trigger.copy(
            precondition = remapConditionGroup(trigger.precondition, varIdMap),
        )
    }
}

