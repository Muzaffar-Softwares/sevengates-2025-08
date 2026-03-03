package com.sevengates.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = SevenTheme.spacing.lg,
                    top = paddingValues.calculateTopPadding() + SevenTheme.spacing.lg,
                    end = SevenTheme.spacing.lg,
                    bottom = paddingValues.calculateBottomPadding() + SevenTheme.spacing.lg,
                ),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            item {
                SevenText(text = "Session history", sevenStyle = SevenTextStyle.HeadlineMedium)
            }

            if (items.isEmpty()) {
                item {
                    SevenText(
                        text = "No sessions logged yet.",
                        sevenStyle = SevenTextStyle.BodyMedium,
                        color = SevenTheme.colors.onSurfaceVariant,
                    )
                }
            } else {
                items(items, key = { it.sessionId }) { item ->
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
