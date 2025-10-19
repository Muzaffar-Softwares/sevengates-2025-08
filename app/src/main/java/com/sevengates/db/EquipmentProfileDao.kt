package com.sevengates.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentProfileDao {
    @Query(
        """
        SELECT * FROM equipment_profiles
        ORDER BY updatedAtEpochMillis DESC
        """,
    )
    fun observeAll(): Flow<List<EquipmentProfileEntity>>

    @Query(
        """
        SELECT * FROM equipment_profiles
        WHERE (:location IS NULL AND location IS NULL) OR location = :location
        ORDER BY updatedAtEpochMillis DESC
        """,
    )
    fun observeByLocation(location: String?): Flow<List<EquipmentProfileEntity>>

    @Query("SELECT * FROM equipment_profiles WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): EquipmentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: EquipmentProfileEntity): Long

    @Delete
    suspend fun delete(profile: EquipmentProfileEntity)
}
