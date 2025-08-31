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
