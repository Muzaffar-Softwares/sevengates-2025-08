package com.sevengates.metrics

import android.content.Context
import android.content.SharedPreferences
import com.sevengates.db.analytics.AnalyticsEventDao
import com.sevengates.db.analytics.AnalyticsEventEntity
import com.sevengates.progress.ProgressKpiSummary
import org.json.JSONObject
import java.time.Clock
import java.util.LinkedHashMap
import java.util.UUID

class RoomEventLogger(
    context: Context,
    prefsName: String,
    private val analyticsEventDao: AnalyticsEventDao,
    private val clock: Clock = Clock.systemUTC(),
    private val uuidSupplier: () -> String = { UUID.randomUUID().toString() },
) : EventLogger {
    private val preferences = context.applicationContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    override val deviceId: String by lazy { preferences.loadOrCreateDeviceId(uuidSupplier) }

    override fun logActivation() {
        record("activation")
    }

    override fun logSession(durationMinutes: Int) {
        record(
            type = "session",
            properties =
                mapOf(
                    "durationMinutes" to durationMinutes,
                ),
        )
    }

    override fun logGreenWeek(
        weekIndex: Int,
        sustained: Boolean,
    ) {
        record(
            type = "green_week",
            properties =
                mapOf(
                    "weekIndex" to weekIndex,
                    "sustained" to sustained,
                ),
        )
    }

    override fun logTabView(tabId: String) {
        record(
            type = "tab_view",
            properties = mapOf("tabId" to tabId),
        )
    }

    override fun logSetLogged(event: SetLogEvent) {
        record(
            type = "set_log",
            properties =
                mapOf(
                    "exercise" to event.exercise,
                    "setNumber" to event.setNumber,
                    "reps" to event.reps,
                    "rir" to event.rir,
                    "weightKg" to event.weightKg,
                    "advice" to event.advice?.analyticsValue,
                ),
        )
    }

    override fun logLessonCompleted(lessonId: String) {
        record(
            type = "lesson_complete",
            properties = mapOf("lessonId" to lessonId),
        )
    }

    override fun logSwapOpened(filterIds: List<String>) {
        val filtersValue = if (filterIds.isEmpty()) null else filterIds.joinToString(",")
        record(
            type = "swap_open",
            properties = mapOf("filters" to filtersValue),
        )
    }

    override fun logProgressViewed(summary: ProgressKpiSummary) {
        record(
            type = "progress_viewed",
            properties =
                mapOf(
                    "workoutsPerWeek" to summary.workoutsPerWeek,
                    "workoutsTargetMet" to summary.workoutsTargetMet,
                    "totalSetsPerWeek" to summary.totalSetsPerWeek,
                    "totalSetsTargetMet" to summary.totalSetsTargetMet,
                    "meanRir" to summary.meanRir,
                    "meanRirTargetMet" to summary.meanRirTargetMet,
                ),
        )
    }

    override fun logSettingsChanged(
        key: String,
        properties: Map<String, Any?>,
    ) {
        val payload = LinkedHashMap<String, Any?>(properties.size + 1)
        payload.putAll(properties)
        payload["key"] = key
        record(type = "settings_changed", properties = payload)
    }

    private fun record(
        type: String,
        properties: Map<String, Any?> = emptyMap(),
    ) {
        val enriched = LinkedHashMap<String, Any?>(properties.size + 1)
        enriched.putAll(properties)
        enriched[DEVICE_ID_FIELD] = deviceId

        analyticsEventDao.insert(
            AnalyticsEventEntity(
                timestamp = clock.instant().toEpochMilli(),
                type = type,
                propertiesJson = enriched.toJsonPayload(),
            ),
        )
    }
}

private fun Map<String, Any?>.toJsonPayload(): String? {
    if (isEmpty()) return null
    val json = JSONObject()
    forEach { (key, value) ->
        if (value == null) {
            json.put(key, JSONObject.NULL)
        } else {
            json.put(key, value)
        }
    }
    return json.toString()
}

private fun SharedPreferences.loadOrCreateDeviceId(uuidSupplier: () -> String): String {
    val existing = getString(KEY_DEVICE_ID, null)
    if (!existing.isNullOrBlank()) return existing
    val generated = uuidSupplier().ifBlank { UUID.randomUUID().toString() }
    edit().putString(KEY_DEVICE_ID, generated).commit()
    return generated
}

private const val DEVICE_ID_FIELD = "deviceId"
private const val KEY_DEVICE_ID = "analytics.device_id"
