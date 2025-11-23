package com.sevengates.db

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SimpleSQLiteQuery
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
class SetLogWalMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun migrate8To9_createsSetLogWalWithSessionForeignKey() {
        val dbName = "migration-set-log-wal"
        context.deleteDatabase(dbName)

        FrameworkSQLiteOpenHelperFactory().create(preMigrationConfig(dbName)).use { helper ->
            helper.writableDatabase.close()
        }

        assertSetLogWalSchema(context, dbName)
    }

    @Test
    fun migrate8To9_rebuildsLegacyStubTable() {
        val dbName = "migration-set-log-wal-legacy"
        context.deleteDatabase(dbName)

        FrameworkSQLiteOpenHelperFactory().create(preMigrationConfig(dbName)).use { helper ->
            helper.writableDatabase.use { db ->
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS set_log_wal (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        assertSetLogWalSchema(context, dbName)
    }
}

private fun preMigrationConfig(dbName: String): SupportSQLiteOpenHelper.Configuration =
    SupportSQLiteOpenHelper.Configuration.builder(ApplicationProvider.getApplicationContext())
        .name(dbName)
        .callback(
            object : SupportSQLiteOpenHelper.Callback(8) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.seedVersion8Schema()
                }

                override fun onUpgrade(
                    db: SupportSQLiteDatabase,
                    oldVersion: Int,
                    newVersion: Int,
                ) {
                    // no-op: handcrafted fixture
                }
            },
        )
        .build()

private fun SupportSQLiteDatabase.seedVersion8Schema() {
    PRE_MIGRATION_8_SQL.forEach(::execSQL)
}

private val PRE_MIGRATION_8_SQL =
    listOf(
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
        """
        CREATE TABLE IF NOT EXISTS sessions (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            date INTEGER NOT NULL,
            type TEXT NOT NULL,
            durationMinutes INTEGER NOT NULL,
            perceivedExertion INTEGER NOT NULL
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS movement_snacks (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            scheduledAtEpochMillis INTEGER NOT NULL,
            doneAtEpochMillis INTEGER,
            missedAtEpochMillis INTEGER
        )
        """.trimIndent(),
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
        """
        CREATE INDEX IF NOT EXISTS index_strength_sets_sessionId
        ON strength_sets(sessionId)
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS sharpness (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            dateEpochDay INTEGER NOT NULL,
            balanceSeconds INTEGER,
            reactionMs INTEGER
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS analytics_events (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            timestamp INTEGER NOT NULL,
            type TEXT NOT NULL,
            propertiesJson TEXT
        )
        """.trimIndent(),
        """
        CREATE TABLE IF NOT EXISTS room_master_table (
            id INTEGER PRIMARY KEY,
            identity_hash TEXT
        )
        """.trimIndent(),
        """
        INSERT OR REPLACE INTO room_master_table (
            id,
            identity_hash
        ) VALUES (42, 'dd62a264316e1e155eb91035d3b700ff')
        """.trimIndent(),
        "PRAGMA user_version = 8",
    )

private fun assertSetLogWalSchema(
    context: Context,
    dbName: String,
) {
    val migratedDb =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            dbName,
        )
            .addMigrations(*AppDatabase.allMigrations(context))
            .allowMainThreadQueries()
            .build()
    try {
        val columnNames =
            buildList {
                migratedDb.query(SimpleSQLiteQuery("PRAGMA table_info(`set_log_wal`)")).use { cursor ->
                    val nameIndex = cursor.getColumnIndexOrThrow("name")
                    while (cursor.moveToNext()) {
                        add(cursor.getString(nameIndex))
                    }
                }
            }
        assertEquals(
            listOf(
                "id",
                "draftId",
                "setId",
                "field",
                "value",
                "updatedAtEpochMillis",
                "appliedSessionId",
            ),
            columnNames,
        )

        migratedDb.query(SimpleSQLiteQuery("PRAGMA foreign_key_list(`set_log_wal`)")).use { cursor ->
            assertTrue(cursor.moveToFirst())
            val tableIndex = cursor.getColumnIndexOrThrow("table")
            val fromIndex = cursor.getColumnIndexOrThrow("from")
            val toIndex = cursor.getColumnIndexOrThrow("to")
            val onDeleteIndex = cursor.getColumnIndexOrThrow("on_delete")
            assertEquals("sessions", cursor.getString(tableIndex))
            assertEquals("appliedSessionId", cursor.getString(fromIndex))
            assertEquals("id", cursor.getString(toIndex))
            assertEquals("SET NULL", cursor.getString(onDeleteIndex))
        }
    } finally {
        migratedDb.close()
    }
}
