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
}
