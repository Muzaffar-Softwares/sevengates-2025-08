package com.sevengates.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(manifest = Config.NONE, sdk = [33])
@RunWith(RobolectricTestRunner::class)
class AnalyticsEventMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun migrate7To8_createsAnalyticsEventsTable() {
        val dbName = "migration-analytics-events"
        context.deleteDatabase(dbName)

        val helper =
            FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(context)
                    .name(dbName)
                    .callback(
                        object : SupportSQLiteOpenHelper.Callback(7) {
                            override fun onCreate(db: SupportSQLiteDatabase) {
                                db.execSQL(
                                    """
                                    CREATE TABLE IF NOT EXISTS day_logs (
                                        dateEpochDay INTEGER NOT NULL,
                                        workload REAL NOT NULL,
                                        proteinMet INTEGER NOT NULL,
                                        creatineTaken INTEGER NOT NULL,
                                        sleepHours REAL,
                                        PRIMARY KEY(dateEpochDay)
                                    )
                                    """.trimIndent(),
                                )
                                db.execSQL(
                                    """
                                    CREATE TABLE IF NOT EXISTS sessions (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                        date INTEGER NOT NULL,
                                        type TEXT NOT NULL,
                                        durationMinutes INTEGER NOT NULL,
                                        perceivedExertion INTEGER NOT NULL
                                    )
                                    """.trimIndent(),
                                )
                                db.execSQL(
                                    """
                                    CREATE TABLE IF NOT EXISTS movement_snacks (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                        scheduledAtEpochMillis INTEGER NOT NULL,
                                        doneAtEpochMillis INTEGER,
                                        missedAtEpochMillis INTEGER
                                    )
                                    """.trimIndent(),
                                )
                                db.execSQL(
                                    """
                                    CREATE TABLE IF NOT EXISTS strength_sets (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                        sessionId INTEGER NOT NULL,
                                        exercise TEXT NOT NULL,
                                        reps INTEGER NOT NULL,
                                        weightKg REAL NOT NULL,
                                        FOREIGN KEY(sessionId) REFERENCES sessions(id) ON DELETE CASCADE
                                    )
                                    """.trimIndent(),
                                )
                                db.execSQL(
                                    """
                                    CREATE INDEX IF NOT EXISTS index_strength_sets_sessionId
                                    ON strength_sets(sessionId)
                                    """.trimIndent(),
                                )
                                db.execSQL(
                                    """
                                    CREATE TABLE IF NOT EXISTS sharpness (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                        dateEpochDay INTEGER NOT NULL,
                                        balanceSeconds INTEGER,
                                        reactionMs INTEGER
                                    )
                                    """.trimIndent(),
                                )
                                db.execSQL(
                                    """
                                    CREATE TABLE IF NOT EXISTS room_master_table (
                                        id INTEGER PRIMARY KEY,
                                        identity_hash TEXT
                                    )
                                    """.trimIndent(),
                                )
                                db.execSQL(
                                    """
                                    INSERT OR REPLACE INTO room_master_table (
                                        id,
                                        identity_hash
                                    ) VALUES (42, '510efa7976255c1b696d2c64c1567b18')
                                    """.trimIndent(),
                                )
                            }

                            override fun onUpgrade(
                                db: SupportSQLiteDatabase,
                                oldVersion: Int,
                                newVersion: Int,
                            ) {
                                // no-op for handcrafted fixture
                            }
                        },
                    )
                    .build(),
            )

        val db = helper.writableDatabase
        MIGRATION_7_8.migrate(db)
        db.execSQL("PRAGMA user_version = 8")

        db.query("SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='analytics_events'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
        }
        db.query("SELECT name FROM pragma_table_info('analytics_events')").use { cursor ->
            val columns = mutableListOf<String>()
            while (cursor.moveToNext()) {
                columns += cursor.getString(cursor.getColumnIndexOrThrow("name"))
            }
            assertEquals(listOf("id", "timestamp", "type", "propertiesJson"), columns)
        }
        db.close()
        helper.close()
    }
}
