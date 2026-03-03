package com.sevengates.repository

import com.sevengates.db.AppDatabase
import com.sevengates.db.Session
import com.sevengates.db.SetLogWalDao
import com.sevengates.db.SetLogWalEntry
import com.sevengates.db.StrengthSet
import com.sevengates.db.StrengthSetDao
import com.sevengates.domain.logger.SetAdvice
import com.sevengates.domain.logger.SetLogHistoryEntry
import com.sevengates.domain.logger.UnilateralSide
import org.json.JSONArray
import org.json.JSONObject
import java.util.LinkedHashMap

data class StrengthSetInput(
    val exercise: String,
    val reps: Int,
    val weightKg: Float,
    val rir: Int? = null,
    val unilateralSide: UnilateralSide? = null,
    val seconds: Int? = null,
    val advice: SetAdvice? = null,
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
    val history: List<SetLogHistoryEntry> = emptyList(),
)

class SessionRepository(
    private val database: AppDatabase,
) {
    private val setDao: StrengthSetDao = database.strengthSetDao()
    private val walDao: SetLogWalDao = database.setLogWalDao()

    // TODO(satria): expose Progress metrics aggregations (see docs/PROGRESS_PROFILE_DATA_CONTRACT.md).
    fun saveSessionWithSets(
        session: Session,
        setInputs: List<StrengthSetInput>,
        draftId: String? = null,
    ): Long {
        var newId: Long = 0
        database.runInTransaction {
            val sessionId = database.sessionDao().insert(session)
            if (setInputs.isNotEmpty()) {
                val sets =
                    setInputs.map {
                        StrengthSet(
                            sessionId = sessionId,
                            exercise = it.exercise,
                            reps = it.reps,
                            weightKg = it.weightKg,
                            rir = it.rir,
                            unilateralSide = it.unilateralSide,
                            seconds = it.seconds,
                            advice = it.advice,
                            updatedAtEpochMillis = it.updatedAtEpochMillis,
                            historyJson = encodeHistory(it.history),
                        )
                    }
                setDao.insertAll(sets)
            }
            if (!draftId.isNullOrBlank()) {
                walDao.markApplied(draftId, sessionId)
            }
            newId = sessionId
        }
        return newId
    }

    fun recordDraftUpdate(
        draftId: String,
        setId: String,
        field: String,
        value: String,
        updatedAtEpochMillis: Long,
    ) {
        walDao.insert(
            SetLogWalEntry(
                draftId = draftId,
                setId = setId,
                field = field,
                value = value,
                updatedAtEpochMillis = updatedAtEpochMillis,
            ),
        )
    }

    fun pendingDraftEntries(draftId: String): List<SetLogWalEntry> = walDao.pendingEntriesForDraft(draftId)

    fun latestSetForExercise(exercise: String) = setDao.latestForExercise(exercise)

    fun setsForSession(sessionId: Long): List<StrengthSet> = setDao.getBySession(sessionId)

    private fun encodeHistory(history: List<SetLogHistoryEntry>): String? {
        if (history.isEmpty()) return null
        val array = JSONArray()
        history.forEach { entry ->
            val obj =
                JSONObject(
                    LinkedHashMap<String, Any?>().apply {
                        put("field", entry.field)
                        put("value", entry.value)
                        put("updatedAtEpochMillis", entry.updatedAtEpochMillis)
                    },
                )
            array.put(obj)
        }
        return array.toString()
    }
}
