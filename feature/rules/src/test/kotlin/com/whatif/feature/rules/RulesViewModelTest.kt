package com.whatif.feature.rules

import com.whatif.core.model.RuleDef
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableType
import com.whatif.core.model.VariableValue
import com.whatif.core.simulation.validation.RuleValidator
import com.whatif.domain.repository.RuleRepository
import com.whatif.domain.repository.VariableRepository
import com.whatif.domain.usecase.model.DeleteRuleUseCase
import com.whatif.domain.usecase.model.ObserveRulesUseCase
import com.whatif.domain.usecase.model.ObserveVariablesUseCase
import com.whatif.domain.usecase.model.ReorderRulePriorityUseCase
import com.whatif.domain.usecase.model.SaveRuleUseCase
import com.whatif.domain.usecase.model.ToggleRuleEnabledUseCase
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RulesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(testDispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `rulesViewModel saves validated rule, toggles enabled state, and deletes cleanly`() = runTest(testDispatcher) {
        val v1 = VariableDef("v1", "s1", "Savings", "", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(1000.0))
        val varRepo = FakeVarRepo(listOf(v1))
        val ruleRepo = FakeRuleRepo()

        val vm = RulesViewModel(
            observeVariables = ObserveVariablesUseCase(varRepo),
            observeRules = ObserveRulesUseCase(ruleRepo),
            saveRule = SaveRuleUseCase(ruleRepo, varRepo, RuleValidator()),
            toggleRuleEnabled = ToggleRuleEnabledUseCase(ruleRepo),
            reorderRulePriority = ReorderRulePriorityUseCase(ruleRepo),
            deleteRule = DeleteRuleUseCase(ruleRepo),
        )

        vm.load("s1")
        advanceUntilIdle()

        vm.onOpenAddRule(isStateTransition = false)
        vm.updateDraft {
            it.copy(
                name = "Monthly Interest",
                actionTargetVarId = "v1",
                actionLiteralInput = "50",
            )
        }
        vm.onSaveDraft()
        advanceUntilIdle()

        assertNull(vm.uiState.value.editorDraft)
        assertEquals(1, vm.uiState.value.rules.size)
        val saved = vm.uiState.value.rules.first()
        assertTrue(saved.isEnabled)

        vm.onToggleEnabled(saved, false)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.rules.first().isEnabled)

        vm.onRequestDelete(saved)
        vm.onConfirmDelete()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.rules.isEmpty())
    }

    private class FakeVarRepo(initial: List<VariableDef>) : VariableRepository {
        private val items = MutableStateFlow(initial)
        override fun observeVariables(scenarioId: String): Flow<List<VariableDef>> = items
        override suspend fun getVariables(scenarioId: String): List<VariableDef> = items.value
        override suspend fun upsertVariable(variable: VariableDef) = Unit
        override suspend fun deleteVariableAndDisableDependents(
            scenarioId: String,
            variableId: String,
            dependentRuleIds: List<String>,
            dependentEventIds: List<String>,
        ) = Unit
    }

    private class FakeRuleRepo : RuleRepository {
        private val items = MutableStateFlow<List<RuleDef>>(emptyList())
        override fun observeRules(scenarioId: String): Flow<List<RuleDef>> = items
        override suspend fun getRules(scenarioId: String): List<RuleDef> = items.value
        override suspend fun upsertRule(rule: RuleDef) {
            items.value = items.value.filterNot { it.id == rule.id } + rule
        }
        override suspend fun updateRulesOrder(scenarioId: String, orderedRules: List<RuleDef>) {
            items.value = orderedRules
        }
        override suspend fun deleteRule(scenarioId: String, ruleId: String) {
            items.value = items.value.filterNot { it.id == ruleId }
        }
    }
}

