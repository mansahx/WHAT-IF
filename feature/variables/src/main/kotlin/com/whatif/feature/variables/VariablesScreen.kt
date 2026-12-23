package com.whatif.feature.variables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.whatif.core.design.components.LabConfirmationDialog
import com.whatif.core.design.components.LabStatePlaceholder
import com.whatif.core.design.components.LabSurfaceCard
import com.whatif.core.design.components.TelemetryChip
import com.whatif.core.design.theme.WhatIfTheme
import com.whatif.core.model.InitialDistribution
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableType
import com.whatif.core.simulation.validation.RuleSummaryFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VariableEditorRoute(
    scenarioId: String,
    onBack: () -> Unit,
    viewModel: VariablesViewModel = hiltViewModel(),
) {
    LaunchedEffect(scenarioId) {
        viewModel.load(scenarioId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    uiState.pendingDeleteVariable?.let { variable ->
        val impact = uiState.pendingDeleteImpact
        val impactText = if (impact != null && impact.hasDependents) {
            val rulesDesc = impact.dependentRules.joinToString(", ") { "\"${it.name}\"" }
            val eventsDesc = impact.dependentEvents.joinToString(", ") { "\"${it.name}\"" }
            buildString {
                append("Variable \"${variable.name}\" is referenced by ")
                if (impact.dependentRules.isNotEmpty()) append("${impact.dependentRules.size} rule(s) ($rulesDesc)")
                if (impact.dependentRules.isNotEmpty() && impact.dependentEvents.isNotEmpty()) append(" and ")
                if (impact.dependentEvents.isNotEmpty()) append("${impact.dependentEvents.size} event(s) ($eventsDesc)")
                append(". Deleting it will automatically disable those dependent items.")
            }
        } else {
            "Permanently delete variable \"${variable.name}\" from this scenario?"
        }

        LabConfirmationDialog(
            title = if (impact?.hasDependents == true) "Dependent Rules Affected" else "Delete Variable?",
            body = impactText,
            confirmLabel = if (impact?.hasDependents == true) "Delete & Disable Dependents" else "Delete",
            isDestructive = true,
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDelete,
        )
    }

    uiState.editorDraft?.let { draft ->
        VariableEditorBottomSheet(
            draft = draft,
            onUpdateDraft = viewModel::updateDraft,
            onSave = viewModel::onSaveDraft,
            onDismiss = viewModel::onDismissEditor,
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Variables (${uiState.variables.size})") },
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::onOpenAddEditor,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Variable")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = WhatIfTheme.spacing.lg),
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = uiState.filter == VariableFilter.ALL,
                    onClick = { viewModel.onFilterSelected(VariableFilter.ALL) },
                    label = { Text("All (${uiState.variables.size})") },
                )
                FilterChip(
                    selected = uiState.filter == VariableFilter.NUMERIC,
                    onClick = { viewModel.onFilterSelected(VariableFilter.NUMERIC) },
                    label = { Text("Numeric") },
                )
                FilterChip(
                    selected = uiState.filter == VariableFilter.LOGIC_STATE,
                    onClick = { viewModel.onFilterSelected(VariableFilter.LOGIC_STATE) },
                    label = { Text("Bool / Category") },
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.filteredVariables.isEmpty()) {
                LabStatePlaceholder(
                    icon = Icons.Rounded.Tune,
                    title = "No Variables Defined",
                    description = "Define measurable quantities, percentages, booleans, or regime states for your world.",
                    primaryActionLabel = "Add First Variable",
                    onPrimaryAction = viewModel::onOpenAddEditor,
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(WhatIfTheme.spacing.md),
                ) {
                    items(uiState.filteredVariables, key = { it.id }) { variable ->
                        VariableItemCard(
                            variable = variable,
                            inFeedbackLoop = variable.id in uiState.feedbackVariableIds,
                            onEdit = { viewModel.onOpenEditEditor(variable) },
                            onDelete = { viewModel.onRequestDelete(variable) },
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VariableItemCard(
    variable: VariableDef,
    inFeedbackLoop: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val labColors = WhatIfTheme.labColors
    val swatch = resolveSwatchColor(variable.displayColorToken, labColors.chartPalette)

    LabSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onEdit,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(swatch),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = variable.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (variable.isKeyMetric) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Key metric",
                                tint = labColors.statusWarning,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete variable",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                val valueText = buildString {
                    append(RuleSummaryFormatter.formatValue(variable.initialValue))
                    if (variable.unit.isNotBlank() && variable.type != VariableType.PERCENTAGE) {
                        append(" ${variable.unit}")
                    }
                }
                Text(
                    text = valueText,
                    style = WhatIfTheme.numericType.metricCard,
                    color = MaterialTheme.colorScheme.primary,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TelemetryChip(text = variable.type.name)
                    if (variable.minBound != null || variable.maxBound != null) {
                        val minTxt = variable.minBound?.toString() ?: "-∞"
                        val maxTxt = variable.maxBound?.toString() ?: "+∞"
                        TelemetryChip(text = "[$minTxt .. $maxTxt]")
                    }
                    if (variable.initialDistribution != InitialDistribution.Fixed) {
                        val distLabel = when (variable.initialDistribution) {
                            is InitialDistribution.Uniform -> "~ UNIFORM"
                            is InitialDistribution.Triangular -> "~ TRIANGULAR"
                            is InitialDistribution.Normal -> "~ NORMAL"
                            InitialDistribution.Fixed -> ""
                        }
                        TelemetryChip(
                            text = distLabel,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    if (inFeedbackLoop) {
                        TelemetryChip(
                            text = "FEEDBACK LOOP",
                            containerColor = labColors.statusInfoContainer,
                            contentColor = labColors.statusInfo,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun VariableEditorBottomSheet(
    draft: VariableEditorDraft,
    onUpdateDraft: ((VariableEditorDraft) -> VariableEditorDraft) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isNumeric = draft.type == VariableType.DECIMAL ||
        draft.type == VariableType.INTEGER ||
        draft.type == VariableType.PERCENTAGE

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (draft.id == null) "Add Variable" else "Edit Variable",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (draft.errors.isNotEmpty()) {
                LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    draft.errors.forEach { err ->
                        Text(
                            text = "• $err",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                VariableType.entries.forEach { type ->
                    FilterChip(
                        selected = draft.type == type,
                        onClick = {
                            onUpdateDraft {
                                it.copy(
                                    type = type,
                                    minBoundInput = if (type == VariableType.PERCENTAGE && it.minBoundInput.isBlank()) "0" else it.minBoundInput,
                                    maxBoundInput = if (type == VariableType.PERCENTAGE && it.maxBoundInput.isBlank()) "100" else it.maxBoundInput,
                                )
                            }
                        },
                        label = { Text(type.name) },
                    )
                }
            }

            OutlinedTextField(
                value = draft.name,
                onValueChange = { v -> onUpdateDraft { it.copy(name = v) } },
                label = { Text("Variable Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (isNumeric) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draft.numericInitialInput,
                        onValueChange = { v -> onUpdateDraft { it.copy(numericInitialInput = v) } },
                        label = { Text("Initial Value *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = draft.unit,
                        onValueChange = { v -> onUpdateDraft { it.copy(unit = v) } },
                        label = { Text("Unit") },
                        placeholder = { Text("USD, %, g") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draft.minBoundInput,
                        onValueChange = { v -> onUpdateDraft { it.copy(minBoundInput = v) } },
                        label = { Text("Min Bound") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = draft.maxBoundInput,
                        onValueChange = { v -> onUpdateDraft { it.copy(maxBoundInput = v) } },
                        label = { Text("Max Bound") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Clamp values to [Min, Max]", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = draft.clampToBounds,
                        onCheckedChange = { c -> onUpdateDraft { it.copy(clampToBounds = c) } },
                    )
                }

                // Monte Carlo Initial Uncertainty
                Text(
                    text = "Monte Carlo Initial Uncertainty",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DistributionChoice.entries.forEach { choice ->
                        FilterChip(
                            selected = draft.distributionChoice == choice,
                            onClick = { onUpdateDraft { it.copy(distributionChoice = choice) } },
                            label = { Text(choice.name) },
                        )
                    }
                }
                when (draft.distributionChoice) {
                    DistributionChoice.FIXED -> Unit
                    DistributionChoice.UNIFORM -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draft.distParamA,
                            onValueChange = { v -> onUpdateDraft { it.copy(distParamA = v) } },
                            label = { Text("Min") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = draft.distParamB,
                            onValueChange = { v -> onUpdateDraft { it.copy(distParamB = v) } },
                            label = { Text("Max") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    DistributionChoice.TRIANGULAR -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draft.distParamA,
                            onValueChange = { v -> onUpdateDraft { it.copy(distParamA = v) } },
                            label = { Text("Min") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = draft.distParamB,
                            onValueChange = { v -> onUpdateDraft { it.copy(distParamB = v) } },
                            label = { Text("Mode") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = draft.distParamC,
                            onValueChange = { v -> onUpdateDraft { it.copy(distParamC = v) } },
                            label = { Text("Max") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    DistributionChoice.NORMAL -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draft.distParamA,
                            onValueChange = { v -> onUpdateDraft { it.copy(distParamA = v) } },
                            label = { Text("Mean") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = draft.distParamB,
                            onValueChange = { v -> onUpdateDraft { it.copy(distParamB = v) } },
                            label = { Text("StdDev") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else if (draft.type == VariableType.BOOLEAN) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Initial Boolean Value (${if (draft.booleanInitial) "TRUE" else "FALSE"})")
                    Switch(
                        checked = draft.booleanInitial,
                        onCheckedChange = { c -> onUpdateDraft { it.copy(booleanInitial = c) } },
                    )
                }
            } else if (draft.type == VariableType.CATEGORY) {
                OutlinedTextField(
                    value = draft.categoryStatesInput,
                    onValueChange = { v -> onUpdateDraft { it.copy(categoryStatesInput = v) } },
                    label = { Text("Category States (comma-separated, >= 2)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                val parsedStates = draft.categoryStatesInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                if (parsedStates.isNotEmpty()) {
                    Text("Initial State", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        parsedStates.forEach { stateLabel ->
                            FilterChip(
                                selected = draft.selectedCategoryInitial == stateLabel,
                                onClick = { onUpdateDraft { it.copy(selectedCategoryInitial = stateLabel) } },
                                label = { Text(stateLabel) },
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Pin as Key Metric on Charts", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = draft.isKeyMetric,
                    onCheckedChange = { c -> onUpdateDraft { it.copy(isKeyMetric = c) } },
                )
            }

            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text("Save Variable")
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun resolveSwatchColor(token: String, palette: List<Color>): Color {
    val idx = when (token) {
        "viz_blue" -> 0
        "viz_amber" -> 1
        "viz_violet" -> 2
        "viz_teal" -> 3
        "viz_coral" -> 4
        "viz_lime" -> 5
        else -> 0
    }
    return palette.getOrElse(idx) { palette.first() }
}

