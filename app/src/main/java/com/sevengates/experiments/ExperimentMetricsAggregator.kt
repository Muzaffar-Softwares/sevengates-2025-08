package com.sevengates.experiments

import com.sevengates.metrics.RetentionAggregator
import com.sevengates.metrics.RetentionEvent
import com.sevengates.metrics.RetentionSummary

class ExperimentMetricsAggregator(
    private val assigner: ExperimentAssigner,
    private val retentionAggregator: RetentionAggregator = RetentionAggregator(),
) {
    fun retentionByVariant(
        toggleId: String,
        events: List<RetentionEvent>,
    ): Map<String, RetentionSummary> {
        if (events.isEmpty()) return emptyMap()

        val eventsByVariant = events.groupBy { event -> assigner.assignmentFor(toggleId, event.deviceId).variantId }
        return eventsByVariant.mapValues { (_, variantEvents) ->
            retentionAggregator.compute(variantEvents)
        }
    }
}
