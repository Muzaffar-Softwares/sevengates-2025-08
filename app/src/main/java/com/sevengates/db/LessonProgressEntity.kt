package com.sevengates.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey
    val lessonId: String,
    val completed: Boolean,
    val completedAtEpochMillis: Long? = null,
)
