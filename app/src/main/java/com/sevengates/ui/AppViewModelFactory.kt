package com.sevengates.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.DayLogDao
import com.sevengates.db.MovementSnackDao
import com.sevengates.metrics.EventLogger
import com.sevengates.repository.SessionRepository

class AppViewModelFactory(
    private val preferencesRepository: PreferencesRepository,
    private val sessionRepository: SessionRepository,
    private val dayLogDao: DayLogDao,
    private val movementSnackDao: MovementSnackDao,
    private val eventLogger: EventLogger,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            return AppViewModel(
                preferencesRepository = preferencesRepository,
                sessionRepository = sessionRepository,
                dayLogDao = dayLogDao,
                movementSnackDao = movementSnackDao,
                eventLogger = eventLogger,
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class ${modelClass.name}")
    }
}
