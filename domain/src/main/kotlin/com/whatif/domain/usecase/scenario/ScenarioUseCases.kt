package com.whatif.domain.usecase.scenario

import com.whatif.core.model.Scenario
import com.whatif.core.model.ScenarioSummary
import com.whatif.domain.repository.CreateScenarioRequest
import com.whatif.domain.repository.ScenarioRepository
import com.whatif.domain.repository.TemplateBundleProvider
import com.whatif.domain.repository.UpdateScenarioRequest
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

sealed interface ScenarioActionResult<out T> {
    data class Success<T>(val value: T) : ScenarioActionResult<T>
    data class ValidationError(
        val titleError: String? = null,
        val timeUnitError: String? = null,
        val maxTicksError: String? = null,
        val descriptionError: String? = null,
        val generalError: String? = null,
    ) : ScenarioActionResult<Nothing>
}

object ScenarioInputValidator {
    const val MAX_TITLE_LENGTH = 100
    const val MAX_DESCRIPTION_LENGTH = 1000
    const val MIN_TICKS = 1
    const val MAX_TICKS = 1000
    const val MAX_TAGS = 10

    fun validate(
        title: String,
        description: String,
        timeUnitLabel: String,
        maxTicks: Int,
    ): ScenarioActionResult.ValidationError? {
        val cleanTitle = title.trim()
        val cleanUnit = timeUnitLabel.trim()
        val titleErr = when {
            cleanTitle.isEmpty() -> "Scenario title is required."
            cleanTitle.length > MAX_TITLE_LENGTH -> "Title cannot exceed $MAX_TITLE_LENGTH characters."
            else -> null
        }
        val descErr = if (description.length > MAX_DESCRIPTION_LENGTH) {
            "Description cannot exceed $MAX_DESCRIPTION_LENGTH characters."
        } else {
            null
        }
        val unitErr = when {
            cleanUnit.isEmpty() -> "Time unit label is required."
            cleanUnit.length > 24 -> "Time unit label is too long."
            else -> null
        }
        val ticksErr = if (maxTicks !in MIN_TICKS..MAX_TICKS) {
            "Horizon must be between $MIN_TICKS and $MAX_TICKS ticks."
        } else {
            null
        }
        return if (titleErr != null || descErr != null || unitErr != null || ticksErr != null) {
            ScenarioActionResult.ValidationError(
                titleError = titleErr,
                descriptionError = descErr,
                timeUnitError = unitErr,
                maxTicksError = ticksErr,
            )
        } else {
            null
        }
    }

    fun sanitizeTags(rawTags: List<String>): List<String> =
        rawTags.map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(MAX_TAGS)
}

class ObserveScenarioSummariesUseCase @Inject constructor(
    private val scenarioRepository: ScenarioRepository,
) {
    operator fun invoke(includeArchived: Boolean = false): Flow<List<ScenarioSummary>> =
        scenarioRepository.observeScenarioSummaries(includeArchived)
}

class ObserveScenarioSummaryUseCase @Inject constructor(
    private val scenarioRepository: ScenarioRepository,
) {
    operator fun invoke(scenarioId: String): Flow<ScenarioSummary?> =
        scenarioRepository.observeScenarioSummary(scenarioId)
}

class CreateScenarioUseCase @Inject constructor(
    private val scenarioRepository: ScenarioRepository,
) {
    suspend operator fun invoke(request: CreateScenarioRequest): ScenarioActionResult<Scenario> {
        val error = ScenarioInputValidator.validate(
            title = request.title,
            description = request.description,
            timeUnitLabel = request.timeUnitLabel,
            maxTicks = request.maxTicks,
        )
        if (error != null) return error

        val sanitized = request.copy(
            title = request.title.trim(),
            description = request.description.trim(),
            timeUnitLabel = request.timeUnitLabel.trim(),
            tags = ScenarioInputValidator.sanitizeTags(request.tags),
            assumptionsNotes = request.assumptionsNotes.trim(),
        )
        return ScenarioActionResult.Success(scenarioRepository.createScenario(sanitized))
    }
}

class UpdateScenarioUseCase @Inject constructor(
    private val scenarioRepository: ScenarioRepository,
) {
    suspend operator fun invoke(request: UpdateScenarioRequest): ScenarioActionResult<Scenario> {
        val error = ScenarioInputValidator.validate(
            title = request.title,
            description = request.description,
            timeUnitLabel = request.timeUnitLabel,
            maxTicks = request.maxTicks,
        )
        if (error != null) return error

        val sanitized = request.copy(
            title = request.title.trim(),
            description = request.description.trim(),
            timeUnitLabel = request.timeUnitLabel.trim(),
            tags = ScenarioInputValidator.sanitizeTags(request.tags),
            assumptionsNotes = request.assumptionsNotes.trim(),
        )
        val updated = scenarioRepository.updateScenario(sanitized)
            ?: return ScenarioActionResult.ValidationError(generalError = "Scenario no longer exists.")
        return ScenarioActionResult.Success(updated)
    }
}

class DuplicateScenarioUseCase @Inject constructor(
    private val scenarioRepository: ScenarioRepository,
) {
    suspend operator fun invoke(scenarioId: String): Scenario? =
        scenarioRepository.duplicateScenario(scenarioId)
}

class DeleteScenarioUseCase @Inject constructor(
    private val scenarioRepository: ScenarioRepository,
) {
    suspend operator fun invoke(scenarioId: String) =
        scenarioRepository.deleteScenario(scenarioId)
}

class ArchiveScenarioUseCase @Inject constructor(
    private val scenarioRepository: ScenarioRepository,
) {
    suspend operator fun invoke(scenarioId: String, archived: Boolean) =
        scenarioRepository.setScenarioArchived(scenarioId, archived)
}

class CloneTemplateUseCase @Inject constructor(
    private val templateBundleProvider: TemplateBundleProvider,
    private val scenarioRepository: ScenarioRepository,
) {
    suspend operator fun invoke(
        templateId: String,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): ScenarioActionResult<Scenario> {
        val bundle = templateBundleProvider.buildCloneableBundle(templateId, nowEpochMs)
            ?: return ScenarioActionResult.ValidationError(generalError = "Unknown template: $templateId")
        val saved = scenarioRepository.insertScenarioBundle(bundle)
        return ScenarioActionResult.Success(saved)
    }
}

