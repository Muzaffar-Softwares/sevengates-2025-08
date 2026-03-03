@file:Suppress("MaxLineLength")

package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Scaffold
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

@Suppress("FunctionName", "LongMethod", "LongParameterList")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MobilitySessionScreen(
    state: MobilitySessionUiState,
    onMinutesLoggedChanged: (Int?) -> Unit,
    onComplete: () -> Unit,
    onBack: () -> Unit,
) {
    val minuteChoices =
        listOf(state.targetDurationMinutes, state.targetDurationMinutes + 5, state.targetDurationMinutes + 10)
    Scaffold(
        topBar = {
            BackTopAppBar(
                title = "Mobility / recovery",
                onBack = onBack,
                navigationTestTag = "Mobility-Back",
            )
        },
    ) { paddingValues ->
        SevenSection(
            modifier = Modifier.padding(paddingValues),
            title = "Recovery session",
            titleStyle = SevenTextStyle.HeadlineMedium,
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(
                        text = "Target ${state.targetDurationMinutes} minutes",
                        sevenStyle = SevenTextStyle.TitleMedium,
                    )
                    SevenText(
                        text = state.recipe,
                        sevenStyle = SevenTextStyle.BodyMedium,
                        color = SevenTheme.colors.onSurfaceVariant,
                    )
                }
            }
            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(
                        text = "Optional minutes logged",
                        sevenStyle = SevenTextStyle.TitleSmall,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                    ) {
                        minuteChoices.forEach { value ->
                            FilterChip(
                                selected = state.optionalMinutesLogged == value,
                                onClick = { onMinutesLoggedChanged(value) },
                                label = { SevenText("$value min", sevenStyle = SevenTextStyle.LabelMedium) },
                            )
                        }
                        FilterChip(
                            selected = state.optionalMinutesLogged == null,
                            onClick = { onMinutesLoggedChanged(null) },
                            label = { SevenText("Use target", sevenStyle = SevenTextStyle.LabelMedium) },
                        )
                    }
                }
            }
            SevenButton(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth().testTag("Mobility-Complete"),
            ) {
                SevenText(
                    text = "Complete mobility session",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
        }
    }
}
