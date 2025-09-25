package com.sevengates.db.analytics

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface AnalyticsEventDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(event: AnalyticsEventEntity): Long

    @Query("SELECT * FROM analytics_events ORDER BY id")
    fun getAllOrderedById(): List<AnalyticsEventEntity>
}
