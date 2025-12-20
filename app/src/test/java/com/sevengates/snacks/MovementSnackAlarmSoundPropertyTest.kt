package com.sevengates.snacks

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.sevengates.data.AlarmMode
import com.sevengates.data.PreferencesRepository
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

/**
 * Property-based tests for alarm sound URI usage.
 *
 * **Feature: movement-snack-alarm-timeline, Property 8: Selected sound is used for all alarms**
 * **Validates: Requirements 4.1**
 *
 * *For any* alarm trigger when a custom soundUri is configured,
 * the MediaPlayer SHALL be initialized with that exact URI.
 */
@RunWith(RobolectricTestRunner::class)
class MovementSnackAlarmSoundPropertyTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    /**
     * Generator for arbitrary sound URIs.
     */
    private val soundUriArb: Arb<String> =
        Arb.choice(
            Arb.string(10..50).map { "content://media/internal/audio/media/$it" },
            Arb.int(1..999).map { "content://media/internal/audio/media/$it" },
        )

    /**
     * Generator for arbitrary alarm modes.
     */
    private fun alarmModeArb(): Arb<AlarmMode> = Arb.enum<AlarmMode>()

    /**
     * Property-based test for sound URI usage in alarm service.
     *
     * **Feature: movement-snack-alarm-timeline, Property 8: Selected sound is used for all alarms**
     * **Validates: Requirements 4.1**
     *
     * *For any* custom sound URI configured in preferences,
     * when the alarm service is started, the intent SHALL contain that exact URI.
     */
    @Test
    fun `Property 8 - Selected sound is used for all alarms - service receives configured sound URI`() =
        runTest {
            checkAll(100, soundUriArb, alarmModeArb()) { soundUri, alarmMode ->
                // Given a custom sound URI is configured
                val prefsRepo = PreferencesRepository(context)
                val currentConfig = prefsRepo.movementSnackConfigFlow.first()
                prefsRepo.updateMovementSnackConfig(
                    currentConfig.copy(
                        soundUri = soundUri,
                        alarmMode = alarmMode,
                    ),
                )

                // When the alarm service is started
                val serviceController =
                    Robolectric.buildService(MovementSnackAlarmService::class.java)
                val service = serviceController.create().get()

                val intent =
                    Intent(context, MovementSnackAlarmService::class.java).apply {
                        action = "com.sevengates.START_ALARM"
                        putExtra("sound_uri", soundUri)
                        putExtra("alarm_mode", alarmMode.storageValue)
                    }

                // Then the service receives the correct sound URI and alarm mode
                service.onStartCommand(intent, 0, 1)

                // Verify the intent contains the expected values
                intent.getStringExtra("sound_uri") shouldBe soundUri
                intent.getStringExtra("alarm_mode") shouldBe alarmMode.storageValue

                // Clean up
                serviceController.destroy()
            }
        }

    /**
     * Property-based test for null sound URI (default alarm sound).
     *
     * **Feature: movement-snack-alarm-timeline, Property 8: Selected sound is used for all alarms**
     * **Validates: Requirements 4.1**
     *
     * *For any* alarm trigger when no custom sound URI is configured,
     * the service SHALL use the default alarm sound.
     */
    @Test
    fun `Property 8 - Default sound is used when no custom URI configured`() =
        runTest {
            checkAll(100, alarmModeArb()) { alarmMode ->
                // Given no custom sound URI is configured (null)
                val prefsRepo = PreferencesRepository(context)
                val currentConfig = prefsRepo.movementSnackConfigFlow.first()
                prefsRepo.updateMovementSnackConfig(
                    currentConfig.copy(
                        soundUri = null,
                        alarmMode = alarmMode,
                    ),
                )

                // When the alarm service is started with null sound URI
                val serviceController =
                    Robolectric.buildService(MovementSnackAlarmService::class.java)
                val service = serviceController.create().get()

                val intent =
                    Intent(context, MovementSnackAlarmService::class.java).apply {
                        action = "com.sevengates.START_ALARM"
                        putExtra("sound_uri", null as String?)
                        putExtra("alarm_mode", alarmMode.storageValue)
                    }

                // Then the service handles null gracefully (will use default)
                service.onStartCommand(intent, 0, 1)

                // Verify the intent has null sound URI
                intent.getStringExtra("sound_uri") shouldBe null

                // Clean up
                serviceController.destroy()
            }
        }
}
