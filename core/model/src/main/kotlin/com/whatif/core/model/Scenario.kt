package com.whatif.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class ScenarioMode {
    INFINITE_WORLDS,
    PERSONAL_POSSIBILITIES,
}

@Serializable
enum class EvaluationMode {
    SEQUENTIAL,
    SYNCHRONOUS_SNAPSHOT,
}

@Serializable
enum class SimulationParadigm {
    DISCRETE_RULES_V1,
    AGENT_GRID_V2,
}

@Serializable
enum class ThemeMode {
    LAB_DARK,
    LAB_LIGHT,
    SYSTEM,
}

@Serializable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.LAB_DARK,
    val useDynamicColor: Boolean = false,
    val reduceMotion: Boolean = false,
    val alwaysShowDataTableToggle: Boolean = false,
    val defaultMonteCarloRuns: Int = 200,
    val defaultPlaybackSpeedMultiplier: Int = 1,
    val autoRunChildOnFork: Boolean = true,
    val retainUnpinnedRunCount: Int = 20,
    val onboardingCompleted: Boolean = false,
)

@Serializable
data class Scenario(
    val id: String,
    val title: String,
    val description: String = "",
    val mode: ScenarioMode = ScenarioMode.INFINITE_WORLDS,
    val tags: List<String> = emptyList(),
    val timeUnitLabel: String = "Years",
    val maxTicks: Int = 50,
    val defaultSeed: Long = 42L,
    val evaluationMode: EvaluationMode = EvaluationMode.SEQUENTIAL,
    val assumptionsNotes: String = "",
    val sourceTemplateId: String? = null,
    val isArchived: Boolean = false,
    val createdAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
enum class TemplateDifficulty {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED,
}

@Serializable
data class ScenarioTemplateOverview(
    val id: String,
    val title: String,
    val mode: ScenarioMode,
    val difficulty: TemplateDifficulty,
    val premise: String,
    val assumptionsSummary: String,
    val timeUnitLabel: String,
    val defaultTicks: Int,
    val variableCount: Int,
    val ruleCount: Int,
    val eventCount: Int,
    val sampleVariables: List<String>,
)

