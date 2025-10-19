package com.sevengates.repository

import com.sevengates.db.LessonProgressDao
import com.sevengates.db.LessonProgressEntity
import com.sevengates.metrics.EventLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock

enum class LessonTrack {
    Foundation,
    Recovery,
    Programming,
}

data class Lesson(
    val id: String,
    val title: String,
    val description: String,
    val track: LessonTrack,
    val durationMinutes: Int,
    val requiredGate: Int?,
) {
    val isRequired: Boolean = requiredGate != null
}

data class LessonWithProgress(
    val lesson: Lesson,
    val completed: Boolean,
    val completedAtEpochMillis: Long?,
)

class LessonRepository(
    private val dao: LessonProgressDao,
    private val clock: Clock = Clock.systemUTC(),
    private val eventLogger: EventLogger? = null,
) {
    fun observeLessons(): Flow<List<LessonWithProgress>> =
        dao.observeAll().map { progress ->
            val progressMap = progress.associateBy { it.lessonId }
            LESSONS.map { lesson ->
                val match = progressMap[lesson.id]
                LessonWithProgress(
                    lesson = lesson,
                    completed = match?.completed == true,
                    completedAtEpochMillis = match?.completedAtEpochMillis,
                )
            }
        }

    suspend fun markComplete(lessonId: String) {
        val lesson = LESSONS.firstOrNull { it.id == lessonId } ?: return
        dao.upsert(
            LessonProgressEntity(
                lessonId = lesson.id,
                completed = true,
                completedAtEpochMillis = clock.instant().toEpochMilli(),
            ),
        )
        eventLogger?.logLessonCompleted(lesson.id)
    }

    suspend fun reset(lessonId: String) {
        dao.delete(lessonId)
    }

    fun tracks(): List<LessonTrack> = LessonTrack.values().toList()

    fun lessonsForTrack(track: LessonTrack): List<Lesson> = LESSONS.filter { it.track == track }

    companion object {
        private val LESSONS =
            listOf(
                Lesson(
                    id = "foundation-baseline",
                    title = "Your baseline & readiness loop",
                    description = "How readiness signals shape each session.",
                    track = LessonTrack.Foundation,
                    durationMinutes = 3,
                    requiredGate = 1,
                ),
                Lesson(
                    id = "foundation-load",
                    title = "How we progress load & volume",
                    description = "Understand double progression + deload cadence.",
                    track = LessonTrack.Foundation,
                    durationMinutes = 3,
                    requiredGate = 1,
                ),
                Lesson(
                    id = "foundation-safety",
                    title = "Safety flags & swaps",
                    description = "Why plyos and sprints rotate when flags trigger.",
                    track = LessonTrack.Foundation,
                    durationMinutes = 2,
                    requiredGate = 2,
                ),
                Lesson(
                    id = "recovery-snacks",
                    title = "Movement snacks & recovery",
                    description = "Use snacks to maintain streaks and tissue health.",
                    track = LessonTrack.Recovery,
                    durationMinutes = 2,
                    requiredGate = 1,
                ),
                Lesson(
                    id = "recovery-sleep",
                    title = "Sleep and protein anchors",
                    description = "Daily log habits and readiness adjustments.",
                    track = LessonTrack.Recovery,
                    durationMinutes = 2,
                    requiredGate = null,
                ),
                Lesson(
                    id = "programming-plyo",
                    title = "Plyo + sprint exposure caps",
                    description = "Protect tendons with staged plyo ramps.",
                    track = LessonTrack.Programming,
                    durationMinutes = 3,
                    requiredGate = 2,
                ),
                Lesson(
                    id = "programming-strength",
                    title = "Session structure & RIR targets",
                    description = "Top sets vs back-off work and RIR cues.",
                    track = LessonTrack.Programming,
                    durationMinutes = 4,
                    requiredGate = 3,
                ),
            )
    }
}
