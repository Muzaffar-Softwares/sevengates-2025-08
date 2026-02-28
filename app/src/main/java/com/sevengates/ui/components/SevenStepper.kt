package com.sevengates.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

/**
 * SevenStepper is an accessible stepper control for adjusting numeric values.
 * Implements accessibility requirements from Requirements 9.1, 9.2, 9.3, 9.4.
 *
 * Features:
 * - Content descriptions for screen readers (9.1)
 * - Long-press acceleration for faster value changes (9.2)
 * - Optional direct numeric input (9.3)
 * - 48dp minimum touch targets (9.4)
 *
 * @param value Current value
 * @param onValueChange Callback when value changes
 * @param label Label for the stepper
 * @param modifier Optional modifier
 * @param contentDescription Optional content description for the entire row
 * @param allowDirectInput Whether to allow direct numeric input (default: false)
 * @param minValue Minimum allowed value (default: 0)
 * @param maxValue Maximum allowed value (default: Int.MAX_VALUE)
 * @param step Step size for increment/decrement (default: 1)
 */
@Suppress("FunctionName", "LongParameterList", "LongMethod")
@Composable
fun SevenStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    allowDirectInput: Boolean = false,
    minValue: Int = 0,
    maxValue: Int = Int.MAX_VALUE,
    step: Int = 1,
) {
    var showDirectInput by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    if (contentDescription != null) {
                        Modifier.semantics { this.contentDescription = contentDescription }
                    } else {
                        Modifier
                    },
                )
                .testTag("SevenStepper"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SevenText(text = label, sevenStyle = SevenTextStyle.BodyMedium)

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Decrement button with accessibility
            StepperButton(
                onClick = { onValueChange((value - step).coerceAtLeast(minValue)) },
                onLongPress = {
                    // Accelerated decrement on long press (Requirement 9.2)
                    // Apply cumulative changes to achieve acceleration effect
                    var currentValue = value
                    repeat(LONG_PRESS_REPEAT_COUNT) {
                        currentValue = (currentValue - step).coerceAtLeast(minValue)
                    }
                    onValueChange(currentValue)
                },
                contentDescription = "Decrease $label",
                testTag = "SevenStepper-Decrement",
                iconText = "−", // Minus sign
            )

            // Value display or direct input
            if (allowDirectInput && showDirectInput) {
                DirectInputField(
                    value = value,
                    onValueChange = { newValue ->
                        onValueChange(newValue.coerceIn(minValue, maxValue))
                        showDirectInput = false
                        focusManager.clearFocus()
                    },
                    onDismiss = {
                        showDirectInput = false
                        focusManager.clearFocus()
                    },
                )
            } else {
                ValueLabel(
                    value = value,
                    onClick =
                        if (allowDirectInput) {
                            { showDirectInput = true }
                        } else {
                            null
                        },
                )
            }

            // Increment button with accessibility
            StepperButton(
                onClick = { onValueChange((value + step).coerceAtMost(maxValue)) },
                onLongPress = {
                    // Accelerated increment on long press (Requirement 9.2)
                    // Apply cumulative changes to achieve acceleration effect
                    var currentValue = value
                    repeat(LONG_PRESS_REPEAT_COUNT) {
                        currentValue = (currentValue + step).coerceAtMost(maxValue)
                    }
                    onValueChange(currentValue)
                },
                contentDescription = "Increase $label",
                testTag = "SevenStepper-Increment",
                iconText = "+", // Plus sign
            )
        }
    }
}

/**
 * Accessible stepper button with long-press acceleration support.
 * Implements Requirements 9.1 (content descriptions), 9.2 (long-press acceleration),
 * 9.4 (48dp touch targets)
 */
@Suppress("FunctionName")
@Composable
private fun StepperButton(
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    contentDescription: String,
    testTag: String,
    iconText: String,
) {
    IconButton(
        onClick = onClick,
        modifier =
            Modifier
                .minimumInteractiveComponentSize()
                .size(48.dp) // Requirement 9.4: 48dp minimum touch target
                .semantics { this.contentDescription = contentDescription }
                .testTag(testTag)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = { onLongPress() },
                    )
                },
    ) {
        SevenText(
            text = iconText,
            sevenStyle = SevenTextStyle.HeadlineMedium,
            color = SevenTheme.colors.onSurface,
        )
    }
}

/**
 * Value label that can optionally be tapped to open direct input.
 */
@Suppress("FunctionName")
@Composable
private fun ValueLabel(
    value: Int,
    onClick: (() -> Unit)?,
) {
    SevenText(
        text = value.toString(),
        sevenStyle = SevenTextStyle.BodyLarge,
        modifier =
            Modifier
                .padding(horizontal = SevenTheme.spacing.sm)
                .testTag("SevenStepper-ValueLabel")
                .then(
                    if (onClick != null) {
                        Modifier.clickable { onClick() }
                    } else {
                        Modifier
                    },
                ),
    )
}

/**
 * Direct numeric input field for entering values directly.
 * Implements Requirement 9.3: Optional direct numeric input
 */
@Suppress("FunctionName", "UnusedParameter")
@Composable
private fun DirectInputField(
    value: Int,
    onValueChange: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var textValue by remember { mutableStateOf(value.toString()) }

    OutlinedTextField(
        value = textValue,
        onValueChange = { newText ->
            // Only allow numeric input
            if (newText.isEmpty() || newText.all { it.isDigit() }) {
                textValue = newText
            }
        },
        modifier =
            Modifier
                .padding(horizontal = SevenTheme.spacing.xs)
                .size(width = 64.dp, height = 48.dp)
                .testTag("SevenStepper-DirectInput"),
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
        keyboardActions =
            KeyboardActions(
                onDone = {
                    val newValue = textValue.toIntOrNull() ?: value
                    onValueChange(newValue)
                },
            ),
        singleLine = true,
    )
}

/**
 * Number of times to repeat the action on long press for acceleration.
 * Requirement 9.2: Long-press acceleration
 */
private const val LONG_PRESS_REPEAT_COUNT = 3

/**
 * SevenStepperWithHaptics is an accessible stepper control with haptic feedback support.
 * Extends SevenStepper with haptic feedback on value changes.
 *
 * Implements Requirement 9.5:
 * WHEN the User interacts with steppers, THE SevenDomains System SHALL provide haptic feedback
 * on value changes
 *
 * @param value Current value
 * @param onValueChange Callback when value changes
 * @param label Label for the stepper
 * @param modifier Optional modifier
 * @param contentDescription Optional content description for the entire row
 * @param allowDirectInput Whether to allow direct numeric input (default: false)
 * @param minValue Minimum allowed value (default: 0)
 * @param maxValue Maximum allowed value (default: Int.MAX_VALUE)
 * @param step Step size for increment/decrement (default: 1)
 * @param onHapticFeedback Callback to trigger haptic feedback with feedback type constant
 */
@Suppress("FunctionName", "LongParameterList", "LongMethod")
@Composable
fun SevenStepperWithHaptics(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    allowDirectInput: Boolean = false,
    minValue: Int = 0,
    maxValue: Int = Int.MAX_VALUE,
    step: Int = 1,
    onHapticFeedback: (Int) -> Unit = {},
) {
    var showDirectInput by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    if (contentDescription != null) {
                        Modifier.semantics { this.contentDescription = contentDescription }
                    } else {
                        Modifier
                    },
                )
                .testTag("SevenStepper"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SevenText(text = label, sevenStyle = SevenTextStyle.BodyMedium)

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Decrement button with accessibility and haptic feedback
            StepperButtonWithHaptics(
                onClick = {
                    val newValue = (value - step).coerceAtLeast(minValue)
                    if (newValue != value) {
                        onValueChange(newValue)
                        onHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    }
                },
                onLongPress = {
                    // Accelerated decrement on long press (Requirement 9.2)
                    // Apply cumulative changes to achieve acceleration effect
                    var currentValue = value
                    repeat(LONG_PRESS_REPEAT_COUNT) {
                        currentValue = (currentValue - step).coerceAtLeast(minValue)
                    }
                    if (currentValue != value) {
                        onValueChange(currentValue)
                    }
                    onHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                },
                contentDescription = "Decrease $label",
                testTag = "SevenStepper-Decrement",
                iconText = "−", // Minus sign
            )

            // Value display or direct input
            if (allowDirectInput && showDirectInput) {
                DirectInputField(
                    value = value,
                    onValueChange = { newValue ->
                        onValueChange(newValue.coerceIn(minValue, maxValue))
                        showDirectInput = false
                        focusManager.clearFocus()
                    },
                    onDismiss = {
                        showDirectInput = false
                        focusManager.clearFocus()
                    },
                )
            } else {
                ValueLabel(
                    value = value,
                    onClick =
                        if (allowDirectInput) {
                            { showDirectInput = true }
                        } else {
                            null
                        },
                )
            }

            // Increment button with accessibility and haptic feedback
            StepperButtonWithHaptics(
                onClick = {
                    val newValue = (value + step).coerceAtMost(maxValue)
                    if (newValue != value) {
                        onValueChange(newValue)
                        onHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    }
                },
                onLongPress = {
                    // Accelerated increment on long press (Requirement 9.2)
                    // Apply cumulative changes to achieve acceleration effect
                    var currentValue = value
                    repeat(LONG_PRESS_REPEAT_COUNT) {
                        currentValue = (currentValue + step).coerceAtMost(maxValue)
                    }
                    if (currentValue != value) {
                        onValueChange(currentValue)
                    }
                    onHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                },
                contentDescription = "Increase $label",
                testTag = "SevenStepper-Increment",
                iconText = "+", // Plus sign
            )
        }
    }
}

/**
 * Accessible stepper button with haptic feedback support.
 * Implements Requirements 9.1, 9.2, 9.4, 9.5
 */
@Suppress("FunctionName")
@Composable
private fun StepperButtonWithHaptics(
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    contentDescription: String,
    testTag: String,
    iconText: String,
) {
    IconButton(
        onClick = onClick,
        modifier =
            Modifier
                .minimumInteractiveComponentSize()
                .size(48.dp) // Requirement 9.4: 48dp minimum touch target
                .semantics { this.contentDescription = contentDescription }
                .testTag(testTag)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = { onLongPress() },
                    )
                },
    ) {
        SevenText(
            text = iconText,
            sevenStyle = SevenTextStyle.HeadlineMedium,
            color = SevenTheme.colors.onSurface,
        )
    }
}
