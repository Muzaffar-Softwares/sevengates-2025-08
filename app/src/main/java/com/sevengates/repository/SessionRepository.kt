package com.sevengates.repository

import com.sevengates.db.AppDatabase
import com.sevengates.db.Session
import com.sevengates.db.StrengthSet

data class StrengthSetInput(
    val exercise: String,
    val reps: Int,
    val weightKg: Float,
)

class SessionRepository(
    private val database: AppDatabase,
) {
    // TODO(satria): expose Progress metrics aggregations (see docs/PROGRESS_PROFILE_DATA_CONTRACT.md).
    fun saveSessionWithSets(
        session: Session,
        setInputs: List<StrengthSetInput>,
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
                        )
                    }
                database.strengthSetDao().insertAll(sets)
            }
            newId = sessionId
        }
        return newId
    }
}
