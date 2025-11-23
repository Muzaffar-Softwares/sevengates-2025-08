package com.sevengates.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests for PersonaProfile Room entity persistence.
 * Requirements: 8.1 - Persona-Aware Copy Infrastructure
 *
 * This test verifies that PersonaProfile can be stored and retrieved from Room database.
 */
@RunWith(RobolectricTestRunner::class)
class PersonaProfileDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: PersonaProfileDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room
                .inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = db.personaProfileDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `insert and retrieve PersonaProfile entity`() =
        runTest {
            // Given a PersonaProfile entity
            val selectedAt = 1_700_000_000_000L
            val entity =
                PersonaProfileEntity(
                    persona = "PERFORMANCE_SEEKER",
                    selectedAtEpochMillis = selectedAt,
                    onboardingTone = "credibility-focused",
                    sessionTone = "data-driven",
                    safetyTone = "evidence-based",
                    reinforcementTone = "achievement-oriented",
                    quickLookEnabled = true,
                    experimentModeAvailable = true,
                    safetyBiasLevel = "BALANCED",
                    touchTargetSizeDp = 48,
                )

            // When inserting the entity
            val id = dao.insert(entity)

            // Then it should be retrievable
            val retrieved = dao.getById(id).first()
            assertNotNull(retrieved)
            assertEquals("PERFORMANCE_SEEKER", retrieved?.persona)
            assertEquals(selectedAt, retrieved?.selectedAtEpochMillis)
            assertEquals("credibility-focused", retrieved?.onboardingTone)
            assertEquals("data-driven", retrieved?.sessionTone)
            assertEquals("evidence-based", retrieved?.safetyTone)
            assertEquals("achievement-oriented", retrieved?.reinforcementTone)
            assertEquals(true, retrieved?.quickLookEnabled)
            assertEquals(true, retrieved?.experimentModeAvailable)
            assertEquals("BALANCED", retrieved?.safetyBiasLevel)
            assertEquals(48, retrieved?.touchTargetSizeDp)
        }

    @Test
    fun `retrieve current persona profile`() =
        runTest {
            // Given no persona profile exists
            val initial = dao.getCurrent().first()
            assertNull(initial)

            // When inserting a persona profile
            val entity =
                PersonaProfileEntity(
                    persona = "ACTIVE_OLDER_ADULT",
                    selectedAtEpochMillis = 1_700_000_000_000L,
                    onboardingTone = "reassurance-first",
                    sessionTone = "supportive",
                    safetyTone = "empathetic-reassurance",
                    reinforcementTone = "encouraging",
                    quickLookEnabled = true,
                    experimentModeAvailable = false,
                    safetyBiasLevel = "CONSERVATIVE",
                    touchTargetSizeDp = 56,
                )
            dao.insert(entity)

            // Then it should be retrievable as current
            val current = dao.getCurrent().first()
            assertNotNull(current)
            assertEquals("ACTIVE_OLDER_ADULT", current?.persona)
            assertEquals(56, current?.touchTargetSizeDp)
        }

    @Test
    fun `update persona profile`() =
        runTest {
            // Given an existing persona profile
            val entity =
                PersonaProfileEntity(
                    persona = "LONGEVITY_ENTHUSIAST",
                    selectedAtEpochMillis = 1_700_000_000_000L,
                    onboardingTone = "insight-driven",
                    sessionTone = "data-informed",
                    safetyTone = "evidence-based",
                    reinforcementTone = "insight-focused",
                    quickLookEnabled = true,
                    experimentModeAvailable = true,
                    safetyBiasLevel = "BALANCED",
                    touchTargetSizeDp = 48,
                )
            val id = dao.insert(entity)

            // When updating the entity
            val updated =
                entity.copy(
                    id = id,
                    experimentModeAvailable = false,
                    touchTargetSizeDp = 56,
                )
            dao.update(updated)

            // Then the changes should be persisted
            val retrieved = dao.getById(id).first()
            assertEquals(false, retrieved?.experimentModeAvailable)
            assertEquals(56, retrieved?.touchTargetSizeDp)
        }

    @Test
    fun `delete persona profile`() =
        runTest {
            // Given an existing persona profile
            val entity =
                PersonaProfileEntity(
                    persona = "PERFORMANCE_SEEKER",
                    selectedAtEpochMillis = 1_700_000_000_000L,
                    onboardingTone = "credibility-focused",
                    sessionTone = "data-driven",
                    safetyTone = "evidence-based",
                    reinforcementTone = "achievement-oriented",
                    quickLookEnabled = true,
                    experimentModeAvailable = true,
                    safetyBiasLevel = "BALANCED",
                    touchTargetSizeDp = 48,
                )
            val id = dao.insert(entity)

            // When deleting the entity
            dao.delete(entity.copy(id = id))

            // Then it should no longer be retrievable
            val retrieved = dao.getById(id).first()
            assertNull(retrieved)
        }

    @Test
    fun `observe persona profile changes`() =
        runTest {
            // Given a persona profile
            val entity =
                PersonaProfileEntity(
                    persona = "PERFORMANCE_SEEKER",
                    selectedAtEpochMillis = 1_700_000_000_000L,
                    onboardingTone = "credibility-focused",
                    sessionTone = "data-driven",
                    safetyTone = "evidence-based",
                    reinforcementTone = "achievement-oriented",
                    quickLookEnabled = true,
                    experimentModeAvailable = true,
                    safetyBiasLevel = "BALANCED",
                    touchTargetSizeDp = 48,
                )

            // When observing and inserting
            val id = dao.insert(entity)

            // Then the flow should emit the new value
            val observed = dao.getCurrent().first()
            assertNotNull(observed)
            assertEquals(id, observed?.id)
        }
}
