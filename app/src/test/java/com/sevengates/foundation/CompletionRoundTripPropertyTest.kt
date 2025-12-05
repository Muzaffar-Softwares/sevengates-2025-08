package com.sevengates.foundation

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.sevengates.data.PreferencesRepository
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Property-based test for Completion Round-Trip.
 *
 * **Feature: foundation-stability, Property 7: Completion Round-Trip**
 * **Validates: Requirements 4.1**
 *
 * *For any* valid epochDay, calling `saveFoundationLastCompleted(epochDay)` then querying
 * the last completed date SHALL return that same epochDay.
 */
@RunWith(RobolectricTestRunner::class)
class CompletionRoundTripPropertyTest {
    @Test
    fun `Property 7 - Completion Round-Trip - save then query returns identical epochDay`() =
        runTest {
            // epochDay represents days since Unix epoch
            // Use reasonable range: 0 (Jan 1, 1970) to ~25000 (year 2038+)
            val epochDayArb = Arb.long(0L..25000L)

            checkAll(100, epochDayArb) { epochDay ->
                val context: Context = ApplicationProvider.getApplicationContext()
                val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
                val store: DataStore<Preferences> =
                    PreferenceDataStoreFactory.create(
                        scope = scope,
                        produceFile = {
                            kotlin.io.path
                                .createTempFile(prefix = "prefs-completion-", suffix = ".preferences_pb")
                                .toFile()
                        },
                    )
                val repo = PreferencesRepository(context, store)

                try {
                    // When saving the completion date
                    repo.saveFoundationLastCompleted(epochDay)

                    // Then querying should return the same epochDay
                    repo.foundationProgressFlow.test {
                        val progress = awaitItem()
                        progress.lastCompletedDate shouldBe epochDay
                    }
                } finally {
                    scope.cancel()
                }
            }
        }
}
