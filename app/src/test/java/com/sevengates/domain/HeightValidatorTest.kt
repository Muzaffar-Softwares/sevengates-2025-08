package com.sevengates.domain

import com.sevengates.data.UnitSystem
import io.kotest.matchers.shouldBe
import org.junit.Test

class HeightValidatorTest {
    @Test
    fun `isValid accepts values in supported range`() {
        HeightValidator.isValid(100f) shouldBe true
        HeightValidator.isValid(175f) shouldBe true
        HeightValidator.isValid(250f) shouldBe true
    }

    @Test
    fun `isValid rejects values outside supported range`() {
        HeightValidator.isValid(99f) shouldBe false
        HeightValidator.isValid(251f) shouldBe false
    }

    @Test
    fun `getValidationError returns metric bounds message`() {
        HeightValidator.getValidationError(90f, UnitSystem.Metric) shouldBe "Height must be at least 100 cm"
        HeightValidator.getValidationError(260f, UnitSystem.Metric) shouldBe "Height must be at most 250 cm"
    }

    @Test
    fun `getValidationError returns imperial bounds message`() {
        HeightValidator.getValidationError(90f, UnitSystem.Imperial) shouldBe "Height must be at least 3.3 ft"
        HeightValidator.getValidationError(260f, UnitSystem.Imperial) shouldBe "Height must be at most 8.2 ft"
    }
}
