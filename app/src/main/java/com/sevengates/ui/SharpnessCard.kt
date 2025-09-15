package com.sevengates.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.sevengates.repository.SharpnessRepository
import java.time.LocalDate

@Suppress("FunctionName")
@Composable
fun SharpnessCard(repo: SharpnessRepository) {
    val savedBalance = remember { mutableStateOf(false) }
    val savedReaction = remember { mutableStateOf(false) }
    Card(modifier = Modifier.padding(8.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "Sharpness mini-battery")
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                Button(
                    onClick = {
                        repo.saveBalance(LocalDate.now(), 30)
                        savedBalance.value = true
                    },
                    modifier = Modifier.testTag("Sharpness-Balance-Start"),
                ) { Text("Start Balance 30s") }
            }
            if (savedBalance.value) Text("Balance saved")
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                Button(
                    onClick = {
                        repo.saveReaction(LocalDate.now(), 350)
                        savedReaction.value = true
                    },
                    modifier = Modifier.testTag("Sharpness-Reaction-Start"),
                ) { Text("Start Reaction 30s") }
            }
            if (savedReaction.value) Text("Reaction saved")
        }
    }
}
