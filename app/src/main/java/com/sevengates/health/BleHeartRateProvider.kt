package com.sevengates.health

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import java.time.Instant

/** Simple model of a heart rate reading. */
data class HeartRateSample(
    val bpm: Int,
    val timestamp: Instant,
)

/** Provider of BLE heart-rate samples as a cold Flow. */
interface BleHeartRateProvider {
    fun stream(): Flow<HeartRateSample>
}

/**
 * Fake provider for tests and UI/worker previews.
 * Call [emit] to push values to active collectors.
 */
class FakeBleHeartRateProvider : BleHeartRateProvider {
    private val shared =
        MutableSharedFlow<HeartRateSample>(
            // Replay recent samples so late subscribers (e.g., tests) don't miss early emits
            replay = 64,
            extraBufferCapacity = 64,
        )

    override fun stream(): Flow<HeartRateSample> = shared

    suspend fun emit(
        bpm: Int,
        timestamp: Instant = Instant.now(),
    ) {
        shared.emit(HeartRateSample(bpm, timestamp))
    }
}

/**
 * Moving average over last [windowSize] samples.
 * For first N<windowSize samples, average uses available prefix.
 */
fun Flow<HeartRateSample>.movingAverage(windowSize: Int): Flow<Double> {
    require(windowSize > 0) { "windowSize must be > 0" }
    val buffer = ArrayDeque<Int>()
    var sum = 0
    return this.map { sample ->
        buffer.addLast(sample.bpm)
        sum += sample.bpm
        if (buffer.size > windowSize) {
            sum -= buffer.removeFirst()
        }
        sum.toDouble() / buffer.size
    }
}
