package com.sevengates.metrics

data class RetentionEvent(
    val deviceId: String,
    val dayOffset: Int,
    val type: RetentionEventType,
)

enum class RetentionEventType {
    ACTIVATION,
    SESSION,
}

data class RetentionSummary(
    val activationCount: Int,
    val d1Retention: Int,
    val d7Retention: Int,
    val d28Retention: Int,
    val greenWeekRate: Double,
)

class RetentionAggregator {
    fun compute(events: List<RetentionEvent>): RetentionSummary {
        val eventsByDevice = events.groupBy { it.deviceId }

        var activationCount = 0
        var d1Retention = 0
        var d7Retention = 0
        var d28Retention = 0
        var greenWeekDevices = 0

        eventsByDevice.forEach { (_, deviceEvents) ->
            val hasActivation = deviceEvents.any { it.type == RetentionEventType.ACTIVATION }
            if (!hasActivation) return@forEach

            activationCount += 1

            val sessionDays =
                deviceEvents
                    .asSequence()
                    .filter { it.type == RetentionEventType.SESSION }
                    .map { it.dayOffset }
                    .toSet()

            if (sessionDays.contains(1)) {
                d1Retention += 1
            }
            if (sessionDays.contains(7)) {
                d7Retention += 1
            }
            if (sessionDays.contains(28)) {
                d28Retention += 1
            }
            val sessionsInFirstWeek = sessionDays.count { it in 1..7 }
            if (sessionsInFirstWeek >= 2) {
                greenWeekDevices += 1
            }
        }

        val greenWeekRate = if (activationCount == 0) 0.0 else (greenWeekDevices.toDouble() / activationCount) * 100.0

        return RetentionSummary(
            activationCount = activationCount,
            d1Retention = d1Retention,
            d7Retention = d7Retention,
            d28Retention = d28Retention,
            greenWeekRate = greenWeekRate,
        )
    }
}
