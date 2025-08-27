package com.sevengates.domain

/**
 * Returns the sum of the last [n] entries in [dailyWorkload].
 * If inputs are invalid, returns 0.0.
 */
fun sumOfLastNDays(
    dailyWorkload: List<Double>,
    n: Int,
): Double {
    if (n <= 0) return 0.0
    if (dailyWorkload.isEmpty()) return 0.0
    val takeCount = n.coerceAtMost(dailyWorkload.size)
    val tail = dailyWorkload.takeLast(takeCount)
    if (tail.any { it.isNaN() || it < 0.0 }) return 0.0
    return tail.sum()
}
