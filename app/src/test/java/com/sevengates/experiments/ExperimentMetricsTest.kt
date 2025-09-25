package com.sevengates.experiments

import com.sevengates.metrics.RetentionEvent
import com.sevengates.metrics.RetentionEventType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ExperimentMetricsTest {
    @Test
    fun test_variantMetricsAggregation() {
        val toggle =
            ExperimentToggle(
                id = "session_duration",
                variants =
                    listOf(
                        ExperimentVariant(id = "control", flags = mapOf("planner.session_minutes" to "20")),
                        ExperimentVariant(id = "variant_a", flags = mapOf("planner.session_minutes" to "30")),
                    ),
            )

        val assigner = ExperimentAssigner(listOf(toggle))
        val aggregator = ExperimentMetricsAggregator(assigner)

        val devicesByVariant = allocateDevices(assigner, toggle.id, toggle.variants.map { it.id }, perVariant = 2)
        assertEquals(toggle.variants.size, devicesByVariant.size)

        val controlDevices = devicesByVariant.getValue("control")
        val variantDevices = devicesByVariant.getValue("variant_a")

        val events =
            listOf(
                RetentionEvent(controlDevices[0], 0, RetentionEventType.ACTIVATION),
                RetentionEvent(controlDevices[0], 1, RetentionEventType.SESSION),
                RetentionEvent(controlDevices[0], 7, RetentionEventType.SESSION),
                RetentionEvent(controlDevices[1], 0, RetentionEventType.ACTIVATION),
                RetentionEvent(variantDevices[0], 0, RetentionEventType.ACTIVATION),
                RetentionEvent(variantDevices[0], 1, RetentionEventType.SESSION),
                RetentionEvent(variantDevices[0], 28, RetentionEventType.SESSION),
                RetentionEvent(variantDevices[1], 0, RetentionEventType.ACTIVATION),
                RetentionEvent(variantDevices[1], 6, RetentionEventType.SESSION),
                RetentionEvent(variantDevices[1], 7, RetentionEventType.SESSION),
            )

        val metrics = aggregator.retentionByVariant(toggle.id, events)

        assertEquals(2, metrics.size)

        val controlSummary = metrics.getValue("control")
        assertEquals(2, controlSummary.activationCount)
        assertEquals(1, controlSummary.d1Retention)
        assertEquals(1, controlSummary.d7Retention)
        assertEquals(0, controlSummary.d28Retention)
        assertEquals(50.0, controlSummary.greenWeekRate)

        val variantSummary = metrics.getValue("variant_a")
        assertEquals(2, variantSummary.activationCount)
        assertEquals(1, variantSummary.d1Retention)
        assertEquals(1, variantSummary.d7Retention)
        assertEquals(1, variantSummary.d28Retention)
        assertEquals(50.0, variantSummary.greenWeekRate)
    }

    private fun allocateDevices(
        assigner: ExperimentAssigner,
        toggleId: String,
        variantIds: List<String>,
        perVariant: Int,
    ): Map<String, List<String>> {
        val buckets = variantIds.associateWith { mutableListOf<String>() }.toMutableMap()
        var counter = 0
        val maxAttempts = 500
        while (buckets.values.any { it.size < perVariant }) {
            if (counter > maxAttempts) {
                error("Unable to allocate devices for all variants")
            }
            val deviceId = "device-$counter"
            val variantId = assigner.assignmentFor(toggleId, deviceId).variantId
            val bucket = buckets[variantId] ?: continue
            if (bucket.size < perVariant) {
                bucket.add(deviceId)
            }
            counter += 1
        }
        return buckets.mapValues { (_, value) ->
            require(value.size == perVariant) { "Variant missing required devices" }
            value.toList()
        }
    }
}
