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
}
