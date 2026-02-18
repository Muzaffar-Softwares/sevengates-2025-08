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
            EquipmentProfileEntity::class,
            LessonProgressEntity::class,
            HealthSnapshotEntity::class,
            PersonaProfileEntity::class,
            BalanceLogEntity::class,
            CarryLogEntity::class,
            MicrodoseReadinessCheckEntity::class,
            MicrodoseDailyRecommendationEntity::class,
            Zone5SessionLogEntity::class,
        ],
    version = 19,
    exportSchema = true,
)
@TypeConverters(
    DateConverters::class,
    EnumConverters::class,
    ListConverters::class,
)
@Suppress("TooManyFunctions")
abstract class AppDatabase : RoomDatabase() {
    abstract fun dayLogDao(): DayLogDao

    abstract fun sessionDao(): SessionDao

    abstract fun movementSnackDao(): MovementSnackDao

    abstract fun strengthSetDao(): StrengthSetDao

    abstract fun sharpnessDao(): SharpnessDao

    abstract fun analyticsEventDao(): AnalyticsEventDao

    abstract fun setLogWalDao(): SetLogWalDao

    abstract fun equipmentProfileDao(): EquipmentProfileDao

    abstract fun lessonProgressDao(): LessonProgressDao

    abstract fun healthSnapshotDao(): HealthSnapshotDao

    abstract fun personaProfileDao(): PersonaProfileDao

    abstract fun balanceLogDao(): BalanceLogDao

    abstract fun carryLogDao(): CarryLogDao

    abstract fun microdoseReadinessDao(): MicrodoseReadinessDao

    abstract fun microdoseRecommendationDao(): MicrodoseRecommendationDao

    abstract fun zone5SessionLogDao(): Zone5SessionLogDao

    companion object {
        fun allMigrations() =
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
                MIGRATION_10_11,
                MIGRATION_11_12,
                MIGRATION_12_13,
                migration13To14(),
                migration14To15(),
                migration15To16(),
                migration16To17(),
                migration17To18(),
                MIGRATION_18_19,
            )
    }
}
