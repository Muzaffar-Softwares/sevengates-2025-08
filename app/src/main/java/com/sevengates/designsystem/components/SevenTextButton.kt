package com.sevengates.designsystem.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme

@Suppress("FunctionName", "LongParameterList")
@Composable
fun SevenTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors =
        ButtonDefaults.textButtonColors(
            contentColor = SevenTheme.colors.primary,
            disabledContentColor = SevenTheme.colors.onSurface.copy(alpha = 0.38f),
        ),
    contentPadding: PaddingValues? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    val resolvedPadding =
        contentPadding
            ?: PaddingValues(
                horizontal = SevenTheme.spacing.md,
                vertical = SevenTheme.spacing.sm,
            )

    TextButton(
        onClick = onClick,
        modifier =
            modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .widthIn(min = 48.dp)
                .heightIn(min = 48.dp),
        enabled = enabled,
        colors = colors,
        contentPadding = resolvedPadding,
        interactionSource = interactionSource,
    ) {
        ProvideTextStyle(SevenTheme.typography.labelLarge) {
            content()
        }
    }
}
