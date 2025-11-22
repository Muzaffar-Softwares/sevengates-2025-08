package com.sevengates.snacks

import com.sevengates.data.MovementSnackConfig
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class MovementSnackSchedulingLogicTest {
    private val zone = ZoneId.of("UTC")

    @Test
    fun `next snack is 30 mins later if within active hours`() {
        val config = MovementSnackConfig(true, 0b1111111, 9, 18)
        val now = ZonedDateTime.of(2023, 1, 1, 10, 0, 0, 0, zone).toInstant()

        val next = MovementSnackSchedulingLogic.computeNextSnackTime(now, config, null, zone)

        val expected = ZonedDateTime.of(2023, 1, 1, 10, 30, 0, 0, zone).toInstant()
        assertEquals(expected, next)
    }

    @Test
    fun `next snack is start of next day if close to end of day`() {
        val config = MovementSnackConfig(true, 0b1111111, 9, 18)
        val now = ZonedDateTime.of(2023, 1, 1, 17, 40, 0, 0, zone).toInstant()

        val next = MovementSnackSchedulingLogic.computeNextSnackTime(now, config, null, zone)

        val expected = ZonedDateTime.of(2023, 1, 2, 9, 0, 0, 0, zone).toInstant()
        assertEquals(expected, next)
    }

    @Test
    fun `next snack is start of day if before start hours`() {
        val config = MovementSnackConfig(true, 0b1111111, 9, 18)
        val now = ZonedDateTime.of(2023, 1, 1, 7, 0, 0, 0, zone).toInstant()

        val next = MovementSnackSchedulingLogic.computeNextSnackTime(now, config, null, zone)

        val expected = ZonedDateTime.of(2023, 1, 1, 9, 0, 0, 0, zone).toInstant()
        assertEquals(expected, next)
    }

    @Test
    fun `next snack skips inactive days`() {
        val config = MovementSnackConfig(true, 21, 9, 18) // Mon, Wed, Fri
        val now = ZonedDateTime.of(2023, 1, 2, 17, 50, 0, 0, zone).toInstant()

        val next = MovementSnackSchedulingLogic.computeNextSnackTime(now, config, null, zone)

        val expected = ZonedDateTime.of(2023, 1, 4, 9, 0, 0, 0, zone).toInstant()
        assertEquals(expected, next)
    }

    @Test
    fun `next snack respects pause until`() {
        val config = MovementSnackConfig(true, 0b1111111, 9, 18)
        val now = ZonedDateTime.of(2023, 1, 1, 10, 0, 0, 0, zone).toInstant()
        val pauseUntil = ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, zone).toInstant().toEpochMilli()

        val next = MovementSnackSchedulingLogic.computeNextSnackTime(now, config, pauseUntil, zone)

        val expected = ZonedDateTime.of(2023, 1, 1, 12, 30, 0, 0, zone).toInstant()
        assertEquals(expected, next)
    }

    @Test
    fun `no active days defers scheduling far into the future`() {
        val config = MovementSnackConfig(true, 0, 9, 18)
        val now = ZonedDateTime.of(2023, 1, 1, 10, 0, 0, 0, zone).toInstant()

        val next = MovementSnackSchedulingLogic.computeNextSnackTime(now, config, null, zone)

        val expected = ZonedDateTime.of(2123, 1, 1, 9, 0, 0, 0, zone).toInstant()
        assertEquals(expected, next)
    }
}
