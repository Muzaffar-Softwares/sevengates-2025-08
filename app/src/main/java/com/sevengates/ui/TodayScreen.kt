package com.sevengates.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Suppress("FunctionName")
@Composable
fun TodayScreen(onStartSession: () -> Unit) {
    SevenSection(
        modifier = Modifier.fillMaxSize(),
        title = "Today",
        titleStyle = SevenTextStyle.HeadlineMedium,
    ) {
        SevenButton(
            onClick = onStartSession,
            modifier =
                Modifier
                    .testTag("Today-StartSession")
                    .minimumInteractiveComponentSize(),
        ) {
            SevenText(
                text = "Start Session",
                sevenStyle = SevenTextStyle.LabelLarge,
                color = SevenTheme.colors.onPrimary,
            )
        }
    }
}
