package com.sevengates.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.sevengates.designsystem.tokens.DefaultSevenElevation
import com.sevengates.designsystem.tokens.DefaultSevenSpacing
import com.sevengates.designsystem.tokens.SevenColors
import com.sevengates.designsystem.tokens.SevenElevation
import com.sevengates.designsystem.tokens.SevenSpacing
import com.sevengates.designsystem.tokens.SevenTypography

private val LocalSevenSpacing = staticCompositionLocalOf { DefaultSevenSpacing }
private val LocalSevenElevation = staticCompositionLocalOf { DefaultSevenElevation }

/**
 * Entry point for Seven's design system. Applies consistent colors, typography, spacing, and elevation tokens.
 */
@Suppress("FunctionName")
@Composable
fun SevenTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (useDarkTheme) SevenColors.DarkColorScheme else SevenColors.LightColorScheme
    val typography = SevenTypography.Default
    val spacing = DefaultSevenSpacing
    val elevation = DefaultSevenElevation

    CompositionLocalProvider(
        LocalSevenSpacing provides spacing,
        LocalSevenElevation provides elevation,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}

object SevenTheme {
    val colors: ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography

    val spacing: SevenSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSevenSpacing.current

    val elevation: SevenElevation
        @Composable
        @ReadOnlyComposable
        get() = LocalSevenElevation.current
}
