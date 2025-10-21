package com.sevengates.metrics

import com.sevengates.domain.logger.SetAdvice
import com.sevengates.progress.ProgressKpiSummary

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

    fun logLessonCompleted(lessonId: String)

    fun logSwapOpened(filterIds: List<String>)

    fun logProgressViewed(summary: ProgressKpiSummary)

    fun logSettingsChanged(
        key: String,
        properties: Map<String, Any?> = emptyMap(),
    )
}

data class SetLogEvent(
    val exercise: String,
    val setNumber: Int,
    val reps: Int?,
    val rir: Int?,
    val weightKg: Float?,
    val advice: SetAdvice?,
)
