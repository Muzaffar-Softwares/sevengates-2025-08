# Design Document: Onboarding Weight Input Enhancement

## Overview

This design enhances the weight input component in the onboarding flow to support:
1. Two decimal places precision for weight values
2. Unit selection between kilograms (kg) and pounds (lbs)
3. Input validation with clear feedback
4. Persistence of unit preference for app-wide use

The implementation follows the existing patterns in the codebase, extending `OnboardingUiState` and the `WeightInputCard` composable while leveraging the existing `UnitSystem` enum for unit preference storage.

## Architecture

The feature follows the existing MVVM architecture:

```mermaid
flowchart TB
    subgraph UI Layer
        WIC[WeightInputCard]
        UT[UnitToggle]
    end
    
    subgraph State
        OUS[OnboardingUiState]
    end
    
    subgraph Domain
        WC[WeightConverter]
        WV[WeightValidator]
    end
    
    subgraph Data
        SP[SettingsPreferences]
    end
    
    WIC --> OUS
    UT --> OUS
    OUS --> WC
    OUS --> WV
    OUS --> SP
```

Key architectural decisions:
- Weight is always stored internally in kilograms (Float with two decimal precision)
- Unit conversion happens at the UI boundary
- Validation logic is pure Kotlin in the domain layer
- Unit preference is stored via existing `UnitSystem` in settings

## Components and Interfaces

### 1. WeightConverter (Domain)

Pure Kotlin utility for weight unit conversion.

```kotlin
object WeightConverter {
    const val LBS_PER_KG = 2.20462f
    
    fun kgToLbs(kg: Float): Float
    fun lbsToKg(lbs: Float): Float
    fun roundToTwoDecimals(value: Float): Float
}
```

### 2. WeightValidator (Domain)

Pure Kotlin validation for weight values.

```kotlin
object WeightValidator {
    const val MIN_WEIGHT_KG = 20f
    const val MAX_WEIGHT_KG = 300f
    
    fun isValid(weightKg: Float): Boolean
    fun getValidationError(weightKg: Float, unitSystem: UnitSystem): String?
}
```

### 3. WeightInputCard (UI)

Enhanced composable with unit toggle and decimal input.

```kotlin
@Composable
fun WeightInputCard(
    weightKg: Float?,
    unitSystem: UnitSystem,
    onWeightChanged: (Float?) -> Unit,
    onUnitChanged: (UnitSystem) -> Unit,
    modifier: Modifier = Modifier
)
```

### 4. UnitToggle (UI)

Segmented button for kg/lbs selection.

```kotlin
@Composable
fun UnitToggle(
    selectedUnit: UnitSystem,
    onUnitSelected: (UnitSystem) -> Unit,
    modifier: Modifier = Modifier
)
```

## Data Models

### OnboardingUiState Extension

The existing `OnboardingUiState` already has `weightKg: Float?`. We add:

```kotlin
@Parcelize
data class OnboardingUiState(
    // ... existing fields ...
    val weightKg: Float? = null,           // Existing - now supports 2 decimal places
    val weightUnitSystem: UnitSystem = UnitSystem.METRIC,  // New - unit preference
) : Parcelable
```

### UnitSystem (Existing)

The existing `UnitSystem` enum in `com.sevengates.data` already supports:

```kotlin
enum class UnitSystem {
    METRIC,   // kg
    IMPERIAL  // lbs
}
```

### Weight Display State

Internal state for the input field:

```kotlin
data class WeightDisplayState(
    val displayValue: String,      // What user sees in text field
    val storedValueKg: Float?,     // Internal kg value
    val unitSystem: UnitSystem,    // Current display unit
    val validationError: String?   // Error message if invalid
)
```



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

Based on the prework analysis, the following properties have been identified after consolidating redundant criteria:

### Property 1: Decimal Truncation Preserves Precision

*For any* floating-point weight value, truncating to two decimal places SHALL produce a value with at most two decimal places, and the truncated value SHALL be within 0.01 of the original value.

**Validates: Requirements 1.2, 1.4**

### Property 2: Unit Conversion Round-Trip

*For any* weight value in kilograms within the valid range [20, 300], converting to pounds and back to kilograms SHALL produce a value within 0.01 kg of the original value.

**Validates: Requirements 2.4, 2.5**

### Property 3: Weight Range Validation

*For any* weight value in kilograms:
- Values in the range [20.0, 300.0] SHALL be considered valid
- Values below 20.0 or above 300.0 SHALL be considered invalid

**Validates: Requirements 3.1, 3.2, 3.4**

### Property 4: Unit Preference Persistence Round-Trip

*For any* UnitSystem value (METRIC or IMPERIAL), storing the preference and then reading it back SHALL return the same UnitSystem value.

**Validates: Requirements 4.1**

## Error Handling

### Input Validation Errors

| Condition | Error Message (kg) | Error Message (lbs) |
|-----------|-------------------|---------------------|
| Weight < 20 kg | "Weight must be at least 20 kg" | "Weight must be at least 44 lbs" |
| Weight > 300 kg | "Weight must be at most 300 kg" | "Weight must be at most 661 lbs" |
| Empty input | "Please enter your weight" | "Please enter your weight" |
| Non-numeric input | Input is filtered to only allow digits and decimal point | Same |

### Conversion Edge Cases

- Null weight values are preserved through unit conversion (null → null)
- Very small decimal differences from floating-point arithmetic are handled by rounding to 2 decimal places

## Testing Strategy

### Property-Based Testing

The implementation will use **Kotest** property-based testing library (already available in the project) to verify the correctness properties:

1. **Property 1 (Decimal Truncation)**: Generate arbitrary floats, apply truncation, verify result has ≤2 decimal places
2. **Property 2 (Unit Conversion)**: Generate floats in [20, 300], convert kg→lbs→kg, verify within tolerance
3. **Property 3 (Range Validation)**: Generate floats across full range, verify validation result matches expected
4. **Property 4 (Unit Preference)**: Generate UnitSystem values, store/read, verify equality

Each property-based test will run a minimum of 100 iterations.

Property tests must be tagged with: `**Feature: onboarding-weight-input, Property {number}: {property_text}**`

### Unit Tests

Unit tests will cover:
- WeightConverter conversion accuracy for known values (e.g., 100 kg = 220.46 lbs)
- WeightValidator boundary conditions (exactly 20 kg, exactly 300 kg)
- Display formatting for edge cases (whole numbers, single decimal, two decimals)

### UI Tests

Compose UI tests will verify:
- Unit toggle displays both options
- Input field accepts decimal values
- Validation error messages appear correctly
- Continue button enabled/disabled state matches validation
