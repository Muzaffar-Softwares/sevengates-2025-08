@file:Suppress("FunctionName")

package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Composable
fun ProgressScreen(
    state: ProgressUiState,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .testTag("ProgressScreen"),
    ) {
        val isWide = maxWidth >= 700.dp
        val contentWidthModifier =
            if (isWide) {
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
            } else {
                Modifier.fillMaxWidth()
            }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = contentWidthModifier,
                contentPadding = PaddingValues(SevenTheme.spacing.lg),
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
            ) {
                item {
                    SevenText(text = "Progress", sevenStyle = SevenTextStyle.HeadlineMedium)
                }
                item { MetricsRow(state = state, isWide = isWide) }
                item { RirDistributionCard(state.rirBuckets) }
                item { OneRmCard(state.oneRmEstimates) }
            }
        }
    }
}

@Composable
private fun MetricsRow(
    state: ProgressUiState,
    isWide: Boolean,
) {
    if (!isWide) {
        Column(
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            MetricCard(metric = state.workouts, modifier = Modifier.testTag("Progress-Metric-Workouts"))
            MetricCard(metric = state.totalSets, modifier = Modifier.testTag("Progress-Metric-Sets"))
            MetricCard(metric = state.meanRir, modifier = Modifier.testTag("Progress-Metric-Rir"))
        }
    } else {
        Column(
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
            ) {
                MetricCard(
                    metric = state.workouts,
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("Progress-Metric-Workouts"),
                )
                MetricCard(
                    metric = state.totalSets,
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("Progress-Metric-Sets"),
                )
            }
            MetricCard(metric = state.meanRir, modifier = Modifier.testTag("Progress-Metric-Rir"))
        }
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
                SevenText(
                    text = metric.label,
                    sevenStyle = SevenTextStyle.TitleSmall,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                SevenText(
                    text = metric.targetLabel,
                    sevenStyle = SevenTextStyle.LabelSmall,
                    color = SevenTheme.colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = SevenTheme.spacing.sm),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
                        SevenText(
                            text = "RIR ${bucket.label}",
                            sevenStyle = SevenTextStyle.BodySmall,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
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
                            SevenText(
                                text = estimate.exercise,
                                sevenStyle = SevenTextStyle.BodyMedium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            SevenText(
                                text = estimate.estimateLabel,
                                sevenStyle = SevenTextStyle.BodyMedium,
                                modifier = Modifier.padding(start = SevenTheme.spacing.sm),
                            )
                        }
                    }
                }
            }
        }
    }
}
