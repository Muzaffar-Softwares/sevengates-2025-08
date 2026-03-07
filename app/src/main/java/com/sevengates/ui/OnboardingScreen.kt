@file:Suppress("TooManyFunctions")

package com.sevengates.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sevengates.data.BaselineAssessment
import com.sevengates.data.DecathlonCategory
import com.sevengates.data.DecathlonTaskLibrary
import com.sevengates.data.EquipmentCategory
import com.sevengates.data.EquipmentItem
import com.sevengates.data.Sex
import com.sevengates.data.UnitSystem
import com.sevengates.data.UserDecathlonGoals
import com.sevengates.data.Vo2ProxyLevel
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.domain.HeightConverter
import com.sevengates.domain.HeightValidator
import com.sevengates.domain.WeightConverter
import com.sevengates.domain.WeightValidator
import com.sevengates.ui.components.BackTopAppBar
import com.sevengates.ui.components.UnitToggle
import java.util.Locale
import kotlin.math.roundToInt

@Suppress("FunctionName", "LongParameterList", "LongMethod")
@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onAgeChanged: (Int?) -> Unit = {},
    onSexSelected: (Sex) -> Unit = {},
    onHeightChanged: (Float?) -> Unit = {},
    onHeightUnitChanged: (UnitSystem) -> Unit = {},
    onWeightChanged: (Float?) -> Unit = {},
    onWeightUnitChanged: (UnitSystem) -> Unit = {},
    onDecathlonGoalsChanged: (UserDecathlonGoals) -> Unit = {},
    onBaselineChanged: (BaselineAssessment) -> Unit = {},
    onBaselineSkipped: () -> Unit = {},
    onMinutesSelected: (Int) -> Unit,
    onCautionToggle: (Boolean) -> Unit,
    onEquipmentSelected: (EquipmentOption) -> Unit,
    onEquipmentItemToggled: (EquipmentItem, Boolean) -> Unit = { _, _ -> },
    onToggleAdvancedEquipment: (Boolean) -> Unit,
    onSnackToggle: (Boolean) -> Unit = {},
    onAdvanceStep: (OnboardingStep) -> Unit,
    onCompleteOnboarding: () -> Unit,
) {
    when (state.currentStep) {
        OnboardingStep.HERO ->
            OnboardingHeroScreen(
                onContinue = { onAdvanceStep(OnboardingStep.ABOUT_YOU) },
            )
        OnboardingStep.ABOUT_YOU ->
            OnboardingAboutYouScreen(
                state = state,
                onAgeChanged = onAgeChanged,
                onSexSelected = onSexSelected,
                onHeightChanged = onHeightChanged,
                onHeightUnitChanged = onHeightUnitChanged,
                onWeightChanged = onWeightChanged,
                onWeightUnitChanged = onWeightUnitChanged,
                onContinue = { onAdvanceStep(OnboardingStep.DECATHLON) },
                onBack = { onAdvanceStep(OnboardingStep.HERO) },
            )
        OnboardingStep.DECATHLON ->
            OnboardingDecathlonScreen(
                state = state,
                onGoalsChanged = onDecathlonGoalsChanged,
                onContinue = { onAdvanceStep(OnboardingStep.BASELINE) },
                onBack = { onAdvanceStep(OnboardingStep.ABOUT_YOU) },
            )
        OnboardingStep.BASELINE ->
            OnboardingBaselineScreen(
                state = state,
                onBaselineChanged = onBaselineChanged,
                onSkip = {
                    onBaselineSkipped()
                    onAdvanceStep(OnboardingStep.EQUIPMENT)
                },
                onContinue = { onAdvanceStep(OnboardingStep.EQUIPMENT) },
                onBack = { onAdvanceStep(OnboardingStep.DECATHLON) },
            )
        OnboardingStep.EQUIPMENT ->
            OnboardingEquipmentScreen(
                state = state,
                onMinutesSelected = onMinutesSelected,
                onEquipmentSelected = onEquipmentSelected,
                onEquipmentItemToggled = onEquipmentItemToggled,
                onToggleAdvancedEquipment = onToggleAdvancedEquipment,
                onContinue = { onAdvanceStep(OnboardingStep.SAFETY) },
                onBack = { onAdvanceStep(OnboardingStep.BASELINE) },
            )
        OnboardingStep.SAFETY ->
            OnboardingSafetyScreen(
                state = state,
                onCautionToggle = onCautionToggle,
                onSnackToggle = onSnackToggle,
                onContinue = { onAdvanceStep(OnboardingStep.PLAN_PREVIEW) },
                onBack = { onAdvanceStep(OnboardingStep.EQUIPMENT) },
            )
        OnboardingStep.PLAN_PREVIEW ->
            OnboardingPlanPreviewScreen(
                state = state,
                onContinue = onCompleteOnboarding,
                onBack = { onAdvanceStep(OnboardingStep.SAFETY) },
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
    val scrollState = rememberScrollState()
    Scaffold { paddingValues ->
        SevenSection(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .verticalScroll(scrollState),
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
 * About You screen for collecting personal details (age, sex, height, weight).
 */
@Suppress("FunctionName", "LongParameterList", "UnusedParameter")
@Composable
private fun OnboardingAboutYouScreen(
    state: OnboardingUiState,
    onAgeChanged: (Int?) -> Unit,
    onSexSelected: (Sex) -> Unit,
    onHeightChanged: (Float?) -> Unit,
    onHeightUnitChanged: (UnitSystem) -> Unit,
    onWeightChanged: (Float?) -> Unit,
    onWeightUnitChanged: (UnitSystem) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val scrollState = rememberScrollState()
    Scaffold(
        topBar = {
            BackTopAppBar(
                title = Copy.Onboarding.title,
                onBack = onBack,
                navigationTestTag = "Onboarding-AboutYou-Back",
            )
        },
    ) { paddingValues ->
        SevenSection(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .verticalScroll(scrollState)
                    .testTag("Onboarding-AboutYou"),
            title = null,
            titleStyle = SevenTextStyle.HeadlineMedium,
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            SevenText(
                text = "Tell us about yourself",
                sevenStyle = SevenTextStyle.HeadlineSmall,
            )
            SevenText(
                text = "This helps us personalize your training and calculate accurate fitness metrics.",
                sevenStyle = SevenTextStyle.BodyMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )

            AgeInputCard(
                age = state.age,
                onAgeChanged = onAgeChanged,
            )
            SexSelectionCard(
                selectedSex = state.sex,
                onSexSelected = onSexSelected,
            )
            HeightInputCard(
                heightCm = state.heightCm,
                unitSystem = state.heightUnitSystem,
                onHeightChanged = onHeightChanged,
                onUnitChanged = onHeightUnitChanged,
            )
            WeightInputCard(
                weightKg = state.weightKg,
                unitSystem = state.weightUnitSystem,
                onWeightChanged = onWeightChanged,
                onUnitChanged = onWeightUnitChanged,
            )

            Spacer(modifier = Modifier.height(SevenTheme.spacing.md))
            AboutYouContinueCta(
                enabled = state.personalDetailsComplete,
                onContinue = onContinue,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun AgeInputCard(
    age: Int?,
    onAgeChanged: (Int?) -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-Age"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Age", sevenStyle = SevenTextStyle.TitleMedium)
            OutlinedTextField(
                value = age?.toString() ?: "",
                onValueChange = { value ->
                    val parsed = value.filter { it.isDigit() }.take(3).toIntOrNull()
                    onAgeChanged(parsed)
                },
                label = { Text("Years") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("Onboarding-Age-Input"),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("FunctionName")
@Composable
private fun SexSelectionCard(
    selectedSex: Sex?,
    onSexSelected: (Sex) -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-Sex"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Gender", sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                text = "Used for physiological calculations",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedSex == Sex.MALE,
                    onClick = { onSexSelected(Sex.MALE) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("Onboarding-Sex-Male"),
                    label = { Text("Male") },
                )
                SegmentedButton(
                    selected = selectedSex == Sex.FEMALE,
                    onClick = { onSexSelected(Sex.FEMALE) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("Onboarding-Sex-Female"),
                    label = { Text("Female") },
                )
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun HeightInputCard(
    heightCm: Float?,
    unitSystem: UnitSystem,
    onHeightChanged: (Float?) -> Unit,
    onUnitChanged: (UnitSystem) -> Unit,
) {
    val displayValue =
        remember(heightCm, unitSystem) {
            heightCm?.let { cm ->
                when (unitSystem) {
                    UnitSystem.Metric -> cm
                    UnitSystem.Imperial -> HeightConverter.cmToFeet(cm)
                }
            }
        }
    var textValue by
        remember(displayValue, unitSystem) {
            mutableStateOf(
                displayValue?.let { formatHeightDisplay(it, unitSystem) } ?: "",
            )
        }
    val validationError =
        remember(heightCm, unitSystem) {
            heightCm?.let { HeightValidator.getValidationError(it, unitSystem) }
        }

    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-Height"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Height", sevenStyle = SevenTextStyle.TitleMedium)
            HeightUnitToggle(
                unitSystem = unitSystem,
                onUnitChanged = onUnitChanged,
            )
            HeightTextField(
                textValue = textValue,
                onTextValueChange = { newValue ->
                    textValue = newValue
                    handleHeightChange(newValue, unitSystem, onHeightChanged)
                },
                unitSystem = unitSystem,
                validationError = validationError,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun HeightUnitToggle(
    unitSystem: UnitSystem,
    onUnitChanged: (UnitSystem) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
            selected = unitSystem == UnitSystem.Metric,
            onClick = { onUnitChanged(UnitSystem.Metric) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            modifier = Modifier.testTag("Onboarding-Height-Unit-Cm"),
            label = { Text("cm") },
        )
        SegmentedButton(
            selected = unitSystem == UnitSystem.Imperial,
            onClick = { onUnitChanged(UnitSystem.Imperial) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            modifier = Modifier.testTag("Onboarding-Height-Unit-Ft"),
            label = { Text("ft") },
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun HeightTextField(
    textValue: String,
    onTextValueChange: (String) -> Unit,
    unitSystem: UnitSystem,
    validationError: String?,
) {
    OutlinedTextField(
        value = textValue,
        onValueChange = { value ->
            val filtered = filterHeightInput(value, unitSystem)
            onTextValueChange(filtered)
        },
        label = {
            Text(
                when (unitSystem) {
                    UnitSystem.Metric -> "cm"
                    UnitSystem.Imperial -> "ft"
                },
            )
        },
        keyboardOptions =
            KeyboardOptions(
                keyboardType =
                    when (unitSystem) {
                        UnitSystem.Metric -> KeyboardType.Number
                        UnitSystem.Imperial -> KeyboardType.Decimal
                    },
            ),
        singleLine = true,
        isError = validationError != null,
        supportingText =
            validationError?.let {
                { Text(it) }
            },
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-Height-Input"),
    )
}

private fun formatHeightDisplay(
    value: Float,
    unitSystem: UnitSystem,
): String =
    when (unitSystem) {
        UnitSystem.Metric -> value.roundToInt().toString()
        UnitSystem.Imperial -> formatDecimalDisplay(value)
    }

private fun filterHeightInput(
    value: String,
    unitSystem: UnitSystem,
): String =
    when (unitSystem) {
        UnitSystem.Metric -> value.filter { it.isDigit() }.take(3)
        UnitSystem.Imperial ->
            value.filter { it.isDigit() || it == '.' }
                .let { ensureSingleDecimalPoint(it) }
                .let { limitDecimalPlaces(it) }
    }

private fun handleHeightChange(
    textValue: String,
    unitSystem: UnitSystem,
    onHeightChanged: (Float?) -> Unit,
) {
    val parsed = textValue.toFloatOrNull()
    val heightInCm =
        parsed?.let { displayHeight ->
            when (unitSystem) {
                UnitSystem.Metric -> displayHeight
                UnitSystem.Imperial -> HeightConverter.feetToCm(displayHeight)
            }
        }
    onHeightChanged(heightInCm)
}

@Suppress("FunctionName")
@Composable
private fun WeightInputCard(
    weightKg: Float?,
    unitSystem: UnitSystem,
    onWeightChanged: (Float?) -> Unit,
    onUnitChanged: (UnitSystem) -> Unit,
) {
    val displayValue = rememberDisplayValue(weightKg, unitSystem)
    var textValue by rememberTextValue(displayValue)
    val validationError = rememberValidationError(weightKg, unitSystem)

    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-Weight"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Weight", sevenStyle = SevenTextStyle.TitleMedium)

            UnitToggle(
                selectedUnit = unitSystem,
                onUnitSelected = onUnitChanged,
            )

            WeightTextField(
                textValue = textValue,
                onTextValueChange = { newValue ->
                    textValue = newValue
                    handleWeightChange(newValue, unitSystem, onWeightChanged)
                },
                unitSystem = unitSystem,
                validationError = validationError,
            )
        }
    }
}

@Composable
private fun rememberDisplayValue(
    weightKg: Float?,
    unitSystem: UnitSystem,
): Float? =
    remember(weightKg, unitSystem) {
        weightKg?.let { kg ->
            when (unitSystem) {
                UnitSystem.Metric -> kg
                UnitSystem.Imperial -> WeightConverter.kgToLbs(kg)
            }
        }
    }

@Composable
private fun rememberTextValue(displayValue: Float?): MutableState<String> =
    remember(displayValue) {
        mutableStateOf(
            displayValue?.let { formatWeightDisplay(it) } ?: "",
        )
    }

private fun formatWeightDisplay(value: Float): String = formatDecimalDisplay(value)

private fun formatDecimalDisplay(value: Float): String =
    if (value % 1 == 0f) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
    }

@Composable
private fun rememberValidationError(
    weightKg: Float?,
    unitSystem: UnitSystem,
): String? =
    remember(weightKg, unitSystem) {
        weightKg?.let { WeightValidator.getValidationError(it, unitSystem) }
    }

@Suppress("FunctionName")
@Composable
private fun WeightTextField(
    textValue: String,
    onTextValueChange: (String) -> Unit,
    unitSystem: UnitSystem,
    validationError: String?,
) {
    OutlinedTextField(
        value = textValue,
        onValueChange = { value ->
            val filtered = filterWeightInput(value)
            onTextValueChange(filtered)
        },
        label = {
            Text(
                when (unitSystem) {
                    UnitSystem.Metric -> "kg"
                    UnitSystem.Imperial -> "lbs"
                },
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        isError = validationError != null,
        supportingText =
            validationError?.let {
                { Text(it) }
            },
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-Weight-Input"),
    )
}

private fun filterWeightInput(value: String): String =
    value.filter { it.isDigit() || it == '.' }
        .let { ensureSingleDecimalPoint(it) }
        .let { limitDecimalPlaces(it) }

private fun ensureSingleDecimalPoint(str: String): String {
    val firstDot = str.indexOf('.')
    return if (firstDot >= 0) {
        str.substring(0, firstDot + 1) + str.substring(firstDot + 1).replace(".", "")
    } else {
        str
    }
}

private fun limitDecimalPlaces(str: String): String {
    val dotIndex = str.indexOf('.')
    return if (dotIndex >= 0 && str.length > dotIndex + 3) {
        str.substring(0, dotIndex + 3)
    } else {
        str
    }
}

private fun handleWeightChange(
    textValue: String,
    unitSystem: UnitSystem,
    onWeightChanged: (Float?) -> Unit,
) {
    val parsed = textValue.toFloatOrNull()
    val weightInKg =
        parsed?.let { displayWeight ->
            when (unitSystem) {
                UnitSystem.Metric -> displayWeight
                UnitSystem.Imperial -> WeightConverter.lbsToKg(displayWeight)
            }
        }
    onWeightChanged(weightInKg)
}

@Suppress("FunctionName")
@Composable
private fun AboutYouContinueCta(
    enabled: Boolean,
    onContinue: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .requiredHeightIn(min = 48.dp)
                .semantics(mergeDescendants = true) {}
                .testTag("Onboarding-AboutYou-Continue"),
    ) {
        SevenButton(
            onClick = onContinue,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        ) {
            SevenText(
                text = "Continue",
                sevenStyle = SevenTextStyle.LabelLarge,
                color = if (enabled) SevenTheme.colors.onPrimary else SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName", "UnusedPrivateMember")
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

@Suppress("FunctionName", "UnusedPrivateMember")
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

@Suppress("FunctionName", "UnusedPrivateMember")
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

@Suppress("FunctionName", "UnusedPrivateMember")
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

@Suppress("FunctionName", "UnusedPrivateMember")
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

@Suppress("FunctionName", "UnusedPrivateMember")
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

@Suppress("FunctionName", "UnusedPrivateMember")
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

@Suppress("FunctionName", "UnusedPrivateMember")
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

@Suppress("FunctionName", "UnusedPrivateMember")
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

/**
 * Formats a weekly time range (min–max minutes) into a human-readable string.
 * Examples: "60–80m", "1h 30m–2h", "2–3h"
 */
private fun formatWeeklyTimeRange(
    minMinutes: Int,
    maxMinutes: Int,
): String {
    fun formatTime(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return when {
            hours > 0 && mins > 0 -> "${hours}h ${mins}m"
            hours > 0 -> "${hours}h"
            else -> "${mins}m"
        }
    }
    return "${formatTime(minMinutes)}–${formatTime(maxMinutes)} per week"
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

@Suppress("FunctionName", "UnusedPrivateMember")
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

// ============================================================================
// Decathlon Goal Selection Screen
// ============================================================================

@OptIn(ExperimentalLayoutApi::class)
@Suppress("FunctionName", "LongMethod")
@Composable
private fun OnboardingDecathlonScreen(
    state: OnboardingUiState,
    onGoalsChanged: (UserDecathlonGoals) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val scrollState = rememberScrollState()
    var customGoalText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            BackTopAppBar(
                title = Copy.Onboarding.title,
                onBack = onBack,
                navigationTestTag = "Onboarding-Back",
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .padding(horizontal = SevenTheme.spacing.md)
                    .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            LinearProgressIndicator(
                progress = { 3f / 7f },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .testTag("Onboarding-Progress"),
            )
            SevenText(
                text = Copy.Onboarding.Decathlon.headline,
                sevenStyle = SevenTextStyle.HeadlineSmall,
            )
            SevenText(
                text = Copy.Onboarding.Decathlon.subheadline,
                sevenStyle = SevenTextStyle.BodyMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )

            DecathlonCategory.entries.forEach { category ->
                DecathlonCategoryCard(
                    category = category,
                    selectedTaskIds = state.decathlonGoals.selectedTaskIds,
                    onTaskToggled = { taskId, selected ->
                        val newIds =
                            if (selected) {
                                state.decathlonGoals.selectedTaskIds + taskId
                            } else {
                                state.decathlonGoals.selectedTaskIds - taskId
                            }
                        onGoalsChanged(state.decathlonGoals.copy(selectedTaskIds = newIds))
                    },
                )
            }

            // Custom goal input
            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(
                        text = Copy.Onboarding.Decathlon.addCustomLabel,
                        sevenStyle = SevenTextStyle.TitleSmall,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = customGoalText,
                            onValueChange = { customGoalText = it },
                            placeholder = {
                                Text(Copy.Onboarding.Decathlon.addCustomPlaceholder)
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                        )
                        SevenButton(
                            onClick = {
                                if (customGoalText.isNotBlank()) {
                                    val newCustom =
                                        state.decathlonGoals.customTasks + customGoalText.trim()
                                    onGoalsChanged(
                                        state.decathlonGoals.copy(customTasks = newCustom),
                                    )
                                    customGoalText = ""
                                }
                            },
                            enabled = customGoalText.isNotBlank(),
                        ) {
                            SevenText(
                                text = "Add",
                                sevenStyle = SevenTextStyle.LabelMedium,
                                color = SevenTheme.colors.onPrimary,
                            )
                        }
                    }
                    if (state.decathlonGoals.customTasks.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        ) {
                            state.decathlonGoals.customTasks.forEachIndexed { index, custom ->
                                FilterChip(
                                    selected = true,
                                    onClick = {
                                        val newCustom =
                                            state.decathlonGoals.customTasks.toMutableList()
                                                .apply { removeAt(index) }
                                        onGoalsChanged(
                                            state.decathlonGoals.copy(customTasks = newCustom),
                                        )
                                    },
                                    label = { Text(custom) },
                                    trailingIcon = { Text("×") },
                                )
                            }
                        }
                    }
                }
            }

            // Goal count and continue
            if (!state.decathlonGoals.hasMinimumGoals) {
                SevenText(
                    text = Copy.Onboarding.Decathlon.minimumGoalsHint,
                    sevenStyle = SevenTextStyle.LabelMedium,
                    color = SevenTheme.colors.error,
                )
            } else {
                SevenText(
                    text = "${state.decathlonGoals.totalGoals} goals selected",
                    sevenStyle = SevenTextStyle.LabelMedium,
                    color = SevenTheme.colors.primary,
                )
            }

            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            SevenButton(
                onClick = onContinue,
                enabled = state.decathlonGoals.hasMinimumGoals,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("Onboarding-Decathlon-Continue"),
            ) {
                SevenText(
                    text = Copy.Onboarding.Decathlon.ctaContinue,
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
            Spacer(modifier = Modifier.height(SevenTheme.spacing.lg))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Suppress("FunctionName")
@Composable
private fun DecathlonCategoryCard(
    category: DecathlonCategory,
    selectedTaskIds: Set<String>,
    onTaskToggled: (String, Boolean) -> Unit,
) {
    val tasks = DecathlonTaskLibrary.byCategory(category)
    SevenCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(
                text = category.displayName,
                sevenStyle = SevenTextStyle.TitleMedium,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
            ) {
                tasks.forEach { task ->
                    val isSelected = task.id in selectedTaskIds
                    FilterChip(
                        selected = isSelected,
                        onClick = { onTaskToggled(task.id, !isSelected) },
                        label = { Text(task.title) },
                        leadingIcon =
                            if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                                    )
                                }
                            } else {
                                null
                            },
                    )
                }
            }
        }
    }
}

// ============================================================================
// Baseline Assessment Screen
// ============================================================================

@Suppress("FunctionName", "LongMethod")
@Composable
private fun OnboardingBaselineScreen(
    state: OnboardingUiState,
    onBaselineChanged: (BaselineAssessment) -> Unit,
    onSkip: () -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            BackTopAppBar(
                title = Copy.Onboarding.title,
                onBack = onBack,
                navigationTestTag = "Onboarding-Back",
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .padding(horizontal = SevenTheme.spacing.md)
                    .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            LinearProgressIndicator(
                progress = { 4f / 7f },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .testTag("Onboarding-Progress"),
            )
            SevenText(
                text = Copy.Onboarding.Baseline.headline,
                sevenStyle = SevenTextStyle.HeadlineSmall,
            )
            SevenText(
                text = Copy.Onboarding.Baseline.subheadline,
                sevenStyle = SevenTextStyle.BodyMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )

            // VO2 Proxy Question
            BaselineQuestionCard(
                question = Copy.Onboarding.Baseline.vo2Question,
                options =
                    listOf(
                        "Struggle with stairs or short walks" to Vo2ProxyLevel.LOW,
                        "Can walk briskly for 30+ minutes" to Vo2ProxyLevel.MODERATE,
                        "Can jog comfortably for 20+ minutes" to Vo2ProxyLevel.HIGH,
                    ),
                selectedValue = state.baseline.vo2Proxy,
                onSelected = { level ->
                    onBaselineChanged(state.baseline.copy(vo2Proxy = level))
                },
            )

            // Balance Question
            BaselineYesNoCard(
                question = Copy.Onboarding.Baseline.balanceQuestion,
                value = state.baseline.balanceCapable,
                onChanged = { value ->
                    onBaselineChanged(state.baseline.copy(balanceCapable = value))
                },
            )

            // Grip Question
            BaselineYesNoCard(
                question = Copy.Onboarding.Baseline.gripQuestion,
                value = state.baseline.gripCapable,
                onChanged = { value ->
                    onBaselineChanged(state.baseline.copy(gripCapable = value))
                },
            )

            // Floor Rise Question
            BaselineYesNoCard(
                question = Copy.Onboarding.Baseline.floorRiseQuestion,
                value = state.baseline.floorRiseCapable,
                onChanged = { value ->
                    onBaselineChanged(state.baseline.copy(floorRiseCapable = value))
                },
            )

            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
            ) {
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag("Onboarding-Baseline-Skip"),
                ) {
                    Text(Copy.Onboarding.Baseline.skipLabel)
                }
                SevenButton(
                    onClick = onContinue,
                    enabled = state.baseline.isComplete,
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("Onboarding-Baseline-Continue"),
                ) {
                    SevenText(
                        text = Copy.Onboarding.Baseline.ctaContinue,
                        sevenStyle = SevenTextStyle.LabelLarge,
                        color = SevenTheme.colors.onPrimary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(SevenTheme.spacing.lg))
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun <T> BaselineQuestionCard(
    question: String,
    options: List<Pair<String, T>>,
    selectedValue: T?,
    onSelected: (T) -> Unit,
) {
    SevenCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(
                text = question,
                sevenStyle = SevenTextStyle.TitleSmall,
            )
            options.forEach { (label, value) ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelected(value) }
                            .padding(vertical = SevenTheme.spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = selectedValue == value,
                        onClick = { onSelected(value) },
                    )
                    SevenText(
                        text = label,
                        sevenStyle = SevenTextStyle.BodyMedium,
                        modifier = Modifier.padding(start = SevenTheme.spacing.xs),
                    )
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun BaselineYesNoCard(
    question: String,
    value: Boolean?,
    onChanged: (Boolean?) -> Unit,
) {
    SevenCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(
                text = question,
                sevenStyle = SevenTextStyle.TitleSmall,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
            ) {
                listOf("Yes" to true, "No" to false, "Not sure" to null).forEach { (label, ans) ->
                    val isSelected = value == ans
                    FilterChip(
                        selected = isSelected,
                        onClick = { onChanged(ans) },
                        label = { Text(label) },
                    )
                }
            }
        }
    }
}

// ============================================================================
// Equipment & Session Length Screen
// ============================================================================

@Suppress("FunctionName", "LongMethod", "LongParameterList", "UNUSED_PARAMETER")
@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun OnboardingEquipmentScreen(
    state: OnboardingUiState,
    onMinutesSelected: (Int) -> Unit,
    onEquipmentSelected: (EquipmentOption) -> Unit,
    onEquipmentItemToggled: (EquipmentItem, Boolean) -> Unit,
    @Suppress("unused") onToggleAdvancedEquipment: (Boolean) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val scrollState = rememberScrollState()
    val sessionOptions = listOf(20, 30, 45, 60)

    Scaffold(
        topBar = {
            BackTopAppBar(
                title = Copy.Onboarding.title,
                onBack = onBack,
                navigationTestTag = "Onboarding-Back",
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .padding(horizontal = SevenTheme.spacing.md)
                    .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            LinearProgressIndicator(
                progress = { 5f / 7f },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .testTag("Onboarding-Progress"),
            )
            SevenText(
                text = Copy.Onboarding.Equipment.headline,
                sevenStyle = SevenTextStyle.HeadlineSmall,
            )

            // Session Length Card
            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(
                        text = Copy.Onboarding.Equipment.sessionHeader,
                        sevenStyle = SevenTextStyle.TitleMedium,
                    )
                    SevenText(
                        text = Copy.Onboarding.Equipment.sessionTip,
                        sevenStyle = SevenTextStyle.BodySmall,
                        color = SevenTheme.colors.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                    ) {
                        sessionOptions.forEach { mins ->
                            val isSelected = state.defaultSessionMinutes == mins
                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) {
                                                SevenTheme.colors.primaryContainer
                                            } else {
                                                SevenTheme.colors.surfaceVariant
                                            },
                                        )
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color =
                                                if (isSelected) {
                                                    SevenTheme.colors.primary
                                                } else {
                                                    SevenTheme.colors.outline
                                                },
                                            shape = RoundedCornerShape(8.dp),
                                        )
                                        .clickable { onMinutesSelected(mins) }
                                        .padding(vertical = SevenTheme.spacing.md),
                                contentAlignment = Alignment.Center,
                            ) {
                                SevenText(
                                    text = "${mins}m",
                                    sevenStyle = SevenTextStyle.TitleMedium,
                                    color =
                                        if (isSelected) {
                                            SevenTheme.colors.onPrimaryContainer
                                        } else {
                                            SevenTheme.colors.onSurfaceVariant
                                        },
                                )
                            }
                        }
                    }
                    // Weekly time commitment display (Requirement 11.5)
                    // Hero copy promises 3-4 sessions per week, so show a range
                    val minWeeklyMinutes = state.defaultSessionMinutes * 3
                    val maxWeeklyMinutes = state.defaultSessionMinutes * 4
                    val weeklyText = formatWeeklyTimeRange(minWeeklyMinutes, maxWeeklyMinutes)
                    SevenText(
                        text = "≈ $weeklyText (3–4 sessions)",
                        sevenStyle = SevenTextStyle.BodySmall,
                        color = SevenTheme.colors.secondary,
                    )
                }
            }

            // Quick Equipment Selection Card
            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(
                        text = Copy.Onboarding.Equipment.equipmentHeader,
                        sevenStyle = SevenTextStyle.TitleMedium,
                    )
                    SevenText(
                        text = Copy.Onboarding.Equipment.equipmentTip,
                        sevenStyle = SevenTextStyle.BodySmall,
                        color = SevenTheme.colors.onSurfaceVariant,
                    )
                    EquipmentOption.entries.forEach { option ->
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        onEquipmentSelected(option)
                                        onToggleAdvancedEquipment(false)
                                    }
                                    .padding(vertical = SevenTheme.spacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = !state.showAdvancedEquipment && state.equipment == option,
                                onClick = {
                                    onEquipmentSelected(option)
                                    onToggleAdvancedEquipment(false)
                                },
                            )
                            SevenText(
                                text = option.displayName(),
                                sevenStyle = SevenTextStyle.BodyMedium,
                                modifier = Modifier.padding(start = SevenTheme.spacing.xs),
                            )
                        }
                    }
                    val customSummary =
                        if (state.equipmentInventory.hasAnyEquipment) {
                            String.format(
                                Locale.US,
                                Copy.Onboarding.Equipment.customSelectionSummary,
                                state.equipmentInventory.selectedItems.size,
                            )
                        } else {
                            Copy.Onboarding.Equipment.customOptionDescription
                        }
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onToggleAdvancedEquipment(true) }
                                .padding(vertical = SevenTheme.spacing.xs)
                                .testTag("Onboarding-Equipment-Custom"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = state.showAdvancedEquipment,
                            onClick = { onToggleAdvancedEquipment(true) },
                        )
                        Column(
                            modifier = Modifier.padding(start = SevenTheme.spacing.xs),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            SevenText(
                                text = Copy.Onboarding.Equipment.customOptionLabel,
                                sevenStyle = SevenTextStyle.BodyMedium,
                            )
                            SevenText(
                                text = customSummary,
                                sevenStyle = SevenTextStyle.BodySmall,
                                color = SevenTheme.colors.onSurfaceVariant,
                            )
                        }
                    }
                    TextButton(
                        onClick = { onToggleAdvancedEquipment(!state.showAdvancedEquipment) },
                        modifier = Modifier.testTag("Onboarding-Equipment-DetailToggle"),
                    ) {
                        Text(
                            text =
                                if (state.showAdvancedEquipment) {
                                    Copy.Onboarding.Equipment.customSelectionHide
                                } else {
                                    Copy.Onboarding.Equipment.customSelectionCta
                                },
                        )
                    }
                }
            }

            // Detailed Equipment Inventory (expandable)
            if (state.showAdvancedEquipment) {
                EquipmentCategory.entries.forEach { category ->
                    DetailedEquipmentCategoryCard(
                        category = category,
                        selectedItems = state.equipmentInventory.selectedItems,
                        onItemToggled = onEquipmentItemToggled,
                    )
                }
            }

            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            SevenButton(
                onClick = onContinue,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("Onboarding-Equipment-Continue"),
            ) {
                SevenText(
                    text = Copy.Onboarding.Equipment.ctaContinue,
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
            Spacer(modifier = Modifier.height(SevenTheme.spacing.lg))
        }
    }
}

// ============================================================================
// Safety & Movement Snacks Screen
// ============================================================================

@Suppress("FunctionName", "LongMethod")
@Composable
private fun OnboardingSafetyScreen(
    state: OnboardingUiState,
    onCautionToggle: (Boolean) -> Unit,
    onSnackToggle: (Boolean) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            BackTopAppBar(
                title = Copy.Onboarding.title,
                onBack = onBack,
                navigationTestTag = "Onboarding-Back",
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .padding(horizontal = SevenTheme.spacing.md)
                    .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            LinearProgressIndicator(
                progress = { 6f / 7f },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .testTag("Onboarding-Progress"),
            )
            SevenText(
                text = Copy.Onboarding.Safety.headline,
                sevenStyle = SevenTextStyle.HeadlineSmall,
            )

            // Safety Mode Card
            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SevenText(
                                text = Copy.Onboarding.Safety.cautionHeader,
                                sevenStyle = SevenTextStyle.TitleMedium,
                            )
                            SevenText(
                                text = Copy.Onboarding.Safety.cautionDescription,
                                sevenStyle = SevenTextStyle.BodySmall,
                                color = SevenTheme.colors.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = state.caution,
                            onCheckedChange = onCautionToggle,
                        )
                    }
                }
            }

            // Movement Snacks Card
            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SevenText(
                                text = Copy.Onboarding.Safety.snackHeader,
                                sevenStyle = SevenTextStyle.TitleMedium,
                            )
                            SevenText(
                                text = Copy.Onboarding.Safety.snackDescription,
                                sevenStyle = SevenTextStyle.BodySmall,
                                color = SevenTheme.colors.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = state.movementSnackEnabled,
                            onCheckedChange = onSnackToggle,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(SevenTheme.spacing.md))
            SevenButton(
                onClick = onContinue,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("Onboarding-Safety-Continue"),
            ) {
                SevenText(
                    text = Copy.Onboarding.Safety.ctaContinue,
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
            Spacer(modifier = Modifier.height(SevenTheme.spacing.lg))
        }
    }
}

// ============================================================================
// Plan Preview Screen
// ============================================================================

@Suppress("FunctionName", "LongMethod")
@Composable
private fun OnboardingPlanPreviewScreen(
    state: OnboardingUiState,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val scrollState = rememberScrollState()
    val selectedTasks = DecathlonTaskLibrary.getSelectedTasks(state.decathlonGoals)

    Scaffold(
        topBar = {
            BackTopAppBar(
                title = Copy.Onboarding.title,
                onBack = onBack,
                navigationTestTag = "Onboarding-Back",
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .padding(horizontal = SevenTheme.spacing.md)
                    .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            LinearProgressIndicator(
                progress = { 1f },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .testTag("Onboarding-Progress"),
            )
            SevenText(
                text = Copy.Onboarding.PlanPreview.headline,
                sevenStyle = SevenTextStyle.HeadlineSmall,
            )
            SevenText(
                text = Copy.Onboarding.PlanPreview.subheadline,
                sevenStyle = SevenTextStyle.BodyMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )

            // Your Decathlon Goals Card
            SevenCard(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("Onboarding-PlanPreview-Goals"),
            ) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(
                        text = Copy.Onboarding.PlanPreview.goalsSection,
                        sevenStyle = SevenTextStyle.TitleMedium,
                    )
                    if (selectedTasks.isNotEmpty()) {
                        selectedTasks.take(5).forEach { task ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement =
                                    Arrangement.spacedBy(SevenTheme.spacing.xs),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = SevenTheme.colors.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                SevenText(
                                    text = task.title,
                                    sevenStyle = SevenTextStyle.BodyMedium,
                                )
                            }
                        }
                        if (selectedTasks.size > 5) {
                            SevenText(
                                text = "+${selectedTasks.size - 5} more goals",
                                sevenStyle = SevenTextStyle.BodySmall,
                                color = SevenTheme.colors.onSurfaceVariant,
                            )
                        }
                    }
                    state.decathlonGoals.customTasks.forEach { custom ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = SevenTheme.colors.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            SevenText(
                                text = custom,
                                sevenStyle = SevenTextStyle.BodyMedium,
                            )
                        }
                    }
                }
            }

            // Training Focus Card
            SevenCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(
                        text = Copy.Onboarding.PlanPreview.focusSection,
                        sevenStyle = SevenTextStyle.TitleMedium,
                    )
                    PlanFocusItem(
                        label = "Session Length",
                        value = "${state.defaultSessionMinutes} minutes",
                    )
                    PlanFocusItem(
                        label = "Equipment",
                        value = state.equipment.displayName(),
                    )
                    if (state.caution) {
                        PlanFocusItem(
                            label = "Safety Mode",
                            value = "Enabled - prioritizing low-impact options",
                        )
                    }
                    if (state.movementSnackEnabled) {
                        PlanFocusItem(
                            label = "Movement Snacks",
                            value = "Daily reminders enabled",
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(SevenTheme.spacing.md))
            SevenButton(
                onClick = onContinue,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("Onboarding-PlanPreview-Start"),
            ) {
                SevenText(
                    text = Copy.Onboarding.PlanPreview.ctaStart,
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
            Spacer(modifier = Modifier.height(SevenTheme.spacing.lg))
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun PlanFocusItem(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SevenText(
            text = label,
            sevenStyle = SevenTextStyle.BodyMedium,
            color = SevenTheme.colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        SevenText(
            text = value,
            sevenStyle = SevenTextStyle.BodyMedium,
            modifier = Modifier.padding(start = SevenTheme.spacing.sm),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun DetailedEquipmentCategoryCard(
    category: EquipmentCategory,
    selectedItems: Set<EquipmentItem>,
    onItemToggled: (EquipmentItem, Boolean) -> Unit,
) {
    val items = EquipmentItem.byCategory(category)
    var expanded by remember { mutableStateOf(false) }
    val selectedCount = items.count { it in selectedItems }

    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Onboarding-Equipment-Category-${category.name}"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            EquipmentCategoryHeader(category, selectedCount, expanded) { expanded = !expanded }
            if (expanded) {
                EquipmentItemsFlowRow(items, selectedItems, onItemToggled)
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun EquipmentCategoryHeader(
    category: EquipmentCategory,
    selectedCount: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = onToggle),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            SevenText(text = category.displayName, sevenStyle = SevenTextStyle.TitleSmall)
            if (selectedCount > 0) {
                SevenText(
                    text = "$selectedCount selected",
                    sevenStyle = SevenTextStyle.LabelSmall,
                    color = SevenTheme.colors.primary,
                )
            }
        }
        Text(text = if (expanded) "▲" else "▼")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Suppress("FunctionName")
@Composable
private fun EquipmentItemsFlowRow(
    items: List<EquipmentItem>,
    selectedItems: Set<EquipmentItem>,
    onItemToggled: (EquipmentItem, Boolean) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
    ) {
        items.forEach { item ->
            val isSelected = item in selectedItems
            FilterChip(
                selected = isSelected,
                onClick = { onItemToggled(item, !isSelected) },
                label = { Text(item.displayName) },
                leadingIcon =
                    if (isSelected) {
                        { Icon(Icons.Default.Check, null, Modifier.size(FilterChipDefaults.IconSize)) }
                    } else {
                        null
                    },
                modifier = Modifier.testTag("Onboarding-Equipment-Item-${item.name}"),
            )
        }
    }
}
