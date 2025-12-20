package com.sevengates.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

/**
 * Collapsible card displaying movement snacks summary and timeline.
 */
@Suppress("FunctionName", "LongParameterList")
@Composable
fun CollapsibleSnacksCard(
    completedCount: Int,
    totalCount: Int,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    SevenCard(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("CollapsibleSnacksCard"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            // Header with summary
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable { onToggleExpand() }
                        .testTag("CollapsibleSnacksCard-Header"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    SevenText(
                        text = "Movement snacks",
                        sevenStyle = SevenTextStyle.TitleMedium,
                    )
                    SevenText(
                        text = "$completedCount/$totalCount completed",
                        sevenStyle = SevenTextStyle.BodySmall,
                        color = SevenTheme.colors.onSurfaceVariant,
                        modifier = Modifier.testTag("CollapsibleSnacksCard-Summary"),
                    )
                }
                SevenText(
                    text = if (isExpanded) "▲" else "▼",
                    sevenStyle = SevenTextStyle.TitleMedium,
                    modifier = Modifier.testTag("CollapsibleSnacksCard-ExpandIcon"),
                )
            }

            // Expanded content
            if (isExpanded) {
                Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
                content()
            }
        }
    }
}
