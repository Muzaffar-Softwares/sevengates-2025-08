package com.sevengates.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "microdose_daily_recommendations")
data class MicrodoseDailyRecommendationEntity(
    @PrimaryKey val dateEpochDay: Long,
    val readinessState: String,
    val sessionType: String,
    val reasonKey: String,
    val reasonText: String,
    val configVersion: String,
    val computedAtEpochMillis: Long,
    val userOverrideSessionType: String? = null,
)
