package com.sevengates.domain

/**
 * Returns the sum of the last [n] entries in [dailyWorkload].
 * If inputs are invalid, returns 0.0.
 */
fun sumOfLastNDays(
    dailyWorkload: List<Double>,
    n: Int,
): Double {
    val isInvalidN = n <= 0
    val isEmptyInput = dailyWorkload.isEmpty()

    val takeCount = if (!isInvalidN && !isEmptyInput) n.coerceAtMost(dailyWorkload.size) else 0
    val tail = if (takeCount > 0) dailyWorkload.takeLast(takeCount) else emptyList()

    val hasInvalidValues = tail.any { it.isNaN() || it < 0.0 }

    if (isInvalidN || isEmptyInput || hasInvalidValues) return 0.0

    return tail.sum()
}
