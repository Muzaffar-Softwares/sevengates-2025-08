package com.sevengates.metrics

interface EventLogger {
    val deviceId: String

    fun logActivation()

    fun logSession(durationMinutes: Int)

    fun logGreenWeek(
        weekIndex: Int,
        sustained: Boolean,
    )

    fun logTabView(tabId: String)
}
