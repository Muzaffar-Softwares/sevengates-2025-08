package com.sevengates.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.sevengates.R
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Suppress("FunctionName", "LongParameterList")
@Composable
internal fun StepperRow(
    label: String,
    valueLabel: String,
    decrement: () -> Unit,
    increment: () -> Unit,
    rowDescription: String,
    tag: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Stepper-$tag")
                .semantics { contentDescription = rowDescription },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SevenText(text = label, sevenStyle = SevenTextStyle.BodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            AccessibleStepperButton(
                onClick = decrement,
                description = "Decrease $label",
                modifier = Modifier.testTag("Stepper-$tag-Down"),
                icon = R.drawable.ic_stepper_minus,
            )
            Text(
                text = valueLabel,
                modifier = Modifier.padding(horizontal = SevenTheme.spacing.sm),
            )
            AccessibleStepperButton(
                onClick = increment,
                description = "Increase $label",
                modifier = Modifier.testTag("Stepper-$tag-Up"),
                icon = R.drawable.ic_stepper_plus,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
internal fun AccessibleStepperButton(
    onClick: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    icon: Int,
) {
    IconButton(
        onClick = onClick,
        modifier =
            modifier
                .minimumInteractiveComponentSize()
                .semantics { contentDescription = description }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = {
                            repeat(3) { onClick() }
                        },
                    )
                },
    ) {
        Icon(painter = painterResource(id = icon), contentDescription = description)
    }
}
