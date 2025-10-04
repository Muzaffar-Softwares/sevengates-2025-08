package com.sevengates.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme

@Suppress("FunctionName", "LongParameterList")
@Composable
fun SevenButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    border: BorderStroke? = null,
    elevation: ButtonElevation? = null,
    contentPadding: PaddingValues? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    val resolvedShape = shape ?: MaterialTheme.shapes.medium
    val resolvedElevation = elevation ?: ButtonDefaults.buttonElevation(defaultElevation = SevenTheme.elevation.level1)
    val resolvedPadding =
        contentPadding
            ?: PaddingValues(
                horizontal = SevenTheme.spacing.lg,
                vertical = SevenTheme.spacing.lg,
            )

    Button(
        onClick = onClick,
        modifier =
            modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .widthIn(min = 48.dp)
                .heightIn(min = 48.dp),
        enabled = enabled,
        shape = resolvedShape,
        colors = colors,
        border = border,
        elevation = resolvedElevation,
        contentPadding = resolvedPadding,
        interactionSource = interactionSource,
    ) {
        ProvideTextStyle(SevenTheme.typography.labelLarge) {
            content()
        }
    }
}
