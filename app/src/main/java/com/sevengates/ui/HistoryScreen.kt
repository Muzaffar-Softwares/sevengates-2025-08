package com.sevengates.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.ui.components.BackTopAppBar

@Suppress("FunctionName")
@Composable
fun HistoryScreen(
    items: List<HistoryItemUi>,
    onOpenSession: (Long) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            BackTopAppBar(
                title = "History",
                onBack = onBack,
                navigationTestTag = "History-Back",
            )
        },
    ) { paddingValues ->
        SevenSection(
            modifier = Modifier.padding(paddingValues),
            title = "Session history",
            titleStyle = SevenTextStyle.HeadlineMedium,
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            if (items.isEmpty()) {
                SevenText(
                    text = "No sessions logged yet.",
                    sevenStyle = SevenTextStyle.BodyMedium,
                    color = SevenTheme.colors.onSurfaceVariant,
                )
            } else {
                items.forEach { item ->
                    SevenCard(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSession(item.sessionId) }
                                .testTag("History-Item-${item.sessionId}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(SevenTheme.spacing.md),
                            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        ) {
                            SevenText(item.sessionTypeLabel, sevenStyle = SevenTextStyle.TitleSmall)
                            SevenText(item.dateLabel, sevenStyle = SevenTextStyle.BodySmall)
                            SevenText(item.durationLabel, sevenStyle = SevenTextStyle.BodySmall)
                        }
                    }
                }
            }
        }
    }
}
