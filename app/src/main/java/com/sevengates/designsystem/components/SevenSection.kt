package com.sevengates.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sevengates.designsystem.SevenTheme

@Suppress("FunctionName")
@Composable
fun SevenSection(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleStyle: SevenTextStyle = SevenTextStyle.TitleLarge,
    verticalArrangement: Arrangement.Vertical? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val arrangement = verticalArrangement ?: Arrangement.spacedBy(SevenTheme.spacing.md)
    Column(
        modifier = modifier.padding(SevenTheme.spacing.lg),
        verticalArrangement = arrangement,
    ) {
        if (title != null) {
            SevenText(text = title, sevenStyle = titleStyle)
        }
        content()
    }
}
