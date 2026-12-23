package com.whatif.feature.scenario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.whatif.core.design.components.EpistemicDisclaimerBanner
import com.whatif.core.design.components.LabConfirmationDialog
import com.whatif.core.design.components.LabStatePlaceholder
import com.whatif.core.design.components.LabSurfaceCard
import com.whatif.core.design.components.ModeBadge
import com.whatif.core.design.components.TelemetryChip
import com.whatif.core.design.theme.WhatIfTheme
import com.whatif.core.model.ScenarioMode

private val TIME_UNIT_PRESETS = listOf("Days", "Weeks", "Months", "Years", "Decades")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateScenarioRoute(
    onBack: () -> Unit,
    onScenarioCreated: (String) -> Unit,
    viewModel: CreateScenarioViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Create Scenario") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WhatIfTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(WhatIfTheme.spacing.lg),
        ) {
            // Mode Selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Simulation Mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LabSurfaceCard(
                        modifier = Modifier.weight(1f),
                        selected = uiState.mode == ScenarioMode.INFINITE_WORLDS,
                        onClick = { viewModel.onModeSelected(ScenarioMode.INFINITE_WORLDS) },
                    ) {
                        ModeBadge(mode = ScenarioMode.INFINITE_WORLDS)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Speculative worlds & macro systems",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    LabSurfaceCard(
                        modifier = Modifier.weight(1f),
                        selected = uiState.mode == ScenarioMode.PERSONAL_POSSIBILITIES,
                        onClick = { viewModel.onModeSelected(ScenarioMode.PERSONAL_POSSIBILITIES) },
                    ) {
                        ModeBadge(mode = ScenarioMode.PERSONAL_POSSIBILITIES)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Private conditional life choices",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (uiState.mode == ScenarioMode.PERSONAL_POSSIBILITIES) {
                    EpistemicDisclaimerBanner()
                }
            }

            // Identity Card
            LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Premise & Identity",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = viewModel::onTitleChanged,
                    label = { Text("Scenario Title *") },
                    placeholder = { Text("e.g., What if Earth gravity dropped 15%?") },
                    isError = uiState.titleError != null,
                    supportingText = uiState.titleError?.let { err -> { Text(err) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = viewModel::onDescriptionChanged,
                    label = { Text("Premise Description") },
                    placeholder = { Text("Summarize the hypothetical question you want to explore...") },
                    isError = uiState.descriptionError != null,
                    supportingText = uiState.descriptionError?.let { err -> { Text(err) } },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = uiState.tagsInput,
                    onValueChange = viewModel::onTagsChanged,
                    label = { Text("Tags (comma-separated)") },
                    placeholder = { Text("physics, finance, alt-history") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Time & Reproducibility Card
            LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Time Horizon & Seed",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TIME_UNIT_PRESETS.forEach { preset ->
                        FilterChip(
                            selected = uiState.timeUnitLabel.equals(preset, ignoreCase = true),
                            onClick = { viewModel.onTimeUnitSelected(preset) },
                            label = { Text(preset) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.timeUnitLabel,
                        onValueChange = viewModel::onTimeUnitSelected,
                        label = { Text("Time Unit") },
                        isError = uiState.timeUnitError != null,
                        supportingText = uiState.timeUnitError?.let { err -> { Text(err) } },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = uiState.maxTicksInput,
                        onValueChange = viewModel::onMaxTicksChanged,
                        label = { Text("Horizon (1–1000)") },
                        isError = uiState.maxTicksError != null,
                        supportingText = uiState.maxTicksError?.let { err -> { Text(err) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.seedInput,
                        onValueChange = viewModel::onSeedChanged,
                        label = { Text("Deterministic Seed") },
                        isError = uiState.seedError != null,
                        supportingText = uiState.seedError?.let { err -> { Text(err) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = viewModel::onRerollSeed) {
                        Icon(Icons.Rounded.Casino, contentDescription = "Reroll deterministic seed")
                    }
                }
            }

            // Transparent Assumptions Notes
            LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Assumptions & Model Notes",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = uiState.assumptionsNotes,
                    onValueChange = viewModel::onAssumptionsNotesChanged,
                    placeholder = { Text("Document your key starting assumptions and simplifications...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Button(
                onClick = { viewModel.submit(onScenarioCreated) },
                enabled = !uiState.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (uiState.isSubmitting) "Creating in Room..." else "Create Scenario")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScenarioConfigRoute(
    scenarioId: String,
    onBack: () -> Unit,
    onOpenScenario: (String) -> Unit,
    onOpenVariables: (String) -> Unit,
    onOpenRules: (String) -> Unit,
    viewModel: ScenarioConfigViewModel = hiltViewModel(),
) {
    LaunchedEffect(scenarioId) {
        viewModel.load(scenarioId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val labColors = WhatIfTheme.labColors

    if (uiState.showDeleteDialog) {
        val sum = uiState.summary
        LabConfirmationDialog(
            title = "Delete Scenario?",
            body = "This permanently removes \"${uiState.title}\" along with ${sum?.variableCount ?: 0} variables, ${sum?.ruleCount ?: 0} rules, ${sum?.eventCount ?: 0} events, and ${sum?.branchCount ?: 0} timelines from local storage.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = { viewModel.onDeleteConfirmed(onBack) },
            onDismiss = viewModel::onDeleteDismissed,
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Scenario Configuration") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = viewModel::saveChanges,
                        enabled = uiState.hasUnsavedChanges,
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = "Save changes")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        when {
            uiState.notFound -> {
                LabStatePlaceholder(
                    icon = Icons.Rounded.ErrorOutline,
                    title = "Scenario Not Found",
                    description = "This scenario may have been deleted from local storage.",
                    primaryActionLabel = "Return to Library",
                    onPrimaryAction = onBack,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }

            uiState.summary != null -> {
                val summary = uiState.summary!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = WhatIfTheme.spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(WhatIfTheme.spacing.lg),
                ) {
                    // Header Badges & Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ModeBadge(mode = summary.scenario.mode)
                        when {
                            uiState.hasUnsavedChanges -> TelemetryChip(
                                text = "UNSAVED EDITS",
                                containerColor = labColors.statusWarningContainer,
                                contentColor = labColors.statusWarning,
                            )

                            uiState.statusMessage != null -> TelemetryChip(
                                text = uiState.statusMessage!!.uppercase(),
                                containerColor = labColors.statusPositiveContainer,
                                contentColor = labColors.statusPositive,
                            )

                            else -> TelemetryChip(text = "SAVED LOCALLY")
                        }
                    }

                    if (summary.scenario.mode == ScenarioMode.PERSONAL_POSSIBILITIES) {
                        EpistemicDisclaimerBanner()
                    }

                    // Structural Telemetry Card
                    LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Persisted Model Structure",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TelemetryChip(text = "${summary.variableCount} VARS")
                            TelemetryChip(text = "${summary.ruleCount} RULES")
                            TelemetryChip(text = "${summary.eventCount} EVENTS")
                            TelemetryChip(text = "${summary.branchCount} BRANCHES")
                            TelemetryChip(text = "${summary.runCount} RUNS")
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onOpenVariables(scenarioId) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Variables (${summary.variableCount})")
                            }
                            OutlinedButton(
                                onClick = { onOpenRules(scenarioId) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Rules (${summary.ruleCount})")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Local discrete-time simulation execution & stepping attach next in Stage D.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Editable Metadata Card
                    LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Premise & Metadata",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = uiState.title,
                            onValueChange = viewModel::onTitleChanged,
                            label = { Text("Scenario Title") },
                            isError = uiState.titleError != null,
                            supportingText = uiState.titleError?.let { err -> { Text(err) } },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = uiState.description,
                            onValueChange = viewModel::onDescriptionChanged,
                            label = { Text("Description") },
                            isError = uiState.descriptionError != null,
                            supportingText = uiState.descriptionError?.let { err -> { Text(err) } },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = uiState.tagsInput,
                            onValueChange = viewModel::onTagsChanged,
                            label = { Text("Tags (comma-separated)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = uiState.assumptionsNotes,
                            onValueChange = viewModel::onAssumptionsNotesChanged,
                            label = { Text("Assumptions & Model Notes") },
                            minLines = 2,
                            maxLines = 5,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    // Time & Seed Card
                    LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Time Horizon & Determinism",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OutlinedTextField(
                                value = uiState.timeUnitLabel,
                                onValueChange = viewModel::onTimeUnitChanged,
                                label = { Text("Time Unit") },
                                isError = uiState.timeUnitError != null,
                                supportingText = uiState.timeUnitError?.let { err -> { Text(err) } },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = uiState.maxTicksInput,
                                onValueChange = viewModel::onMaxTicksChanged,
                                label = { Text("Max Ticks") },
                                isError = uiState.maxTicksError != null,
                                supportingText = uiState.maxTicksError?.let { err -> { Text(err) } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = uiState.seedInput,
                                onValueChange = viewModel::onSeedChanged,
                                label = { Text("Default Seed") },
                                isError = uiState.seedError != null,
                                supportingText = uiState.seedError?.let { err -> { Text(err) } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = viewModel::onRerollSeed) {
                                Icon(Icons.Rounded.Casino, contentDescription = "Reroll seed")
                            }
                        }
                    }

                    // Primary Save + Lifecycle Actions
                    Button(
                        onClick = viewModel::saveChanges,
                        enabled = uiState.hasUnsavedChanges,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Save Changes")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.onDuplicate(onOpenScenario) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Duplicate")
                        }
                        OutlinedButton(
                            onClick = viewModel::onDeleteRequested,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Delete")
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

