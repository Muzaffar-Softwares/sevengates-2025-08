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
            val builder =
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sevengates.db",
                )

            // Apply migrations without using spread operator to avoid detekt warning
            for (migration in AppDatabase.allMigrations()) {
                builder.addMigrations(migration)
            }

            val created =
                builder
                    .allowMainThreadQueries()
                    .build()
            PersonaProfileSeeder.launchIfNeeded(context.applicationContext, created)
            instance = created
            created
        }
    }
}
