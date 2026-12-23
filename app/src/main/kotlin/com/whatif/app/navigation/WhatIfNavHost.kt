package com.whatif.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.whatif.app.BuildConfig
import com.whatif.core.simulation.kernel.EngineMetadata
import com.whatif.feature.home.ExploreRoute
import com.whatif.feature.home.HomeRoute
import com.whatif.feature.home.OnboardingRoute
import com.whatif.feature.home.TemplatesRoute
import com.whatif.feature.rules.RuleBuilderRoute
import com.whatif.feature.scenario.CreateScenarioRoute
import com.whatif.feature.scenario.ScenarioConfigRoute
import com.whatif.feature.settings.SettingsRoute
import com.whatif.feature.variables.VariableEditorRoute
import kotlinx.serialization.Serializable

// Type-safe Navigation Compose routes (NAVIGATION_FLOW.md)
@Serializable data object OnboardingDest
@Serializable data object HomeDest
@Serializable data object ExploreDest
@Serializable data object TemplatesDest
@Serializable data object SettingsDest
@Serializable data object CreateScenarioDest
@Serializable data class ScenarioConfigDest(val scenarioId: String)
@Serializable data class VariableEditorDest(val scenarioId: String)
@Serializable data class RuleBuilderDest(val scenarioId: String)

private data class TopLevelNavItem(
    val route: Any,
    val label: String,
    val icon: ImageVector,
)

private val TOP_LEVEL_ITEMS = listOf(
    TopLevelNavItem(HomeDest, "Home", Icons.Rounded.Home),
    TopLevelNavItem(ExploreDest, "Explore", Icons.Rounded.Explore),
    TopLevelNavItem(TemplatesDest, "Templates", Icons.Rounded.AutoAwesomeMotion),
    TopLevelNavItem(SettingsDest, "Settings", Icons.Rounded.Settings),
)

@Composable
fun WhatIfNavHost(
    startOnOnboarding: Boolean,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = currentDestination?.let { dest ->
        TOP_LEVEL_ITEMS.any { dest.hasRoute(it.route::class) }
    } ?: !startOnOnboarding

    fun navigateTopLevel(target: Any) {
        navController.navigate(target) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (isTopLevel && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        TOP_LEVEL_ITEMS.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isTopLevel && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        TOP_LEVEL_ITEMS.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = if (startOnOnboarding) OnboardingDest else HomeDest,
                    ) {
                        composable<OnboardingDest> {
                            OnboardingRoute(
                                onFinished = {
                                    navController.navigate(HomeDest) {
                                        popUpTo<OnboardingDest> { inclusive = true }
                                    }
                                },
                            )
                        }

                        composable<HomeDest> {
                            HomeRoute(
                                onCreateScenario = { navController.navigate(CreateScenarioDest) },
                                onOpenScenario = { id ->
                                    navController.navigate(ScenarioConfigDest(id))
                                },
                                onNavigateToTemplates = { navigateTopLevel(TemplatesDest) },
                            )
                        }

                        composable<ExploreDest> {
                            ExploreRoute(
                                onOpenScenario = { id ->
                                    navController.navigate(ScenarioConfigDest(id))
                                },
                            )
                        }

                        composable<TemplatesDest> {
                            TemplatesRoute(
                                onTemplateCloned = { id ->
                                    navController.navigate(ScenarioConfigDest(id))
                                },
                            )
                        }

                        composable<CreateScenarioDest> {
                            CreateScenarioRoute(
                                onBack = { navController.popBackStack() },
                                onScenarioCreated = { newId ->
                                    navController.navigate(ScenarioConfigDest(newId)) {
                                        popUpTo<CreateScenarioDest> { inclusive = true }
                                    }
                                },
                            )
                        }

                        composable<ScenarioConfigDest> { entry ->
                            val args = entry.toRoute<ScenarioConfigDest>()
                            ScenarioConfigRoute(
                                scenarioId = args.scenarioId,
                                onBack = { navController.popBackStack() },
                                onOpenScenario = { otherId ->
                                    navController.navigate(ScenarioConfigDest(otherId)) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenVariables = { id ->
                                    navController.navigate(VariableEditorDest(id))
                                },
                                onOpenRules = { id ->
                                    navController.navigate(RuleBuilderDest(id))
                                },
                            )
                        }

                        composable<VariableEditorDest> { entry ->
                            val args = entry.toRoute<VariableEditorDest>()
                            VariableEditorRoute(
                                scenarioId = args.scenarioId,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<RuleBuilderDest> { entry ->
                            val args = entry.toRoute<RuleBuilderDest>()
                            RuleBuilderRoute(
                                scenarioId = args.scenarioId,
                                onBack = { navController.popBackStack() },
                                onGoToVariables = {
                                    navController.navigate(VariableEditorDest(args.scenarioId))
                                },
                            )
                        }

                        composable<SettingsDest> {
                            SettingsRoute(
                                engineVersion = EngineMetadata.ENGINE_VERSION,
                                appVersionName = BuildConfig.VERSION_NAME,
                            )
                        }
                    }
                }
            }
        }
    }
}
