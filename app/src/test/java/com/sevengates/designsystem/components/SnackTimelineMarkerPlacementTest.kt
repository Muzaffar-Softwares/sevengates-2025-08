package com.sevengates.designsystem.components

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class SnackTimelineMarkerPlacementTest {
    @Test
    fun `position at start keeps touch target and marker in bounds`() {
        val placement = calculateMarkerPlacement(0f, 284.dp, 16.dp, 48.dp)

        assertEquals(0.dp, placement.touchTargetOffset)
        assertEquals(0.dp, placement.markerOffsetInTouchTarget)
    }

    @Test
    fun `position at midpoint keeps marker centered in touch target`() {
        val placement = calculateMarkerPlacement(0.5f, 284.dp, 16.dp, 48.dp)

        assertEquals(126.dp, placement.touchTargetOffset)
        assertEquals(16.dp, placement.markerOffsetInTouchTarget)
    }

    @Test
    fun `position at end keeps touch target and marker in bounds`() {
        val placement = calculateMarkerPlacement(1f, 284.dp, 16.dp, 48.dp)

        assertEquals(252.dp, placement.touchTargetOffset)
        assertEquals(32.dp, placement.markerOffsetInTouchTarget)
    }
}
