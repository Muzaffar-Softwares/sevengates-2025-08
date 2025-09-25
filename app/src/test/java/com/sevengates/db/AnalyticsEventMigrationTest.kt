package com.sevengates.db

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertArrayEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class AnalyticsEventMigrationTest {
    @get:Rule
    val helper =
        MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            AppDatabase::class.java,
            emptyList(),
            FrameworkSQLiteOpenHelperFactory(),
        )

    @Test
    fun migrate7To8_createsAnalyticsEventsTable() {
        val dbName = "migration-analytics-events"
        helper.createDatabase(dbName, 7).close()

        helper.runMigrationsAndValidate(dbName, 8, true, MIGRATION_7_8).use { migratedDb ->
            migratedDb.query("SELECT * FROM analytics_events").use { cursor ->
                assertArrayEquals(
                    arrayOf("id", "timestamp", "type", "propertiesJson"),
                    cursor.columnNames,
                )
            }
        }
    }
}
