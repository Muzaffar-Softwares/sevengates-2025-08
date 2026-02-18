package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(session: Session): Long

    @Query("SELECT * FROM sessions WHERE id = :id LIMIT 1")
    fun getById(id: Long): Session?

    @Query("SELECT * FROM sessions WHERE date >= :sinceEpochDay ORDER BY date DESC")
    fun findSince(sinceEpochDay: Long): List<Session>

    @Query("SELECT COUNT(*) FROM sessions WHERE type = :type")
    fun countByType(type: SessionType): Int

    @Query("SELECT date FROM sessions WHERE type = :type ORDER BY date DESC LIMIT 1")
    fun latestDateByType(type: SessionType): java.time.LocalDate?

    @Query("SELECT date FROM sessions WHERE type = :type ORDER BY date DESC LIMIT 1")
    fun latestSessionDateEpochDayByType(type: SessionType): Long?
}
