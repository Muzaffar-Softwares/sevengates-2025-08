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

@RunWith(RobolectricTestRunner::class)
class MovementSnackDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: MovementSnackDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = db.movementSnackDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `insert, get, and count due`() {
        val now = 1_700_000_000_000L
        val past = now - 60_000
        val future = now + 60_000

        val idPast = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = past))
        val idFuture = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = future))

        val loadedPast = dao.getById(idPast)
        val loadedFuture = dao.getById(idFuture)
        assertNotNull(loadedPast)
        assertNotNull(loadedFuture)

        val dueCount = dao.countDue(now)
        assertEquals(1, dueCount)
    }

    @Test
    fun `mark done and snooze updates counts`() {
        val now = 1_700_000_000_000L
        val past = now - 60_000
        val id = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = past))
        assertEquals(1, dao.countDue(now))

        dao.markDone(id, doneAtEpochMillis = now)
        assertEquals(0, dao.countDue(now))

        // Recreate as due again via snooze in the near future
        val id2 = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now + 10_000))
        // Not due yet
        assertEquals(0, dao.countDue(now))
        // Snooze earlier to make it due
        dao.markSnoozed(id2, newScheduledAtEpochMillis = past)
        assertEquals(1, dao.countDue(now))
    }

    @Test
    fun `mark dismissed excludes from due`() {
        val now = 1_700_000_000_000L
        val id = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now - 60_000))
        assertEquals(1, dao.countDue(now))

        dao.markDismissed(id, dismissedAtEpochMillis = now)
        assertEquals(0, dao.countDue(now))

        val loaded = dao.getById(id)
        assertNotNull(loaded)
        assertEquals(now, loaded!!.dismissedAtEpochMillis)
    }
}
