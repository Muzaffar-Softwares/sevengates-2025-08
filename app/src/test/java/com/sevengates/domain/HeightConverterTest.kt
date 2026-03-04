package com.sevengates.domain

import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe
import org.junit.Test

class HeightConverterTest {
    @Test
    fun `feetToCm converts known value`() {
        HeightConverter.feetToCm(6f) shouldBe (182.88f plusOrMinus 0.01f)
    }

    @Test
    fun `cmToFeet and feetToCm round-trip within tolerance`() {
        val originalCm = 175f
        val feet = HeightConverter.cmToFeet(originalCm)
        val cmAgain = HeightConverter.feetToCm(feet)

        cmAgain shouldBe (originalCm plusOrMinus 0.05f)
    }
}
