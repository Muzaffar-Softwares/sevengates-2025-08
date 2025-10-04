package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Suppress("FunctionName")
@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onMinutesSelected: (Int) -> Unit,
    onCautionToggle: (Boolean) -> Unit,
    onEquipmentSelected: (EquipmentOption) -> Unit,
    onContinue: () -> Unit,
) {
    SevenSection(
        title = Copy.Onboarding.title,
        titleStyle = SevenTextStyle.HeadlineMedium,
    ) {
        SessionMinutesCard(state.sessionMinutes, onMinutesSelected)
        EquipmentCard(state.equipment, onEquipmentSelected)
        CautionCard(state.caution, onCautionToggle)
        Spacer(modifier = Modifier.height(SevenTheme.spacing.md))
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .requiredHeightIn(min = 48.dp)
                    .semantics(mergeDescendants = true) {}
                    .testTag("Onboarding-Continue"),
        ) {
            SevenButton(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
            ) {
                SevenText(
                    text = Copy.Onboarding.ctaContinue,
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SessionMinutesCard(
    selectedMinutes: Int,
    onMinutesSelected: (Int) -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-SessionMinutes"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Session length", sevenStyle = SevenTextStyle.TitleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm)) {
                listOf(20, 30, 45).forEach { minutes ->
                    val selected = minutes == selectedMinutes
                    SevenButton(
                        onClick = { onMinutesSelected(minutes) },
                        modifier =
                            Modifier
                                .testTag("Onboarding-Session-$minutes")
                                .minimumInteractiveComponentSize(),
                        enabled = !selected,
                    ) {
                        SevenText(
                            text = "$minutes min",
                            sevenStyle = SevenTextStyle.LabelLarge,
                            color = SevenTheme.colors.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun EquipmentCard(
    selected: EquipmentOption,
    onEquipmentSelected: (EquipmentOption) -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-Equipment"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Equipment available", sevenStyle = SevenTextStyle.TitleMedium)
            EquipmentOption.values().forEach { option ->
                SevenButton(
                    onClick = { onEquipmentSelected(option) },
                    modifier =
                        Modifier
                            .testTag("Onboarding-Equipment-${option.name}")
                            .minimumInteractiveComponentSize(),
                    enabled = option != selected,
                ) {
                    SevenText(
                        text = option.displayName(),
                        sevenStyle = SevenTextStyle.LabelLarge,
                        color = SevenTheme.colors.onPrimary,
                    )
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun CautionCard(
    caution: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-Caution"),
    ) {
        Row(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
                SevenText(text = "Recent irritation?", sevenStyle = SevenTextStyle.TitleMedium)
                Text(text = "Flag if knee/Achilles/hamstring/back is cranky today.")
            }
            Switch(
                checked = caution,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("Onboarding-CautionToggle"),
            )
        }
    }
}

private fun EquipmentOption.displayName(): String =
    when (this) {
        EquipmentOption.BODYWEIGHT -> "Bodyweight only"
        EquipmentOption.DUMBBELLS -> "Dumbbells / kettlebells"
    }
