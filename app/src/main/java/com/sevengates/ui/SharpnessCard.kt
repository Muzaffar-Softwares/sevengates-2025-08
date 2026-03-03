package com.sevengates.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.repository.SharpnessRepository
import java.time.LocalDate

@Suppress("FunctionName")
@Composable
fun SharpnessCard(repo: SharpnessRepository) {
    val savedBalance = remember { mutableStateOf(false) }
    val savedReaction = remember { mutableStateOf(false) }
    SevenCard(modifier = Modifier.padding(SevenTheme.spacing.sm)) {
        Column(modifier = Modifier.padding(SevenTheme.spacing.md)) {
            SevenText(text = "Sharpness mini-battery", sevenStyle = SevenTextStyle.TitleMedium)
            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            Row {
                SevenButton(
                    onClick = {
                        repo.saveBalance(LocalDate.now(), 30)
                        savedBalance.value = true
                    },
                    modifier = Modifier.testTag("Sharpness-Balance-Start"),
                ) {
                    SevenText(
                        text = "Start Balance 30s",
                        sevenStyle = SevenTextStyle.LabelLarge,
                        color = SevenTheme.colors.onPrimary,
                    )
                }
            }
            if (savedBalance.value) {
                SevenText(text = "Balance saved", sevenStyle = SevenTextStyle.BodySmall)
            }
            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            Row {
                SevenButton(
                    onClick = {
                        repo.saveReaction(LocalDate.now(), 350)
                        savedReaction.value = true
                    },
                    modifier = Modifier.testTag("Sharpness-Reaction-Start"),
                ) {
                    SevenText(
                        text = "Start Reaction 30s",
                        sevenStyle = SevenTextStyle.LabelLarge,
                        color = SevenTheme.colors.onPrimary,
                    )
                }
            }
            if (savedReaction.value) {
                SevenText(text = "Reaction saved", sevenStyle = SevenTextStyle.BodySmall)
            }
        }
    }
}
