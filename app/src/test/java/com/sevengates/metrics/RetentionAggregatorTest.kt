package com.sevengates.metrics

import org.junit.Assert.assertEquals
import org.junit.Test

class RetentionAggregatorTest {
    @Test
    fun test_d1D7D28ComputedFromEvents() {
        val events =
            listOf(
                retentionEvent("device-a", day = 0, type = RetentionEventType.ACTIVATION),
                retentionEvent("device-a", day = 1, type = RetentionEventType.SESSION),
                retentionEvent("device-a", day = 7, type = RetentionEventType.SESSION),
                retentionEvent("device-a", day = 28, type = RetentionEventType.SESSION),
                retentionEvent("device-b", day = 0, type = RetentionEventType.ACTIVATION),
                retentionEvent("device-b", day = 1, type = RetentionEventType.SESSION),
                retentionEvent("device-b", day = 3, type = RetentionEventType.SESSION),
                retentionEvent("device-c", day = 0, type = RetentionEventType.ACTIVATION),
                retentionEvent("device-c", day = 7, type = RetentionEventType.SESSION),
            )

        val aggregator = RetentionAggregator()
        val summary = aggregator.compute(events)

        assertEquals(3, summary.activationCount)
        assertEquals(2, summary.d1Retention)
        assertEquals(2, summary.d7Retention)
        assertEquals(1, summary.d28Retention)
        assertEquals((2.0 / 3.0) * 100, summary.greenWeekRate, 0.001)
    }

    private fun retentionEvent(
        deviceId: String,
        day: Int,
        type: RetentionEventType,
    ): RetentionEvent {
        return RetentionEvent(
            deviceId = deviceId,
            dayOffset = day,
            type = type,
        )
    }
}
