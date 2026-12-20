package com.whatif.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.whatif.core.design.components.BifurcationEmblem
import com.whatif.core.design.components.EpistemicDisclaimerBanner
import com.whatif.core.design.components.LabStatePlaceholder
import com.whatif.core.design.components.LabSurfaceCard
import com.whatif.core.design.components.ModeBadge
import com.whatif.core.design.components.TelemetryChip
import com.whatif.core.design.theme.WhatIfTheme
import com.whatif.core.model.ScenarioMode
import com.whatif.core.model.ScenarioTemplateOverview
import com.whatif.core.model.TemplateDifficulty
import kotlinx.coroutines.launch

@Composable
fun OnboardingRoute(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .padding(WhatIfTheme.spacing.xl),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TelemetryChip(text = "100% OFFLINE LAB")
                TextButton(onClick = { viewModel.completeOnboarding(onFinished) }) {
                    Text("Skip")
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { page ->
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    when (page) {
                        0 -> {
                            BifurcationEmblem(size = 84.dp)
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "WHAT IF",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "The future is not predicted. It is explored.",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Model hypothetical worlds and life choices locally on Android using deterministic rules, branching timelines, and reproducible Monte Carlo runs.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }

                        1 -> {
                            Text(
                                text = "Two Exploration Modes",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                ModeBadge(mode = ScenarioMode.INFINITE_WORLDS)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Simulate speculative systems: 200-year lifespans, gravity shifts, alternate history, or algorithmic governance.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                ModeBadge(mode = ScenarioMode.PERSONAL_POSSIBILITIES)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Stress-test your own personal assumptions around graduate study, startups, career pivots, or relocation.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            EpistemicDisclaimerBanner()
                        }

                        else -> {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(56.dp),
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Transparent & Reproducible",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Zero cloud AI, zero API keys, and zero network permissions. Every calculation runs locally with explicit seeds and rule-level traceability.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (active) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    },
                                ),
                        )
                    }
                }

                Button(
                    onClick = {
                        if (pagerState.currentPage < 2) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            viewModel.completeOnboarding(onFinished)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (pagerState.currentPage < 2) "Continue" else "Enter Laboratory")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeRoute(
    engineVersion: String,
    onNavigateToTemplates: () -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val labColors = WhatIfTheme.labColors

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(labColors.ambientHeaderBrush)
            .padding(horizontal = WhatIfTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(WhatIfTheme.spacing.md),
    ) {
        item {
            Spacer(modifier = Modifier.height(WhatIfTheme.spacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BifurcationEmblem(size = 38.dp)
                    Column {
                        Text(
                            text = "WHAT IF",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "The Possibility Engine",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                TelemetryChip(
                    text = "LOCAL",
                    containerColor = labColors.statusPositiveContainer,
                    contentColor = labColors.statusPositive,
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WhatIfTheme.spacing.md),
            ) {
                LabSurfaceCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToTemplates,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesomeMotion,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Templates",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${uiState.totalTemplateCount} offline models",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                LabSurfaceCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToExplore,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Explore",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Search & filter",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Stage A — Laboratory Foundation",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    TelemetryChip(text = "ENGINE $engineVersion")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Clean Architecture modules, offline dark-first design system, deterministic PRNG/safety kernel, navigation, and persisted settings are active. Local Room scenario creation and persistence attach next in Stage B.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(onClick = onNavigateToSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Configure Theme & Engine Defaults")
                }
            }
        }

        item {
            Text(
                text = "Curated Scenario Blueprints",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = uiState.selectedModeFilter == null,
                    onClick = { viewModel.onModeFilterSelected(null) },
                    label = { Text("All") },
                )
                FilterChip(
                    selected = uiState.selectedModeFilter == ScenarioMode.INFINITE_WORLDS,
                    onClick = { viewModel.onModeFilterSelected(ScenarioMode.INFINITE_WORLDS) },
                    label = { Text("Infinite Worlds") },
                )
                FilterChip(
                    selected = uiState.selectedModeFilter == ScenarioMode.PERSONAL_POSSIBILITIES,
                    onClick = { viewModel.onModeFilterSelected(ScenarioMode.PERSONAL_POSSIBILITIES) },
                    label = { Text("Personal") },
                )
            }
        }

        items(uiState.featuredTemplates, key = { it.id }) { template ->
            TemplateOverviewCard(
                template = template,
                onClick = onNavigateToTemplates,
            )
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ExploreRoute(
    viewModel: ExploreViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    uiState.inspectedTemplate?.let { template ->
        TemplateDetailBottomSheet(
            template = template,
            onDismiss = viewModel::onDismissTemplateSheet,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = WhatIfTheme.spacing.lg),
    ) {
        Spacer(modifier = Modifier.height(WhatIfTheme.spacing.lg))
        Text(
            text = "Explore Scenarios",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = viewModel::onQueryChanged,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search premises, variables, or worlds...") },
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = uiState.selectedMode == null,
                onClick = { viewModel.onModeSelected(null) },
                label = { Text("All Modes") },
            )
            FilterChip(
                selected = uiState.selectedMode == ScenarioMode.INFINITE_WORLDS,
                onClick = { viewModel.onModeSelected(ScenarioMode.INFINITE_WORLDS) },
                label = { Text("Infinite Worlds") },
            )
            FilterChip(
                selected = uiState.selectedMode == ScenarioMode.PERSONAL_POSSIBILITIES,
                onClick = { viewModel.onModeSelected(ScenarioMode.PERSONAL_POSSIBILITIES) },
                label = { Text("Personal") },
            )
            TemplateDifficulty.entries.forEach { diff ->
                FilterChip(
                    selected = uiState.selectedDifficulty == diff,
                    onClick = {
                        viewModel.onDifficultySelected(
                            if (uiState.selectedDifficulty == diff) null else diff,
                        )
                    },
                    label = { Text(diff.name.lowercase().replaceFirstChar(Char::uppercase)) },
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.results.isEmpty()) {
            LabStatePlaceholder(
                icon = Icons.Rounded.SearchOff,
                title = "No matching scenarios",
                description = "Adjust your search terms or reset active filters to view all offline blueprints.",
                primaryActionLabel = "Reset Filters",
                onPrimaryAction = viewModel::onResetFilters,
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(WhatIfTheme.spacing.md),
            ) {
                items(uiState.results, key = { it.id }) { template ->
                    TemplateOverviewCard(
                        template = template,
                        onClick = { viewModel.onInspectTemplate(template) },
                    )
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TemplatesRoute(
    viewModel: TemplatesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    uiState.inspectedTemplate?.let { template ->
        TemplateDetailBottomSheet(
            template = template,
            onDismiss = viewModel::onDismissTemplateSheet,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = WhatIfTheme.spacing.lg),
    ) {
        Spacer(modifier = Modifier.height(WhatIfTheme.spacing.lg))
        Text(
            text = "Scenario Templates",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Inspect transparent starting assumptions across 8 offline templates.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = uiState.selectedMode == null,
                onClick = { viewModel.onModeSelected(null) },
                label = { Text("All (8)") },
            )
            FilterChip(
                selected = uiState.selectedMode == ScenarioMode.INFINITE_WORLDS,
                onClick = { viewModel.onModeSelected(ScenarioMode.INFINITE_WORLDS) },
                label = { Text("Infinite Worlds (4)") },
            )
            FilterChip(
                selected = uiState.selectedMode == ScenarioMode.PERSONAL_POSSIBILITIES,
                onClick = { viewModel.onModeSelected(ScenarioMode.PERSONAL_POSSIBILITIES) },
                label = { Text("Personal (4)") },
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(WhatIfTheme.spacing.md),
        ) {
            items(uiState.templates, key = { it.id }) { template ->
                TemplateOverviewCard(
                    template = template,
                    onClick = { viewModel.onInspectTemplate(template) },
                )
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TemplateOverviewCard(
    template: ScenarioTemplateOverview,
    onClick: () -> Unit,
) {
    LabSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ModeBadge(mode = template.mode)
            TelemetryChip(text = template.difficulty.name)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = template.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = template.premise,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TelemetryChip(text = "${template.defaultTicks} ${template.timeUnitLabel.uppercase()}")
            TelemetryChip(text = "${template.variableCount} VARS")
            TelemetryChip(text = "${template.ruleCount} RULES")
            TelemetryChip(text = "${template.eventCount} EVENTS")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TemplateDetailBottomSheet(
    template: ScenarioTemplateOverview,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ModeBadge(mode = template.mode)
            Text(
                text = template.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = template.premise,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (template.mode == ScenarioMode.PERSONAL_POSSIBILITIES) {
                EpistemicDisclaimerBanner()
            }
            LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Transparent Assumptions & Model Notes",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = template.assumptionsSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "Key Variables Included",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                template.sampleVariables.forEach { variableName ->
                    TelemetryChip(text = variableName)
                }
            }
            Text(
                text = "Template cloning into Room persistence unlocks in Stage B.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Close Preview")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

