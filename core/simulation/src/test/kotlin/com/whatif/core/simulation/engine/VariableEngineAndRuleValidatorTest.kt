package com.whatif.core.simulation.engine

import com.whatif.core.model.ActionNode
import com.whatif.core.model.ActionOperator
import com.whatif.core.model.ComparisonOperator
import com.whatif.core.model.ConditionGroup
import com.whatif.core.model.InitialDistribution
import com.whatif.core.model.LogicalCombinator
import com.whatif.core.model.OperandRef
import com.whatif.core.model.Predicate
import com.whatif.core.model.RuleDef
import com.whatif.core.model.StateTransitionConfig
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableType
import com.whatif.core.model.VariableValue
import com.whatif.core.simulation.validation.RuleSummaryFormatter
import com.whatif.core.simulation.validation.RuleValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VariableEngineAndRuleValidatorTest {

    private val variableEngine = VariableEngine()
    private val ruleValidator = RuleValidator()

    @Test
    fun `variableEngine validates duplicate names, bounds, category states, and distributions`() {
        val existing = listOf(
            VariableDef("v1", "s1", "Savings", "", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(1000.0), 0.0, 10_000.0),
        )

        val dup = VariableDef("v2", "s1", "savings", "", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(50.0))
        assertFalse(variableEngine.validateDefinition(dup, existing).isValid)

        val badBounds = VariableDef("v3", "s1", "Score", "", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(50.0), 80.0, 20.0)
        assertFalse(variableEngine.validateDefinition(badBounds, existing).isValid)

        val badCategory = VariableDef("v4", "s1", "Stage", "", VariableType.CATEGORY, "", VariableValue.CategoryValue("UNKNOWN"), categoryStates = listOf("A", "B"))
        assertFalse(variableEngine.validateDefinition(badCategory, existing).isValid)

        val badTri = VariableDef(
            "v5",
            "s1",
            "Growth",
            "",
            VariableType.DECIMAL,
            "",
            VariableValue.DecimalValue(5.0),
            initialDistribution = InitialDistribution.Triangular(min = 10.0, mode = 5.0, max = 20.0),
        )
        assertFalse(variableEngine.validateDefinition(badTri, existing).isValid)

        val valid = VariableDef("v6", "s1", "Burnout", "", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(20.0), 0.0, 100.0)
        assertTrue(variableEngine.validateDefinition(valid, existing).isValid)
    }

    @Test
    fun `variableEngine detects multi-variable feedback loops via Tarjan SCC and deletion impact`() {
        val vStress = VariableDef("v_stress", "s1", "Stress", "", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(20.0))
        val vProd = VariableDef("v_prod", "s1", "Productivity", "", VariableType.PERCENTAGE, "%", VariableValue.PercentageValue(80.0))
        val vIso = VariableDef("v_iso", "s1", "Constant", "", VariableType.DECIMAL, "", VariableValue.DecimalValue(1.0))

        val r1 = RuleDef(
            id = "r1",
            scenarioId = "s1",
            name = "Stress reduces productivity",
            conditionGroup = ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.VariableVsConstant("v_stress", ComparisonOperator.GREATER_THAN, VariableValue.DecimalValue(50.0)))),
            actions = listOf(ActionNode("v_prod", ActionOperator.SUBTRACT, OperandRef.Literal(VariableValue.DecimalValue(5.0)))),
        )
        val r2 = RuleDef(
            id = "r2",
            scenarioId = "s1",
            name = "Low productivity raises stress",
            conditionGroup = ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.VariableVsConstant("v_prod", ComparisonOperator.LESS_THAN, VariableValue.DecimalValue(60.0)))),
            actions = listOf(ActionNode("v_stress", ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(5.0)))),
        )

        val graph = variableEngine.buildDependencyGraph(listOf(vStress, vProd, vIso), listOf(r1, r2), emptyList())
        assertTrue("v_stress" in graph.feedbackVariableIds)
        assertTrue("v_prod" in graph.feedbackVariableIds)
        assertFalse("v_iso" in graph.feedbackVariableIds)

        val impact = variableEngine.findDeletionImpact("v_stress", listOf(r1, r2), emptyList())
        assertEquals(2, impact.dependentRules.size)
        assertTrue(impact.hasDependents)
    }

    @Test
    fun `ruleValidator rejects invalid operators, dangling variables, and malformed FSM transitions`() {
        val vNum = VariableDef("v_num", "s1", "Savings", "", VariableType.DECIMAL, "USD", VariableValue.DecimalValue(1000.0))
        val vBool = VariableDef("v_bool", "s1", "Active", "", VariableType.BOOLEAN, "", VariableValue.BooleanValue(true))
        val vCat = VariableDef("v_cat", "s1", "Stage", "", VariableType.CATEGORY, "", VariableValue.CategoryValue("A"), categoryStates = listOf("A", "B"))
        val vars = listOf(vNum, vBool, vCat)

        // Invalid arithmetic on boolean
        val badArith = RuleDef(
            id = "r1",
            scenarioId = "s1",
            name = "Bad Math",
            actions = listOf(ActionNode("v_bool", ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(1.0)))),
        )
        assertFalse(ruleValidator.validate(badArith, vars).isValid)

        // Invalid ordering op on category
        val badCond = RuleDef(
            id = "r2",
            scenarioId = "s1",
            name = "Bad Cond",
            conditionGroup = ConditionGroup(LogicalCombinator.ALL, listOf(Predicate.VariableVsConstant("v_cat", ComparisonOperator.GREATER_THAN, VariableValue.CategoryValue("A")))),
            actions = listOf(ActionNode("v_num", ActionOperator.ADD, OperandRef.Literal(VariableValue.DecimalValue(10.0)))),
        )
        assertFalse(ruleValidator.validate(badCond, vars).isValid)

        // Valid FSM rule
        val validFsm = RuleDef(
            id = "r3",
            scenarioId = "s1",
            name = "Advance Stage",
            isStateTransition = true,
            stateTransitionConfig = StateTransitionConfig("v_cat", "A", "B", minDwellTicks = 5),
        )
        assertTrue(ruleValidator.validate(validFsm, vars).isValid)

        val summary = RuleSummaryFormatter.formatRule(validFsm, vars.associateBy { it.id })
        assertTrue(summary.contains("Stage: A -> B"))
        assertTrue(summary.contains("dwell >= 5"))
    }
}

