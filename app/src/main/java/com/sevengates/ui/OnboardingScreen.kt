@file:Suppress("TooManyFunctions")

package com.sevengates.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.ui.components.BackTopAppBar

@Suppress("FunctionName", "LongParameterList", "LongMethod")
@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onMinutesSelected: (Int) -> Unit,
    onCautionToggle: (Boolean) -> Unit,
    onEquipmentSelected: (EquipmentOption) -> Unit,
    onToggleAdvancedEquipment: (Boolean) -> Unit,
    onSnackToggle: (Boolean) -> Unit = {},
    onAdvanceStep: (OnboardingStep) -> Unit,
    onCompleteOnboarding: () -> Unit,
) {
    when (state.currentStep) {
        OnboardingStep.HERO ->
            OnboardingHeroScreen(
                onContinue = { onAdvanceStep(OnboardingStep.CONFIGURATION) },
            )
        OnboardingStep.CONFIGURATION ->
            OnboardingConfigurationScreen(
                state = state,
                onMinutesSelected = onMinutesSelected,
                onCautionToggle = onCautionToggle,
                onEquipmentSelected = onEquipmentSelected,
                onToggleAdvancedEquipment = onToggleAdvancedEquipment,
                onSnackToggle = onSnackToggle,
                onContinue = { onAdvanceStep(OnboardingStep.TODAY_PREVIEW) },
                onBack = { onAdvanceStep(OnboardingStep.HERO) },
            )
        OnboardingStep.TODAY_PREVIEW ->
            OnboardingTodayPreviewScreen(
                state = state,
                onContinue = onCompleteOnboarding,
                onBack = { onAdvanceStep(OnboardingStep.CONFIGURATION) },
            )
    }
}

/**
 * Hero screen displaying value proposition and time commitment.
 * Requirements: 1.1, 1.2
 */
@Suppress("FunctionName")
@Composable
private fun OnboardingHeroScreen(onContinue: () -> Unit) {
    Scaffold { paddingValues ->
        SevenSection(
            modifier = Modifier.padding(paddingValues),
            title = null,
            titleStyle = SevenTextStyle.HeadlineMedium,
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.lg),
        ) {
            HeroContent()
            Spacer(modifier = Modifier.height(SevenTheme.spacing.md))
            HeroCta(onContinue = onContinue)
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun HeroContent() {
    Column(
        modifier = Modifier.testTag("Onboarding-Hero"),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        LinearProgressIndicator(
            progress = { 0f },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .testTag("Onboarding-Progress"),
        )
        SevenText(
            text = Copy.Onboarding.Progress.heroLabel,
            sevenStyle = SevenTextStyle.LabelLarge,
            color = SevenTheme.colors.secondary,
        )
        SevenText(
            text = Copy.Onboarding.Hero.valueProposition,
            sevenStyle = SevenTextStyle.HeadlineSmall,
        )
        HeroTimeCommitmentCard()
        HeroWhatsNextCard()
    }
}

@Suppress("FunctionName")
@Composable
private fun HeroTimeCommitmentCard() {
    SevenCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Time commitment", sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                text = Copy.Onboarding.Hero.timeCommitment,
                sevenStyle = SevenTextStyle.BodyMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun HeroWhatsNextCard() {
    SevenCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Here's what happens next", sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                text = Copy.Onboarding.Hero.whatsNext,
                sevenStyle = SevenTextStyle.BodyMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun HeroCta(onContinue: () -> Unit) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .requiredHeightIn(min = 48.dp)
                .semantics(mergeDescendants = true) {}
                .testTag("Onboarding-Hero-Continue"),
    ) {
        SevenButton(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            SevenText(
                text = Copy.Onboarding.Hero.ctaStart,
                sevenStyle = SevenTextStyle.LabelLarge,
                color = SevenTheme.colors.onPrimary,
            )
        }
    }
}

/**
 * Configuration screen with session length, equipment, and safety settings.
 */
@Suppress("FunctionName", "LongParameterList")
@Composable
private fun OnboardingConfigurationScreen(
    state: OnboardingUiState,
    onMinutesSelected: (Int) -> Unit,
    onCautionToggle: (Boolean) -> Unit,
    onEquipmentSelected: (EquipmentOption) -> Unit,
    onToggleAdvancedEquipment: (Boolean) -> Unit,
    onSnackToggle: (Boolean) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val totalSteps = Copy.Onboarding.Progress.totalSteps
    val stepsComplete =
        when {
            state.cautionAcknowledged -> totalSteps
            state.equipmentConfirmed -> totalSteps - 1
            else -> 1
        }
    val progress = stepsComplete.toFloat() / totalSteps.toFloat()
    val stepLabel =
        Copy.Onboarding.Progress.currentLabel(
            state.equipmentConfirmed,
            state.cautionAcknowledged,
            totalSteps,
        )

    Scaffold(
        topBar = {
            BackTopAppBar(
                title = Copy.Onboarding.title,
                onBack = onBack,
                navigationTestTag = "Onboarding-Back",
            )
        },
    ) { paddingValues ->
        SevenSection(
            modifier = Modifier.padding(paddingValues),
            title = null,
            titleStyle = SevenTextStyle.HeadlineMedium,
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            OnboardingIntro(progress = progress, stepLabel = stepLabel)
            SessionMinutesCard(
                selectedMinutes = state.sessionMinutes,
                onMinutesSelected = onMinutesSelected,
            )
            EquipmentCard(
                selected = state.equipment,
                showAdvanced = state.showAdvancedEquipment,
                onEquipmentSelected = onEquipmentSelected,
                onToggleAdvancedEquipment = onToggleAdvancedEquipment,
            )
            CautionCard(
                caution = state.caution,
                acknowledged = state.cautionAcknowledged,
                onToggle = onCautionToggle,
            )
            MovementSnackCard(
                enabled = state.movementSnackEnabled,
                onToggle = onSnackToggle,
            )
            Spacer(modifier = Modifier.height(SevenTheme.spacing.md))
            ContinueCta(onContinue = onContinue)
        }
    }
}

/**
 * Today preview screen showing personalized dashboard before final commitment.
 * Requirements: 1.3
 */
@Suppress("FunctionName")
@Composable
private fun OnboardingTodayPreviewScreen(
    state: OnboardingUiState,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            BackTopAppBar(
                title = Copy.Onboarding.TodayPreview.headline,
                onBack = onBack,
                navigationTestTag = "Onboarding-TodayPreview-Back",
            )
        },
    ) { paddingValues ->
        SevenSection(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .testTag("Onboarding-TodayPreview"),
            title = null,
            titleStyle = SevenTextStyle.HeadlineMedium,
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            SevenText(text = Copy.Onboarding.TodayPreview.subheadline, sevenStyle = SevenTextStyle.BodyLarge)
            TodayPreviewMilestonesCard()
            if (state.caution) {
                TodayPreviewSafetyBadge()
            }
            TodayPreviewSessionInfoCard(
                sessionMinutes = state.sessionMinutes,
                equipment = state.equipment,
            )
            Spacer(modifier = Modifier.height(SevenTheme.spacing.md))
            TodayPreviewCommitCta(onContinue = onContinue)
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun TodayPreviewMilestonesCard() {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-TodayPreview-Milestones"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = Copy.Onboarding.TodayPreview.milestoneLabel, sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                text = Copy.Onboarding.TodayPreview.milestoneDescription,
                sevenStyle = SevenTextStyle.BodyMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun TodayPreviewSafetyBadge() {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-TodayPreview-SafetyBadge"),
    ) {
        Row(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .background(
                            color = SevenTheme.colors.secondary.copy(alpha = 0.12f),
                            shape = MaterialTheme.shapes.small,
                        )
                        .padding(SevenTheme.spacing.sm),
            ) {
                SevenText(
                    text = "Safety Mode",
                    sevenStyle = SevenTextStyle.LabelMedium,
                    color = SevenTheme.colors.secondary,
                )
            }
            SevenText(
                text = "Active - We'll prioritize low-impact options",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun TodayPreviewSessionInfoCard(
    sessionMinutes: Int,
    equipment: EquipmentOption,
) {
    SevenCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Your first sessions", sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                text = "$sessionMinutes-minute sessions, ${equipment.displayName().lowercase()}",
                sevenStyle = SevenTextStyle.BodyMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun TodayPreviewCommitCta(onContinue: () -> Unit) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .requiredHeightIn(min = 48.dp)
                .semantics(mergeDescendants = true) {}
                .testTag("Onboarding-TodayPreview-Commit"),
    ) {
        SevenButton(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            SevenText(
                text = Copy.Onboarding.TodayPreview.ctaCommit,
                sevenStyle = SevenTextStyle.LabelLarge,
                color = SevenTheme.colors.onPrimary,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun OnboardingIntro(
    progress: Float,
    stepLabel: String,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        modifier = Modifier.testTag("Onboarding-Intro"),
    ) {
        SevenText(text = Copy.Onboarding.intro, sevenStyle = SevenTextStyle.BodyLarge)
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .testTag("Onboarding-Progress"),
        )
        SevenText(text = stepLabel, sevenStyle = SevenTextStyle.LabelLarge, color = SevenTheme.colors.secondary)
    }
}

@Suppress("FunctionName")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionMinutesCard(
    selectedMinutes: Int,
    onMinutesSelected: (Int) -> Unit,
) {
    val options = listOf(20, 30, 45)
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
            SevenText(
                text = Copy.Onboarding.Progress.stepLabel(step = 1),
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            SevenText(text = Copy.Onboarding.sessionHeader, sevenStyle = SevenTextStyle.TitleMedium)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                options.forEachIndexed { index, minutes ->
                    SegmentedButton(
                        selected = minutes == selectedMinutes,
                        onClick = { onMinutesSelected(minutes) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                        modifier = Modifier.testTag("Onboarding-Session-$minutes"),
                        label = {
                            Text(text = "$minutes min")
                        },
                    )
                }
            }
            SevenText(
                text = Copy.Onboarding.sessionTip,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun EquipmentCard(
    selected: EquipmentOption,
    showAdvanced: Boolean,
    onEquipmentSelected: (EquipmentOption) -> Unit,
    onToggleAdvancedEquipment: (Boolean) -> Unit,
) {
    val primaryOptions = listOf(EquipmentOption.BODYWEIGHT, EquipmentOption.DUMBBELLS)
    val advancedOptions = listOf(EquipmentOption.BARBELLS, EquipmentOption.FULL_GYM)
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
            SevenText(
                text = Copy.Onboarding.Progress.stepLabel(step = 2),
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            SevenText(
                text = Copy.Onboarding.equipmentHeader,
                sevenStyle = SevenTextStyle.TitleMedium,
            )
            SevenText(
                text = Copy.Onboarding.equipmentTip,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            primaryOptions.forEach { option ->
                EquipmentOptionRow(
                    option = option,
                    selected = option == selected,
                    onSelect = onEquipmentSelected,
                )
            }
            if (showAdvanced) {
                advancedOptions.forEach { option ->
                    EquipmentOptionRow(
                        option = option,
                        selected = option == selected,
                        onSelect = onEquipmentSelected,
                    )
                }
            }
            TextButton(
                onClick = { onToggleAdvancedEquipment(!showAdvanced) },
                modifier = Modifier.testTag("Onboarding-Equipment-AdvancedToggle"),
            ) {
                Text(
                    text =
                        if (showAdvanced) {
                            Copy.Onboarding.equipmentAdvancedDismiss
                        } else {
                            Copy.Onboarding.equipmentAdvancedCta
                        },
                )
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun EquipmentOptionRow(
    option: EquipmentOption,
    selected: Boolean,
    onSelect: (EquipmentOption) -> Unit,
) {
    val background = if (selected) SevenTheme.colors.secondary.copy(alpha = 0.12f) else Color.Transparent
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(color = background, shape = MaterialTheme.shapes.medium)
                .clickable(role = Role.RadioButton) { onSelect(option) }
                .padding(horizontal = SevenTheme.spacing.md, vertical = SevenTheme.spacing.sm)
                .testTag("Onboarding-Equipment-${option.name}"),
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = { onSelect(option) },
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SevenText(
                text = option.displayName(),
                sevenStyle = SevenTextStyle.BodyLarge,
            )
            SevenText(
                text = option.description(),
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun CautionCard(
    caution: Boolean,
    acknowledged: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val statusColor =
        if (acknowledged) {
            SevenTheme.colors.secondary
        } else {
            SevenTheme.colors.onSurfaceVariant
        }
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-Caution"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(
                text = Copy.Onboarding.Progress.stepLabel(step = 3),
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            CautionToggleRow(caution = caution, statusColor = statusColor, onToggle = onToggle)
            SafetyModeSupport(caution = caution)
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun MovementSnackCard(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-MovementSnack"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(
                text = Copy.Onboarding.Progress.stepLabel(step = 4),
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    SevenText(
                        text = Copy.Onboarding.snackHeader,
                        sevenStyle = SevenTextStyle.TitleMedium,
                    )
                    SevenText(
                        text = Copy.Onboarding.snackBody,
                        sevenStyle = SevenTextStyle.BodySmall,
                        color = SevenTheme.colors.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    modifier =
                        Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("Onboarding-MovementSnackToggle")
                            .semantics { contentDescription = "Toggle movement snacks" },
                )
            }
            SevenText(
                text = Copy.Onboarding.snackTip,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

private fun EquipmentOption.displayName(): String =
    when (this) {
        EquipmentOption.BODYWEIGHT -> "Bodyweight only"
        EquipmentOption.DUMBBELLS -> "Dumbbells or kettlebells"
        EquipmentOption.BARBELLS -> "Barbell rack or trap bar"
        EquipmentOption.FULL_GYM -> "Full gym access"
    }

private fun EquipmentOption.description(): String =
    when (this) {
        EquipmentOption.BODYWEIGHT -> "We will bias unilateral strength, tempo work, and isometrics."
        EquipmentOption.DUMBBELLS -> "Expect split stance lifts, carries, and moderate load pressing."
        EquipmentOption.BARBELLS -> "We can program heavy hinges, squats, and pulls with progressive loading."
        EquipmentOption.FULL_GYM -> "Full menu unlocked: heavy lifts, machines, and accessory variety."
    }

@Suppress("FunctionName")
@Composable
private fun CautionToggleRow(
    caution: Boolean,
    statusColor: Color,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
            SevenText(
                text = Copy.Onboarding.cautionHeader,
                sevenStyle = SevenTextStyle.TitleMedium,
                color = statusColor,
            )
            SevenText(
                text = Copy.Onboarding.cautionBody(caution),
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
        Switch(
            checked = caution,
            onCheckedChange = onToggle,
            modifier =
                Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("Onboarding-CautionToggle")
                    .semantics { contentDescription = "Toggle safety mode" },
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun SafetyModeSupport(caution: Boolean) {
    if (caution) {
        SevenText(
            text = Copy.Onboarding.cautionAlternativesTitle,
            sevenStyle = SevenTextStyle.LabelSmall,
            color = SevenTheme.colors.secondary,
        )
        Copy.Onboarding.cautionAlternatives.forEachIndexed { index, guidance ->
            SevenText(
                text = "${index + 1}. $guidance",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
    SevenText(
        text = Copy.Onboarding.cautionHelp(caution),
        sevenStyle = SevenTextStyle.BodySmall,
        color = SevenTheme.colors.onSurfaceVariant,
    )
}

@Suppress("FunctionName")
@Composable
private fun ContinueCta(onContinue: () -> Unit) {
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
