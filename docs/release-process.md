# Release Process

Follow this checklist whenever we publish a new SevenDomains build. Keep this document and the changelog in sync—every release must reference the work captured under **Unreleased** in `CHANGELOG.md`.

## 1. Pre-release Checks
- [ ] CI green on `main` (ktlint, detekt, unit tests, coverage ≥ 70%).
- [ ] No open critical bugs or TODOs tagged for the release.
- [ ] `CHANGELOG.md` updated under **Unreleased** with grouped items (Added/Changed/Fixed/Docs).
- [ ] Module READMEs and docs updated for any architectural change.
- [ ] Verify database migrations: schema exported to `app/schemas`, migration tests in place.
- [ ] Smoke test on a physical device or emulator (launch, TodayScreen, schedule snack).

## 2. Versioning & Metadata
- [ ] Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
- [ ] Update app store metadata (if applicable) with highlights from the changelog.
- [ ] Capture screenshots or release notes snippets for comms.

## 3. Build & Verify
- [ ] Run `./gradlew clean assembleRelease` (or `assembleDebug` for internal drops).
- [ ] Sign the artifact using release keystore (kept outside VCS).
- [ ] Validate the APK/AAB on a device: login/offline flows, TodayScreen, scheduling, logging.
- [ ] Re-run the local gate (`ktlintCheck`, `detekt`, `testDebugUnitTest`, `jacocoTestCoverageVerification`).

## 4. Finalize the Release
- [ ] Move **Unreleased** entries in `CHANGELOG.md` to a new version section with release date.
- [ ] Commit version/changelog changes using Conventional Commits (`chore(release): 0.x.y`).
- [ ] Tag the release (`git tag v0.x.y`) and push tags.
- [ ] Upload signed artifacts to the distribution channel (Play Console, internal testers, etc.).

## 5. Post-release Tasks
- [ ] Announce in Slack/email with highlights, known issues, and rollout plan.
- [ ] Monitor crash and analytics dashboards for regressions.
- [ ] Create follow-up tasks for deferred issues or wishlist items.
- [ ] Run `scripts/sync-roadmap.mjs` to keep the roadmap aligned with shipped work.

## 6. Rollback Plan
- Keep the previous stable artifact and tag available.
- Be prepared to revert via Play Console staged rollout or distribute the prior build to testers.
- File an incident report if a rollback occurs; capture root cause and mitigation.

Need help? See `docs/README.md` for context or ping the release captain for the sprint.
