package com.whatif.domain.repository

import com.whatif.core.model.Scenario
import com.whatif.core.model.ScenarioBundle
import com.whatif.core.model.ScenarioMode
import com.whatif.core.model.ScenarioSummary
import kotlinx.coroutines.flow.Flow

data class CreateScenarioRequest(
    val title: String,
    val description: String = "",
    val mode: ScenarioMode = ScenarioMode.INFINITE_WORLDS,
    val tags: List<String> = emptyList(),
    val timeUnitLabel: String = "Years",
    val maxTicks: Int = 50,
    val defaultSeed: Long = 42L,
    val assumptionsNotes: String = "",
)

data class UpdateScenarioRequest(
    val id: String,
    val title: String,
    val description: String,
    val tags: List<String>,
    val timeUnitLabel: String,
    val maxTicks: Int,
    val defaultSeed: Long,
    val assumptionsNotes: String,
)

interface ScenarioRepository {
    fun observeScenarioSummaries(includeArchived: Boolean = false): Flow<List<ScenarioSummary>>
    fun observeScenarioSummary(scenarioId: String): Flow<ScenarioSummary?>
    suspend fun getScenario(scenarioId: String): Scenario?
    suspend fun createScenario(request: CreateScenarioRequest): Scenario
    suspend fun updateScenario(request: UpdateScenarioRequest): Scenario?
    suspend fun duplicateScenario(scenarioId: String): Scenario?
    suspend fun setScenarioArchived(scenarioId: String, archived: Boolean)
    suspend fun deleteScenario(scenarioId: String)
    suspend fun insertScenarioBundle(bundle: ScenarioBundle): Scenario
}

interface TemplateBundleProvider {
    fun buildCloneableBundle(templateId: String, nowEpochMs: Long): ScenarioBundle?
}

