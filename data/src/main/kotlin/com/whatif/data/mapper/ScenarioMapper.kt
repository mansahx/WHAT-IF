package com.whatif.data.mapper

import com.whatif.core.database.converter.DatabaseJson
import com.whatif.core.database.dao.ScenarioWithCountsRow
import com.whatif.core.database.entity.EventEntity
import com.whatif.core.database.entity.RuleEntity
import com.whatif.core.database.entity.ScenarioEntity
import com.whatif.core.database.entity.VariableEntity
import com.whatif.core.model.ActionNode
import com.whatif.core.model.ConditionGroup
import com.whatif.core.model.EvaluationMode
import com.whatif.core.model.EventDef
import com.whatif.core.model.EventTriggerConfig
import com.whatif.core.model.EventTriggerType
import com.whatif.core.model.InitialDistribution
import com.whatif.core.model.RuleDef
import com.whatif.core.model.Scenario
import com.whatif.core.model.ScenarioMode
import com.whatif.core.model.ScenarioSummary
import com.whatif.core.model.StateTransitionConfig
import com.whatif.core.model.StopCondition
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableType
import com.whatif.core.model.VariableValue

private val json = DatabaseJson.instance

fun ScenarioEntity.toModel(): Scenario = Scenario(
    id = id,
    title = title,
    description = description,
    mode = runCatching { ScenarioMode.valueOf(mode) }.getOrDefault(ScenarioMode.INFINITE_WORLDS),
    tags = runCatching { json.decodeFromString<List<String>>(tagsJson) }.getOrDefault(emptyList()),
    timeUnitLabel = timeUnitLabel,
    maxTicks = maxTicks,
    defaultSeed = defaultSeed,
    evaluationMode = runCatching { EvaluationMode.valueOf(evaluationMode) }
        .getOrDefault(EvaluationMode.SEQUENTIAL),
    assumptionsNotes = assumptionsNotes,
    sourceTemplateId = sourceTemplateId,
    isArchived = isArchived,
    createdAtEpochMs = createdAt,
    updatedAtEpochMs = updatedAt,
)

fun Scenario.toEntity(stopConditions: List<StopCondition> = emptyList()): ScenarioEntity = ScenarioEntity(
    id = id,
    title = title,
    description = description,
    mode = mode.name,
    tagsJson = json.encodeToString(tags),
    timeUnitLabel = timeUnitLabel,
    maxTicks = maxTicks,
    defaultSeed = defaultSeed,
    evaluationMode = evaluationMode.name,
    stopConditionsJson = json.encodeToString(stopConditions),
    assumptionsNotes = assumptionsNotes,
    sourceTemplateId = sourceTemplateId,
    isArchived = isArchived,
    createdAt = createdAtEpochMs,
    updatedAt = updatedAtEpochMs,
)

fun ScenarioWithCountsRow.toSummary(): ScenarioSummary = ScenarioSummary(
    scenario = scenario.toModel(),
    variableCount = variableCount,
    ruleCount = ruleCount,
    eventCount = eventCount,
    branchCount = branchCount,
    runCount = runCount,
)

fun VariableDef.toEntity(): VariableEntity = VariableEntity(
    id = id,
    scenarioId = scenarioId,
    name = name,
    description = description,
    type = type.name,
    unit = unit,
    initialValueJson = json.encodeToString(VariableValue.serializer(), initialValue),
    minBound = minBound,
    maxBound = maxBound,
    clampToBounds = clampToBounds,
    categoryStatesJson = json.encodeToString(categoryStates),
    initialDistributionJson = if (initialDistribution == InitialDistribution.Fixed) {
        null
    } else {
        json.encodeToString(InitialDistribution.serializer(), initialDistribution)
    },
    isKeyMetric = isKeyMetric,
    displayColorToken = displayColorToken,
    orderIndex = orderIndex,
)

fun VariableEntity.toModel(): VariableDef = VariableDef(
    id = id,
    scenarioId = scenarioId,
    name = name,
    description = description,
    type = runCatching { VariableType.valueOf(type) }.getOrDefault(VariableType.DECIMAL),
    unit = unit,
    initialValue = json.decodeFromString(VariableValue.serializer(), initialValueJson),
    minBound = minBound,
    maxBound = maxBound,
    clampToBounds = clampToBounds,
    categoryStates = runCatching { json.decodeFromString<List<String>>(categoryStatesJson) }
        .getOrDefault(emptyList()),
    initialDistribution = initialDistributionJson?.let {
        json.decodeFromString(InitialDistribution.serializer(), it)
    } ?: InitialDistribution.Fixed,
    isKeyMetric = isKeyMetric,
    displayColorToken = displayColorToken,
    orderIndex = orderIndex,
)

fun RuleDef.toEntity(): RuleEntity = RuleEntity(
    id = id,
    scenarioId = scenarioId,
    name = name,
    description = description,
    priority = priority,
    orderIndex = orderIndex,
    isEnabled = isEnabled,
    isStateTransition = isStateTransition,
    fsmConfigJson = stateTransitionConfig?.let { json.encodeToString(it) },
    conditionAstJson = json.encodeToString(conditionGroup),
    actionsAstJson = json.encodeToString(actions),
)

fun RuleEntity.toModel(): RuleDef = RuleDef(
    id = id,
    scenarioId = scenarioId,
    name = name,
    description = description,
    priority = priority,
    orderIndex = orderIndex,
    isEnabled = isEnabled,
    isStateTransition = isStateTransition,
    stateTransitionConfig = fsmConfigJson?.let { json.decodeFromString<StateTransitionConfig>(it) },
    conditionGroup = json.decodeFromString<ConditionGroup>(conditionAstJson),
    actions = json.decodeFromString<List<ActionNode>>(actionsAstJson),
)

fun EventDef.toEntity(): EventEntity = EventEntity(
    id = id,
    scenarioId = scenarioId,
    name = name,
    description = description,
    triggerType = triggerType.name,
    priority = priority,
    isEnabled = isEnabled,
    oneShot = oneShot,
    cooldownTicks = cooldownTicks,
    maxOccurrences = maxOccurrences,
    triggerConfigJson = json.encodeToString(EventTriggerConfig.serializer(), triggerConfig),
    actionsAstJson = json.encodeToString(actions),
)

fun EventEntity.toModel(): EventDef = EventDef(
    id = id,
    scenarioId = scenarioId,
    name = name,
    description = description,
    triggerType = runCatching { EventTriggerType.valueOf(triggerType) }
        .getOrDefault(EventTriggerType.SCHEDULED),
    priority = priority,
    isEnabled = isEnabled,
    oneShot = oneShot,
    cooldownTicks = cooldownTicks,
    maxOccurrences = maxOccurrences,
    triggerConfig = json.decodeFromString(EventTriggerConfig.serializer(), triggerConfigJson),
    actions = json.decodeFromString<List<ActionNode>>(actionsAstJson),
)

