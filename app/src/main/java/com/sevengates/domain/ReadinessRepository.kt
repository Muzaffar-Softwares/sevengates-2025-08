package com.sevengates.domain

import com.sevengates.db.DayLogDao
import java.time.LocalDate

class ReadinessRepository(private val dayLogDao: DayLogDao) {
    fun sleepHoursFor(date: LocalDate): Float? {
        val epochDay = date.toEpochDay()
        return dayLogDao.getByDate(epochDay)?.sleepHours
    }
}
