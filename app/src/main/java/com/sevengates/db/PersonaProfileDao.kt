package com.sevengates.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO for persona profile persistence.
 * Requirements: 8.1 - Persona-Aware Copy Infrastructure
 */
@Dao
interface PersonaProfileDao {
    @Insert
    suspend fun insert(entity: PersonaProfileEntity): Long

    @Update
    suspend fun update(entity: PersonaProfileEntity)

    @Delete
    suspend fun delete(entity: PersonaProfileEntity)

    @Query("SELECT * FROM persona_profiles WHERE id = :id")
    fun getById(id: Long): Flow<PersonaProfileEntity?>

    @Query("SELECT * FROM persona_profiles ORDER BY selectedAtEpochMillis DESC LIMIT 1")
    fun getCurrent(): Flow<PersonaProfileEntity?>
}
