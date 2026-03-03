@file:Suppress("TooManyFunctions") // Migration file with one function per schema version

package com.sevengates.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SimpleSQLiteQuery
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
            val hasMovementSnacks = database.hasTable("movement_snacks")
            val hasMissedColumn =
                hasMovementSnacks && database.tableColumns("movement_snacks").contains("missedAtEpochMillis")
            if (hasMovementSnacks && !hasMissedColumn) {
                database.execSQL(
                    """
                    ALTER TABLE movement_snacks ADD COLUMN missedAtEpochMillis INTEGER
                    """.trimIndent(),
                )
            }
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
            database.ensureSetLogWalTable()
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

val MIGRATION_9_10 =
    object : Migration(9, 10) {
        override fun migrate(database: SupportSQLiteDatabase) {
            if (!database.hasTable("set_log_wal")) {
                database.ensureSetLogWalTable()
                return
            }
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS set_log_wal_new (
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
                INSERT INTO set_log_wal_new (
                    id,
                    draftId,
                    setId,
                    field,
                    value,
                    updatedAtEpochMillis,
                    appliedSessionId
                )
                SELECT
                    id,
                    draftId,
                    setId,
                    field,
                    value,
                    updatedAtEpochMillis,
                    appliedSessionId
                FROM set_log_wal
                """.trimIndent(),
            )
            database.execSQL("DROP TABLE IF EXISTS set_log_wal")
            database.execSQL("ALTER TABLE set_log_wal_new RENAME TO set_log_wal")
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

val MIGRATION_10_11 =
    object : Migration(10, 11) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS equipment_profiles (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    location TEXT,
                    items TEXT NOT NULL,
                    dumbbellMaxKg REAL,
                    platesKg TEXT NOT NULL,
                    createdAtEpochMillis INTEGER NOT NULL,
                    updatedAtEpochMillis INTEGER NOT NULL
                )
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_equipment_profiles_location
                ON equipment_profiles(location)
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS lesson_progress (
                    lessonId TEXT NOT NULL,
                    completed INTEGER NOT NULL DEFAULT 0,
                    completedAtEpochMillis INTEGER,
                    PRIMARY KEY(lessonId)
                )
                """.trimIndent(),
            )
        }
    }

val MIGRATION_11_12 =
    object : Migration(11, 12) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS health_snapshots (
                    dateEpochDay INTEGER PRIMARY KEY NOT NULL,
                    steps INTEGER,
                    sleepMinutes INTEGER,
                    restingHeartRateBpm INTEGER,
                    syncedAtEpochMillis INTEGER NOT NULL
                )
                """.trimIndent(),
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS index_health_snapshots_dateEpochDay ON health_snapshots(dateEpochDay)",
            )
        }
    }

val MIGRATION_12_13 =
    object : Migration(12, 13) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                ALTER TABLE movement_snacks ADD COLUMN dismissedAtEpochMillis INTEGER
                """.trimIndent(),
            )
        }
    }

fun migration13To14(): Migration =
    object : Migration(13, 14) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.createPersonaProfilesTable()
        }
    }

fun migration14To15(): Migration =
    object : Migration(14, 15) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.createBalanceLogTable()
        }
    }

fun migration15To16(): Migration =
    object : Migration(15, 16) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.migrateBalanceLogToUniqueEpochDay()
        }
    }

fun migration16To17(): Migration =
    object : Migration(16, 17) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.createCarryLogTable()
        }
    }

fun migration17To18(): Migration =
    object : Migration(17, 18) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.removePerceivedExertionFromSessions()
        }
    }

val MIGRATION_18_19 =
    object : Migration(18, 19) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS microdose_readiness_checks (
                    dateEpochDay INTEGER PRIMARY KEY NOT NULL,
                    painLevel TEXT NOT NULL,
                    painRegion TEXT,
                    energy TEXT NOT NULL,
                    createdAtEpochMillis INTEGER NOT NULL,
                    updatedAtEpochMillis INTEGER NOT NULL
                )
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS microdose_daily_recommendations (
                    dateEpochDay INTEGER PRIMARY KEY NOT NULL,
                    readinessState TEXT NOT NULL,
                    sessionType TEXT NOT NULL,
                    reasonKey TEXT NOT NULL,
                    reasonText TEXT NOT NULL,
                    configVersion TEXT NOT NULL,
                    computedAtEpochMillis INTEGER NOT NULL,
                    userOverrideSessionType TEXT
                )
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS zone5_session_logs (
                    sessionId INTEGER PRIMARY KEY NOT NULL,
                    templateId TEXT NOT NULL,
                    modality TEXT NOT NULL,
                    effortBucket TEXT,
                    painLevel TEXT NOT NULL,
                    painRegion TEXT,
                    createdAtEpochMillis INTEGER NOT NULL,
                    updatedAtEpochMillis INTEGER NOT NULL,
                    FOREIGN KEY(sessionId) REFERENCES sessions(id) ON DELETE CASCADE
                )
                """.trimIndent(),
            )
        }
    }

private fun SupportSQLiteDatabase.removePerceivedExertionFromSessions() {
    // SQLite doesn't support DROP COLUMN directly, so we recreate the table
    execSQL(
        """
        CREATE TABLE IF NOT EXISTS sessions_new (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            date INTEGER NOT NULL,
            type TEXT NOT NULL,
            durationMinutes INTEGER NOT NULL
        )
        """.trimIndent(),
    )
    execSQL(
        """
        INSERT INTO sessions_new (id, date, type, durationMinutes)
        SELECT id, date, type, durationMinutes
        FROM sessions
        """.trimIndent(),
    )
    execSQL("DROP TABLE IF EXISTS sessions")
    execSQL("ALTER TABLE sessions_new RENAME TO sessions")
}

private fun SupportSQLiteDatabase.createCarryLogTable() {
    execSQL(
        """
        CREATE TABLE IF NOT EXISTS carry_log (
            epoch_day INTEGER PRIMARY KEY NOT NULL,
            weight_lbs INTEGER NOT NULL
        )
        """.trimIndent(),
    )
}

private fun SupportSQLiteDatabase.migrateBalanceLogToUniqueEpochDay() {
    // Step 1: Create new table (without index yet)
    execSQL(
        """
        CREATE TABLE IF NOT EXISTS balance_log_new (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            epoch_day INTEGER NOT NULL,
            left_seconds INTEGER NOT NULL,
            right_seconds INTEGER NOT NULL
        )
        """.trimIndent(),
    )

    // Step 2: Copy data, keeping only the highest id per epoch_day
    execSQL(
        """
        INSERT INTO balance_log_new (id, epoch_day, left_seconds, right_seconds)
        SELECT id, epoch_day, left_seconds, right_seconds
        FROM balance_log
        WHERE id IN (
            SELECT MAX(id) FROM balance_log GROUP BY epoch_day
        )
        """.trimIndent(),
    )

    // Step 3: Drop old table and rename new table
    execSQL("DROP TABLE IF EXISTS balance_log")
    execSQL("ALTER TABLE balance_log_new RENAME TO balance_log")

    // Step 4: Create unique index on the renamed table
    execSQL(
        "CREATE UNIQUE INDEX IF NOT EXISTS index_balance_log_epoch_day ON balance_log(epoch_day)",
    )
}

private fun SupportSQLiteDatabase.createBalanceLogTable() {
    execSQL(
        """
        CREATE TABLE IF NOT EXISTS balance_log (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            epoch_day INTEGER NOT NULL,
            left_seconds INTEGER NOT NULL,
            right_seconds INTEGER NOT NULL
        )
        """.trimIndent(),
    )
    execSQL(
        "CREATE INDEX IF NOT EXISTS index_balance_log_epoch_day ON balance_log(epoch_day)",
    )
}

private fun SupportSQLiteDatabase.createPersonaProfilesTable() {
    execSQL(
        """
        CREATE TABLE IF NOT EXISTS persona_profiles (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            persona TEXT NOT NULL,
            selectedAtEpochMillis INTEGER NOT NULL,
            onboardingTone TEXT NOT NULL,
            sessionTone TEXT NOT NULL,
            safetyTone TEXT NOT NULL,
            reinforcementTone TEXT NOT NULL,
            quickLookEnabled INTEGER NOT NULL,
            experimentModeAvailable INTEGER NOT NULL,
            safetyBiasLevel TEXT NOT NULL,
            touchTargetSizeDp INTEGER NOT NULL
        )
        """.trimIndent(),
    )
}

private fun SupportSQLiteDatabase.ensureSetLogWalTable() {
    val tableName = "set_log_wal"
    if (hasTable(tableName)) {
        val existingColumns = tableColumns(tableName)
        if (existingColumns.isNotEmpty() && existingColumns != EXPECTED_SET_LOG_WAL_COLUMNS) {
            // Legacy dev builds shipped a stub table; rebuild to match the current schema.
            execSQL("DROP TABLE IF EXISTS $tableName")
        }
    }
    execSQL(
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
}

private fun SupportSQLiteDatabase.hasTable(tableName: String): Boolean =
    query(
        SimpleSQLiteQuery(
            """
            SELECT name
            FROM sqlite_master
            WHERE type = 'table' AND name = ?
            """.trimIndent(),
            arrayOf(tableName),
        ),
    ).use { cursor -> cursor.moveToFirst() }

private fun SupportSQLiteDatabase.tableColumns(tableName: String): Set<String> =
    query(SimpleSQLiteQuery("PRAGMA table_info(`$tableName`)")).use { cursor ->
        val nameIndex = cursor.getColumnIndexOrThrow("name")
        buildSet {
            while (cursor.moveToNext()) {
                add(cursor.getString(nameIndex))
            }
        }
    }

private val EXPECTED_SET_LOG_WAL_COLUMNS =
    setOf(
        "id",
        "draftId",
        "setId",
        "field",
        "value",
        "updatedAtEpochMillis",
        "appliedSessionId",
    )
