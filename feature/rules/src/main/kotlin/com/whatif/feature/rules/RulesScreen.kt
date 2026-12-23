package com.whatif.feature.rules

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.whatif.core.design.components.LabConfirmationDialog
import com.whatif.core.design.components.LabStatePlaceholder
import com.whatif.core.design.components.LabSurfaceCard
import com.whatif.core.design.components.TelemetryChip
import com.whatif.core.design.theme.WhatIfTheme
import com.whatif.core.model.ActionOperator
import com.whatif.core.model.ComparisonOperator
import com.whatif.core.model.LogicalCombinator
import com.whatif.core.model.RuleDef
import com.whatif.core.model.VariableDef
import com.whatif.core.model.VariableType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleBuilderRoute(
    scenarioId: String,
    onBack: () -> Unit,
    onGoToVariables: () -> Unit,
    viewModel: RulesViewModel = hiltViewModel(),
) {
    LaunchedEffect(scenarioId) {
        viewModel.load(scenarioId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    uiState.pendingDeleteRule?.let { rule ->
        LabConfirmationDialog(
            title = "Delete Rule?",
            body = "Remove \"${rule.name}\" from this scenario's execution pipeline?",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDelete,
        )
    }

    uiState.editorDraft?.let { draft ->
        RuleBuilderBottomSheet(
            draft = draft,
            variables = uiState.variables,
            categoryVariables = uiState.categoryVariables,
            onUpdateDraft = viewModel::updateDraft,
            onSave = viewModel::onSaveDraft,
            onDismiss = viewModel::onDismissEditor,
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Rules (${uiState.rules.size})") },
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
                .padding(horizontal = WhatIfTheme.spacing.lg),
        ) {
            if (uiState.variables.isEmpty()) {
                LabStatePlaceholder(
                    icon = Icons.Rounded.Rule,
                    title = "Define Variables First",
                    description = "Rules operate on typed scenario variables. Add at least one variable before building cause-and-effect rules.",
                    primaryActionLabel = "Open Variable Editor",
                    onPrimaryAction = onGoToVariables,
                )
            } else {
                Text(
                    text = "Executes top-to-bottom deterministically every tick.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { viewModel.onOpenAddRule(isStateTransition = false) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Add Rule")
                    }
                    OutlinedButton(
                        onClick = { viewModel.onOpenAddRule(isStateTransition = true) },
                        enabled = uiState.categoryVariables.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("State Transition")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (uiState.rules.isEmpty()) {
                    LabStatePlaceholder(
                        icon = Icons.Rounded.Rule,
                        title = "No Rules Yet",
                        description = "Without rules, variables remain constant across ticks. Create your first conditional rule above.",
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(WhatIfTheme.spacing.md),
                    ) {
                        itemsIndexed(uiState.rules, key = { _, r -> r.id }) { idx, rule ->
                            RuleSummaryItemCard(
                                index = idx,
                                total = uiState.rules.size,
                                rule = rule,
                                summary = uiState.summaryOf(rule),
                                onEdit = { viewModel.onOpenEditRule(rule) },
                                onToggleEnabled = { viewModel.onToggleEnabled(rule, it) },
                                onMoveUp = { viewModel.onMoveRuleUp(idx) },
                                onMoveDown = { viewModel.onMoveRuleDown(idx) },
                                onDelete = { viewModel.onRequestDelete(rule) },
                            )
                        }
                        item { Spacer(modifier = Modifier.height(24.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleSummaryItemCard(
    index: Int,
    total: Int,
    rule: RuleDef,
    summary: String,
    onEdit: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
) {
    LabSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onEdit,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TelemetryChip(text = "#%02d".format(index + 1))
                if (rule.isStateTransition) {
                    TelemetryChip(
                        text = "STATE TRANSITION",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            Switch(
                checked = rule.isEnabled,
                onCheckedChange = onToggleEnabled,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = rule.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = summary,
            style = WhatIfTheme.numericType.seedCode,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onMoveUp, enabled = index > 0) {
                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Increase priority", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onMoveDown, enabled = index < total - 1) {
                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Decrease priority", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete rule",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RuleBuilderBottomSheet(
    draft: RuleEditorDraft,
    variables: List<VariableDef>,
    categoryVariables: List<VariableDef>,
    onUpdateDraft: ((RuleEditorDraft) -> RuleEditorDraft) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val varsById = variables.associateBy { it.id }
    val selectedCondVar = varsById[draft.condVarId]
    val selectedTargetVar = varsById[draft.actionTargetVarId]
    val selectedFsmVar = varsById[draft.fsmVarId]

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
                text = when {
                    draft.isStateTransition && draft.id == null -> "Add State Transition"
                    draft.isStateTransition -> "Edit State Transition"
                    draft.id == null -> "Add Conditional Rule"
                    else -> "Edit Rule"
                },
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

            OutlinedTextField(
                value = draft.name,
                onValueChange = { v -> onUpdateDraft { it.copy(name = v) } },
                label = { Text("Rule Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            // Condition Section
            Text("Trigger Condition", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    LogicalCombinator.ALWAYS to "Every Tick",
                    LogicalCombinator.ALL to "When Condition Matches",
                ).forEach { (comb, label) ->
                    FilterChip(
                        selected = draft.combinator == comb || (comb == LogicalCombinator.ALL && draft.combinator == LogicalCombinator.ANY),
                        onClick = { onUpdateDraft { it.copy(combinator = comb) } },
                        label = { Text(label) },
                    )
                }
            }

            if (draft.combinator != LogicalCombinator.ALWAYS) {
                Text("Condition Variable", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    variables.forEach { v ->
                        FilterChip(
                            selected = draft.condVarId == v.id,
                            onClick = { onUpdateDraft { it.copy(condVarId = v.id) } },
                            label = { Text(v.name) },
                        )
                    }
                }
                val allowedCondOps = if (selectedCondVar?.type == VariableType.BOOLEAN || selectedCondVar?.type == VariableType.CATEGORY) {
                    listOf(ComparisonOperator.EQUALS, ComparisonOperator.NOT_EQUALS)
                } else {
                    ComparisonOperator.entries
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    allowedCondOps.forEach { op ->
                        FilterChip(
                            selected = draft.condOp == op,
                            onClick = { onUpdateDraft { it.copy(condOp = op) } },
                            label = { Text(op.name.replace("_", " ")) },
                        )
                    }
                }
                OutlinedTextField(
                    value = draft.condConstantInput,
                    onValueChange = { v -> onUpdateDraft { it.copy(condConstantInput = v) } },
                    label = { Text("Threshold / Expected Value") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // State Transition Section
            if (draft.isStateTransition) {
                Text("Category State Transition", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categoryVariables.forEach { v ->
                        FilterChip(
                            selected = draft.fsmVarId == v.id,
                            onClick = {
                                onUpdateDraft {
                                    it.copy(
                                        fsmVarId = v.id,
                                        fsmFromState = v.categoryStates.getOrNull(0).orEmpty(),
                                        fsmToState = v.categoryStates.getOrNull(1).orEmpty(),
                                    )
                                }
                            },
                            label = { Text(v.name) },
                        )
                    }
                }
                selectedFsmVar?.categoryStates?.let { states ->
                    Text("From State", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        states.forEach { st ->
                            FilterChip(
                                selected = draft.fsmFromState == st,
                                onClick = { onUpdateDraft { it.copy(fsmFromState = st) } },
                                label = { Text(st) },
                            )
                        }
                    }
                    Text("To State", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        states.forEach { st ->
                            FilterChip(
                                selected = draft.fsmToState == st,
                                onClick = { onUpdateDraft { it.copy(fsmToState = st) } },
                                label = { Text(st) },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = draft.fsmMinDwellInput,
                    onValueChange = { v -> onUpdateDraft { it.copy(fsmMinDwellInput = v) } },
                    label = { Text("Minimum Ticks in From-State (Dwell)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Include Side-Effect Action")
                    Switch(
                        checked = draft.includeAction,
                        onCheckedChange = { c -> onUpdateDraft { it.copy(includeAction = c) } },
                    )
                }
            }

            // Action Section
            if (draft.includeAction) {
                Text("Action Effect", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    variables.forEach { v ->
                        FilterChip(
                            selected = draft.actionTargetVarId == v.id,
                            onClick = {
                                val nextOp = when (v.type) {
                                    VariableType.BOOLEAN -> ActionOperator.TOGGLE_BOOLEAN
                                    VariableType.CATEGORY -> ActionOperator.SET_CATEGORY
                                    else -> ActionOperator.ADD
                                }
                                onUpdateDraft { it.copy(actionTargetVarId = v.id, actionOperator = nextOp) }
                            },
                            label = { Text(v.name) },
                        )
                    }
                }
                val allowedOps = when (selectedTargetVar?.type) {
                    VariableType.BOOLEAN -> listOf(ActionOperator.TOGGLE_BOOLEAN, ActionOperator.SET)
                    VariableType.CATEGORY -> listOf(ActionOperator.SET_CATEGORY)
                    else -> listOf(
                        ActionOperator.ADD,
                        ActionOperator.SUBTRACT,
                        ActionOperator.MULTIPLY,
                        ActionOperator.DIVIDE,
                        ActionOperator.ADD_PERCENT,
                        ActionOperator.SET,
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    allowedOps.forEach { op ->
                        FilterChip(
                            selected = draft.actionOperator == op,
                            onClick = { onUpdateDraft { it.copy(actionOperator = op) } },
                            label = { Text(op.name) },
                        )
                    }
                }

                if (draft.actionOperator != ActionOperator.TOGGLE_BOOLEAN) {
                    val isNumericTarget = selectedTargetVar?.type in listOf(
                        VariableType.DECIMAL,
                        VariableType.INTEGER,
                        VariableType.PERCENTAGE,
                    )
                    if (isNumericTarget) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OperandKindChoice.entries.forEach { kind ->
                                FilterChip(
                                    selected = draft.operandKind == kind,
                                    onClick = { onUpdateDraft { it.copy(operandKind = kind) } },
                                    label = { Text(kind.name.replace("_", " ")) },
                                )
                            }
                        }
                    }

                    when {
                        !isNumericTarget && selectedTargetVar?.type == VariableType.CATEGORY -> {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                selectedTargetVar.categoryStates.forEach { st ->
                                    FilterChip(
                                        selected = draft.actionLiteralInput == st,
                                        onClick = { onUpdateDraft { it.copy(actionLiteralInput = st) } },
                                        label = { Text(st) },
                                    )
                                }
                            }
                        }

                        !isNumericTarget || draft.operandKind == OperandKindChoice.LITERAL -> {
                            OutlinedTextField(
                                value = draft.actionLiteralInput,
                                onValueChange = { v -> onUpdateDraft { it.copy(actionLiteralInput = v) } },
                                label = { Text("Value") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        draft.operandKind == OperandKindChoice.SCALED_VAR -> {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                variables.filter {
                                    it.type == VariableType.DECIMAL || it.type == VariableType.INTEGER || it.type == VariableType.PERCENTAGE
                                }.forEach { src ->
                                    FilterChip(
                                        selected = draft.actionSourceVarId == src.id,
                                        onClick = { onUpdateDraft { it.copy(actionSourceVarId = src.id) } },
                                        label = { Text(src.name) },
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = draft.actionCoeffInput,
                                onValueChange = { v -> onUpdateDraft { it.copy(actionCoeffInput = v) } },
                                label = { Text("Multiplier Coefficient (e.g. 1.0)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        draft.operandKind == OperandKindChoice.UNIFORM_RANGE -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = draft.actionRangeMinInput,
                                    onValueChange = { v -> onUpdateDraft { it.copy(actionRangeMinInput = v) } },
                                    label = { Text("Min") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = draft.actionRangeMaxInput,
                                    onValueChange = { v -> onUpdateDraft { it.copy(actionRangeMaxInput = v) } },
                                    label = { Text("Max") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text("Save Rule")
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

