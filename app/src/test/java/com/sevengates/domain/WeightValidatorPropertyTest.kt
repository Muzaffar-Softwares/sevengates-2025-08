package com.sevengates.domain

import com.sevengates.data.UnitSystem
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.float
import io.kotest.property.checkAll
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Property-based tests for WeightValidator.
 *
 * **Feature: onboarding-weight-input**
 */
@RunWith(RobolectricTestRunner::class)
class WeightValidatorPropertyTest {
    /**
     * Generator for valid weight values in the range [20, 300] kg.
     * These values should always pass validation.
     */
    private val validWeightKgArb: Arb<Float> =
        Arb.float(
            WeightValidator.MIN_WEIGHT_KG..WeightValidator.MAX_WEIGHT_KG,
        )

    /**
     * Generator for weight values below the minimum (0.01 to 19.99 kg).
     * These values should always fail validation.
     */
    private val belowMinWeightKgArb: Arb<Float> = Arb.float(0.01f..19.99f)

    /**
     * Generator for weight values above the maximum (300.01 to 1000 kg).
     * These values should always fail validation.
     */
    private val aboveMaxWeightKgArb: Arb<Float> = Arb.float(300.01f..1000f)

    /**
     * Property-based test for Weight Range Validation - Valid Range.
     *
     * **Feature: onboarding-weight-input, Property 3: Weight Range Validation**
     * **Validates: Requirements 3.1, 3.2, 3.4**
     *
     * *For any* weight value in kilograms within the range [20.0, 300.0],
     * the value SHALL be considered valid.
     */
    @Test
    fun `Property 3 - Weight Range Validation - values in valid range are accepted`() =
        runTest {
            checkAll(100, validWeightKgArb) { weightKg ->
                // When validating a weight in the valid range
                val isValid = WeightValidator.isValid(weightKg)
                val error = WeightValidator.getValidationError(weightKg, UnitSystem.Metric)

                // Then it should be valid with no error
                isValid shouldBe true
                error.shouldBeNull()
            }
        }

    /**
     * Property-based test for Weight Range Validation - Below Minimum.
     *
     * **Feature: onboarding-weight-input, Property 3: Weight Range Validation**
     * **Validates: Requirements 3.1, 3.2, 3.4**
     *
     * *For any* weight value in kilograms below 20.0,
     * the value SHALL be considered invalid.
     */
    @Test
    fun `Property 3 - Weight Range Validation - values below minimum are rejected`() =
        runTest {
            checkAll(100, belowMinWeightKgArb) { weightKg ->
                // When validating a weight below the minimum
                val isValid = WeightValidator.isValid(weightKg)
                val errorMetric = WeightValidator.getValidationError(weightKg, UnitSystem.Metric)
                val errorImperial = WeightValidator.getValidationError(weightKg, UnitSystem.Imperial)

                // Then it should be invalid with appropriate error messages
                isValid shouldBe false
                errorMetric.shouldNotBeNull()
                errorMetric shouldBe "Weight must be at least 20 kg"
                errorImperial.shouldNotBeNull()
                errorImperial shouldBe "Weight must be at least ${WeightValidator.MIN_WEIGHT_LBS} lbs"
            }
        }

    /**
     * Property-based test for Weight Range Validation - Above Maximum.
     *
     * **Feature: onboarding-weight-input, Property 3: Weight Range Validation**
     * **Validates: Requirements 3.1, 3.2, 3.4**
     *
     * *For any* weight value in kilograms above 300.0,
     * the value SHALL be considered invalid.
     */
    @Test
    fun `Property 3 - Weight Range Validation - values above maximum are rejected`() =
        runTest {
            checkAll(100, aboveMaxWeightKgArb) { weightKg ->
                // When validating a weight above the maximum
                val isValid = WeightValidator.isValid(weightKg)
                val errorMetric = WeightValidator.getValidationError(weightKg, UnitSystem.Metric)
                val errorImperial = WeightValidator.getValidationError(weightKg, UnitSystem.Imperial)

                // Then it should be invalid with appropriate error messages
                isValid shouldBe false
                errorMetric.shouldNotBeNull()
                errorMetric shouldBe "Weight must be at most 300 kg"
                errorImperial.shouldNotBeNull()
                errorImperial shouldBe "Weight must be at most ${WeightValidator.MAX_WEIGHT_LBS} lbs"
            }
        }

    /**
     * Property-based test for Weight Range Validation - Boundary Consistency.
     *
     * **Feature: onboarding-weight-input, Property 3: Weight Range Validation**
     * **Validates: Requirements 3.1, 3.2, 3.4**
     *
     * *For any* weight value, isValid and getValidationError SHALL be consistent:
     * isValid returns true if and only if getValidationError returns null.
     */
    @Test
    fun `Property 3 - Weight Range Validation - isValid and getValidationError are consistent`() =
        runTest {
            // Test across the full range including invalid values
            val fullRangeArb: Arb<Float> = Arb.float(0.01f..1000f)

            checkAll(100, fullRangeArb) { weightKg ->
                // When checking both validation methods
                val isValid = WeightValidator.isValid(weightKg)
                val error = WeightValidator.getValidationError(weightKg, UnitSystem.Metric)

                // Then they should be consistent
                if (isValid) {
                    error.shouldBeNull()
                } else {
                    error.shouldNotBeNull()
                }
            }
        }
}
