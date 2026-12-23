package com.whatif.feature.scenario

import com.whatif.core.model.Scenario
import com.whatif.core.model.ScenarioBundle
import com.whatif.core.model.ScenarioMode
import com.whatif.core.model.ScenarioSummary
import com.whatif.domain.repository.CreateScenarioRequest
import com.whatif.domain.repository.ScenarioRepository
import com.whatif.domain.repository.UpdateScenarioRequest
import com.whatif.domain.usecase.scenario.CreateScenarioUseCase
import com.whatif.domain.usecase.scenario.DeleteScenarioUseCase
import com.whatif.domain.usecase.scenario.DuplicateScenarioUseCase
import com.whatif.domain.usecase.scenario.ObserveScenarioSummaryUseCase
import com.whatif.domain.usecase.scenario.UpdateScenarioUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScenarioViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `createScenarioViewModel surfaces validation errors and creates valid scenario`() = runTest(testDispatcher) {
        val repo = FakeScenarioRepository()
        val vm = CreateScenarioViewModel(CreateScenarioUseCase(repo))

        var createdId: String? = null
        vm.onMaxTicksChanged("not-a-number")
        vm.submit { createdId = it }
        assertNotNull(vm.uiState.value.maxTicksError)
        assertNull(createdId)

        vm.onModeSelected(ScenarioMode.PERSONAL_POSSIBILITIES)
        vm.onTitleChanged("Master's Abroad Test")
        vm.onMaxTicksChanged("60")
        vm.onSeedChanged("12345")
        vm.submit { createdId = it }
        advanceUntilIdle()

        assertNotNull(createdId)
        val saved = repo.getScenario(createdId!!)
        assertEquals("Master's Abroad Test", saved?.title)
        assertEquals(ScenarioMode.PERSONAL_POSSIBILITIES, saved?.mode)
        assertEquals(60, saved?.maxTicks)
    }

    @Test
    fun `scenarioConfigViewModel hydrates, saves updates, and deletes cleanly`() = runTest(testDispatcher) {
        val repo = FakeScenarioRepository()
        val created = repo.createScenario(CreateScenarioRequest(title = "Initial World", maxTicks = 50))
        val vm = ScenarioConfigViewModel(
            observeScenarioSummary = ObserveScenarioSummaryUseCase(repo),
            updateScenario = UpdateScenarioUseCase(repo),
            duplicateScenario = DuplicateScenarioUseCase(repo),
            deleteScenario = DeleteScenarioUseCase(repo),
        )

        vm.load(created.id)
        advanceUntilIdle()

        assertEquals("Initial World", vm.uiState.value.title)
        assertFalse(vm.uiState.value.hasUnsavedChanges)

        vm.onTitleChanged("Updated World")
        vm.onMaxTicksChanged("80")
        assertTrue(vm.uiState.value.hasUnsavedChanges)

        vm.saveChanges()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.hasUnsavedChanges)
        assertEquals("Updated World", repo.getScenario(created.id)?.title)
        assertEquals(80, repo.getScenario(created.id)?.maxTicks)

        var deletedCallback = false
        vm.onDeleteRequested()
        assertTrue(vm.uiState.value.showDeleteDialog)
        vm.onDeleteConfirmed { deletedCallback = true }
        advanceUntilIdle()

        assertTrue(deletedCallback)
        assertNull(repo.getScenario(created.id))
    }

    private class FakeScenarioRepository : ScenarioRepository {
        private val items = MutableStateFlow<Map<String, Scenario>>(emptyMap())
        private var seq = 0

        override fun observeScenarioSummaries(includeArchived: Boolean): Flow<List<ScenarioSummary>> =
            items.map { m -> m.values.map { ScenarioSummary(it, 3, 2, 1, 1, 0) } }

        override fun observeScenarioSummary(scenarioId: String): Flow<ScenarioSummary?> =
            items.map { m -> m[scenarioId]?.let { ScenarioSummary(it, 3, 2, 1, 1, 0) } }

        override suspend fun getScenario(scenarioId: String): Scenario? = items.value[scenarioId]

        override suspend fun createScenario(request: CreateScenarioRequest): Scenario {
            val id = "id-${++seq}"
            val s = Scenario(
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
            items.value = items.value + (id to s)
            return s
        }

        override suspend fun updateScenario(request: UpdateScenarioRequest): Scenario? {
            val old = items.value[request.id] ?: return null
            val updated = old.copy(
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
            val old = items.value[scenarioId] ?: return null
            val id = "id-${++seq}"
            val copy = old.copy(id = id, title = "${old.title} (Copy)")
            items.value = items.value + (id to copy)
            return copy
        }

        override suspend fun setScenarioArchived(scenarioId: String, archived: Boolean) = Unit

        override suspend fun deleteScenario(scenarioId: String) {
            items.value = items.value - scenarioId
        }

        override suspend fun insertScenarioBundle(bundle: ScenarioBundle): Scenario = bundle.scenario
    }
}

