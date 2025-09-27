package com.sevengates.ui.testing

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

fun contrastRatio(
    foreground: Color,
    background: Color,
): Double {
    val l1 = foreground.luminance()
    val l2 = background.luminance()
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
}

private fun Color.luminance(): Double {
    fun channel(c: Float): Double {
        val srgb = c.toDouble()
        return if (srgb <= 0.04045) {
            srgb / 12.92
        } else {
            ((srgb + 0.055) / 1.055).pow(2.4)
        }
    }
    val red = channel(red)
    val green = channel(green)
    val blue = channel(blue)
    return 0.2126 * red + 0.7152 * green + 0.0722 * blue
}
