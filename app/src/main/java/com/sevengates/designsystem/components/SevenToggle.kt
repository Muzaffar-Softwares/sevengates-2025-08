package com.sevengates.designsystem.components

import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.sevengates.designsystem.SevenTheme

/**
 * SevenToggle is a Seven Design System styled checkbox component.
 * It provides consistent styling with the design system while maintaining
 * accessibility features.
 *
 * @param checked Whether the toggle is checked
 * @param onCheckedChange Callback invoked when the toggle state changes
 * @param modifier Optional modifier for the toggle
 * @param enabled Whether the toggle is enabled
 * @param contentDescription Accessibility content description
 */
@Suppress("FunctionName")
@Composable
fun SevenToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
) {
    Checkbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier =
            modifier.then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
        enabled = enabled,
        colors =
            CheckboxDefaults.colors(
                checkedColor = SevenTheme.colors.primary,
                uncheckedColor = SevenTheme.colors.outline,
                checkmarkColor = SevenTheme.colors.onPrimary,
                disabledCheckedColor = SevenTheme.colors.primary.copy(alpha = 0.38f),
                disabledUncheckedColor = SevenTheme.colors.outline.copy(alpha = 0.38f),
            ),
    )
}
