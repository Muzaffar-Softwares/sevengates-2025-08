package com.sevengates.db

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var instance: AppDatabase? = null

    fun get(context: Context): AppDatabase {
        val existing = instance
        if (existing != null) return existing
        return synchronized(this) {
            val again = instance
            if (again != null) return@synchronized again
            val created =
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sevengates.db",
                )
                    .addMigrations(*AppDatabase.ALL_MIGRATIONS)
                    .allowMainThreadQueries()
                    .build()
            instance = created
            created
        }
    }
}
