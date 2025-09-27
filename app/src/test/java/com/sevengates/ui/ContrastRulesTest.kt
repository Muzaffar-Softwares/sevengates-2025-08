package com.sevengates.ui

import androidx.compose.ui.graphics.Color
import com.sevengates.designsystem.tokens.SevenColors
import com.sevengates.ui.testing.contrastRatio
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ContrastRulesTest {
    private data class TokenPair(
        val foreground: () -> Color,
        val background: () -> Color,
        val minimum: Double,
    )

    @Test
    fun tokenPairs_meetContrastRequirements() {
        val lightPairs =
            listOf(
                TokenPair(
                    foreground = { SevenColors.LightColorScheme.onPrimary },
                    background = { SevenColors.LightColorScheme.primary },
                    minimum = 4.5,
                ),
                TokenPair(
                    foreground = { SevenColors.LightColorScheme.onSurface },
                    background = { SevenColors.LightColorScheme.surface },
                    minimum = 4.5,
                ),
                TokenPair(
                    foreground = { SevenColors.LightColorScheme.primary },
                    background = { SevenColors.LightColorScheme.surface },
                    minimum = 3.0,
                ),
            )

        val darkPairs =
            listOf(
                TokenPair(
                    foreground = { SevenColors.DarkColorScheme.onPrimary },
                    background = { SevenColors.DarkColorScheme.primary },
                    minimum = 4.5,
                ),
                TokenPair(
                    foreground = { SevenColors.DarkColorScheme.onSurface },
                    background = { SevenColors.DarkColorScheme.surface },
                    minimum = 4.5,
                ),
                TokenPair(
                    foreground = { SevenColors.DarkColorScheme.primary },
                    background = { SevenColors.DarkColorScheme.surface },
                    minimum = 3.0,
                ),
            )

        (lightPairs + darkPairs).forEach { pair ->
            val ratio = contrastRatio(pair.foreground(), pair.background())
            val message =
                "Expected contrast ratio >= " + pair.minimum + ", but was " + ratio
            assertTrue(ratio >= pair.minimum, message)
        }
    }
}
