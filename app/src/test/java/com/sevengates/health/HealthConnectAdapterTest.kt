package com.sevengates.health

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.LocalDate

class HealthConnectAdapterTest {
    @Test
    fun `returns fixture RHR for a date`() =
        runBlocking {
            val date = LocalDate.of(2025, 1, 1)
            val stub = StubHealthConnectAdapter(rhrFixtures = mapOf(date to 52))

            val rhr = stub.restingHeartRate(date)

            assertEquals(52, rhr)
        }

    @Test
    fun `returns fixture sleep minutes for a date`() =
        runBlocking {
            val date = LocalDate.of(2025, 1, 2)
            val stub = StubHealthConnectAdapter(sleepFixtures = mapOf(date to 420))

            val sleep = stub.sleepMinutes(date)

            assertEquals(420, sleep)
        }

    @Test
    fun `returns null when fixture missing`() =
        runBlocking {
            val date = LocalDate.of(2025, 1, 3)
            val stub = StubHealthConnectAdapter()

            val rhr = stub.restingHeartRate(date)
            val sleep = stub.sleepMinutes(date)

            assertNull(rhr)
            assertNull(sleep)
        }
}
