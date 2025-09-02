package com.sevengates.ui

import androidx.lifecycle.ViewModel
import com.sevengates.db.Session
import com.sevengates.db.SessionType
import com.sevengates.repository.SessionRepository
import com.sevengates.repository.StrengthSetInput
import java.time.LocalDate

class LogSessionViewModel(
    private val repository: SessionRepository,
) : ViewModel() {
    fun saveDefaultStrengthSession(): Long {
        val session =
            Session(
                date = LocalDate.now(),
                type = SessionType.STRENGTH,
                durationMinutes = 45,
                perceivedExertion = 6,
            )
        val sets =
            listOf(
                StrengthSetInput("Back Squat", 5, 100f),
                StrengthSetInput("Bench Press", 8, 60f),
            )
        return repository.saveSessionWithSets(session, sets)
    }
}
