package com.whatif.domain.usecase.scenario

import com.whatif.core.model.Scenario
import com.whatif.core.model.ScenarioBundle
import com.whatif.core.model.ScenarioMode
import com.whatif.core.model.ScenarioSummary
import com.whatif.domain.repository.CreateScenarioRequest
import com.whatif.domain.repository.ScenarioRepository
import com.whatif.domain.repository.TemplateBundleProvider
import com.whatif.domain.repository.UpdateScenarioRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScenarioUseCasesTest {

    @Test
    fun `createScenario rejects blank title and out-of-range ticks`() = runTest {
        val repo = InMemoryScenarioRepository()
        val useCase = CreateScenarioUseCase(repo)

        val result = useCase(
            CreateScenarioRequest(
                title = "   ",
                timeUnitLabel = "",
                maxTicks = 1500,
            ),
        )

        assertTrue(result is ScenarioActionResult.ValidationError)
        val err = result as ScenarioActionResult.ValidationError
        assertNotNull(err.titleError)
        assertNotNull(err.timeUnitError)
        assertNotNull(err.maxTicksError)
    }

    @Test
    fun `createScenario trims fields and sanitizes duplicate tags`() = runTest {
        val repo = InMemoryScenarioRepository()
        val useCase = CreateScenarioUseCase(repo)

        val result = useCase(
            CreateScenarioRequest(
                title = "  Gravity Shift  ",
                description = "  Test world  ",
                mode = ScenarioMode.INFINITE_WORLDS,
                tags = listOf("Physics", "physics", "  Space  ", ""),
                timeUnitLabel = " Years ",
                maxTicks = 60,
                defaultSeed = 99L,
            ),
        )

        assertTrue(result is ScenarioActionResult.Success)
        val created = (result as ScenarioActionResult.Success).value
        assertEquals("Gravity Shift", created.title)
        assertEquals("Test world", created.description)
        assertEquals("Years", created.timeUnitLabel)
        assertEquals(listOf("Physics", "Space"), created.tags)
    }

    @Test
    fun `updateScenario, duplicateScenario, and deleteScenario work deterministically`() = runTest {
        val repo = InMemoryScenarioRepository()
        val create = CreateScenarioUseCase(repo)
        val update = UpdateScenarioUseCase(repo)
        val duplicate = DuplicateScenarioUseCase(repo)
        val delete = DeleteScenarioUseCase(repo)

        val created = (create(CreateScenarioRequest(title = "Original")) as ScenarioActionResult.Success).value
        val updated = (update(
            UpdateScenarioRequest(
                id = created.id,
                title = "Renamed World",
                description = "Updated desc",
                tags = listOf("macro"),
                timeUnitLabel = "Months",
                maxTicks = 48,
                defaultSeed = 777L,
                assumptionsNotes = "Assumptions",
            ),
        ) as ScenarioActionResult.Success).value

        assertEquals("Renamed World", updated.title)
        assertEquals(48, updated.maxTicks)

        val copy = duplicate(updated.id)
        assertNotNull(copy)
        assertTrue(copy!!.id != updated.id)
        assertEquals("Renamed World (Copy)", copy.title)

        delete(updated.id)
        assertNull(repo.getScenario(updated.id))
        assertNotNull(repo.getScenario(copy.id))
    }

    @Test
    fun `cloneTemplate rejects unknown id and persists valid bundle`() = runTest {
        val repo = InMemoryScenarioRepository()
        val provider = object : TemplateBundleProvider {
            override fun buildCloneableBundle(templateId: String, nowEpochMs: Long): ScenarioBundle? {
                if (templateId != "tpl_valid") return null
                return ScenarioBundle(
                    scenario = Scenario(id = "cloned-1", title = "Cloned Template"),
                    variables = emptyList(),
                    rules = emptyList(),
                    events = emptyList(),
                )
            }
        }
        val clone = CloneTemplateUseCase(provider, repo)

        val missing = clone("tpl_unknown")
        assertTrue(missing is ScenarioActionResult.ValidationError)

        val ok = clone("tpl_valid", nowEpochMs = 1_000L)
        assertTrue(ok is ScenarioActionResult.Success)
        assertEquals("cloned-1", (ok as ScenarioActionResult.Success).value.id)
    }

    private class InMemoryScenarioRepository : ScenarioRepository {
        private val items = MutableStateFlow<Map<String, Scenario>>(emptyMap())
        private var seq = 0

        override fun observeScenarioSummaries(includeArchived: Boolean): Flow<List<ScenarioSummary>> =
            items.map { map ->
                map.values.filter { it.isArchived == includeArchived }.map {
                    ScenarioSummary(it, 0, 0, 0, 1, 0)
                }
            }

        override fun observeScenarioSummary(scenarioId: String): Flow<ScenarioSummary?> =
            items.map { map -> map[scenarioId]?.let { ScenarioSummary(it, 0, 0, 0, 1, 0) } }

        override suspend fun getScenario(scenarioId: String): Scenario? = items.value[scenarioId]

        override suspend fun createScenario(request: CreateScenarioRequest): Scenario {
            val id = "scen-${++seq}"
            val scenario = Scenario(
                id = id,
                title = request.title,
                description = request.description,
                mode = request.mode,
                tags = request.tags,
                timeUnitLabel = request.timeUnitLabel,
                maxTicks = request.maxTicks,
                defaultSeed = request.defaultSeed,
                assumptionsNotes = request.assumptionsNotes,
            )
            items.value = items.value + (id to scenario)
            return scenario
        }

        override suspend fun updateScenario(request: UpdateScenarioRequest): Scenario? {
            val existing = items.value[request.id] ?: return null
            val updated = existing.copy(
                title = request.title,
                description = request.description,
                tags = request.tags,
                timeUnitLabel = request.timeUnitLabel,
                maxTicks = request.maxTicks,
                defaultSeed = request.defaultSeed,
                assumptionsNotes = request.assumptionsNotes,
            )
            items.value = items.value + (updated.id to updated)
            return updated
        }

        override suspend fun duplicateScenario(scenarioId: String): Scenario? {
            val existing = items.value[scenarioId] ?: return null
            val id = "scen-${++seq}"
            val copy = existing.copy(id = id, title = "${existing.title} (Copy)")
            items.value = items.value + (id to copy)
            return copy
        }

        override suspend fun setScenarioArchived(scenarioId: String, archived: Boolean) {
            val existing = items.value[scenarioId] ?: return
            items.value = items.value + (scenarioId to existing.copy(isArchived = archived))
        }

        override suspend fun deleteScenario(scenarioId: String) {
            items.value = items.value - scenarioId
        }

        override suspend fun insertScenarioBundle(bundle: ScenarioBundle): Scenario {
            items.value = items.value + (bundle.scenario.id to bundle.scenario)
            return bundle.scenario
        }
    }
}

