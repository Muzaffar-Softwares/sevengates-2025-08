package com.sevengates.health

import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant

class BleHeartRateProviderTest {
    @Test
    fun `stream emits samples in order`() =
        runBlocking {
            val fake = FakeBleHeartRateProvider()
            val received = mutableListOf<HeartRateSample>()

            val job =
                launch {
                    fake.stream().take(3).toList(received)
                }

            val now = Instant.parse("2025-01-01T00:00:00Z")
            fake.emit(60, now)
            fake.emit(63, now.plusSeconds(1))
            fake.emit(66, now.plusSeconds(2))
            job.join()

            assertEquals(listOf(60, 63, 66), received.map { it.bpm })
        }

    @Test
    fun `moving average computes expected sequence`() =
        runBlocking {
            val fake = FakeBleHeartRateProvider()
            val now = Instant.parse("2025-01-01T00:00:00Z")

            val avgs = mutableListOf<Double>()
            val job =
                launch {
                    fake
                        .stream()
                        .movingAverage(windowSize = 3)
                        .take(4)
                        .toList(avgs)
                }

            listOf(60, 63, 66, 69).forEachIndexed { i, v ->
                fake.emit(v, now.plusSeconds(i.toLong()))
            }
            job.join()

            // Expected: [60.0, (60+63)/2=61.5, (60+63+66)/3=63.0, (63+66+69)/3=66.0]
            assertEquals(listOf(60.0, 61.5, 63.0, 66.0), avgs)
        }
}
