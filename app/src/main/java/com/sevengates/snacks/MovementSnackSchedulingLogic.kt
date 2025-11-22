package com.sevengates.snacks

import com.sevengates.data.MovementSnackConfig
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

object MovementSnackSchedulingLogic {
    private const val NO_ACTIVE_DAYS_OFFSET_YEARS = 100L

    fun computeNextSnackTime(
        now: Instant,
        config: MovementSnackConfig,
        pauseUntilEpochMillis: Long?,
        zone: ZoneId,
    ): Instant {
        val effectiveNow =
            pauseUntilEpochMillis?.let { Instant.ofEpochMilli(it) }?.takeIf { it.isAfter(now) }
                ?: now
        val nowZdt = effectiveNow.atZone(zone)
        val startHour = config.startHour
        val endHour = config.endHour

        fun disabledUntil(fromDate: LocalDate): ZonedDateTime =
            fromDate.plusYears(NO_ACTIVE_DAYS_OFFSET_YEARS).atTime(startHour, 0).atZone(zone)

        fun isActiveDay(dowIndex: Int): Boolean {
            // Mon..Sun mapped to bits 0..6
            return (config.activeDaysBitmask and (1 shl dowIndex)) != 0
        }

        fun nextActiveDayStart(fromDate: LocalDate): ZonedDateTime {
            var d = fromDate
            repeat(8) {
                val dowIndex = d.dayOfWeek.value - 1 // MON=1..SUN=7 -> 0..6
                if (isActiveDay(dowIndex)) {
                    return d.atTime(startHour, 0).atZone(zone)
                }
                d = d.plusDays(1)
            }
            // No active days configured: push scheduling far into the future to effectively disable snacks.
            return disabledUntil(fromDate)
        }

        if (config.activeDaysBitmask == 0) {
            return disabledUntil(nowZdt.toLocalDate()).toInstant()
        }

        val todayDowIndex = nowZdt.dayOfWeek.value - 1
        val minutesOfDay = nowZdt.hour * 60 + nowZdt.minute
        val startMinutes = startHour * 60
        val endMinutes = endHour * 60 // end exclusive

        val result: ZonedDateTime =
            when {
                // If today inactive -> next active day start
                !isActiveDay(todayDowIndex) -> nextActiveDayStart(nowZdt.toLocalDate())
                // If before start -> today at start
                minutesOfDay < startMinutes -> nowZdt.toLocalDate().atTime(startHour, 0).atZone(zone)
                // If after or at end -> next active day start
                minutesOfDay >= endMinutes -> nextActiveDayStart(nowZdt.toLocalDate().plusDays(1))
                else -> {
                    // Within window: try now + 30m; if it crosses the end, go to next active day start
                    val candidate = nowZdt.plusMinutes(30)
                    val candidateMinutes = candidate.hour * 60 + candidate.minute
                    if (candidateMinutes < endMinutes) {
                        candidate
                    } else {
                        nextActiveDayStart(nowZdt.toLocalDate().plusDays(1))
                    }
                }
            }
        return result.toInstant()
    }
}
