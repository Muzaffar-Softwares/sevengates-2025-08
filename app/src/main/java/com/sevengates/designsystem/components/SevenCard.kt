package com.sevengates.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.sevengates.designsystem.SevenTheme

@Suppress("FunctionName", "LongParameterList")
@Composable
fun SevenCard(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    colors: CardColors = CardDefaults.cardColors(),
    border: BorderStroke? = null,
    elevation: CardElevation? = null,
    contentPadding: PaddingValues? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val resolvedShape = shape ?: MaterialTheme.shapes.medium
    val resolvedElevation = elevation ?: CardDefaults.cardElevation(defaultElevation = SevenTheme.elevation.level1)
    val resolvedPadding = contentPadding ?: PaddingValues(SevenTheme.spacing.lg)

    if (onClick != null) {
        val resolvedInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
        Card(
            modifier = modifier,
            shape = resolvedShape,
            colors = colors,
            border = border,
            elevation = resolvedElevation,
            onClick = onClick,
            enabled = enabled,
            interactionSource = resolvedInteractionSource,
        ) {
            Column(modifier = Modifier.padding(resolvedPadding), content = content)
        }
    } else {
        Card(
            modifier = modifier,
            shape = resolvedShape,
            colors = colors,
            border = border,
            elevation = resolvedElevation,
        ) {
            Column(modifier = Modifier.padding(resolvedPadding), content = content)
        }
    }
}
