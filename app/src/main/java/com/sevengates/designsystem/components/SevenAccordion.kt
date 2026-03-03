package com.sevengates.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import com.sevengates.designsystem.SevenTheme

/**
 * SevenAccordion provides a collapsible container for multi-set exercises and other expandable content.
 * Reduces scroll fatigue by allowing users to collapse content they're not actively editing.
 *
 * @param title The header text displayed in the accordion
 * @param state Controls expansion as well as the expansion callback
 * @param modifier Optional modifier for the accordion
 * @param badge Optional composable for a badge indicator (e.g., set completion status)
 * @param content The content to display when expanded
 */
@Suppress("FunctionName")
@Composable
fun SevenAccordion(
    title: String,
    state: SevenAccordionState,
    modifier: Modifier = Modifier,
    badge: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val rotationAngle by animateFloatAsState(
        targetValue = if (state.expanded) 180f else 0f,
        label = "accordion_rotation",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        // Header row with title, badge, and expand icon
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable { state.onExpandChange(!state.expanded) }
                    .padding(SevenTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = SevenTheme.typography.titleMedium,
                color = SevenTheme.colors.onSurface,
                modifier = Modifier.weight(1f),
            )

            if (badge != null) {
                Spacer(modifier = Modifier.width(SevenTheme.spacing.sm))
                badge()
            }

            Spacer(modifier = Modifier.width(SevenTheme.spacing.sm))

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = if (state.expanded) "Collapse" else "Expand",
                tint = SevenTheme.colors.onSurfaceVariant,
                modifier = Modifier.rotate(rotationAngle),
            )
        }

        // Expandable content with animation
        AnimatedVisibility(
            visible = state.expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = SevenTheme.spacing.md),
            ) {
                content()
            }
        }
    }
}
