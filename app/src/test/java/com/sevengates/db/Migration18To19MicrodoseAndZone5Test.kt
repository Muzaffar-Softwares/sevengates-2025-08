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
class Migration18To19MicrodoseAndZone5Test {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    @Suppress("LongMethod")
    fun migrate18to19_createsMicrodoseTablesAndZone5Logs() {
        val dbName = "room-migration-18-19-microdose-test-db"
        context.deleteDatabase(dbName)

        val helper =
            FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(context)
                    .name(dbName)
                    .callback(
                        object : SupportSQLiteOpenHelper.Callback(18) {
                            override fun onCreate(db: SupportSQLiteDatabase) {
                                db.execSQL(
                                    """
                                    CREATE TABLE IF NOT EXISTS sessions (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                        date INTEGER NOT NULL,
                                        type TEXT NOT NULL,
                                        durationMinutes INTEGER NOT NULL
                                    )
                                    """.trimIndent(),
                                )
                                db.execSQL(
                                    """
                                    INSERT INTO sessions (id, date, type, durationMinutes)
                                    VALUES (1, 10000, 'ZONE5', 15)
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
        MIGRATION_18_19.migrate(db)
        db.execSQL("PRAGMA user_version = 19")

        db.execSQL(
            """
            INSERT INTO microdose_readiness_checks (
                dateEpochDay, painLevel, painRegion, energy, createdAtEpochMillis, updatedAtEpochMillis
            ) VALUES (
                10000, 'NONE', NULL, 'OK', 123, 123
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO microdose_daily_recommendations (
                dateEpochDay, readinessState, sessionType, reasonKey, reasonText, configVersion, computedAtEpochMillis
            ) VALUES (
                10000, 'GREEN', 'ZONE5', 'green_zone5_needed', 'why', 'mvp_rules_v2', 123
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO zone5_session_logs (
                sessionId, templateId, modality, effortBucket, painLevel, painRegion, createdAtEpochMillis, updatedAtEpochMillis
            ) VALUES (
                1, 'z5_intermediate_60_120', 'bike', 'HARD', 'NONE', NULL, 123, 123
            )
            """.trimIndent(),
        )

        db.query("SELECT COUNT(*) FROM microdose_readiness_checks").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
        }
        db.query(
            "SELECT sessionType, configVersion " +
                "FROM microdose_daily_recommendations " +
                "WHERE dateEpochDay = 10000",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("ZONE5", cursor.getString(0))
            assertEquals("mvp_rules_v2", cursor.getString(1))
        }
        db.query("SELECT modality FROM zone5_session_logs WHERE sessionId = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("bike", cursor.getString(0))
        }

        db.close()
        helper.close()
    }
}
