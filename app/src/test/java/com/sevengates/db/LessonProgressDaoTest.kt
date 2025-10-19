package com.sevengates.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LessonProgressDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: LessonProgressDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room
                .inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = db.lessonProgressDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun upsertAndDelete_updatesCompletionState() =
        runTest {
            val lessonId = "foundation-baseline"
            val completedAt = 1_701_200_000_000L
            dao.upsert(
                LessonProgressEntity(
                    lessonId = lessonId,
                    completed = true,
                    completedAtEpochMillis = completedAt,
                ),
            )

            val stored = dao.observeAll().first()
            assertEquals(1, stored.size)
            val progress = stored.first()
            assertEquals(lessonId, progress.lessonId)
            assertTrue(progress.completed)
            assertEquals(completedAt, progress.completedAtEpochMillis)

            dao.delete(lessonId)
            val afterDelete = dao.observeAll().first()
            assertTrue(afterDelete.isEmpty())
        }
}
