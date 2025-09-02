package com.sevengates.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sevengates.db.AppDatabase
import com.sevengates.db.Session
import com.sevengates.db.SessionType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class SessionRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: SessionRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        repo = SessionRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `save session with sets persists both`() {
        val session =
            Session(
                date = LocalDate.of(2025, 1, 3),
                type = SessionType.STRENGTH,
                durationMinutes = 30,
                perceivedExertion = 5,
            )
        val id =
            repo.saveSessionWithSets(
                session,
                listOf(
                    StrengthSetInput("Squat", 5, 90f),
                    StrengthSetInput("Press", 8, 50f),
                ),
            )
        val loaded = db.sessionDao().getById(id)
        assertNotNull(loaded)
        val sets = db.strengthSetDao().getBySession(id)
        assertEquals(2, sets.size)
        assertEquals("Squat", sets[0].exercise)
    }
}
