package com.sevengates.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sevengates.data.PreferencesRepository
import com.sevengates.domain.Persona
import com.sevengates.ui.EquipmentOption
import com.sevengates.ui.UserProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Tests for migrating existing user data to PersonaProfile.
 * Requirements: 8.1 - Persona-Aware Copy Infrastructure
 *
 * This test verifies that existing user profiles can be migrated to include
 * persona classification based on their configuration choices.
 */
@RunWith(RobolectricTestRunner::class)
class PersonaProfileMigrationTest {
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
            clearDataStore(context, "sevengates_prefs")

            val prefsRepo = PreferencesRepository(context)
            prefsRepo.saveProfile(
                UserProfile(
                    sessionMinutes = 50,
                    caution = false,
                    equipment = EquipmentOption.FULL_GYM,
                ),
            )

            val dbName = "persona-migration-test"
            prepareDatabaseAtVersion(context, dbName, 13)

            val migratedDb =
                Room
                    .databaseBuilder(context, AppDatabase::class.java, dbName)
                    .addMigrations(*AppDatabase.allMigrations())
                    .allowMainThreadQueries()
                    .build()

            PersonaProfileSeeder.seedIfMissing(
                preferencesRepository = prefsRepo,
                personaProfileDao = migratedDb.personaProfileDao(),
            )

            val migratedProfile = migratedDb.personaProfileDao().getCurrent().first()

            assertNotNull(migratedProfile)
            assertEquals("PERFORMANCE_SEEKER", migratedProfile?.persona)

            val storedPersona = prefsRepo.personaFlow.first()
            assertEquals(Persona.PERFORMANCE_SEEKER, storedPersona)

            migratedDb.close()
        }

    private fun clearDataStore(
        context: Context,
        name: String,
    ) {
        val dataStoreFile = File(context.filesDir, "datastore/$name.preferences_pb")
        if (dataStoreFile.exists()) {
            dataStoreFile.delete()
        }
    }

    private fun prepareDatabaseAtVersion(
        context: Context,
        dbName: String,
        version: Int,
    ) {
        val schemaJson = loadSchemaJson(version)
        val databaseBundle = JSONObject(schemaJson).getJSONObject("database")
        val dbFile = context.getDatabasePath(dbName)
        if (dbFile.exists()) {
            dbFile.delete()
        }
        dbFile.parentFile?.mkdirs()

        val database = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        database.beginTransaction()

        val entities = databaseBundle.getJSONArray("entities")
        for (index in 0 until entities.length()) {
            val entity = entities.getJSONObject(index)
            val tableName = entity.getString("tableName")
            database.execSQL(
                entity
                    .getString("createSql")
                    .replace(TABLE_NAME_PLACEHOLDER, tableName),
            )
            val indices = entity.optJSONArray("indices")
            if (indices != null) {
                for (i in 0 until indices.length()) {
                    val indexBundle = indices.getJSONObject(i)
                    database.execSQL(
                        indexBundle
                            .getString("createSql")
                            .replace(TABLE_NAME_PLACEHOLDER, tableName),
                    )
                }
            }
        }

        val views = databaseBundle.optJSONArray("views")
        if (views != null) {
            for (viewIndex in 0 until views.length()) {
                val viewBundle = views.getJSONObject(viewIndex)
                database.execSQL(viewBundle.getString("createSql"))
            }
        }

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS room_master_table (
                id INTEGER PRIMARY KEY,
                identity_hash TEXT
            )
            """.trimIndent(),
        )
        database.execSQL(
            "INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES(42, ?)",
            arrayOf(databaseBundle.getString("identityHash")),
        )
        database.version = version
        database.setTransactionSuccessful()
        database.endTransaction()
        database.close()
    }

    private fun loadSchemaJson(version: Int): String {
        val candidates =
            listOf(
                File("src/test/assets/schemas/com.sevengates.db.AppDatabase/$version.json"),
                File("schemas/com.sevengates.db.AppDatabase/$version.json"),
                File("app/schemas/com.sevengates.db.AppDatabase/$version.json"),
            )
        val existingFile = candidates.firstOrNull { it.exists() }
        if (existingFile != null) return existingFile.readText()

        val resourceStream =
            javaClass.classLoader
                ?.getResourceAsStream("schemas/com.sevengates.db.AppDatabase/$version.json")
                ?: javaClass.classLoader
                    ?.getResourceAsStream("com.sevengates.db.AppDatabase/$version.json")

        if (resourceStream != null) {
            return resourceStream.bufferedReader().use { it.readText() }
        }

        error("Schema file for version $version not found")
    }
}

private const val TABLE_NAME_PLACEHOLDER = "\${TABLE_NAME}"
