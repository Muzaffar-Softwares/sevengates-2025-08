package com.sevengates.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities =
        [
            DayLog::class,
            Session::class,
            MovementSnack::class,
            StrengthSet::class,
            SharpnessEntry::class,
        ],
    version = 7,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dayLogDao(): DayLogDao

    abstract fun sessionDao(): SessionDao

    abstract fun movementSnackDao(): MovementSnackDao

    abstract fun strengthSetDao(): StrengthSetDao

    abstract fun sharpnessDao(): SharpnessDao

    companion object {
        val ALL_MIGRATIONS =
            arrayOf(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
            )
    }
}
