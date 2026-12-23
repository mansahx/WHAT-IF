package com.whatif.feature.variables

import com.whatif.core.model.EventDef
import com.whatif.core.model.RuleDef
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableType
import com.whatif.core.simulation.engine.VariableEngine
import com.whatif.domain.repository.EventRepository
import com.whatif.domain.repository.RuleRepository
import com.whatif.domain.repository.VariableRepository
import com.whatif.domain.usecase.model.DeleteVariableSafelyUseCase
import com.whatif.domain.usecase.model.InspectVariableDeletionImpactUseCase
import com.whatif.domain.usecase.model.ObserveVariableDependencyGraphUseCase
import com.whatif.domain.usecase.model.ObserveVariablesUseCase
import com.whatif.domain.usecase.model.SaveVariableUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VariablesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(testDispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `variablesViewModel validates draft, saves typed variable, and filters list`() = runTest(testDispatcher) {
        val varRepo = FakeVarRepo()
        val ruleRepo = FakeRuleRepo()
        val eventRepo = FakeEventRepo()
        val engine = VariableEngine()

        val vm = VariablesViewModel(
            observeVariables = ObserveVariablesUseCase(varRepo),
            observeDependencyGraph = ObserveVariableDependencyGraphUseCase(varRepo, ruleRepo, eventRepo, engine),
            saveVariable = SaveVariableUseCase(varRepo, engine),
            inspectDeletionImpact = InspectVariableDeletionImpactUseCase(ruleRepo, eventRepo, engine),
            deleteVariableSafely = DeleteVariableSafelyUseCase(varRepo, InspectVariableDeletionImpactUseCase(ruleRepo, eventRepo, engine)),
        )

        vm.load("s1")
        advanceUntilIdle()

        vm.onOpenAddEditor()
        assertNotNull(vm.uiState.value.editorDraft)

        // Blank name should produce validation error and keep sheet open
        vm.onSaveDraft()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.editorDraft!!.errors.isNotEmpty())

        // Valid percentage variable
        vm.updateDraft {
            it.copy(
                name = "Public Trust",
                type = VariableType.PERCENTAGE,
                numericInitialInput = "65",
                minBoundInput = "0",
                maxBoundInput = "100",
            )
        }
        vm.onSaveDraft()
        advanceUntilIdle()

        assertNull(vm.uiState.value.editorDraft)
        assertEquals(1, vm.uiState.value.variables.size)
        assertEquals("Public Trust", vm.uiState.value.variables.first().name)

        vm.onFilterSelected(VariableFilter.LOGIC_STATE)
        assertEquals(0, vm.uiState.value.filteredVariables.size)
    }

    private class FakeVarRepo : VariableRepository {
        private val items = MutableStateFlow<List<VariableDef>>(emptyList())
        override fun observeVariables(scenarioId: String): Flow<List<VariableDef>> = items
        override suspend fun getVariables(scenarioId: String): List<VariableDef> = items.value
        override suspend fun upsertVariable(variable: VariableDef) {
            items.value = items.value.filterNot { it.id == variable.id } + variable
        }
        override suspend fun deleteVariableAndDisableDependents(
            scenarioId: String,
            variableId: String,
            dependentRuleIds: List<String>,
            dependentEventIds: List<String>,
        ) {
            items.value = items.value.filterNot { it.id == variableId }
        }
    }

    private class FakeRuleRepo : RuleRepository {
        private val items = MutableStateFlow<List<RuleDef>>(emptyList())
        override fun observeRules(scenarioId: String): Flow<List<RuleDef>> = items
        override suspend fun getRules(scenarioId: String): List<RuleDef> = items.value
        override suspend fun upsertRule(rule: RuleDef) = Unit
        override suspend fun updateRulesOrder(scenarioId: String, orderedRules: List<RuleDef>) = Unit
        override suspend fun deleteRule(scenarioId: String, ruleId: String) = Unit
    }

    private class FakeEventRepo : EventRepository {
        private val items = MutableStateFlow<List<EventDef>>(emptyList())
        override fun observeEvents(scenarioId: String): Flow<List<EventDef>> = items
        override suspend fun getEvents(scenarioId: String): List<EventDef> = items.value
        override suspend fun upsertEvent(event: EventDef) = Unit
        override suspend fun deleteEvent(scenarioId: String, eventId: String) = Unit
    }
}

