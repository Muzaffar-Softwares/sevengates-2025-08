package com.sevengates.db

import android.content.Context
import androidx.datastore.preferences.core.preferencesDataStoreFile
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.sevengates.data.PreferencesRepository
import com.sevengates.domain.Persona
import com.sevengates.ui.EquipmentOption
import com.sevengates.ui.UserProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests for migrating existing user data to PersonaProfile.
 * Requirements: 8.1 - Persona-Aware Copy Infrastructure
 *
 * This test verifies that existing user profiles can be migrated to include
 * persona classification based on their configuration choices.
 */
@RunWith(RobolectricTestRunner::class)
class PersonaProfileMigrationTest {
    @get:Rule
    val migrationHelper =
        MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            AppDatabase::class.java,
        )

    @Test
    fun `migrate user with caution flag to Active Older Adult`() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()

            // Given an existing user profile with caution flag
            val prefsRepo = PreferencesRepository(context)
            val existingProfile =
                UserProfile(
                    sessionMinutes = 30,
                    caution = true,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            prefsRepo.saveProfile(existingProfile)

            // When migrating to persona system
            val inferredPersona = PersonaMigrationHelper.inferPersonaFromProfile(existingProfile)

            // Then should infer Active Older Adult
            assertEquals(Persona.ACTIVE_OLDER_ADULT, inferredPersona)
        }

    @Test
    fun `migrate user without caution and with equipment to Performance Seeker`() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()

            // Given an existing user profile without caution and with equipment
            val prefsRepo = PreferencesRepository(context)
            val existingProfile =
                UserProfile(
                    sessionMinutes = 45,
                    caution = false,
                    equipment = EquipmentOption.FULL_GYM,
                )
            prefsRepo.saveProfile(existingProfile)

            // When migrating to persona system
            val inferredPersona = PersonaMigrationHelper.inferPersonaFromProfile(existingProfile)

            // Then should infer Performance Seeker
            assertEquals(Persona.PERFORMANCE_SEEKER, inferredPersona)
        }

    @Test
    fun `migrate user with moderate session length to Longevity Enthusiast`() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()

            // Given an existing user profile with moderate settings
            val prefsRepo = PreferencesRepository(context)
            val existingProfile =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.DUMBBELLS,
                )
            prefsRepo.saveProfile(existingProfile)

            // When migrating to persona system
            val inferredPersona = PersonaMigrationHelper.inferPersonaFromProfile(existingProfile)

            // Then should infer Longevity Enthusiast
            assertEquals(Persona.LONGEVITY_ENTHUSIAST, inferredPersona)
        }

    @Test
    fun `migration creates PersonaProfile entity in database`() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val db =
                Room
                    .inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                    .allowMainThreadQueries()
                    .build()

            try {
                // Given an existing user profile
                val prefsRepo = PreferencesRepository(context)
                val existingProfile =
                    UserProfile(
                        sessionMinutes = 30,
                        caution = true,
                        equipment = EquipmentOption.BODYWEIGHT,
                    )
                prefsRepo.saveProfile(existingProfile)

                // When running migration
                val inferredPersona = PersonaMigrationHelper.inferPersonaFromProfile(existingProfile)
                val personaProfile = PersonaMigrationHelper.createPersonaProfile(inferredPersona)

                // Then should create entity in database
                val dao = db.personaProfileDao()
                val entity = PersonaMigrationHelper.toEntity(personaProfile)
                dao.insert(entity)

                // And entity should be retrievable
                val retrieved = dao.getCurrent().first()
                assertNotNull(retrieved)
                assertEquals("ACTIVE_OLDER_ADULT", retrieved?.persona)
                assertEquals(56, retrieved?.touchTargetSizeDp)
                assertEquals("CONSERVATIVE", retrieved?.safetyBiasLevel)
            } finally {
                db.close()
            }
        }

    @Test
    fun `migration updates DataStore with persona preference`() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()

            // Given an existing user profile
            val prefsRepo = PreferencesRepository(context)
            val existingProfile =
                UserProfile(
                    sessionMinutes = 45,
                    caution = false,
                    equipment = EquipmentOption.FULL_GYM,
                )
            prefsRepo.saveProfile(existingProfile)

            // When running migration
            val inferredPersona = PersonaMigrationHelper.inferPersonaFromProfile(existingProfile)
            prefsRepo.savePersona(inferredPersona)

            // Then DataStore should contain the persona
            val storedPersona = prefsRepo.personaFlow.first()
            assertEquals(Persona.PERFORMANCE_SEEKER, storedPersona)
        }

    @Test
    fun `migration preserves existing user profile data`() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()

            // Given an existing user profile
            val prefsRepo = PreferencesRepository(context)
            val existingProfile =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.DUMBBELLS,
                )
            prefsRepo.saveProfile(existingProfile)

            // When running migration
            val inferredPersona = PersonaMigrationHelper.inferPersonaFromProfile(existingProfile)
            prefsRepo.savePersona(inferredPersona)

            // Then existing profile should still be accessible
            val retrievedProfile = prefsRepo.profileFlow.first()
            assertNotNull(retrievedProfile)
            assertEquals(30, retrievedProfile?.sessionMinutes)
            assertEquals(false, retrievedProfile?.caution)
            assertEquals(EquipmentOption.DUMBBELLS, retrievedProfile?.equipment)
        }

    @Test
    fun `migration seeds persona profile from existing onboarding data`() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val dataStoreFile = context.preferencesDataStoreFile("sevengates_prefs")
            if (dataStoreFile.exists()) {
                dataStoreFile.delete()
            }

            val prefsRepo = PreferencesRepository(context)
            prefsRepo.saveProfile(
                UserProfile(
                    sessionMinutes = 50,
                    caution = false,
                    equipment = EquipmentOption.FULL_GYM,
                ),
            )

            migrationHelper.createDatabase("persona-migration-test", 13).apply { close() }

            val migratedDb =
                Room
                    .databaseBuilder(context, AppDatabase::class.java, "persona-migration-test")
                    .addMigrations(*AppDatabase.allMigrations(context))
                    .allowMainThreadQueries()
                    .build()

            val migratedProfile = migratedDb.personaProfileDao().getCurrent().first()

            assertNotNull(migratedProfile)
            assertEquals("PERFORMANCE_SEEKER", migratedProfile?.persona)

            val storedPersona = prefsRepo.personaFlow.first()
            assertEquals(Persona.PERFORMANCE_SEEKER, storedPersona)

            migratedDb.close()
        }
}
