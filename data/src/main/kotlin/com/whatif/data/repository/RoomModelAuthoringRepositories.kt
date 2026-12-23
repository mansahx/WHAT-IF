package com.whatif.data.repository

import androidx.room.withTransaction
import com.whatif.core.common.dispatchers.IoDispatcher
import com.whatif.core.database.WhatIfDatabase
import com.whatif.core.database.dao.EventDao
import com.whatif.core.database.dao.RuleDao
import com.whatif.core.database.dao.ScenarioDao
import com.whatif.core.database.dao.VariableDao
import com.whatif.core.model.EventDef
import com.whatif.core.model.RuleDef
import com.whatif.core.model.VariableDef
import com.whatif.data.mapper.toEntity
import com.whatif.data.mapper.toModel
import com.whatif.domain.repository.EventRepository
import com.whatif.domain.repository.RuleRepository
import com.whatif.domain.repository.VariableRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomVariableRepository @Inject constructor(
    private val database: WhatIfDatabase,
    private val scenarioDao: ScenarioDao,
    private val variableDao: VariableDao,
    private val ruleDao: RuleDao,
    private val eventDao: EventDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : VariableRepository {

    override fun observeVariables(scenarioId: String): Flow<List<VariableDef>> =
        variableDao.observeByScenario(scenarioId)
            .map { list -> list.map { it.toModel() } }
            .flowOn(ioDispatcher)

    override suspend fun getVariables(scenarioId: String): List<VariableDef> =
        withContext(ioDispatcher) {
            variableDao.getByScenario(scenarioId).map { it.toModel() }
        }

    override suspend fun upsertVariable(variable: VariableDef) = withContext(ioDispatcher) {
        database.withTransaction {
            variableDao.upsert(variable.toEntity())
            scenarioDao.touchUpdatedAt(variable.scenarioId, System.currentTimeMillis())
        }
    }

    override suspend fun deleteVariableAndDisableDependents(
        scenarioId: String,
        variableId: String,
        dependentRuleIds: List<String>,
        dependentEventIds: List<String>,
    ) = withContext(ioDispatcher) {
        database.withTransaction {
            if (dependentRuleIds.isNotEmpty()) {
                ruleDao.disableByIds(dependentRuleIds)
            }
            if (dependentEventIds.isNotEmpty()) {
                eventDao.disableByIds(dependentEventIds)
            }
            variableDao.deleteById(variableId)
            scenarioDao.touchUpdatedAt(scenarioId, System.currentTimeMillis())
        }
    }
}

@Singleton
class RoomRuleRepository @Inject constructor(
    private val database: WhatIfDatabase,
    private val scenarioDao: ScenarioDao,
    private val ruleDao: RuleDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : RuleRepository {

    override fun observeRules(scenarioId: String): Flow<List<RuleDef>> =
        ruleDao.observeByScenario(scenarioId)
            .map { list -> list.map { it.toModel() } }
            .flowOn(ioDispatcher)

    override suspend fun getRules(scenarioId: String): List<RuleDef> = withContext(ioDispatcher) {
        ruleDao.getByScenario(scenarioId).map { it.toModel() }
    }

    override suspend fun upsertRule(rule: RuleDef) = withContext(ioDispatcher) {
        database.withTransaction {
            ruleDao.upsert(rule.toEntity())
            scenarioDao.touchUpdatedAt(rule.scenarioId, System.currentTimeMillis())
        }
    }

    override suspend fun updateRulesOrder(scenarioId: String, orderedRules: List<RuleDef>) =
        withContext(ioDispatcher) {
            database.withTransaction {
                ruleDao.insertAll(orderedRules.map { it.toEntity() })
                scenarioDao.touchUpdatedAt(scenarioId, System.currentTimeMillis())
            }
        }

    override suspend fun deleteRule(scenarioId: String, ruleId: String) = withContext(ioDispatcher) {
        database.withTransaction {
            ruleDao.deleteById(ruleId)
            scenarioDao.touchUpdatedAt(scenarioId, System.currentTimeMillis())
        }
    }
}

@Singleton
class RoomEventRepository @Inject constructor(
    private val database: WhatIfDatabase,
    private val scenarioDao: ScenarioDao,
    private val eventDao: EventDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : EventRepository {

    override fun observeEvents(scenarioId: String): Flow<List<EventDef>> =
        eventDao.observeByScenario(scenarioId)
            .map { list -> list.map { it.toModel() } }
            .flowOn(ioDispatcher)

    override suspend fun getEvents(scenarioId: String): List<EventDef> = withContext(ioDispatcher) {
        eventDao.getByScenario(scenarioId).map { it.toModel() }
    }

    override suspend fun upsertEvent(event: EventDef) = withContext(ioDispatcher) {
        database.withTransaction {
            eventDao.upsert(event.toEntity())
            scenarioDao.touchUpdatedAt(event.scenarioId, System.currentTimeMillis())
        }
    }

    override suspend fun deleteEvent(scenarioId: String, eventId: String) = withContext(ioDispatcher) {
        database.withTransaction {
            eventDao.deleteById(eventId)
            scenarioDao.touchUpdatedAt(scenarioId, System.currentTimeMillis())
        }
    }
}

