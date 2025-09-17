package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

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
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                RowWithCheckbox(
                    label = "Protein met",
                    checked = proteinMet,
                    onCheckedChange = onProteinChange,
                    tag = "DailyLog-Protein",
                )
                Spacer(modifier = Modifier.height(8.dp))
                RowWithCheckbox(
                    label = "Creatine taken",
                    checked = creatineTaken,
                    onCheckedChange = onCreatineChange,
                    tag = "DailyLog-Creatine",
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "Sleep hours", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = sleepHours,
                    onValueChange = onSleepChange,
                    valueRange = 0f..12f,
                    modifier = Modifier.testTag("DailyLog-Sleep"),
                )
            }
        }

        // Weekly insights placeholder for tests
        Text(text = "Weekly insights", modifier = Modifier.testTag("DailyLog-WeeklyInsights"))
    }
}

@Suppress("FunctionName")
@Composable
private fun RowWithCheckbox(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .testTag(tag),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label)
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
    }
}
