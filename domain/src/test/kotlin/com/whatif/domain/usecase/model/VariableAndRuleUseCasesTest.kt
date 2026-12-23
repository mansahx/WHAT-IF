package com.whatif.domain.usecase.model

import com.whatif.core.model.ActionNode
import com.whatif.core.model.ActionOperator
import com.whatif.core.model.EventDef
import com.whatif.core.model.OperandRef
import com.whatif.core.model.RuleDef
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableType
import com.whatif.core.model.VariableValue
import com.whatif.core.simulation.engine.VariableEngine
import com.whatif.core.simulation.validation.RuleValidator
import com.whatif.domain.repository.EventRepository
import com.whatif.domain.repository.RuleRepository
import com.whatif.domain.repository.VariableRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VariableAndRuleUseCasesTest {

    @Test
    fun `deleteVariableSafely disables dependent rules atomically`() = runTest {
        val varRepo = InMemoryVariableRepo()
        val ruleRepo = InMemoryRuleRepo()
        val eventRepo = InMemoryEventRepo()
        varRepo.onDisableRules = { ruleRepo.disableIds(it) }
        val engine = VariableEngine()

        val saveVar = SaveVariableUseCase(varRepo, engine)
        val saveRule = SaveRuleUseCase(ruleRepo, varRepo, RuleValidator())
        val inspectImpact = InspectVariableDeletionImpactUseCase(ruleRepo, eventRepo, engine)
        val deleteSafely = DeleteVariableSafelyUseCase(varRepo, inspectImpact)

        val v1 = VariableDef("v1", "s1", "Savings", "", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(1000.0))
        assertEquals(ModelEditResult.Success, saveVar(v1))

        val r1 = RuleDef(
            id = "r1",
            scenarioId = "s1",
            name = "Grow Savings",
            isEnabled = true,
            actions = listOf(ActionNode("v1", ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(50.0)))),
        )
        assertEquals(ModelEditResult.Success, saveRule(r1))

        val impact = deleteSafely("s1", "v1")
        assertEquals(1, impact.dependentRules.size)
        assertTrue(varRepo.getVariables("s1").isEmpty())
        assertFalse(ruleRepo.getRules("s1").first().isEnabled)
    }

    @Test
    fun `reorderRulePriority updates deterministic priority indices`() = runTest {
        val ruleRepo = InMemoryRuleRepo()
        val reorder = ReorderRulePriorityUseCase(ruleRepo)

        val r1 = RuleDef("r1", "s1", "First", priority = 10, orderIndex = 0)
        val r2 = RuleDef("r2", "s1", "Second", priority = 20, orderIndex = 1)
        ruleRepo.upsertRule(r1)
        ruleRepo.upsertRule(r2)

        reorder("s1", listOf(r1, r2), fromIndex = 1, toIndex = 0)
        val updated = ruleRepo.getRules("s1")
        assertEquals("r2", updated[0].id)
        assertEquals(10, updated[0].priority)
        assertEquals("r1", updated[1].id)
        assertEquals(20, updated[1].priority)
    }

    private class InMemoryVariableRepo : VariableRepository {
        private val state = MutableStateFlow<List<VariableDef>>(emptyList())
        override fun observeVariables(scenarioId: String): Flow<List<VariableDef>> = state
        override suspend fun getVariables(scenarioId: String): List<VariableDef> = state.value
        override suspend fun upsertVariable(variable: VariableDef) {
            state.value = state.value.filterNot { it.id == variable.id } + variable
        }
        var disabledRuleIds: List<String> = emptyList()
        override suspend fun deleteVariableAndDisableDependents(
            scenarioId: String,
            variableId: String,
            dependentRuleIds: List<String>,
            dependentEventIds: List<String>,
        ) {
            disabledRuleIds = dependentRuleIds
            state.value = state.value.filterNot { it.id == variableId }
            onDisableRules(dependentRuleIds)
        }
        var onDisableRules: (List<String>) -> Unit = {}
    }

    private class InMemoryRuleRepo : RuleRepository {
        private val state = MutableStateFlow<List<RuleDef>>(emptyList())
        override fun observeRules(scenarioId: String): Flow<List<RuleDef>> = state
        override suspend fun getRules(scenarioId: String): List<RuleDef> = state.value.sortedBy { it.priority }
        override suspend fun upsertRule(rule: RuleDef) {
            state.value = state.value.filterNot { it.id == rule.id } + rule
        }
        override suspend fun updateRulesOrder(scenarioId: String, orderedRules: List<RuleDef>) {
            state.value = orderedRules
        }
        override suspend fun deleteRule(scenarioId: String, ruleId: String) {
            state.value = state.value.filterNot { it.id == ruleId }
        }
        fun disableIds(ids: List<String>) {
            state.value = state.value.map { if (it.id in ids) it.copy(isEnabled = false) else it }
        }
    }

    private class InMemoryEventRepo : EventRepository {
        private val state = MutableStateFlow<List<EventDef>>(emptyList())
        override fun observeEvents(scenarioId: String): Flow<List<EventDef>> = state
        override suspend fun getEvents(scenarioId: String): List<EventDef> = state.value
        override suspend fun upsertEvent(event: EventDef) {
            state.value = state.value.filterNot { it.id == event.id } + event
        }
        override suspend fun deleteEvent(scenarioId: String, eventId: String) {
            state.value = state.value.filterNot { it.id == eventId }
        }
    }
}
