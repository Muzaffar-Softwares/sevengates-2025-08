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
class RoomSchemaTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: DayLogDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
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
    fun `insert and fetch DayLog round-trip`() {
        val todayEpochDay = LocalDate.of(2024, 10, 1).toEpochDay()
        val log = DayLog(dateEpochDay = todayEpochDay, workload = 125.0)
        dao.upsert(log)

        val fetched = dao.getByDate(todayEpochDay)
        assertNotNull(fetched)
        assertEquals(125.0, fetched!!.workload, 0.0)
    }

    @Test
    fun `getLastNDays returns most recent first`() {
        val base = LocalDate.of(2024, 10, 1)
        repeat(10) { i ->
            val log =
                DayLog(
                    dateEpochDay = base.minusDays((9 - i).toLong()).toEpochDay(),
                    workload = i.toDouble(),
                )
            dao.upsert(log)
        }
        val last3 = dao.getLastNDays(3)
        assertEquals(listOf(9.0, 8.0, 7.0), last3.map { it.workload })
    }
}
