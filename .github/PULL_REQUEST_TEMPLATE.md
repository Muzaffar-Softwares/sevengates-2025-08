# Pull Request

## Task ID

Include the token `TASK-[A-Z]+-[0-9]+` in the PR title or body (docs-only PRs are exempt).

Example: `TASK-CORE-012`

## Summary

What is changing and why?

## Changes

- Brief bullet list of notable changes

## Test Plan

- Steps to validate locally
- Unit tests added/updated
- Robolectric/instrumented tests when required

## Migration Notes (DB/Room)

- Schema version bumped? [ ] Yes / [ ] No
- Migrations added? [ ] Yes / [ ] No
- Schema exported to `app/schemas` and snapshots committed? [ ] Yes / [ ] N/A
- Migration tests added/updated? [ ] Yes / [ ] N/A

## Screenshots / Logs

Attach relevant screenshots or test logs.

## Visual Acceptance Checklist

- [ ] Tokens only (use design tokens; no ad-hoc hex values)
- [ ] No inline colors/spacing overrides in Compose
- [ ] Touch targets ≥ 48dp and clickable areas marked
- [ ] Contrast meets WCAG AA in light & dark
- [ ] Dark mode visuals reviewed
- [ ] RTL sanity check (mirrors without clipping)

## Checklist

- [ ] PR includes `TASK-[A-Z]+-[0-9]+` in title or body (docs-only exempt)
- [ ] Conventional Commits used; no WIP commits (squash/fixup locally)
- [ ] `./gradlew ktlintCheck` passes locally
- [ ] `./gradlew detekt` passes locally
- [ ] `./gradlew testDebugUnitTest` is green locally
- [ ] `./gradlew jacocoTestCoverageVerification` passes (domain ≥ 70%)
- [ ] `./gradlew assembleDebug` succeeds
- [ ] `CHANGELOG.md` updated under [Unreleased]
- [ ] Docs updated if needed
- [ ] No secrets or credentials committed
- [ ] PR size kept ≤ 300 LOC where possible

---

Roadmap sync runs weekly (Mon 06:00 UTC), after merges, and on non-docs pushes to `main`.
