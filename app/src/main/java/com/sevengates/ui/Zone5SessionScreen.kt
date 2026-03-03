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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.domain.microdose.EffortBucket
import com.sevengates.domain.microdose.PainLevel
import com.sevengates.domain.microdose.PainRegion
import com.sevengates.ui.components.BackTopAppBar
import kotlinx.coroutines.delay

@Suppress("FunctionName", "LongMethod", "LongParameterList")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Zone5SessionScreen(
    state: Zone5SessionUiState,
    onModalitySelected: (String) -> Unit,
    onEffortSelected: (EffortBucket?) -> Unit,
    onPainLevelSelected: (PainLevel) -> Unit,
    onPainRegionSelected: (PainRegion?) -> Unit,
    onComplete: () -> Unit,
    onBack: () -> Unit,
) {
    var running by rememberSaveable { mutableStateOf(false) }
    var currentRep by rememberSaveable { mutableIntStateOf(1) }
    var inHardPhase by rememberSaveable { mutableStateOf(true) }
    var remainingSeconds by rememberSaveable { mutableIntStateOf(state.hardSeconds) }

    LaunchedEffect(running, state.hardSeconds, state.easySeconds, state.reps) {
        while (running) {
            delay(1000)
            if (remainingSeconds > 1) {
                remainingSeconds -= 1
            } else {
                if (inHardPhase) {
                    inHardPhase = false
                    remainingSeconds = state.easySeconds
                } else if (currentRep < state.reps) {
                    currentRep += 1
                    inHardPhase = true
                    remainingSeconds = state.hardSeconds
                } else {
                    running = false
                }
            }
        }
    }

    Scaffold(
        topBar = {
            BackTopAppBar(
                title = "Zone 5 session",
                onBack = onBack,
                navigationTestTag = "Zone5-Back",
            )
        },
    ) { paddingValues ->
        SevenSection(
            modifier = Modifier.padding(paddingValues),
            title = "VO2 microdose",
            titleStyle = SevenTextStyle.HeadlineMedium,
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(
                        text = "Template ${state.templateId}",
                        sevenStyle = SevenTextStyle.TitleMedium,
                    )
                    SevenText(
                        text = "Rep $currentRep / ${state.reps}",
                        sevenStyle = SevenTextStyle.BodyMedium,
                    )
                    SevenText(
                        text = if (inHardPhase) "Hard interval" else "Easy recovery",
                        sevenStyle = SevenTextStyle.BodyMedium,
                    )
                    SevenText(
                        text = "${remainingSeconds}s remaining",
                        sevenStyle = SevenTextStyle.TitleLarge,
                    )
                    SevenButton(
                        onClick = { running = !running },
                        modifier = Modifier.fillMaxWidth().testTag("Zone5-TimerToggle"),
                    ) {
                        SevenText(
                            text = if (running) "Pause timer" else "Start timer",
                            sevenStyle = SevenTextStyle.LabelLarge,
                            color = SevenTheme.colors.onPrimary,
                        )
                    }
                }
            }

            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(text = "Modality", sevenStyle = SevenTextStyle.TitleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                    ) {
                        state.modalityOptions.forEach { modality ->
                            FilterChip(
                                selected = modality == state.selectedModality,
                                onClick = { onModalitySelected(modality) },
                                label = {
                                    SevenText(
                                        modality.toReadableLabel(),
                                        sevenStyle = SevenTextStyle.LabelMedium,
                                    )
                                },
                            )
                        }
                    }
                }
            }

            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(text = "Effort (optional)", sevenStyle = SevenTextStyle.TitleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                    ) {
                        EffortBucket.entries.forEach { effort ->
                            FilterChip(
                                selected = state.effortBucket == effort,
                                onClick = {
                                    onEffortSelected(
                                        if (state.effortBucket == effort) null else effort,
                                    )
                                },
                                label = {
                                    SevenText(
                                        effort.name.toReadableLabel(),
                                        sevenStyle = SevenTextStyle.LabelMedium,
                                    )
                                },
                            )
                        }
                    }
                }
            }

            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(text = "Pain check", sevenStyle = SevenTextStyle.TitleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                    ) {
                        PainLevel.entries.forEach { level ->
                            FilterChip(
                                selected = state.painLevel == level,
                                onClick = { onPainLevelSelected(level) },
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
                                        onClick = { onPainRegionSelected(region) },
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
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth().testTag("Zone5-Complete"),
            ) {
                SevenText(
                    text = "Complete Zone 5 session",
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
