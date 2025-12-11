package com.sevengates.domain

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.sevengates.data.PreferencesRepository
import com.sevengates.data.UnitSystem
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.enum
import io.kotest.property.checkAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Property-based tests for unit preference persistence.
 *
 * **Feature: onboarding-weight-input**
 */
@RunWith(RobolectricTestRunner::class)
class UnitPreferencePersistencePropertyTest {
    private val testDataStoreFiles = mutableListOf<File>()

    @After
    fun cleanup() {
        testDataStoreFiles.forEach { it.delete() }
        testDataStoreFiles.clear()
    }

    /**
     * Property-based test for Unit Preference Persistence Round-Trip.
     *
     * **Feature: onboarding-weight-input, Property 4: Unit Preference Persistence Round-Trip**
     * **Validates: Requirements 4.1**
     *
     * For any UnitSystem value (METRIC or IMPERIAL), storing the preference and then
     * reading it back SHALL return the same UnitSystem value.
     */
    @Test
    fun `Property 4 - Unit Preference Persistence - storing and reading returns same value`() =
        runTest {
            val unitSystemArb: Arb<UnitSystem> = Arb.enum<UnitSystem>()

            checkAll(100, unitSystemArb) { unitSystem ->
                // Given a fresh PreferencesRepository with unique DataStore
                val context: Context = ApplicationProvider.getApplicationContext()
                val testFile = File(context.filesDir, "test_prefs_${System.nanoTime()}.preferences_pb")
                testDataStoreFiles.add(testFile)

                val dataStore =
                    PreferenceDataStoreFactory.create(
                        produceFile = { testFile },
                    )
                val repository = PreferencesRepository(context, dataStore)

                // When storing a unit system preference
                repository.updateUnitSystem(unitSystem)

                // Then reading it back should return the same value
                val settings = repository.settingsFlow.first()
                settings.unitSystem shouldBe unitSystem
            }
        }
}
