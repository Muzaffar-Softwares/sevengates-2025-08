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
class SessionPersistenceTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: SessionDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = db.sessionDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `insert and reload session with fields`() {
        val id =
            dao.insert(
                Session(
                    date = LocalDate.of(2024, 12, 31),
                    type = SessionType.STRENGTH,
                    durationMinutes = 45,
                    perceivedExertion = 6,
                ),
            )
        val loaded = dao.getById(id)
        assertNotNull(loaded)
        assertEquals(LocalDate.of(2024, 12, 31), loaded!!.date)
        assertEquals(SessionType.STRENGTH, loaded.type)
        assertEquals(45, loaded.durationMinutes)
        assertEquals(6, loaded.perceivedExertion)
    }
}
