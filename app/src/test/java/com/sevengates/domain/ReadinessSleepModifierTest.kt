package com.sevengates.domain

import com.sevengates.db.DayLog
import com.sevengates.db.DayLogDao
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ReadinessSleepModifierTest {
    @Test
    fun `sleepHours soft modifier present when available`() {
        val dao =
            object : DayLogDao {
                override fun upsert(dayLog: DayLog) {
                    // no-op for test double
                }

                override fun getByDate(dateEpochDay: Long): DayLog? =
                    DayLog(
                        dateEpochDay = dateEpochDay,
                        workload = 0.0,
                        proteinMet = false,
                        creatineTaken = false,
                        sleepHours = 7.5f,
                    )

                override fun getLastNDays(numDays: Int): List<DayLog> = emptyList()

                override fun sumWorkloadBetween(
                    fromEpochDay: Long,
                    toEpochDay: Long,
                ): Double = 0.0
            }
        val repo = ReadinessRepository(dao)
        val v =
            repo.sleepHoursFor(
                LocalDate.of(2025, 9, 15),
            )
        assertEquals(7.5f, v)
    }
}
