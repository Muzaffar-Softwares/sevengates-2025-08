package com.sevengates.db

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @get:Rule
    val helper =
        MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            AppDatabase::class.java,
        )

    @Test
    fun migrate1to2_keepsDataInDayLogs() {
        val dbName = "room-migration-test-db"

        val dbV1 = helper.createDatabase(dbName, 1)
        dbV1.execSQL("INSERT INTO day_logs (dateEpochDay, workload) VALUES (12345, 321.0)")
        dbV1.close()

        helper.runMigrationsAndValidate(dbName, 2, true, MIGRATION_1_2)

        val db =
            Room.databaseBuilder(context, AppDatabase::class.java, dbName)
                .addMigrations(MIGRATION_1_2)
                .build()
        val loaded = db.dayLogDao().getByDate(12345)
        assertNotNull(loaded)
        assertEquals(321.0, loaded!!.workload, 0.0)
        db.close()
    }
}
