package com.sevengates.metrics

import com.sevengates.domain.logger.SetAdvice

interface EventLogger {
    val deviceId: String

    fun logActivation()

    fun logSession(durationMinutes: Int)

    fun logGreenWeek(
        weekIndex: Int,
        sustained: Boolean,
    )

    fun logTabView(tabId: String)

    fun logSetLogged(event: SetLogEvent)
}

data class SetLogEvent(
    val exercise: String,
    val setNumber: Int,
    val reps: Int?,
    val rir: Int?,
    val weightKg: Float?,
    val advice: SetAdvice?,
)
