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
class MigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun migrate1to2_keepsDataInDayLogs() {
        val dbName = "room-migration-test-db"
        context.deleteDatabase(dbName)

        val helper =
            FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(context)
                    .name(dbName)
                    .callback(
                        object : SupportSQLiteOpenHelper.Callback(1) {
                            override fun onCreate(db: SupportSQLiteDatabase) {
                                db.execSQL(
                                    """
                                    CREATE TABLE IF NOT EXISTS day_logs (
                                        dateEpochDay INTEGER NOT NULL,
                                        workload REAL NOT NULL,
                                        PRIMARY KEY(dateEpochDay)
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
                                    ) VALUES (42, 'b17c941dd057c4c5597c83b605a7a0ac')
                                    """.trimIndent(),
                                )
                                db.execSQL(
                                    """
                                    INSERT INTO day_logs (dateEpochDay, workload)
                                    VALUES (12345, 321.0)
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
        MIGRATION_1_2.migrate(db)
        db.execSQL("PRAGMA user_version = 2")

        db.query("SELECT workload FROM day_logs WHERE dateEpochDay = 12345").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(321.0, cursor.getDouble(0), 0.0)
        }
        db.close()
        helper.close()
    }

    @Test
    fun migrate3to4_skipsAddingMissedColumnWhenAlreadyPresent() {
        val dbName = "room-migration-3-4-test-db"
        context.deleteDatabase(dbName)

        val helper =
            FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(context)
                    .name(dbName)
                    .callback(
                        object : SupportSQLiteOpenHelper.Callback(3) {
                            override fun onCreate(db: SupportSQLiteDatabase) {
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
                            }

                            override fun onUpgrade(
                                db: SupportSQLiteDatabase,
                                oldVersion: Int,
                                newVersion: Int,
                            ) {
                                // no-op for handcrafted fixture
                            }
                        },
                    ).build(),
            )

        val db = helper.writableDatabase
        MIGRATION_3_4.migrate(db)
        db.execSQL("PRAGMA user_version = 4")

        db.query("PRAGMA table_info(movement_snacks)").use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            val columns = mutableSetOf<String>()
            while (cursor.moveToNext()) {
                columns.add(cursor.getString(nameIndex))
            }
            assertTrue(columns.contains("missedAtEpochMillis"))
        }

        db.close()
        helper.close()
    }

    /**
     * Tests migration 15 to 16 for balance_log deduplication.
     *
     * Verifies:
     * - Duplicate epoch_day entries are deduplicated, keeping only the highest id
     * - Unique constraint is added to epoch_day column
     * - Non-duplicate entries are preserved
     *
     * _Requirements: 3.1, 3.2, 3.3_
     */
    @Test
    fun migrate15to16_deduplicatesBalanceLogByEpochDay() {
        val dbName = "room-migration-15-16-test-db"
        context.deleteDatabase(dbName)

        val helper =
            FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(context)
                    .name(dbName)
                    .callback(
                        object : SupportSQLiteOpenHelper.Callback(15) {
                            override fun onCreate(db: SupportSQLiteDatabase) {
                                // Create balance_log table without unique constraint (v15 schema)
                                db.execSQL(
                                    """
                                    CREATE TABLE IF NOT EXISTS balance_log (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                        epoch_day INTEGER NOT NULL,
                                        left_seconds INTEGER NOT NULL,
                                        right_seconds INTEGER NOT NULL
                                    )
                                    """.trimIndent(),
                                )
                                db.execSQL(
                                    "CREATE INDEX IF NOT EXISTS index_balance_log_epoch_day ON balance_log(epoch_day)",
                                )

                                // Insert duplicate entries for epoch_day 19000
                                // id=1: older entry (should be removed)
                                db.execSQL(
                                    """
                                    INSERT INTO balance_log (id, epoch_day, left_seconds, right_seconds)
                                    VALUES (1, 19000, 10, 15)
                                    """.trimIndent(),
                                )
                                // id=2: newer entry (should be kept)
                                db.execSQL(
                                    """
                                    INSERT INTO balance_log (id, epoch_day, left_seconds, right_seconds)
                                    VALUES (2, 19000, 20, 25)
                                    """.trimIndent(),
                                )

                                // Insert duplicate entries for epoch_day 19001
                                // id=3: older entry (should be removed)
                                db.execSQL(
                                    """
                                    INSERT INTO balance_log (id, epoch_day, left_seconds, right_seconds)
                                    VALUES (3, 19001, 30, 35)
                                    """.trimIndent(),
                                )
                                // id=4: newer entry (should be kept)
                                db.execSQL(
                                    """
                                    INSERT INTO balance_log (id, epoch_day, left_seconds, right_seconds)
                                    VALUES (4, 19001, 40, 45)
                                    """.trimIndent(),
                                )

                                // Insert a unique entry for epoch_day 19002 (should be preserved)
                                db.execSQL(
                                    """
                                    INSERT INTO balance_log (id, epoch_day, left_seconds, right_seconds)
                                    VALUES (5, 19002, 50, 55)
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

        // Run migration
        migration15To16().migrate(db)
        db.execSQL("PRAGMA user_version = 16")

        // Verify total count: should be 3 entries (one per unique epoch_day)
        db.query("SELECT COUNT(*) FROM balance_log").use { cursor ->
            assertTrue("Should have results", cursor.moveToFirst())
            assertEquals("Should have exactly 3 entries after deduplication", 3, cursor.getInt(0))
        }

        // Verify epoch_day 19000: should have id=2 (highest id)
        db.query("SELECT id, left_seconds, right_seconds FROM balance_log WHERE epoch_day = 19000").use { cursor ->
            assertTrue("Should find entry for epoch_day 19000", cursor.moveToFirst())
            assertEquals("Should keep highest id for epoch_day 19000", 2, cursor.getInt(0))
            assertEquals("Should have correct left_seconds", 20, cursor.getInt(1))
            assertEquals("Should have correct right_seconds", 25, cursor.getInt(2))
        }

        // Verify epoch_day 19001: should have id=4 (highest id)
        db.query("SELECT id, left_seconds, right_seconds FROM balance_log WHERE epoch_day = 19001").use { cursor ->
            assertTrue("Should find entry for epoch_day 19001", cursor.moveToFirst())
            assertEquals("Should keep highest id for epoch_day 19001", 4, cursor.getInt(0))
            assertEquals("Should have correct left_seconds", 40, cursor.getInt(1))
            assertEquals("Should have correct right_seconds", 45, cursor.getInt(2))
        }

        // Verify epoch_day 19002: should have id=5 (only entry, preserved)
        db.query("SELECT id, left_seconds, right_seconds FROM balance_log WHERE epoch_day = 19002").use { cursor ->
            assertTrue("Should find entry for epoch_day 19002", cursor.moveToFirst())
            assertEquals("Should preserve unique entry id", 5, cursor.getInt(0))
            assertEquals("Should have correct left_seconds", 50, cursor.getInt(1))
            assertEquals("Should have correct right_seconds", 55, cursor.getInt(2))
        }

        // Verify unique constraint works by attempting duplicate insert (should fail)
        var duplicateInsertFailed = false
        try {
            db.execSQL(
                """
                INSERT INTO balance_log (epoch_day, left_seconds, right_seconds)
                VALUES (19000, 99, 99)
                """.trimIndent(),
            )
        } catch (
            @Suppress("SwallowedException")
            e: Exception,
        ) {
            // Expected: UNIQUE constraint violation - exception is intentionally swallowed
            // as we only care that the insert failed, not the specific error message
            duplicateInsertFailed = true
        }
        assertTrue("Duplicate epoch_day insert should fail due to unique constraint", duplicateInsertFailed)

        db.close()
        helper.close()
    }
}
