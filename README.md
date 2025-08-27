# SevenGates

Evidence-first training app (Kotlin, Jetpack Compose). Local-first architecture with GateEngine logic and deterministic recommendations.

## Prereqs
- JDK 17
- Android SDK (compileSdk 34)

## First-time setup
1. Generate Gradle wrapper (if not present):
   ```bash
   gradle wrapper --gradle-version 8.9
   ```
   Then use `./gradlew` for all commands.

2. Accept SDK licenses and ensure a 34 platform is installed (in Android Studio or with `sdkmanager`).

## Build
```bash
./gradlew assembleDebug
```

## Test (TDD)
- Start with the provided unit test:
```bash
./gradlew test
```
- Add failing tests first, then implement until green.

## Tech stack
- Kotlin + Jetpack Compose
- JUnit 5 (android-junit5 plugin)

## Notes
- Compose compiler: 1.7.1 (compatible with Kotlin 2.0.20)
- Min SDK: 24, Target SDK: 34
