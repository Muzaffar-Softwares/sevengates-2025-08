package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.ui.components.BackTopAppBar

@Suppress("FunctionName")
@Composable
fun HistoryDetailScreen(
    detail: HistoryDetailUi,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            BackTopAppBar(
                title = "Session detail",
                onBack = onBack,
                navigationTestTag = "HistoryDetail-Back",
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = SevenTheme.spacing.lg,
                    top = paddingValues.calculateTopPadding() + SevenTheme.spacing.lg,
                    end = SevenTheme.spacing.lg,
                    bottom = paddingValues.calculateBottomPadding() + SevenTheme.spacing.lg,
                ),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            item {
                SevenText(text = detail.headline, sevenStyle = SevenTextStyle.HeadlineMedium)
            }
            item {
                SevenCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(SevenTheme.spacing.md),
                        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                    ) {
                        detail.details.forEach { line ->
                            SevenText(
                                text = line,
                                sevenStyle = SevenTextStyle.BodyMedium,
                                color = SevenTheme.colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
