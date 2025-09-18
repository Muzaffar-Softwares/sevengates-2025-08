package com.sevengates.health

import java.time.LocalDate

/**
 * Abstraction for reading basic health metrics.
 *
 * This interface is deliberately small and pure-Kotlin so it can be
 * implemented in unit tests without Android dependencies.
 */
interface HealthConnectAdapter {
    /** Resting heart rate (beats per minute) for a given [date], if available. */
    suspend fun restingHeartRate(date: LocalDate): Int?

    /** Total sleep minutes for a given [date], if available. */
    suspend fun sleepMinutes(date: LocalDate): Int?

    /** Total step count for a given [date], if available. */
    suspend fun steps(date: LocalDate): Int?
}

/**
 * Test stub that returns fixture values. Production implementation is deferred.
 */
class StubHealthConnectAdapter(
    private val rhrFixtures: Map<LocalDate, Int> = emptyMap(),
    private val sleepFixtures: Map<LocalDate, Int> = emptyMap(),
    private val stepsFixtures: Map<LocalDate, Int> = emptyMap(),
) : HealthConnectAdapter {
    override suspend fun restingHeartRate(date: LocalDate): Int? = rhrFixtures[date]

    override suspend fun sleepMinutes(date: LocalDate): Int? = sleepFixtures[date]

    override suspend fun steps(date: LocalDate): Int? = stepsFixtures[date]
}
