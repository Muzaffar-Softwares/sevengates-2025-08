package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import java.util.Locale
import kotlin.math.roundToInt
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
    Column(
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        DailyLogToggleRow(
            label = "Protein target met",
            checked = proteinMet,
            onCheckedChange = onProteinChange,
            tag = "DailyLog-Protein",
        )
        DailyLogToggleRow(
            label = "Creatine taken",
            checked = creatineTaken,
            onCheckedChange = onCreatineChange,
            tag = "DailyLog-Creatine",
        )
        SleepSlider(
            value = sleepHours,
            onValueChange = onSleepChange,
        )
        SevenText(text = "Weekly insights", sevenStyle = SevenTextStyle.BodySmall, modifier = Modifier.testTag("DailyLog-WeeklyInsights"))
    }
}

@Suppress("FunctionName")
@Composable
private fun DailyLogToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SevenText(text = label, sevenStyle = SevenTextStyle.BodyLarge)
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.semantics { contentDescription = label },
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
            text = String.format(Locale.US, "%.1f hours", value),
            sevenStyle = SevenTextStyle.LabelLarge,
            color = SevenTheme.colors.secondary,
        )
        Slider(
            value = value,
            onValueChange = { onValueChange(it.roundToInt().coerceIn(0, 12).toFloat()) },
            valueRange = 0f..12f,
            steps = 11,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag("DailyLog-Sleep"),
            colors = SliderDefaults.colors(thumbColor = SevenTheme.colors.primary),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("0", "6", "8", "12").forEach { tick ->
                SevenText(text = tick, sevenStyle = SevenTextStyle.LabelSmall)
            }
        }
    }
}
