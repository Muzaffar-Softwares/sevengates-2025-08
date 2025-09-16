package com.sevengates.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class DailyLogDaoNutritionSleepTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: DayLogDao

    @Before
    fun setUp() {
        val context: Context = ApplicationProvider.getApplicationContext()
        db =
            Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = db.dayLogDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `persists nutrition and sleep, retrievable by date`() {
        val date = LocalDate.of(2025, 9, 15)
        val epochDay = date.toEpochDay()
        // This will fail until DayLog has the new fields and migration is in place
        val log =
            DayLog(
                dateEpochDay = epochDay,
                workload = 0.0,
                proteinMet = true,
                creatineTaken = false,
                sleepHours = 6.2f,
            )
        dao.upsert(log)

        val got = dao.getByDate(epochDay)
        assertNotNull(got)
        assertEquals(true, got!!.proteinMet)
        assertEquals(false, got.creatineTaken)
        assertEquals(6.2f, got.sleepHours)
    }
}
