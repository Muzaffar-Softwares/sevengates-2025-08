package com.sevengates.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

data class SettingsRowMetadata(
    val label: String,
    val description: String? = null,
    val testTag: String,
)

@Suppress("FunctionName")
@Composable
internal fun SettingsRadioRow(
    metadata: SettingsRowMetadata,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag(metadata.testTag)
                .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
                .heightIn(min = SevenTheme.spacing.xxl + SevenTheme.spacing.lg)
                .padding(vertical = SevenTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null)
            Column(
                modifier = Modifier.padding(start = SevenTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
            ) {
                SevenText(
                    text = metadata.label,
                    sevenStyle = SevenTextStyle.BodyLarge,
                )
                metadata.description?.let {
                    SevenText(
                        text = it,
                        sevenStyle = SevenTextStyle.BodySmall,
                        color = SevenTheme.colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
internal fun SettingsToggleRow(
    metadata: SettingsRowMetadata,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag(metadata.testTag)
                .toggleable(
                    value = checked,
                    onValueChange = onCheckedChange,
                    role = Role.Switch,
                    enabled = enabled,
                )
                .heightIn(min = SevenTheme.spacing.xxl + SevenTheme.spacing.lg)
                .padding(vertical = SevenTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SevenText(
                text = metadata.label,
                sevenStyle = SevenTextStyle.BodyLarge,
                modifier = Modifier.weight(1f),
            )
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
        metadata.description?.let {
            SevenText(
                text = it,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}
