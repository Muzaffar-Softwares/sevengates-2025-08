package com.sevengates.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.sevengates.db.analytics.AnalyticsEventDao
import com.sevengates.db.analytics.AnalyticsEventEntity

@Database(
    entities =
        [
            DayLog::class,
            Session::class,
            MovementSnack::class,
            StrengthSet::class,
            SharpnessEntry::class,
            AnalyticsEventEntity::class,
            SetLogWalEntry::class,
        ],
    version = 10,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dayLogDao(): DayLogDao

    abstract fun sessionDao(): SessionDao

    abstract fun movementSnackDao(): MovementSnackDao

    abstract fun strengthSetDao(): StrengthSetDao

    abstract fun sharpnessDao(): SharpnessDao

    abstract fun analyticsEventDao(): AnalyticsEventDao

    abstract fun setLogWalDao(): SetLogWalDao

    companion object {
        val ALL_MIGRATIONS =
            arrayOf(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
                MIGRATION_7_8,
                MIGRATION_8_9,
                MIGRATION_9_10,
            )
    }
}
