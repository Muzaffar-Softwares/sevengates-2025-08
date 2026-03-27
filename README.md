# VitalArc

VitalArc is a longevity-first training app that plans, guides, and tracks seven training domains—so you can be strong, fast, and sharp at 100.


## 1. Project Overview & Roadmap

### What is VitalArc?

VitalArc is a longevity-first training app that plans, guides, and tracks seven training domains—so you can be strong, fast, and sharp at 100.

Most fitness apps chase short-term gains. VitalArc optimizes for healthspan and lifespan. Built on the Seven Domains Framework, it models your last 24 weeks, runs a pre-session readiness check before every session, and prescribes the right mix of Stability, Zone 2 (aerobic base), Zone 5 (VO2max), Strength, Hypertrophy, Power, and Speed (with Max Speed and Speed Endurance subtypes)—plus movement-snack prompts.

It’s grounded in the science of longevity and modern athlete programming and plyometric progressions. The onboarding flow uses Peter Attia's "Centenarian Decathlon" framework—28 functional tasks you want to perform at age 100—to personalize your training goals. The result: you build mitochondrial health, VO₂max, muscle and power, and resilience—without burning out.

### Who It’s For

-   Adults from beginner to advanced who want performance and longevity.
-   Home or gym users (the app generates equipment-aware plans).

### Seven Domains Framework

1.  **Stability:** Foundational control for trunk, hips, knees, and shoulders to reduce fall/injury risk and improve efficiency.
2.  **Zone 2:** Long, steady aerobic base for mitochondrial health and cognition.
3.  **Zone 5 (VO2max):** Hard intervals to raise peak aerobic capacity, which is tightly linked to survival.
4.  **Strength:** Heavy, low-rep work to protect Type II fibers and preserve function with age.
5.  **Hypertrophy:** Muscle mass for the "exoskeleton," fall resistance, and metabolic reserve.
6.  **Power:** Speed x force (incl. plyo progressions) to slow the fastest-declining quality.
7.  **Speed:** Sprint-focused work for nervous-system and tendon robustness, implemented through Max Speed and Speed Endurance subtypes.

### Essentials

Why: These foundations keep you training consistently and safely for decades. They reduce avoidable injuries, control weekly load, and build the connective‑tissue capacity required for power and sprint work.

-   **Readiness Check:** Automatically adjusts volume and intensity based on recent load (ACWR), sleep, illness, and impact dose. It reduces questions when signals agree and inserts deloads on flags. Deload cadence aligns with the engine’s policy (e.g., 3:1) and trims impacts when ACWR rises too fast.

-   **Stability:** Foundational control for trunk, hips, knees, and shoulders to reduce fall/injury risk and improve efficiency.
    -   Minimum checks: 30s single‑leg balance; 30–60s reaction test (ties into Sharpness).
    -   Canonical drills (3–5 min, 3–5×/week at RPE 4–6): anti‑rotation holds (e.g., Pallof), lateral step‑downs, single‑leg hinge/hip airplanes, scapular control (serratus wall slides/protraction). Move smoothly; range before load.

 -   **Tendon and Ligament Strengthening (capacity first, impacts later):** Especially important for beginners and anyone returning after months/years off.
    -   Summary: 2–3×/week on non‑consecutive days, pain ≤ 3/10 and resolves in 24h, progress time before load, avoid pairing with max sprints or high‑level plyos. Aligns with deload cadence and trims impacts when ACWR rises too fast. Anchored by [Strengthening Tendons and Ligaments: A Comprehensive Guide](docs/exercise/tendons-and-ligaments/Strengthening%20Tendons%20and%20Ligaments_%20A%20Comprehensive%20Guide.md). “Connective tissue” here includes both the muscle–tendon unit and ligaments. If the Menopause/50+ profile is enabled, safety caps bias more conservative progression; specifics live in the profile docs.

### Helpers

-   **Movement Snacks:** 30-minute prompts and logging to encourage regular, non-exercise activity.
-   **Tendon Health:** Live Plyo Contact Budget, Sprint Bank, and Bone Dose with hard safety caps and auto-deloads.
-   **Sharpness:** Quick cognitive-motor tests (30s single-leg balance, 30–60s reaction time) tracked weekly.
-   **Daily Log:** One-tap protein and creatine checkboxes plus sleep duration; feeds readiness and weekly insights.

### How It Works

-   **Undulating Week Design:** A proven template for athletes, balancing one Power, one Strength, and one Hypertrophy session when training 3x/week, with conditioning layered around them.
-   **Zone Balance:** The app nudges for a ~4:1 ratio of Zone 2 to Zone 5 time, building a large aerobic base while still pushing VO₂max.
-   **Plyometric Progression:** Five levels from low-intensity (pogo/rope) to max-effort hops, with volume spread across the week to reduce injury risk.
-   **No-Gear Mode:** Sensor-free defaults using talk test (Z2), RPE for VO₂, and bodyweight strength with tendon-friendly progressions.
-   **Test & Iterate:** Periodic, equipment-aware re-tests and clear KPIs (e.g., Zone 2 pace at a fixed HR, VO₂max proxy, 5RM strength).
-  **Sharpness Re-tests:** Monthly balance and reaction-time mini battery; regressions trigger safer progressions.

### What the App Does

-   **Plan:** Provides a 24-week view with weekly targets for each Domain.
-   **Guide:** Uses a pre-session readiness check to hard-stop or auto-de-load sessions.
-   **Prescribe:** Generates an exercise list, reps/sets, tempo, and rest periods, auto-scaled to user gear and history.
-   **Track:** Logs sets/reps/loads, RPE, intervals, heart-rate targets, and movement snacks.
-   **Coach Nudges:** Offers timely advice, like “You’re short on Zone 2 this week; add 30 min today.”
-   **Safety:** Implements volume caps, plyo contact counters, and tendon-friendly isometric add-ons.
-   **Education:** Includes tooltips that explain the "why" behind a prescribed session, with references.
-   **Green Week:** Weekly win report for safety-compliant consistency and visible progress.

### MVP Focus (Microdose Today Loop + Zone 5)

The current MVP implementation focus is the config-driven "Today" loop documented in [the MVP plan](docs/SevenGates%20MVP%20Plan.md).

-   **Deterministic recommendations:** Daily session recommendations are computed from persisted logs + config + user preferences, with no hidden runtime state.
-   **Persistence split by concern:** Readiness capture, daily recommendation, and Zone 5 completion details are persisted in dedicated tables rather than overloading generic logs.
-   **Zone 5 end-to-end flow:** The MVP includes eligibility, spacing/cap checks, recommendation selection, a dedicated Zone 5 session UI, and completion logging.
-   **Config-first behavior:** `app/src/main/assets/rules/mvp_rules_v2.json` is the source of truth, and `app_version` bumps force recommendation recomputation.

### Development Milestones

-   **M0: Foundation & CI:** Set up the repository, CI pipeline, and pre-commit hooks.
-   **M1: Test Fixtures:** Create helpers for loading test data.
-   **M2: Database:** Implement the local Room database.
-   **M3: Gate Engine:** Build the core domain logic.
-   **M4: Movement Snacks:** Implement notifications and background jobs.
-   **M5: Core UI:** Develop the main screens using Jetpack Compose.
-   **M5.5: Onboarding & Adherence:** Calibration week, time‑boxed sessions (20/30/45), warm‑up/cooldown, weekly compliance and KPI‑tied insights.
-   **M6: Recommendations:** Create a deterministic recommendation service.
-   **M6.5: Mode Toggle:** Default Longevity Base; opt‑in Athlete Mode (reveals sprints/speed endurance and full plyo ladder).
-   **M7: Health Data:** Integrate with health data sources (steps, resting HR trends, sleep stubs).
-   **M8: Safety & Readiness v2:** Safety caps, Sharpness mini‑battery, No‑Gear mode, Daily Log integration.
-   **M9: Analytics & Experiments:** Device‑only instrumentation, retention dashboards, and copy/scheduling experiments.
-   **M10: Documentation & Hygiene:** Docs skeleton, CONTRIBUTING, PR templates, CHANGELOG.
-   **M11: Release 0.1.0:** Prepare and verify the initial release.
-   **M12: Cloud Sync & Auth (post‑PMF):** Add managed auth/sync after retention signal.
---

### ✨ Features

-   **Longevity-First Training:** Optimizes for healthspan and lifespan, not just short-term gains.
-   **Centenarian Decathlon Goals:** Set personalized longevity goals based on functional tasks you want to perform at 100 (hiking, playing with great-grandchildren, traveling independently, volunteering).
-   **Baseline Fitness Assessment:** Self-reported VO2 proxy, balance, grip strength, and floor-rise capability to personalize your starting point.
-   **Readiness Check:** A pre-session check (sleep, soreness, HRV) that modifies or stops a session to prevent overuse and injury.
-   **Config-Driven Today Loop:** Daily readiness capture and deterministic recommendation persistence, including Zone 5 eligibility, spacing, and caps.
-   **Seven Domains Framework:** Prescribes a balanced mix of Stability, Zone 2, Zone 5 (VO2max), Strength, Hypertrophy, Power, and Speed (via Max Speed and Speed Endurance).
-   **Undulating Periodization:** Uses a proven, evidence-based template for structuring weekly training.
-   **Plyometric Progressions:** Safely builds power with a five-level progression system.
-   **Equipment-Aware:** Generates plans that adapt to the user's available equipment.
-   **Movement Snacks:** Encourages regular, non-exercise activity with prompts and logging.

## 2. Getting Started: One-Time Setup

### Prerequisites

-   JDK 17
-   Android SDK (Platform 34)

### First-Time Setup

1.  **Generate Gradle Wrapper** (if it's not already present):
    ```bash
    gradle wrapper --gradle-version 8.9
    ```

2.  **Enable Git Hooks:**
    The pre-commit hook runs important quality checks (linting, tests, code coverage). This is a required step.
    ```bash
    git config core.hooksPath .githooks
    ```

## 3. Development Workflow

We follow a Test-Driven Development (TDD) approach. Keep pull requests small and atomic (under 300 lines of code).

1.  **Create a Feature Branch:**
    Name your branch using the format: `feature/<TASK-ID>-short-description`.

2.  **Write Failing Tests First:**
    -   Based on the task's acceptance criteria, decide on the type of test needed (Unit, Robolectric, Instrumented).
    -   Add your test files under `app/src/test` or `app/src/androidTest`.
    -   For database schema changes, create a migration test.

3.  **Implement the Feature:**
    -   Write the minimum amount of code required to make your tests pass.
    -   Adhere to the Single Responsibility Principle.
    -   Follow the established coding conventions.

4.  **Run Local Quality Checks:**
    Before committing, ensure all local checks are green. The pre-commit hook will run some of these automatically.
    -   **Lint:** `./gradlew ktlintCheck`
    -   **Static Analysis:** `./gradlew detekt`
    -   **Unit Tests:** `./gradlew testDebugUnitTest`
    -   **Code Coverage:** `./gradlew jacocoTestCoverageVerification` (must be >= 70% for the domain layer)
    -   **Build:** `./gradlew assembleDebug`
    -   **Instrumentation Tests:** `./gradlew connectedDebugAndroidTest` (same suite invoked by `connectedAndroidTest`; run locally for UI/platform changes, and CI runs it nightly plus on PRs that touch Android app or CI-relevant files)

5.  **Commit Your Changes:**
    -   Use the Conventional Commits format (see section 5).
    -   No WIP commits; squash/fixup locally before opening or updating a PR.
    -   Include a `TASK-...` token for code/test/config changes (e.g., `feat(db): add DayLog entity -- TASK-DB-001`). For docs-only commits (`docs/**`, `**/*.md`), no token is required and no new token should be minted.

6.  **Create a Pull Request (PR):**
    -   Include the `TASK-[A-Z]+-[0-9]+` token in the PR title or body (docs-only PRs are exempt).
    -   Fill out the PR template in `.github/PULL_REQUEST_TEMPLATE.md`.
    -   Update the `CHANGELOG.md` under the "Unreleased" section.
    -   Ensure the CI pipeline passes.
    -   Request a review.


## 4. Coding Conventions

-   **Kotlin:** Follow the official Kotlin style guide. `ktlint` is used for enforcement.
-   **Compose:** Create small, reusable, single-responsibility composables.
-   **Coroutines:** Use structured concurrency and ensure clear ownership of CoroutineScopes.
-   **Error Handling:** Use the `Result` class in the domain layer for error propagation.
-   **Logging:** Use the `Timber` library for logging, but only in debug builds.

---

## 5. Commit Message Guidelines

All commit messages must follow the **Conventional Commits 1.0.0** specification.

### Structure

```
<type>[optional scope]: <description>

[optional body]

[optional footer(s)]
```

-   **Type:** Must be one of `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert`.
-   **Scope (Optional):** Provides context (e.g., `db`, `ui`, `auth`).
-   **Description:** Short summary in present, imperative tense (e.g., "add feature" not "added feature"). No capitalization, no period at the end.
-   **Body (Optional):** Explains the "why" of the change.
-   **Footer (Optional):** References issue IDs (e.g., `Fixes: #123`) or indicates breaking changes (`BREAKING CHANGE:`).

### Example

```
fix(auth): prevent password reset link from expiring too early

The password reset token was incorrectly configured with a 15-minute
lifespan. This commit extends the lifespan to 2 hours.

Fixes: #42
```

---

## 6. Quality Gates

The project enforces quality through both local and remote checks.

-   **Local (Pre-commit Hook):**
    -   `ktlintCheck`
    -   `detekt`
    -   `testDebugUnitTest`
    -   Jacoco code coverage verification (>= 70% for domain)

-   **CI (GitHub Actions):**
    -   Runs `ktlint`, `detekt`, and all unit tests on PRs to `main` plus a nightly schedule.
    -   Runs `connectedDebugAndroidTest` on an emulator nightly and on PRs that touch Android app or CI-relevant files (same instrumentation suite exposed by `connectedAndroidTest`).
    -   Verifies code coverage.

### Debugging private GitHub Actions runs

GitHub hides run/job logs for private repos unless you authenticate. When you hit a 404 in the browser/CLI, use the helper script so agents (and humans) can still inspect the failure:

1. Create a PAT with read-only access to this repository’s Actions (classic `repo:status repo:read` or a fine-grained token with **Actions: Read** + **Metadata: Read**).
2. Export it locally without committing secrets: `export GITHUB_API_TOKEN=ghp_xxx`.
3. Pull run or job details/logs:
   - `scripts/fetch-github-actions-log.sh --run 19129948698`
   - `scripts/fetch-github-actions-log.sh --job 54669325445`
   - Or pass the public URL directly: `scripts/fetch-github-actions-log.sh --url https://github.com/.../actions/runs/<run>/job/<job>`

The script prints the run summary, job statuses, and step logs (it unpacks the zipped logs GitHub returns). Tokens stay local in your environment; never commit them.

---

## 7. Release Process

See [docs/release-process.md](docs/release-process.md) for the full checklist. High-level steps:

1.  Confirm the full quality gate is green and migrations are covered.
2.  Bump `versionCode`/`versionName` and finalize `CHANGELOG.md`.
3.  Build, sign, and smoke test the release artifact.
4.  Tag the release, upload artifacts, and broadcast the rollout.

## 🤝 Contributing

Contributions are welcome! We follow a structured development process.

-   **Documentation Index:** Start with [docs/README.md](docs/README.md) for links to every living doc.
-   **Contribution Guide:** Follow [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md) for workflow expectations.
-   **Roadmap:** See the chronological development plan in [docs/DEVELOPMENT_ROADMAP.md](docs/DEVELOPMENT_ROADMAP.md).
-   **Checklist:** For day-to-day tasks, please follow the [docs/DEVELOPMENT_CHECKLIST.md](docs/DEVELOPMENT_CHECKLIST.md).
-   **Conventions:** All code must adhere to the coding conventions in section 4 above and [AGENTS.md](AGENTS.md).

### Roadmap Sync

Run `scripts/sync-roadmap.mjs` manually when you need to reconcile `docs/DEVELOPMENT_ROADMAP.md` with merged or closed task IDs.

### Cursor Rules

The repository includes enforceable Cursor rules to keep quality gates and conventions consistent:

-   **TDD:** [`.cursor/rules/tdd.mdc`](.cursor/rules/tdd.mdc)
-   **Commit Messages:** [`.cursor/rules/commit-message-guidelines.mdc`](.cursor/rules/commit-message-guidelines.mdc)
-   **Changelog:** [`.cursor/rules/changelog-guidelines.mdc`](.cursor/rules/changelog-guidelines.mdc)
-   **Kotlin/Android:** [`.cursor/rules/kotlin-android.mdc`](.cursor/rules/kotlin-android.mdc)
-   **Testing:** [`.cursor/rules/testing.mdc`](.cursor/rules/testing.mdc)
-   **Room:** [`.cursor/rules/room.mdc`](.cursor/rules/room.mdc)
-   **Compose:** [`.cursor/rules/compose.mdc`](.cursor/rules/compose.mdc)
-   **Architecture:** [`.cursor/rules/architecture.mdc`](.cursor/rules/architecture.mdc)
-   **CI & Quality Gates:** [`.cursor/rules/ci-quality-gates.mdc`](.cursor/rules/ci-quality-gates.mdc)
-   **Branching & PRs:** [`.cursor/rules/branching-prs.mdc`](.cursor/rules/branching-prs.mdc)
-   **Security & Secrets:** [`.cursor/rules/security-secrets.mdc`](.cursor/rules/security-secrets.mdc)
-   **Cursor Agent Ops:** [`.cursor/rules/cursor-ops.mdc`](.cursor/rules/cursor-ops.mdc)

## 💻 Tech Stack

-   **Language:** Kotlin
-   **UI:** Jetpack Compose
-   **Testing:** JUnit 5
-   **SDK:** Min 24, Target 34
