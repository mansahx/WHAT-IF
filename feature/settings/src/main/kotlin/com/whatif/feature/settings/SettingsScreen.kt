package com.whatif.feature.settings

import android.os.Build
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.whatif.core.design.components.LabConfirmationDialog
import com.whatif.core.design.components.LabSurfaceCard
import com.whatif.core.design.components.TelemetryChip
import com.whatif.core.design.theme.WhatIfTheme
import com.whatif.core.model.ThemeMode

@Composable
fun SettingsRoute(
    engineVersion: String,
    appVersionName: String,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        uiState = uiState,
        engineVersion = engineVersion,
        appVersionName = appVersionName,
        onThemeModeSelected = viewModel::onThemeModeSelected,
        onDynamicColorToggled = viewModel::onDynamicColorToggled,
        onReduceMotionToggled = viewModel::onReduceMotionToggled,
        onAlwaysShowDataTableToggled = viewModel::onAlwaysShowDataTableToggled,
        onDefaultMonteCarloRunsSelected = viewModel::onDefaultMonteCarloRunsSelected,
        onDefaultPlaybackSpeedSelected = viewModel::onDefaultPlaybackSpeedSelected,
        onResetRequested = viewModel::onResetRequested,
        onResetDismissed = viewModel::onResetDismissed,
        onResetConfirmed = viewModel::onResetConfirmed,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    engineVersion: String,
    appVersionName: String,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onDynamicColorToggled: (Boolean) -> Unit,
    onReduceMotionToggled: (Boolean) -> Unit,
    onAlwaysShowDataTableToggled: (Boolean) -> Unit,
    onDefaultMonteCarloRunsSelected: (Int) -> Unit,
    onDefaultPlaybackSpeedSelected: (Int) -> Unit,
    onResetRequested: () -> Unit,
    onResetDismissed: () -> Unit,
    onResetConfirmed: () -> Unit,
) {
    val settings = uiState.settings
    val labColors = WhatIfTheme.labColors

    if (uiState.showResetDialog) {
        LabConfirmationDialog(
            title = "Reset Preferences?",
            body = "Restore laboratory dark theme, Monte Carlo defaults, and accessibility toggles to factory values.",
            confirmLabel = "Reset",
            isDestructive = true,
            onConfirm = onResetConfirmed,
            onDismiss = onResetDismissed,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WhatIfTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(WhatIfTheme.spacing.lg),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Offline laboratory appearance, simulation defaults, and privacy controls.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Appearance Section
        LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    ThemeMode.LAB_DARK to "Laboratory Dark",
                    ThemeMode.LAB_LIGHT to "Daylight Light",
                    ThemeMode.SYSTEM to "System",
                ).forEach { (mode, label) ->
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { onThemeModeSelected(mode) },
                        label = { Text(label) },
                    )
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Spacer(modifier = Modifier.height(12.dp))
                SettingsToggleRow(
                    title = "Material You Dynamic Color",
                    subtitle = "Opt in to wallpaper-derived palette on Android 12+",
                    checked = settings.useDynamicColor,
                    onCheckedChange = onDynamicColorToggled,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            SettingsToggleRow(
                title = "Reduce Motion",
                subtitle = "Prefer instant state transitions over animated glides",
                checked = settings.reduceMotion,
                onCheckedChange = onReduceMotionToggled,
            )

            Spacer(modifier = Modifier.height(12.dp))
            SettingsToggleRow(
                title = "Always Show Data Table Toggle",
                subtitle = "Keep TalkBack-friendly tabular fallback pinned on all charts",
                checked = settings.alwaysShowDataTableToggle,
                onCheckedChange = onAlwaysShowDataTableToggled,
            )
        }

        // Simulation Defaults Section
        LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Simulation Defaults",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Default Monte Carlo Iterations",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(50, 100, 200, 500).forEach { preset ->
                    FilterChip(
                        selected = settings.defaultMonteCarloRuns == preset,
                        onClick = { onDefaultMonteCarloRunsSelected(preset) },
                        label = {
                            Text(
                                text = "$preset runs",
                                style = WhatIfTheme.numericType.deltaBadge,
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Default Step Playback Speed",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 5).forEach { speed ->
                    FilterChip(
                        selected = settings.defaultPlaybackSpeedMultiplier == speed,
                        onClick = { onDefaultPlaybackSpeedSelected(speed) },
                        label = {
                            Text(
                                text = "${speed}x",
                                style = WhatIfTheme.numericType.deltaBadge,
                            )
                        },
                    )
                }
            }
        }

        // Offline Privacy Verification Card
        LabSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = labColors.statusPositive,
                )
                Text(
                    text = "Offline-First Privacy Guarantee",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Zero INTERNET permission is declared in this application. All simulations, seeds, and personal assumptions remain strictly on your device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TelemetryChip(
                    text = "NETWORK: NONE",
                    containerColor = labColors.statusPositiveContainer,
                    contentColor = labColors.statusPositive,
                )
                TelemetryChip(text = "APP $appVersionName")
                TelemetryChip(text = "ENGINE $engineVersion")
            }
        }

        OutlinedButton(
            onClick = onResetRequested,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Reset Preferences to Defaults")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

