@file:Suppress("MaxLineLength")

package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.ui.components.BackTopAppBar

@Suppress("FunctionName", "LongMethod")
@Composable
fun WeekTargetsScreen(
    state: WeekTargetsUiState,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            BackTopAppBar(
                title = "Week targets",
                onBack = onBack,
                navigationTestTag = "WeekTargets-Back",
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
                SevenText(text = "Rolling 7-day targets", sevenStyle = SevenTextStyle.HeadlineMedium)
            }
            item {
                SevenCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(SevenTheme.spacing.md),
                        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                    ) {
                        SevenText(
                            "Strength ${state.rollingTargets.strengthDone}/${state.rollingTargets.strengthTarget}",
                            sevenStyle = SevenTextStyle.BodyMedium,
                        )
                        SevenText(
                            "Zone 2 ${state.rollingTargets.zone2Done}/${state.rollingTargets.zone2Target}",
                            sevenStyle = SevenTextStyle.BodyMedium,
                        )
                        SevenText(
                            "Mobility ${state.rollingTargets.mobilityDone}/${state.rollingTargets.mobilityTarget}",
                            sevenStyle = SevenTextStyle.BodyMedium,
                        )
                        SevenText(
                            "Zone 5 ${state.rollingTargets.zone5Done}/${state.rollingTargets.zone5Target}",
                            sevenStyle = SevenTextStyle.BodyMedium,
                        )
                    }
                }
            }
            item {
                SevenCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(SevenTheme.spacing.md),
                        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                    ) {
                        SevenText("Next best session", sevenStyle = SevenTextStyle.TitleSmall)
                        SevenText(state.nextBestSessionLabel, sevenStyle = SevenTextStyle.BodyMedium)
                        SevenText(
                            state.note,
                            sevenStyle = SevenTextStyle.BodySmall,
                            color = SevenTheme.colors.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                SevenButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().testTag("WeekTargets-Done"),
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
}
