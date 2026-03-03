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
import com.sevengates.domain.microdose.PainLevel
import com.sevengates.domain.microdose.PainRegion
import com.sevengates.ui.components.BackTopAppBar

@Suppress("FunctionName", "LongMethod", "LongParameterList")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PowerPrimerScreen(
    state: PowerPrimerUiState,
    onCompletedChanged: (Boolean) -> Unit,
    onQuietLandingsChanged: (Boolean) -> Unit,
    onPainLevelChanged: (PainLevel) -> Unit,
    onPainRegionChanged: (PainRegion?) -> Unit,
    onContinueToStrength: () -> Unit,
    onSkip: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            BackTopAppBar(
                title = "Power primer",
                onBack = onBack,
                navigationTestTag = "PowerPrimer-Back",
            )
        },
    ) { paddingValues ->
        SevenSection(
            modifier = Modifier.padding(paddingValues),
            title = "Primer before strength",
            titleStyle = SevenTextStyle.HeadlineMedium,
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(
                        text = "${state.targetDurationMinutes}-minute low-contact primer",
                        sevenStyle = SevenTextStyle.TitleSmall,
                    )
                    SevenText(
                        text = "Stop if landings get loud/heavy, form degrades, or pain appears.",
                        sevenStyle = SevenTextStyle.BodySmall,
                        color = SevenTheme.colors.onSurfaceVariant,
                    )
                }
            }
            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText("Completed?", sevenStyle = SevenTextStyle.TitleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                    ) {
                        FilterChip(
                            selected = state.completed,
                            onClick = { onCompletedChanged(true) },
                            label = { SevenText("Yes", sevenStyle = SevenTextStyle.LabelMedium) },
                        )
                        FilterChip(
                            selected = !state.completed,
                            onClick = { onCompletedChanged(false) },
                            label = { SevenText("No", sevenStyle = SevenTextStyle.LabelMedium) },
                        )
                    }
                    SevenText("Landings quiet & controlled?", sevenStyle = SevenTextStyle.TitleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                    ) {
                        FilterChip(
                            selected = state.quietLandings,
                            onClick = { onQuietLandingsChanged(true) },
                            label = { SevenText("Yes", sevenStyle = SevenTextStyle.LabelMedium) },
                        )
                        FilterChip(
                            selected = !state.quietLandings,
                            onClick = { onQuietLandingsChanged(false) },
                            label = { SevenText("No", sevenStyle = SevenTextStyle.LabelMedium) },
                        )
                    }
                    SevenText("Pain during primer", sevenStyle = SevenTextStyle.TitleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                    ) {
                        PainLevel.entries.forEach { level ->
                            FilterChip(
                                selected = state.painLevel == level,
                                onClick = { onPainLevelChanged(level) },
                                label = {
                                    SevenText(
                                        level.name.toReadableLabel(),
                                        sevenStyle = SevenTextStyle.LabelMedium,
                                    )
                                },
                            )
                        }
                    }
                    if (state.painLevel != PainLevel.NONE) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        ) {
                            PainRegion.entries
                                .filter { it != PainRegion.NONE }
                                .forEach { region ->
                                    FilterChip(
                                        selected = state.painRegion == region,
                                        onClick = { onPainRegionChanged(region) },
                                        label = {
                                            SevenText(
                                                region.name.toReadableLabel(),
                                                sevenStyle = SevenTextStyle.LabelSmall,
                                            )
                                        },
                                    )
                                }
                        }
                    }
                }
            }
            SevenButton(
                onClick = onContinueToStrength,
                modifier = Modifier.fillMaxWidth().testTag("PowerPrimer-Continue"),
            ) {
                SevenText(
                    text = "Continue to strength",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
            SevenButton(
                onClick = onSkip,
                modifier = Modifier.fillMaxWidth().testTag("PowerPrimer-Skip"),
            ) {
                SevenText(
                    text = "Skip primer",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
        }
    }
}

private fun String.toReadableLabel(): String {
    val normalized = lowercase().replace('_', ' ')
    return normalized.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}
