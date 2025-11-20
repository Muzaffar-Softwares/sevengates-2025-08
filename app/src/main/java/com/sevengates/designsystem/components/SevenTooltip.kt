package com.sevengates.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme

/**
 * SevenTooltip provides inline help without navigation disruption.
 *
 * Features:
 * - Plain language content (11+ readability)
 * - Optional "Learn more" link
 * - Dismissible on outside tap
 *
 * @param text The tooltip content text
 * @param modifier Optional modifier for the tooltip
 * @param onLearnMore Optional callback invoked when "Learn more" link is clicked
 * @param onDismiss Optional callback invoked when the tooltip is dismissed via outside tap
 */
@Suppress("FunctionName", "ktlint:standard:function-naming")
@Composable
fun SevenTooltip(
    text: String,
    modifier: Modifier = Modifier,
    onLearnMore: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    if (onDismiss != null) {
        // When dismissible, show with a scrim overlay
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            // Scrim layer that dismisses on click
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(SevenTheme.colors.scrim.copy(alpha = 0.32f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss,
                        )
                        .semantics { contentDescription = "Dismiss tooltip" },
            )
            // Tooltip content layer (on top of scrim)
            TooltipContent(
                text = text,
                onLearnMore = onLearnMore,
                modifier = modifier,
            )
        }
    } else {
        // When not dismissible, show inline
        TooltipContent(
            text = text,
            onLearnMore = onLearnMore,
            modifier = modifier,
        )
    }
}

@Suppress("FunctionName", "ktlint:standard:function-naming")
@Composable
private fun TooltipContent(
    text: String,
    onLearnMore: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier =
            modifier
                .widthIn(max = 280.dp)
                .clip(shape)
                .background(SevenTheme.colors.surfaceVariant)
                .padding(SevenTheme.spacing.lg),
    ) {
        Text(
            text = text,
            style = SevenTheme.typography.bodyMedium,
            color = SevenTheme.colors.onSurfaceVariant,
        )

        if (onLearnMore != null) {
            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            TextButton(
                onClick = onLearnMore,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(
                    text = "Learn more",
                    style = SevenTheme.typography.labelLarge,
                )
            }
        }
    }
}
