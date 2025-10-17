package com.sevengates.metrics

import android.content.Context
import com.sevengates.db.analytics.AnalyticsEventDao
import com.sevengates.db.analytics.AnalyticsEventEntity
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

    override val deviceId: String by lazy { loadOrCreateDeviceId() }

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
                propertiesJson = createJsonPayload(enriched),
            ),
        )
    }

    private fun createJsonPayload(properties: Map<String, Any?>): String? {
        if (properties.isEmpty()) return null
        val json = JSONObject()
        properties.forEach { (key, value) ->
            if (value == null) {
                json.put(key, JSONObject.NULL)
            } else {
                json.put(key, value)
            }
        }
        return json.toString()
    }

    private fun loadOrCreateDeviceId(): String {
        val existing = preferences.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val generated = uuidSupplier().ifBlank { UUID.randomUUID().toString() }
        preferences.edit().putString(KEY_DEVICE_ID, generated).commit()
        return generated
    }

    private companion object {
        private const val DEVICE_ID_FIELD = "deviceId"
        private const val KEY_DEVICE_ID = "analytics.device_id"
    }
}
