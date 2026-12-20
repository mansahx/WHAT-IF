package com.whatif.core.design.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.whatif.core.model.ThemeMode

@Immutable
data class WhatIfSpacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val touchMin: Dp = 48.dp,
)

val WhatIfShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val LocalWhatIfLabColors = staticCompositionLocalOf { DarkLabColors }
val LocalWhatIfNumericTypography = staticCompositionLocalOf { WhatIfNumericTypography() }
val LocalWhatIfSpacing = staticCompositionLocalOf { WhatIfSpacing() }

object WhatIfTheme {
    val labColors: WhatIfLabColors
        @Composable
        @ReadOnlyComposable
        get() = LocalWhatIfLabColors.current

    val numericType: WhatIfNumericTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalWhatIfNumericTypography.current

    val spacing: WhatIfSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalWhatIfSpacing.current
}

@Composable
fun WhatIfTheme(
    themeMode: ThemeMode = ThemeMode.LAB_DARK,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LAB_DARK -> true
        ThemeMode.LAB_LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> WhatIfDarkColorScheme
        else -> WhatIfLightColorScheme
    }

    val labColors = if (darkTheme) DarkLabColors else LightLabColors

    CompositionLocalProvider(
        LocalWhatIfLabColors provides labColors,
        LocalWhatIfNumericTypography provides WhatIfNumericTypography(),
        LocalWhatIfSpacing provides WhatIfSpacing(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WhatIfTypography,
            shapes = WhatIfShapes,
            content = content,
        )
    }
}

