package com.sevengates.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class StringLabelUtilsTest {
    @Test
    fun `enum-style tokens are converted to readable labels`() {
        assertEquals("Very hard", "VERY_HARD".toReadableLabel())
        assertEquals("None", "NONE".toReadableLabel())
    }

    @Test
    fun `mixed-case labels are preserved`() {
        assertEquals("Assault Bike", "Assault Bike".toReadableLabel())
    }
}
