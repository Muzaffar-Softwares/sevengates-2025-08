package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSlider
import com.sevengates.designsystem.components.SevenSliderConfig
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.designsystem.components.SevenToggle
import kotlin.math.roundToInt

@Suppress("FunctionName", "LongParameterList")
@Composable
fun DailyLogScreen(
    proteinMet: Boolean,
    creatineTaken: Boolean,
    sleepHours: Float,
    onProteinChange: (Boolean) -> Unit,
    onCreatineChange: (Boolean) -> Unit,
    onSleepChange: (Float) -> Unit,
) {
    SevenCard(
        modifier = Modifier.testTag("DailyLog-Card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            DailyLogToggleRow(
                label = "Protein target met",
                checked = proteinMet,
                onCheckedChange = onProteinChange,
                tag = "DailyLog-SevenToggle-Protein",
                legacyTag = "DailyLog-Protein",
            )
            DailyLogToggleRow(
                label = "Creatine taken",
                checked = creatineTaken,
                onCheckedChange = onCreatineChange,
                tag = "DailyLog-SevenToggle-Creatine",
                legacyTag = "DailyLog-Creatine",
            )
            SleepSlider(
                value = sleepHours,
                onValueChange = onSleepChange,
            )
            SevenText(
                text = "Weekly insights",
                sevenStyle = SevenTextStyle.BodySmall,
                modifier = Modifier.testTag("DailyLog-WeeklyInsights"),
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun DailyLogToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
    legacyTag: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag(legacyTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SevenText(text = label, sevenStyle = SevenTextStyle.BodyLarge)
        SevenToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            contentDescription = label,
            modifier = Modifier.testTag(tag),
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun SleepSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
        SevenText(text = "Sleep", sevenStyle = SevenTextStyle.BodyLarge)
        SevenText(
            text = "${value.roundToInt()} hours",
            sevenStyle = SevenTextStyle.TitleMedium,
            color = SevenTheme.colors.primary,
            modifier =
                Modifier
                    .testTag("DailyLog-SleepValue")
                    .semantics { contentDescription = "${value.roundToInt()} hours of sleep" },
        )
        Column(modifier = Modifier.testTag("DailyLog-Sleep")) {
            SevenSlider(
                value = value,
                onValueChange = { onValueChange(it.roundToInt().coerceIn(0, 12).toFloat()) },
                valueRange = 0f..12f,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("DailyLog-SevenSlider-Sleep"),
                config =
                    SevenSliderConfig(
                        steps = 11,
                        anchorLabels =
                            mapOf(
                                0f to "0h",
                                6f to "6h",
                                8f to "8h",
                                12f to "12h",
                            ),
                    ),
            )
        }
    }
}
