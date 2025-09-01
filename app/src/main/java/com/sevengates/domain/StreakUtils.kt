package com.sevengates.domain

/**
 * Returns the length of the longest consecutive run of `true` in [values].
 */
fun longestTrueStreak(values: List<Boolean>): Int {
    var maxRun = 0
    var current = 0
    for (v in values) {
        if (v) {
            current += 1
            if (current > maxRun) maxRun = current
        } else {
            current = 0
        }
    }
    return maxRun
}
