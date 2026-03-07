# Onboarding Flow (`MainActivity` + `com.sevengates.ui`)

This doc explains the current onboarding implementation as it exists in code, including where state lives, what is persisted, and which constraints are enforced in the About You step.

## Intent

Onboarding gates app entry: users are routed to `AppRoute.Onboarding` until `PreferencesRepository.profileFlow` emits a non-null profile.

Primary code paths:

- Route decision: `app/src/main/java/com/sevengates/ui/AppViewModel.kt` (`observeProfile`)
- UI flow and callbacks: `app/src/main/java/com/sevengates/ui/OnboardingScreen.kt`
- State owner + callback wiring: `app/src/main/java/com/sevengates/MainActivity.kt` (`OnboardingRoute`)

## Step flow (7 steps)

`OnboardingStep` currently defines:

1. `HERO`
2. `ABOUT_YOU`
3. `DECATHLON`
4. `BASELINE`
5. `EQUIPMENT`
6. `SAFETY`
7. `PLAN_PREVIEW`

See `app/src/main/java/com/sevengates/ui/AppUiModels.kt`.

## State ownership and persistence boundaries

### In-memory draft state

- `MainActivity` owns onboarding draft state with:
  - `var onboardingState by rememberSaveable { mutableStateOf(OnboardingUiState()) }`
- Each callback from `OnboardingScreen` updates this local state via `copy(...)`.

### Persisted on completion

When user completes onboarding, `MainActivity` calls:

- `viewModel.completeOnboarding(profile, unitSystem)`

Current persisted values:

- `UserProfile.sessionMinutes`
- `UserProfile.caution`
- `UserProfile.equipment`
- Global settings `unitSystem`

Persistence implementation:

- `PreferencesRepository.saveProfile(...)`
- `PreferencesRepository.updateUnitSystem(...)`

### Important current limitation

Personal detail fields collected in onboarding (age, sex, height, weight), plus decathlon goals/baseline/equipment inventory are **not currently saved during onboarding completion**.

`PreferencesRepository` exposes methods such as `savePersonalDetails`, `saveDecathlonGoals`, and `saveBaselineAssessment`, but onboarding flow does not invoke them at this time.

## About You: units, conversion, and validation contract

### Internal units

- Height is stored in onboarding state as centimeters (`heightCm`).
- Weight is stored as kilograms (`weightKg`).
- Unit toggles only affect input/display and conversion.

### Height behavior

- Converter: `HeightConverter`
  - `cmToFeet(cm)` and `feetToCm(feet)`
  - Constant: `CM_PER_FOOT = 30.48`
  - Conversion rounds to 2 decimals.
- Validator: `HeightValidator`
  - Range: `100 cm .. 250 cm`
  - Imperial error bounds displayed as `3.3 ft .. 8.2 ft`
- Input filtering in `OnboardingScreen`:
  - Metric: digits only, max 3 chars
  - Imperial: one decimal point, max 2 decimal places

Example:

- Input `6` ft -> stored as `182.88` cm (`HeightConverter.feetToCm`)

### Weight behavior

- Converter: `WeightConverter`
  - `kgToLbs(kg)` and `lbsToKg(lbs)`
  - Constant: `LBS_PER_KG = 2.20462`
  - Conversion rounds to 2 decimals.
- Validator: `WeightValidator`
  - Range: `20 kg .. 300 kg`
  - Imperial error bounds displayed as `45 lbs .. 661 lbs`
- Input filtering:
  - one decimal point, max 2 decimal places

### Continue-button gating

`OnboardingUiState.personalDetailsComplete` requires:

- non-null age and sex
- non-null height and weight
- both height and weight pass validators

If any check fails, About You "Continue" remains disabled.

## Troubleshooting runbook

### "Continue" is disabled in About You

Check current values against validator ranges:

- Height: `100..250 cm`
- Weight: `20..300 kg`

Validation errors are generated from stored metric values, even when the user is entering imperial.

### "Height unit switch changed weight unit" (or vice versa)

Current callback contract is separated:

- Height unit -> `onHeightUnitChanged`
- Weight unit -> `onWeightUnitChanged`

See regression coverage in `HeightInputCardTest.heightUnitToggle_updatesHeightUnitOnly`.

### "User finished onboarding but personal details are missing later"

This is expected with current implementation: onboarding completion persists profile + global unit only. Do not assume personal details are persisted unless onboarding completion logic is extended.

### "Global unit setting seems unexpected after onboarding"

Current completion passes `onboardingState.weightUnitSystem` to `completeOnboarding(...)`. Height unit selection is not used for global unit persistence.

## Tests to update when changing this flow

- UI behavior: `app/src/test/java/com/sevengates/ui/HeightInputCardTest.kt`
- Domain conversion/validation:
  - `app/src/test/java/com/sevengates/domain/HeightConverterTest.kt`
  - `app/src/test/java/com/sevengates/domain/HeightValidatorTest.kt`
  - weight converter/validator tests in same package
