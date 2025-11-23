package com.sevengates.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.sevengates.domain.Persona
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tests for persona preference storage in DataStore.
 * Requirements: 8.1 - Persona-Aware Copy Infrastructure
 *
 * This test verifies that persona selection can be stored and retrieved from DataStore
 * for quick lookup without database queries.
 */
@RunWith(RobolectricTestRunner::class)
class PersonaPreferencesTest {
    @Test
    fun `persona preference defaults to null`() =
        runTest {
            val context: Context = ApplicationProvider.getApplicationContext()
            val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
            val store: DataStore<Preferences> =
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = {
                        kotlin.io.path
                            .createTempFile(prefix = "prefs-", suffix = ".preferences_pb")
                            .toFile()
                    },
                )
            val repo = PreferencesRepository(context, store)

            try {
                repo.personaFlow.test {
                    val initial = awaitItem()
                    assertNull(initial)
                }
            } finally {
                scope.cancel()
            }
        }

    @Test
    fun `save and retrieve Performance Seeker persona`() =
        runTest {
            val context: Context = ApplicationProvider.getApplicationContext()
            val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
            val store: DataStore<Preferences> =
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = {
                        kotlin.io.path
                            .createTempFile(prefix = "prefs-", suffix = ".preferences_pb")
                            .toFile()
                    },
                )
            val repo = PreferencesRepository(context, store)

            try {
                repo.personaFlow.test {
                    // Initial state is null
                    assertNull(awaitItem())

                    // Save persona
                    repo.savePersona(Persona.PERFORMANCE_SEEKER)

                    // Should emit the saved persona
                    assertEquals(Persona.PERFORMANCE_SEEKER, awaitItem())
                }
            } finally {
                scope.cancel()
            }
        }

    @Test
    fun `save and retrieve Active Older Adult persona`() =
        runTest {
            val context: Context = ApplicationProvider.getApplicationContext()
            val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
            val store: DataStore<Preferences> =
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = {
                        kotlin.io.path
                            .createTempFile(prefix = "prefs-", suffix = ".preferences_pb")
                            .toFile()
                    },
                )
            val repo = PreferencesRepository(context, store)

            try {
                repo.personaFlow.test {
                    assertNull(awaitItem())

                    repo.savePersona(Persona.ACTIVE_OLDER_ADULT)

                    assertEquals(Persona.ACTIVE_OLDER_ADULT, awaitItem())
                }
            } finally {
                scope.cancel()
            }
        }

    @Test
    fun `save and retrieve Longevity Enthusiast persona`() =
        runTest {
            val context: Context = ApplicationProvider.getApplicationContext()
            val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
            val store: DataStore<Preferences> =
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = {
                        kotlin.io.path
                            .createTempFile(prefix = "prefs-", suffix = ".preferences_pb")
                            .toFile()
                    },
                )
            val repo = PreferencesRepository(context, store)

            try {
                repo.personaFlow.test {
                    assertNull(awaitItem())

                    repo.savePersona(Persona.LONGEVITY_ENTHUSIAST)

                    assertEquals(Persona.LONGEVITY_ENTHUSIAST, awaitItem())
                }
            } finally {
                scope.cancel()
            }
        }

    @Test
    fun `update persona preference`() =
        runTest {
            val context: Context = ApplicationProvider.getApplicationContext()
            val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
            val store: DataStore<Preferences> =
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = {
                        kotlin.io.path
                            .createTempFile(prefix = "prefs-", suffix = ".preferences_pb")
                            .toFile()
                    },
                )
            val repo = PreferencesRepository(context, store)

            try {
                repo.personaFlow.test {
                    assertNull(awaitItem())

                    // Save initial persona
                    repo.savePersona(Persona.PERFORMANCE_SEEKER)
                    assertEquals(Persona.PERFORMANCE_SEEKER, awaitItem())

                    // Update to different persona
                    repo.savePersona(Persona.LONGEVITY_ENTHUSIAST)
                    assertEquals(Persona.LONGEVITY_ENTHUSIAST, awaitItem())
                }
            } finally {
                scope.cancel()
            }
        }

    @Test
    fun `persona preference persists across repository instances`() =
        runTest {
            val context: Context = ApplicationProvider.getApplicationContext()
            val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
            val tempFile =
                kotlin.io.path
                    .createTempFile(prefix = "prefs-", suffix = ".preferences_pb")
                    .toFile()
            val store: DataStore<Preferences> =
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = { tempFile },
                )

            try {
                // Save with first repository instance
                val repo1 = PreferencesRepository(context, store)
                repo1.savePersona(Persona.ACTIVE_OLDER_ADULT)

                // Retrieve with second repository instance
                val repo2 = PreferencesRepository(context, store)
                repo2.personaFlow.test {
                    assertEquals(Persona.ACTIVE_OLDER_ADULT, awaitItem())
                }
            } finally {
                scope.cancel()
            }
        }
}
