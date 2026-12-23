package com.whatif.data.repository

import com.whatif.core.model.EventTriggerConfig
import com.whatif.core.model.OperandRef
import com.whatif.core.model.Predicate
import com.whatif.data.mapper.toEntity
import com.whatif.data.mapper.toModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CuratedTemplateBundleAndMapperTest {

    private val catalog = OfflineTemplateCatalogRepository()
    private val bundleProvider = CuratedTemplateBundleProvider()

    @Test
    fun `all 8 curated templates have valid bundles with zero dangling variable references and exact catalog counts`() =
        runTest {
            val overviews = catalog.observeTemplateOverviews().first()
            assertEquals(8, overviews.size)

            for (overview in overviews) {
                val bundle = bundleProvider.buildCloneableBundle(overview.id, nowEpochMs = 1_700_000_000_000L)
                assertNotNull("Missing bundle for ${overview.id}", bundle)
                bundle!!

                assertEquals(overview.variableCount, bundle.variables.size)
                assertEquals(overview.ruleCount, bundle.rules.size)
                assertEquals(overview.eventCount, bundle.events.size)

                // Unique variable names (case-insensitive)
                val distinctNames = bundle.variables.map { it.name.lowercase() }.toSet()
                assertEquals("Duplicate variable name in ${overview.id}", bundle.variables.size, distinctNames.size)

                val validVarIds = bundle.variables.map { it.id }.toSet()

                // Verify all bounds
                for (v in bundle.variables) {
                    if (v.minBound != null && v.maxBound != null) {
                        assertTrue("Invalid bounds for ${v.name}", v.minBound!! <= v.maxBound!!)
                    }
                    // Verify round-trip entity mapping
                    assertEquals(v, v.toEntity().toModel())
                }

                // Verify all rules reference only valid variables & map cleanly
                for (r in bundle.rules) {
                    r.stateTransitionConfig?.let { fsm ->
                        assertTrue("Dangling FSM var in ${r.name}", fsm.targetVariableId in validVarIds)
                    }
                    assertConditionRefsValid(r.conditionGroup.predicates, validVarIds)
                    for (action in r.actions) {
                        assertTrue("Dangling action target in ${r.name}", action.targetVariableId in validVarIds)
                        if (action.operand is OperandRef.ScaledVariable) {
                            assertTrue(
                                "Dangling operand var in ${r.name}",
                                (action.operand as OperandRef.ScaledVariable).variableId in validVarIds,
                            )
                        }
                    }
                    assertEquals(r, r.toEntity().toModel())
                }

                // Verify all events reference only valid variables & map cleanly
                for (e in bundle.events) {
                    when (val trig = e.triggerConfig) {
                        is EventTriggerConfig.Conditional -> assertConditionRefsValid(trig.conditionGroup.predicates, validVarIds)
                        is EventTriggerConfig.Probabilistic -> assertConditionRefsValid(trig.precondition.predicates, validVarIds)
                        is EventTriggerConfig.Scheduled -> Unit
                    }
                    for (action in e.actions) {
                        assertTrue("Dangling event target in ${e.name}", action.targetVariableId in validVarIds)
                    }
                    assertEquals(e, e.toEntity().toModel())
                }

                // Verify scenario entity round-trip mapping
                assertEquals(bundle.scenario, bundle.scenario.toEntity().toModel())
            }
        }

    @Test
    fun `cloning same template twice yields completely independent UUIDs`() {
        val first = bundleProvider.buildCloneableBundle("tpl_pp_masters_abroad", 100L)!!
        val second = bundleProvider.buildCloneableBundle("tpl_pp_masters_abroad", 200L)!!

        assertNotEquals(first.scenario.id, second.scenario.id)
        val firstVarIds = first.variables.map { it.id }.toSet()
        val secondVarIds = second.variables.map { it.id }.toSet()
        assertTrue(firstVarIds.intersect(secondVarIds).isEmpty())
    }

    private fun assertConditionRefsValid(predicates: List<Predicate>, validVarIds: Set<String>) {
        for (p in predicates) {
            when (p) {
                is Predicate.VariableVsConstant -> assertTrue(p.variableId in validVarIds)
                is Predicate.VariableVsVariable -> {
                    assertTrue(p.leftVariableId in validVarIds)
                    assertTrue(p.rightVariableId in validVarIds)
                }
                is Predicate.TickComparison, is Predicate.TickModulo -> Unit
            }
        }
    }
}

