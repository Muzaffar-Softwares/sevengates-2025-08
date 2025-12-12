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

    @Test
    fun `getByDate returns null for missing`() {
        val missing = dao.getByDate(LocalDate.of(2024, 9, 30).toEpochDay())
        assertEquals(null, missing)
    }

    @Test
    fun `sum workload over range`() {
        val base = LocalDate.of(2024, 10, 1)
        // 10 days workloads: 0..9
        repeat(10) { i ->
            dao.upsert(
                DayLog(
                    dateEpochDay = base.minusDays((9 - i).toLong()).toEpochDay(),
                    workload = i.toDouble(),
                ),
            )
        }
        // We want sum from day 3..7 (values 2+3+4+5+6 = 20)
        val from = base.minusDays(7).toEpochDay()
        val to = base.minusDays(3).toEpochDay()
        val total = db.dayLogDao().sumWorkloadBetween(from, to)
        assertEquals(20.0, total, 0.0)
    }

    @Test
    fun `insert and fetch Session round-trip`() {
        // This test will fail until Session entity, DAO, and converters are implemented
        val baseDate = LocalDate.of(2024, 10, 2)
        val session =
            Session(
                id = 0,
                date = baseDate,
                type = SessionType.STRENGTH,
                durationMinutes = 45,
                perceivedExertion = 7,
            )
        val sessionId = db.sessionDao().insert(session)
        val loaded = db.sessionDao().getById(sessionId)
        assertNotNull(loaded)
        assertEquals(baseDate, loaded!!.date)
        assertEquals(SessionType.STRENGTH, loaded.type)
        assertEquals(45, loaded.durationMinutes)
        assertEquals(7, loaded.perceivedExertion)
    }
}
