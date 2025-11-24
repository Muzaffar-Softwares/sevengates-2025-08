# Repository AGENT Guide

## Project Snapshot
- Single Android app module (`app/`) using Kotlin, Jetpack Compose, Room, WorkManager, KSP, and Paparazzi.
- Gradle 8.x with Kotlin/JVM 17; tests use JUnit5 + Robolectric.
- Each major area has a scoped `AGENTS.md`; use the closest file to your changes.

## Root Setup Commands
- GitHub CLI: `gh auth login --hostname github.com --web --scopes "repo,workflow"` then `gh auth status` (needed for `gh pr create` and Actions log fetches). Set the default repo once per clone: `gh repo set-default Muzaffar-Softwares/sevengates-2025-08`; verify with `gh repo set-default --view` (expect `Muzaffar-Softwares/sevengates-2025-08`) or `gh pr list` to avoid “Could not resolve to a Repository” errors.
- Install + verify toolchain: `./gradlew help`
- Lint/format: `./gradlew ktlintCheck detekt`
- Unit tests + coverage: `./gradlew testDebugUnitTest jacocoTestCoverageVerification`
- UI snapshots: `./gradlew verifyPaparazziDebug`
- Build APK: `./gradlew assembleDebug`
- Instrumentation: `./gradlew connectedDebugAndroidTest` (run when UI/platform behaviour changes)

## Universal Conventions
- Kotlin style enforced by ktlint; Compose components prefer small, stateless functions.
- Conventional Commits; code/config changes include `TASK-[A-Z]+-[0-9]+` token. Docs-only commits (`**/*.md`, `docs/**`) omit the token.
- Branches: `feature/<TASK-ID>-short-description` from `main`; keep diffs scoped (<300 LOC when possible).
- PRs: update `CHANGELOG.md` (“Unreleased”), include test plan/screenshots for UI, and ensure CI gates above are green.

## Security & Secrets
- Never commit secrets or PII; keep keystores/signing configs out of VCS.
- Use `local.properties`/Android Studio configs for local credentials; GitHub Actions secrets for CI.
- Room schema JSON lives in `app/schemas`; regenerate on migrations.

## JIT Index (open, don’t paste)

### Package Structure
- Android app module: `app/` → [see app/AGENTS.md](app/AGENTS.md)
- Compose UI screens & view models: `app/src/main/java/com/sevengates/ui/` → [see app/src/main/java/com/sevengates/ui/AGENTS.md](app/src/main/java/com/sevengates/ui/AGENTS.md)
- Design system tokens/components: `app/src/main/java/com/sevengates/designsystem/` → [see app/src/main/java/com/sevengates/designsystem/AGENTS.md](app/src/main/java/com/sevengates/designsystem/AGENTS.md)
- Room database + DAOs: `app/src/main/java/com/sevengates/db/` → [see app/src/main/java/com/sevengates/db/AGENTS.md](app/src/main/java/com/sevengates/db/AGENTS.md)
- Domain logic/progression rules: `app/src/main/java/com/sevengates/domain/` → [see app/src/main/java/com/sevengates/domain/AGENTS.md](app/src/main/java/com/sevengates/domain/AGENTS.md)
- Tests/fixtures/snapshots: `app/src/test/java/` → [see app/src/test/java/AGENTS.md](app/src/test/java/AGENTS.md)

### Quick Find Commands
- Locate a class/function: `rg -n "class |fun " app/src/main/java`
- Find Compose screens: `rg -n "@Composable" app/src/main/java/com/sevengates/ui`
- Search Room entities/DAOs: `rg -n "@Entity|@Dao" app/src/main/java/com/sevengates/db`
- Find tests/snapshots: `find app/src/test/java -name "*Test.kt" -o -name "*PaparazziTest.kt"`

## Definition of Done
- Code formatted/linted; unit + snapshot + (when relevant) instrumentation tests passing.
- Schema snapshots refreshed for DB changes; docs/CHANGELOG updated as needed.
- PR includes task token (if required), test plan, and any necessary screenshots.
