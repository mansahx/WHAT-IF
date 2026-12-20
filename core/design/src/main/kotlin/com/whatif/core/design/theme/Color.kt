package com.whatif.core.design.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Dark-First Scientific Laboratory Palette (COLOR_TOKENS.md)
val LabVoid = Color(0xFF070A12)
val LabDeepNavy = Color(0xFF0D1322)
val LabInstrument = Color(0xFF131C31)
val LabElevated = Color(0xFF1B2640)
val LabHoverPressed = Color(0xFF233152)

val OutlineSubtle = Color(0xFF1E2942)
val OutlineDefault = Color(0xFF2B3B5E)
val OutlineFocus = Color(0xFF4D94FF)

val ElectricBlue = Color(0xFF4D94FF)
val ElectricBlueBright = Color(0xFF7FB3FF)
val ElectricBlueContainer = Color(0xFF12274A)
val OnElectricBlue = Color(0xFF041024)

val LabViolet = Color(0xFF9B7BFF)
val LabVioletContainer = Color(0xFF221945)
val OnLabViolet = Color(0xFF0C061F)

val ProbeCyan = Color(0xFF2DD4BF)
val ProbeCyanContainer = Color(0xFF0E2C2E)
val OnProbeCyan = Color(0xFF04201C)

val TextPrimaryDark = Color(0xFFF1F5F9)
val TextSecondaryDark = Color(0xFF94A3B8)
val TextMutedDark = Color(0xFF64748B)

val StatusPositive = Color(0xFF34D399)
val StatusPositiveContainer = Color(0xFF0C2E24)
val StatusWarning = Color(0xFFFBBF24)
val StatusWarningContainer = Color(0xFF33250B)
val StatusError = Color(0xFFF87171)
val StatusErrorContainer = Color(0xFF361419)
val StatusInfo = Color(0xFF60A5FA)
val StatusInfoContainer = Color(0xFF122442)

// Colorblind-safe Okabe-Ito-inspired Data Visualization Palette
val VizBlue = Color(0xFF4D94FF)
val VizAmber = Color(0xFFF59E0B)
val VizViolet = Color(0xFFA78BFA)
val VizTeal = Color(0xFF2DD4BF)
val VizCoral = Color(0xFFFB7185)
val VizLime = Color(0xFFA3E635)

// Optional Daylight Scientific Light Theme Palette
val LightVoid = Color(0xFFF4F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightInstrument = Color(0xFFEBF0F8)
val LightElevated = Color(0xFFE1E8F5)
val LightOutlineSubtle = Color(0xFFD8E1EE)
val LightOutlineDefault = Color(0xFFCBD5E1)
val LightElectricBlue = Color(0xFF1D4ED8)
val LightLabViolet = Color(0xFF6D28D9)
val LightProbeCyan = Color(0xFF0F766E)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)

val WhatIfDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = OnElectricBlue,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = Color(0xFFD6E6FF),
    secondary = LabViolet,
    onSecondary = OnLabViolet,
    secondaryContainer = LabVioletContainer,
    onSecondaryContainer = Color(0xFFE7DDFF),
    tertiary = ProbeCyan,
    onTertiary = OnProbeCyan,
    tertiaryContainer = ProbeCyanContainer,
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = LabVoid,
    onBackground = TextPrimaryDark,
    surface = LabDeepNavy,
    onSurface = TextPrimaryDark,
    surfaceVariant = LabInstrument,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = LabVoid,
    surfaceContainerLow = LabDeepNavy,
    surfaceContainer = LabInstrument,
    surfaceContainerHigh = LabElevated,
    surfaceContainerHighest = LabHoverPressed,
    outline = OutlineDefault,
    outlineVariant = OutlineSubtle,
    error = StatusError,
    onError = Color(0xFF2B080C),
    errorContainer = StatusErrorContainer,
    onErrorContainer = Color(0xFFFECACA),
)

val WhatIfLightColorScheme = lightColorScheme(
    primary = LightElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF0A2463),
    secondary = LightLabViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF2E1065),
    tertiary = LightProbeCyan,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCCFBF1),
    onTertiaryContainer = Color(0xFF042F2E),
    background = LightVoid,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightInstrument,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightVoid,
    surfaceContainer = LightInstrument,
    surfaceContainerHigh = LightElevated,
    surfaceContainerHighest = Color(0xFFD5DFEE),
    outline = LightOutlineDefault,
    outlineVariant = LightOutlineSubtle,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
)

@Immutable
data class WhatIfLabColors(
    val isDark: Boolean,
    val hairlineBorder: Color,
    val cardBorder: Color,
    val statusPositive: Color,
    val statusPositiveContainer: Color,
    val statusWarning: Color,
    val statusWarningContainer: Color,
    val statusInfo: Color,
    val statusInfoContainer: Color,
    val infiniteWorldsAccent: Color,
    val infiniteWorldsContainer: Color,
    val personalAccent: Color,
    val personalContainer: Color,
    val chartPalette: List<Color>,
    val ambientHeaderBrush: Brush,
    val branchEdgeBrush: Brush,
)

val DarkLabColors = WhatIfLabColors(
    isDark = true,
    hairlineBorder = OutlineSubtle,
    cardBorder = OutlineDefault,
    statusPositive = StatusPositive,
    statusPositiveContainer = StatusPositiveContainer,
    statusWarning = StatusWarning,
    statusWarningContainer = StatusWarningContainer,
    statusInfo = StatusInfo,
    statusInfoContainer = StatusInfoContainer,
    infiniteWorldsAccent = ElectricBlue,
    infiniteWorldsContainer = ElectricBlueContainer,
    personalAccent = ProbeCyan,
    personalContainer = ProbeCyanContainer,
    chartPalette = listOf(VizBlue, VizAmber, VizViolet, VizTeal, VizCoral, VizLime),
    ambientHeaderBrush = Brush.verticalGradient(
        colors = listOf(Color(0x59121E3A), Color(0x00070A12)),
    ),
    branchEdgeBrush = Brush.horizontalGradient(
        colors = listOf(ElectricBlue, LabViolet),
    ),
)

val LightLabColors = WhatIfLabColors(
    isDark = false,
    hairlineBorder = LightOutlineSubtle,
    cardBorder = LightOutlineDefault,
    statusPositive = Color(0xFF059669),
    statusPositiveContainer = Color(0xFFD1FAE5),
    statusWarning = Color(0xFFB45309),
    statusWarningContainer = Color(0xFFFEF3C7),
    statusInfo = Color(0xFF1D4ED8),
    statusInfoContainer = Color(0xFFDBEAFE),
    infiniteWorldsAccent = LightElectricBlue,
    infiniteWorldsContainer = Color(0xFFDBEAFE),
    personalAccent = LightProbeCyan,
    personalContainer = Color(0xFFCCFBF1),
    chartPalette = listOf(LightElectricBlue, Color(0xFFD97706), LightLabViolet, LightProbeCyan, Color(0xFFE11D48), Color(0xFF4D7C0F)),
    ambientHeaderBrush = Brush.verticalGradient(
        colors = listOf(Color(0x241D4ED8), Color(0x00F4F7FB)),
    ),
    branchEdgeBrush = Brush.horizontalGradient(
        colors = listOf(LightElectricBlue, LightLabViolet),
    ),
)

