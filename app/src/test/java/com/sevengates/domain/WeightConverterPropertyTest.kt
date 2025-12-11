package com.sevengates.domain

import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.float
import io.kotest.property.checkAll
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs

/**
 * Property-based tests for WeightConverter.
 *
 * **Feature: onboarding-weight-input**
 */
@RunWith(RobolectricTestRunner::class)
class WeightConverterPropertyTest {
    /**
     * Generator for arbitrary float values representing weight.
     * Uses a reasonable range that covers typical weight values and edge cases.
     */
    private val weightArb: Arb<Float> = Arb.float(0.01f..1000f)

    /**
     * Generator for valid weight values in the range [20, 300] kg.
     * This is the valid weight range as defined in the requirements.
     */
    private val validWeightKgArb: Arb<Float> = Arb.float(20f..300f)

    /**
     * Property-based test for Decimal Truncation.
     *
     * **Feature: onboarding-weight-input, Property 1: Decimal Truncation Preserves Precision**
     * **Validates: Requirements 1.2, 1.4**
     *
     * *For any* floating-point weight value, truncating to two decimal places SHALL produce
     * a value with at most two decimal places, and the truncated value SHALL be within 0.01
     * of the original value.
     */
    @Test
    fun `Property 1 - Decimal Truncation - roundToTwoDecimals produces value within 0_01 of original`() =
        runTest {
            checkAll(100, weightArb) { value ->
                // When rounding to two decimal places
                val rounded = WeightConverter.roundToTwoDecimals(value)

                // Then the difference should be at most 0.01 (half of the smallest unit)
                val difference = abs(rounded - value)
                difference shouldBeLessThanOrEqual 0.01f
            }
        }

    /**
     * Property-based test verifying rounded values have at most two decimal places.
     *
     * **Feature: onboarding-weight-input, Property 1: Decimal Truncation Preserves Precision**
     * **Validates: Requirements 1.2, 1.4**
     *
     * *For any* floating-point weight value, the rounded result SHALL have at most
     * two decimal places.
     */
    @Test
    fun `Property 1 - Decimal Truncation - roundToTwoDecimals produces at most two decimal places`() =
        runTest {
            checkAll(100, weightArb) { value ->
                // When rounding to two decimal places
                val rounded = WeightConverter.roundToTwoDecimals(value)

                // Then applying the same rounding operation again should produce the same value
                // (idempotence property - if already rounded to 2 decimals, rounding again changes nothing)
                val roundedAgain = WeightConverter.roundToTwoDecimals(rounded)
                rounded shouldBe roundedAgain
            }
        }

    /**
     * Property-based test for Unit Conversion Round-Trip.
     *
     * **Feature: onboarding-weight-input, Property 2: Unit Conversion Round-Trip**
     * **Validates: Requirements 2.4, 2.5**
     *
     * *For any* weight value in kilograms within the valid range [20, 300],
     * converting to pounds and back to kilograms SHALL produce a value
     * within 0.01 kg of the original value.
     */
    @Test
    fun `Property 2 - Unit Conversion Round-Trip - kg to lbs to kg preserves value within tolerance`() =
        runTest {
            checkAll(100, validWeightKgArb) { originalKg ->
                // When converting kg -> lbs -> kg
                val lbs = WeightConverter.kgToLbs(originalKg)
                val backToKg = WeightConverter.lbsToKg(lbs)

                // Then the result should be within 0.01 kg of the original
                val difference = abs(backToKg - originalKg)
                difference shouldBeLessThanOrEqual 0.01f
            }
        }

    /**
     * Property-based test for reverse round-trip (lbs -> kg -> lbs).
     *
     * **Feature: onboarding-weight-input, Property 2: Unit Conversion Round-Trip**
     * **Validates: Requirements 2.4, 2.5**
     *
     * *For any* weight value in pounds within the equivalent valid range,
     * converting to kilograms and back to pounds SHALL produce a value
     * within 0.03 lbs of the original value (accounting for conversion factor).
     */
    @Test
    fun `Property 2 - Unit Conversion Round-Trip - lbs to kg to lbs preserves value within tolerance`() =
        runTest {
            // Valid display range in lbs: ceil(20 * 2.20462) to floor(300 * 2.20462) = 45 to 661 lbs
            val validWeightLbsArb: Arb<Float> = Arb.float(45f..661f)

            checkAll(100, validWeightLbsArb) { originalLbs ->
                // When converting lbs -> kg -> lbs
                val kg = WeightConverter.lbsToKg(originalLbs)
                val backToLbs = WeightConverter.kgToLbs(kg)

                // Then the result should be within 0.03 lbs of the original
                // (slightly larger tolerance due to conversion factor)
                val difference = abs(backToLbs - originalLbs)
                difference shouldBeLessThanOrEqual 0.03f
            }
        }
}
