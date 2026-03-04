package com.sevengates.designsystem.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme

/**
 * SevenChip provides mutually exclusive selection for session length, equipment options,
 * and persona selection. Supports filter, input, and suggestion variants.
 *
 * @param text The label text displayed on the chip
 * @param state Encapsulates selection and enabled flags
 * @param onClick Callback invoked when the chip is clicked
 * @param modifier Optional modifier for the chip
 * @param leadingIcon Optional composable for a leading icon
 */
@Suppress("FunctionName", "LongParameterList")
@Composable
fun SevenChip(
    text: String,
    state: SevenChipState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    FilterChip(
        selected = state.selected,
        onClick = onClick,
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(SevenTheme.spacing.sm))
                }
                Text(
                    text = text,
                    style = SevenTheme.typography.labelLarge,
                    maxLines = maxLines,
                    overflow = overflow,
                )
            }
        },
        modifier = modifier.minimumInteractiveComponentSize(),
        enabled = state.enabled,
        colors =
            FilterChipDefaults.filterChipColors(
                containerColor = SevenTheme.colors.surface,
                labelColor = SevenTheme.colors.onSurface,
                selectedContainerColor = SevenTheme.colors.primaryContainer,
                selectedLabelColor = SevenTheme.colors.onPrimaryContainer,
                disabledContainerColor = SevenTheme.colors.surfaceVariant.copy(alpha = 0.38f),
                disabledLabelColor = SevenTheme.colors.onSurface.copy(alpha = 0.38f),
            ),
        border =
            FilterChipDefaults.filterChipBorder(
                enabled = state.enabled,
                selected = state.selected,
                borderColor = SevenTheme.colors.outline,
                selectedBorderColor = SevenTheme.colors.primary,
                disabledBorderColor = SevenTheme.colors.outline.copy(alpha = 0.12f),
                borderWidth = 1.dp,
                selectedBorderWidth = 2.dp,
            ),
    )
}
