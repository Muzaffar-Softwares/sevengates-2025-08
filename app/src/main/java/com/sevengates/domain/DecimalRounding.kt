package com.sevengates.domain

import kotlin.math.roundToInt

internal fun roundToTwoDecimalPlaces(value: Float): Float = (value * 100).roundToInt() / 100f
