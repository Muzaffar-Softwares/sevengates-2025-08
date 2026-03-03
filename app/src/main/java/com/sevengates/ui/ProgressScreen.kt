@file:Suppress("FunctionName")

package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Composable
fun ProgressScreen(
    state: ProgressUiState,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    SevenSection(
        modifier =
            modifier
                .verticalScroll(scrollState)
                .testTag("ProgressScreen"),
        title = "Progress",
        titleStyle = SevenTextStyle.HeadlineMedium,
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        MetricsRow(state)
        RirDistributionCard(state.rirBuckets)
        OneRmCard(state.oneRmEstimates)
    }
}

@Composable
private fun MetricsRow(state: ProgressUiState) {
    Column(
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
    ) {
        MetricCard(metric = state.workouts, modifier = Modifier.testTag("Progress-Metric-Workouts"))
        MetricCard(metric = state.totalSets, modifier = Modifier.testTag("Progress-Metric-Sets"))
        MetricCard(metric = state.meanRir, modifier = Modifier.testTag("Progress-Metric-Rir"))
    }
}

@Composable
private fun MetricCard(
    metric: ProgressMetricUi,
    modifier: Modifier = Modifier,
) {
    SevenCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SevenText(text = metric.label, sevenStyle = SevenTextStyle.TitleSmall)
                SevenText(
                    text = metric.targetLabel,
                    sevenStyle = SevenTextStyle.LabelSmall,
                    color = SevenTheme.colors.onSurfaceVariant,
                )
            }
            SevenText(
                text = metric.value,
                sevenStyle = SevenTextStyle.DisplaySmall,
                color = if (metric.onTrack) SevenTheme.colors.primary else SevenTheme.colors.onSurface,
            )
        }
    }
}

@Composable
private fun RirDistributionCard(buckets: List<RirBucketUi>) {
    SevenCard(
        modifier = Modifier.fillMaxWidth().testTag("Progress-RirCard"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "RIR distribution", sevenStyle = SevenTextStyle.TitleSmall)
            val total = buckets.sumOf { it.count }
            buckets.forEach { bucket ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs / 2),
                    modifier = Modifier.testTag("Progress-Rir-${bucket.label}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SevenText(text = "RIR ${bucket.label}", sevenStyle = SevenTextStyle.BodySmall)
                        SevenText(text = "${bucket.count}", sevenStyle = SevenTextStyle.BodySmall)
                    }
                    val fraction = if (total == 0) 0f else bucket.count.toFloat() / total
                    LinearProgressIndicator(progress = { fraction })
                }
            }
        }
    }
}

@Composable
private fun OneRmCard(estimates: List<OneRmEstimateUi>) {
    SevenCard(
        modifier = Modifier.fillMaxWidth().testTag("Progress-OneRm"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Estimated 1RM", sevenStyle = SevenTextStyle.TitleSmall)
            if (estimates.isEmpty()) {
                SevenText(
                    text = "Log sessions to unlock estimates.",
                    sevenStyle = SevenTextStyle.BodySmall,
                    color = SevenTheme.colors.onSurfaceVariant,
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                ) {
                    estimates.forEach { estimate ->
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .testTag("OneRm-${estimate.exercise}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            SevenText(text = estimate.exercise, sevenStyle = SevenTextStyle.BodyMedium)
                            SevenText(
                                text = estimate.estimateLabel,
                                sevenStyle = SevenTextStyle.BodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
