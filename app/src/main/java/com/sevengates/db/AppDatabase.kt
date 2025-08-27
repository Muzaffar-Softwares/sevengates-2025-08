package com.sevengates.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [DayLog::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dayLogDao(): DayLogDao
}
