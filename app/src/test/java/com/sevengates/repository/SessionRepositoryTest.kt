package com.sevengates.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sevengates.db.AppDatabase
import com.sevengates.db.Session
import com.sevengates.db.SessionType
import com.sevengates.domain.logger.SetAdvice
import com.sevengates.domain.logger.SetLogHistoryEntry
import com.sevengates.domain.logger.UnilateralSide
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
                    StrengthSetInput(
                        exercise = "Squat",
                        reps = 5,
                        weightKg = 90f,
                        rir = 2,
                        unilateralSide = null,
                        advice = SetAdvice.AddWeightNow,
                        history =
                            listOf(
                                SetLogHistoryEntry(
                                    field = "reps",
                                    value = "4",
                                    updatedAtEpochMillis = 1000,
                                ),
                                SetLogHistoryEntry(
                                    field = "reps",
                                    value = "5",
                                    updatedAtEpochMillis = 1200,
                                ),
                            ),
                        updatedAtEpochMillis = 2000,
                    ),
                    StrengthSetInput(
                        exercise = "Press",
                        reps = 8,
                        weightKg = 50f,
                        rir = 1,
                        unilateralSide = UnilateralSide.Left,
                        advice = SetAdvice.KeepWeightAddReps,
                        history = emptyList(),
                        updatedAtEpochMillis = 3000,
                    ),
                ),
            )
        val loaded = db.sessionDao().getById(id)
        assertNotNull(loaded)
        val sets = db.strengthSetDao().getBySession(id)
        assertEquals(2, sets.size)
        assertEquals("Squat", sets[0].exercise)
        assertEquals(2, sets[0].rir)
        assertEquals(SetAdvice.AddWeightNow, sets[0].advice)
        assertEquals(2000, sets[0].updatedAtEpochMillis)
        assertNotNull(sets[0].historyJson)
        assertEquals(UnilateralSide.Left, sets[1].unilateralSide)
        assertEquals(SetAdvice.KeepWeightAddReps, sets[1].advice)
        assertEquals(3000, sets[1].updatedAtEpochMillis)
    }

    @Test
    fun `record draft update stores wal entries in order`() {
        repo.recordDraftUpdate(
            draftId = "draft-1",
            setId = "set-1",
            field = "weight",
            value = "80",
            updatedAtEpochMillis = 10,
        )
        repo.recordDraftUpdate(
            draftId = "draft-1",
            setId = "set-1",
            field = "reps",
            value = "5",
            updatedAtEpochMillis = 12,
        )

        val entries = repo.pendingDraftEntries("draft-1")
        assertEquals(2, entries.size)
        assertEquals("weight", entries[0].field)
        assertEquals("reps", entries[1].field)
    }

    @Test
    fun `save session marks wal entries as applied`() {
        repo.recordDraftUpdate(
            draftId = "draft-2",
            setId = "set-1",
            field = "weight",
            value = "100",
            updatedAtEpochMillis = 20,
        )
        val session =
            Session(
                date = LocalDate.of(2025, 1, 4),
                type = SessionType.STRENGTH,
                durationMinutes = 40,
                perceivedExertion = 6,
            )
        repo.saveSessionWithSets(
            session = session,
            setInputs = emptyList(),
            draftId = "draft-2",
        )

        val entries = repo.pendingDraftEntries("draft-2")
        assertEquals(0, entries.size)
    }
}
