package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MicrodoseRecommendationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsert(entity: MicrodoseDailyRecommendationEntity)

    @Query("SELECT * FROM microdose_daily_recommendations WHERE dateEpochDay = :dateEpochDay LIMIT 1")
    fun getByDate(dateEpochDay: Long): MicrodoseDailyRecommendationEntity?
}
