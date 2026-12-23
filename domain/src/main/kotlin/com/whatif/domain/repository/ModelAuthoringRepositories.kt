package com.whatif.domain.repository

import com.whatif.core.model.EventDef
import com.whatif.core.model.RuleDef
import com.whatif.core.model.VariableDef
import kotlinx.coroutines.flow.Flow

interface VariableRepository {
    fun observeVariables(scenarioId: String): Flow<List<VariableDef>>
    suspend fun getVariables(scenarioId: String): List<VariableDef>
    suspend fun upsertVariable(variable: VariableDef)
    suspend fun deleteVariableAndDisableDependents(
        scenarioId: String,
        variableId: String,
        dependentRuleIds: List<String>,
        dependentEventIds: List<String>,
    )
}

interface RuleRepository {
    fun observeRules(scenarioId: String): Flow<List<RuleDef>>
    suspend fun getRules(scenarioId: String): List<RuleDef>
    suspend fun upsertRule(rule: RuleDef)
    suspend fun updateRulesOrder(scenarioId: String, orderedRules: List<RuleDef>)
    suspend fun deleteRule(scenarioId: String, ruleId: String)
}

interface EventRepository {
    fun observeEvents(scenarioId: String): Flow<List<EventDef>>
    suspend fun getEvents(scenarioId: String): List<EventDef>
    suspend fun upsertEvent(event: EventDef)
    suspend fun deleteEvent(scenarioId: String, eventId: String)
}

