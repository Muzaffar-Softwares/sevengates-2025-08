package com.sevengates.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class StrengthSetDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var sessionDao: SessionDao
    private lateinit var setDao: StrengthSetDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        sessionDao = db.sessionDao()
        setDao = db.strengthSetDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `insert and query sets by session`() {
        val sessionId =
            sessionDao.insert(
                Session(
                    date = LocalDate.of(2025, 1, 1),
                    type = SessionType.STRENGTH,
                    durationMinutes = 50,
                    perceivedExertion = 7,
                ),
            )

        val ids =
            setDao.insertAll(
                listOf(
                    StrengthSet(
                        sessionId = sessionId,
                        exercise = "Back Squat",
                        reps = 5,
                        weightKg = 100.0f,
                    ),
                    StrengthSet(
                        sessionId = sessionId,
                        exercise = "Bench Press",
                        reps = 8,
                        weightKg = 60.0f,
                    ),
                ),
            )
        assertEquals(2, ids.size)

        val reloaded = setDao.getBySession(sessionId)
        assertEquals(2, reloaded.size)
        assertEquals("Back Squat", reloaded[0].exercise)
        assertEquals(5, reloaded[0].reps)
        assertEquals(100.0f, reloaded[0].weightKg)
    }

    @Test
    fun `delete by session removes sets`() {
        val sessionId =
            sessionDao.insert(
                Session(
                    date = LocalDate.of(2025, 1, 2),
                    type = SessionType.STRENGTH,
                    durationMinutes = 40,
                    perceivedExertion = 6,
                ),
            )
        setDao.insertAll(
            listOf(
                StrengthSet(sessionId = sessionId, exercise = "Row", reps = 10, weightKg = 30f),
            ),
        )
        assertTrue(setDao.getBySession(sessionId).isNotEmpty())

        setDao.deleteBySession(sessionId)
        assertTrue(setDao.getBySession(sessionId).isEmpty())
    }

    @Test
    fun `latestForExercise returns most recent set`() {
        val sessionId =
            sessionDao.insert(
                Session(
                    date = LocalDate.of(2025, 1, 3),
                    type = SessionType.STRENGTH,
                    durationMinutes = 35,
                    perceivedExertion = 7,
                ),
            )
        setDao.insertAll(
            listOf(
                StrengthSet(
                    sessionId = sessionId,
                    exercise = "Row",
                    reps = 10,
                    weightKg = 30f,
                    updatedAtEpochMillis = 100,
                ),
                StrengthSet(
                    sessionId = sessionId,
                    exercise = "Row",
                    reps = 12,
                    weightKg = 35f,
                    updatedAtEpochMillis = 200,
                ),
            ),
        )

        val latest = setDao.latestForExercise("Row")
        assertEquals(12, latest?.reps)
        assertEquals(35f, latest?.weightKg)
    }
}
