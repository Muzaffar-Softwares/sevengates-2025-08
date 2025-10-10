package com.sevengates.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Today screen-specific design tokens that sit on top of the shared Seven design system.
 */
object TodayTokens {
    val readinessMonogramSize: Dp = 28.dp
    val readinessDetailSpacing: Dp = 2.dp
    val primaryActionMinHeight: Dp = 48.dp
    val snackProgressOuterSize: Dp = 72.dp
    val snackProgressInnerSize: Dp = 60.dp
    val snackProgressStroke: Dp = 6.dp

    object ReadinessTint {
        val Sleep: Color = Color(0xFF3B82F6)
        val Protein: Color = Color(0xFF16A34A)
        val Creatine: Color = Color(0xFF8B5CF6)
        val Acwr: Color = Color(0xFFF97316)
        val Fallback: Color = Color(0xFF2563EB)
    }
}
