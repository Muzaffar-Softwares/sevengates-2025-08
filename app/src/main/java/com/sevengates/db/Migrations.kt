package com.sevengates.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 =
    object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // No-op placeholder. Schema unchanged; bump for future changes.
        }
    }

val MIGRATION_2_3 =
    object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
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
    }

val MIGRATION_3_4 =
    object : Migration(3, 4) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                ALTER TABLE movement_snacks ADD COLUMN missedAtEpochMillis INTEGER
                """.trimIndent(),
            )
        }
    }

val MIGRATION_4_5 =
    object : Migration(4, 5) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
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
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS index_strength_sets_sessionId ON strength_sets(sessionId)",
            )
        }
    }

val MIGRATION_5_6 =
    object : Migration(5, 6) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS sharpness (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    dateEpochDay INTEGER NOT NULL,
                    balanceSeconds INTEGER,
                    reactionMs INTEGER
                )
                """.trimIndent(),
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS index_sharpness_date ON sharpness(dateEpochDay)",
            )
        }
    }

val MIGRATION_6_7 =
    object : Migration(6, 7) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Add nutrition and sleep columns to day_logs
            database.execSQL("ALTER TABLE day_logs ADD COLUMN proteinMet INTEGER NOT NULL DEFAULT 0")
            database.execSQL("ALTER TABLE day_logs ADD COLUMN creatineTaken INTEGER NOT NULL DEFAULT 0")
            database.execSQL("ALTER TABLE day_logs ADD COLUMN sleepHours REAL")
        }
    }

val MIGRATION_7_8 =
    object : Migration(7, 8) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS analytics_events (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    timestamp INTEGER NOT NULL,
                    type TEXT NOT NULL,
                    propertiesJson TEXT
                )
                """.trimIndent(),
            )
        }
    }

val MIGRATION_8_9 =
    object : Migration(8, 9) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("ALTER TABLE strength_sets ADD COLUMN rir INTEGER")
            database.execSQL("ALTER TABLE strength_sets ADD COLUMN unilateralSide TEXT")
            database.execSQL("ALTER TABLE strength_sets ADD COLUMN seconds INTEGER")
            database.execSQL("ALTER TABLE strength_sets ADD COLUMN advice TEXT")
            database.execSQL("ALTER TABLE strength_sets ADD COLUMN updatedAtEpochMillis INTEGER NOT NULL DEFAULT 0")
            database.execSQL("ALTER TABLE strength_sets ADD COLUMN historyJson TEXT")
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS set_log_wal (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    draftId TEXT NOT NULL,
                    setId TEXT NOT NULL,
                    field TEXT NOT NULL,
                    value TEXT NOT NULL,
                    updatedAtEpochMillis INTEGER NOT NULL,
                    appliedSessionId INTEGER,
                    FOREIGN KEY(appliedSessionId) REFERENCES sessions(id) ON DELETE SET NULL
                )
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_set_log_wal_draftId_setId_field
                ON set_log_wal(draftId, setId, field)
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_set_log_wal_appliedSessionId
                ON set_log_wal(appliedSessionId)
                """.trimIndent(),
            )
        }
    }
