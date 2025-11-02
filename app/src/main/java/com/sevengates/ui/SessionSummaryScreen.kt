package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.ui.components.BackTopAppBar

@Suppress("FunctionName")
@Composable
fun SessionSummaryScreen(
    summary: SessionSummaryUi,
    onDone: () -> Unit,
    onBack: () -> Unit = onDone,
) {
    Scaffold(
        topBar = {
            BackTopAppBar(
                title = "Session summary",
                onBack = onBack,
                navigationTestTag = "SessionSummary-Back",
            )
        },
    ) { paddingValues ->
        SevenSection(
            modifier = Modifier.padding(paddingValues),
            title = "Session logged",
            titleStyle = SevenTextStyle.HeadlineMedium,
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            SevenCard(modifier = Modifier.fillMaxWidth().testTag("Summary-Card")) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(text = "Session #${summary.sessionId}", sevenStyle = SevenTextStyle.TitleMedium)
                    SevenText(text = "Duration ${summary.durationMinutes} min", sevenStyle = SevenTextStyle.BodyMedium)
                }
            }
            GreenWeekCard(rangesMet = true, accomplishments = summary.accomplishments)
            SevenButton(
                onClick = onDone,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("Summary-Done"),
            ) {
                SevenText(
                    text = "Back to Today",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
        }
    }
}
