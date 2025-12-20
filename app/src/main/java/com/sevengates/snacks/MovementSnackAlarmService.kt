package com.sevengates.snacks

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.sevengates.R
import com.sevengates.data.AlarmMode

/**
 * Foreground service that manages alarm sound and vibration for movement snacks.
 * Respects the configured AlarmMode (SOUND_AND_VIBRATE, SOUND_ONLY, VIBRATE_ONLY).
 */
class MovementSnackAlarmService : Service() {
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        when (intent?.action) {
            ACTION_START_ALARM -> {
                val soundUriString = intent.getStringExtra(EXTRA_SOUND_URI)
                val alarmModeString = intent.getStringExtra(EXTRA_ALARM_MODE)
                val alarmMode =
                    AlarmMode
                        .values()
                        .firstOrNull { it.storageValue == alarmModeString }
                        ?: AlarmMode.SOUND_AND_VIBRATE

                startForeground(NOTIFICATION_ID, createNotification())
                startAlarm(soundUriString, alarmMode)
            }
            ACTION_STOP_ALARM -> {
                stopAlarm()
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun startAlarm(
        soundUriString: String?,
        alarmMode: AlarmMode,
    ) {
        // Start sound if needed
        if (alarmMode == AlarmMode.SOUND_AND_VIBRATE || alarmMode == AlarmMode.SOUND_ONLY) {
            startSound(soundUriString)
        }

        // Start vibration if needed
        if (alarmMode == AlarmMode.SOUND_AND_VIBRATE || alarmMode == AlarmMode.VIBRATE_ONLY) {
            startVibration()
        }
    }

    private fun startSound(soundUriString: String?) {
        try {
            val soundUri =
                if (!soundUriString.isNullOrBlank()) {
                    Uri.parse(soundUriString)
                } else {
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                }

            mediaPlayer =
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes
                            .Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    setDataSource(applicationContext, soundUri)
                    isLooping = true
                    prepare()
                    start()
                }
        } catch (e: IllegalArgumentException) {
            android.util.Log.w("MovementSnackAlarm", "Invalid sound URI", e)
        } catch (e: java.io.IOException) {
            android.util.Log.w("MovementSnackAlarm", "Failed to load sound file", e)
        }
    }

    private fun startVibration() {
        try {
            vibrator = getVibratorCompat()
            vibrator?.let {
                val pattern = longArrayOf(0, 1000, 500, 1000, 500) // Vibrate, pause, repeat
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val effect =
                        VibrationEffect.createWaveform(
                            pattern,
                            0,
                        ) // 0 = repeat from start
                    it.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    it.vibrate(pattern, 0)
                }
            }
        } catch (e: SecurityException) {
            android.util.Log.w("MovementSnackAlarm", "Missing vibration permission", e)
        } catch (e: IllegalArgumentException) {
            android.util.Log.w("MovementSnackAlarm", "Invalid vibration pattern", e)
        }
    }

    private fun getVibratorCompat(): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    private fun stopAlarm() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
            mediaPlayer = null
        }

        vibrator?.cancel()
        vibrator = null
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()
    }

    private fun createNotification(): Notification {
        createNotificationChannel()

        return NotificationCompat
            .Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.movement_snack_alarm_title))
            .setContentText(getString(R.string.movement_snack_alarm_text))
            .setSmallIcon(R.drawable.ic_alarm)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.movement_snack_alarm_channel_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = getString(R.string.movement_snack_alarm_channel_description)
                    setSound(null, null) // Sound is handled by MediaPlayer
                    enableVibration(false) // Vibration is handled by Vibrator
                }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "movement_snack_alarm"
        private const val NOTIFICATION_ID = 1001

        private const val ACTION_START_ALARM = "com.sevengates.START_ALARM"
        private const val ACTION_STOP_ALARM = "com.sevengates.STOP_ALARM"
        private const val EXTRA_SOUND_URI = "sound_uri"
        private const val EXTRA_ALARM_MODE = "alarm_mode"

        fun startAlarm(
            context: Context,
            soundUri: String?,
            alarmMode: AlarmMode,
        ) {
            val intent =
                Intent(context, MovementSnackAlarmService::class.java).apply {
                    action = ACTION_START_ALARM
                    putExtra(EXTRA_SOUND_URI, soundUri)
                    putExtra(EXTRA_ALARM_MODE, alarmMode.storageValue)
                }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopAlarm(context: Context) {
            val intent =
                Intent(context, MovementSnackAlarmService::class.java).apply {
                    action = ACTION_STOP_ALARM
                }
            context.startService(intent)
        }
    }
}
