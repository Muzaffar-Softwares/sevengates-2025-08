package com.sevengates.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Suppress("FunctionName")
@Composable
fun SessionCard(
    title: String,
    subtitle: String,
    durationMinutes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SevenCard(
        modifier = modifier.testTag("SessionCard"),
        onClick = onClick,
        contentPadding = PaddingValues(SevenTheme.spacing.xs),
    ) {
        SevenSection(
            modifier = Modifier.fillMaxWidth(),
            title = title,
            titleStyle = SevenTextStyle.TitleLarge,
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = subtitle, sevenStyle = SevenTextStyle.BodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm)) {
                SevenText(
                    text = durationMinutes.toString() + " min",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.secondary,
                )
                SevenText(
                    text = "Tap to start",
                    sevenStyle = SevenTextStyle.LabelMedium,
                    color = SevenTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}
