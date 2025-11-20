package com.sevengates.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MovementSnackConfigPreferencesTest {
    @Test
    fun `defaults are provided and updates persist`() =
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
                repo.movementSnackConfigFlow.test {
                    val defaults = awaitItem()
                    assertEquals(true, defaults.enabled)
                    assertEquals(0b1111111, defaults.activeDaysBitmask)
                    assertEquals(9, defaults.startHour)
                    assertEquals(18, defaults.endHour)

                    val updated =
                        MovementSnackConfig(
                            enabled = false,
                            activeDaysBitmask = 0b0111110,
                            startHour = 7,
                            endHour = 20,
                        )
                    repo.updateMovementSnackConfig(updated)

                    assertEquals(updated, awaitItem())
                }
            } finally {
                scope.cancel()
            }
        }
}
