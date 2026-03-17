# Exercise Demo Guidelines

This document defines the recording, asset, and validation standards for short exercise demos used in SevenGates.

## Purpose

- Keep exercise demos cheap to produce and easy to maintain.
- Support busy adults with clear movement guidance instead of high-production media.
- Prevent unnecessary APK growth and avoid recording work for drills that are not surfaced in the main flow.

## Current Product Scope

- Foundation is treated as a primer/support layer, not a fixed 7-drill daily obligation.
- The initial surfaced Foundation trio is:
  - `HIP_HINGE`
  - `BALANCE`
  - `SPINE`
- Contextual categories such as `SCAPULAR`, `BREATHING`, and `CARRIES` can receive demos later as the surfaced experience expands.

## Asset Conventions

- Manifest file: `app/src/main/assets/exercise_demo_catalog.json`
- Video folder: `app/src/main/assets/exercise_demos/`
- Foundation demo keys use the drill `id`, for example:
  - `hiphinge_l1`
  - `balance_l2`
- Strength demo keys use normalized exercise slugs, for example:
  - `trap-bar-deadlift`
  - `bench-press`
  - `bodyweight-row`

## Recording Checklist

- Use a tripod and lock the camera position before each recording block.
- Keep framing consistent across drills: full body visible, neutral uncluttered background, steady lighting.
- Record muted clips only.
- Keep each clip between 4 and 8 seconds.
- Show one clear rep or one short repeatable sequence rather than multiple angles in one clip.
- Wear consistent clothing across a batch so the library feels intentional.
- Prioritize accurate movement over polish; if form looks uncertain, re-record.
- Capture a poster frame for every clip when practical.

## Compression Guidelines

- Preferred container: `MP4`
- Target resolution: `480p` or `720p`
- Keep clip size as small as possible without obvious visual breakdown.
- Re-compress before shipping if a clip is visually acceptable at a smaller size.
- Avoid shipping multiple near-identical variants unless the exercise meaningfully changes.

## Metadata Requirements

Each manifest entry should include:

- `key`
- `title`
- `whatToNotice`

Optional fields:

- `videoAssetPath`
- `posterAssetPath`
- `loopByDefault`

If a demo is not recorded yet, metadata-only entries are allowed so the UI can still surface coaching cues without pretending media exists.

## Validation Checklist

### Functional checks

- Confirm the correct demo entry resolves for Foundation drill IDs.
- Confirm the correct demo entry resolves for normalized strength exercise names.
- Confirm the UI degrades cleanly across:
  - video metadata present
  - poster-only metadata present
  - metadata-only placeholder state

### UX checks

- Verify demo cards only appear on focused surfaces such as expanded drill cards and exercise accordions.
- Verify looping behavior is limited to expanded/focused contexts.
- Verify the copy still reads as practical coaching for adults 35+, not as rehab homework.
- Verify the default surfaced Foundation trio remains `HIP_HINGE`, `BALANCE`, and `SPINE`.

### Accessibility checks

- Ensure all demo surfaces expose meaningful content descriptions or visible text labels.
- Ensure cue text remains readable at larger font scales.
- Ensure demo cards do not create cramped tap targets or force horizontal scrolling.

### Release checks

- Review APK size impact before and after adding new demo assets.
- Add or update targeted JVM/Robolectric tests for manifest parsing and UI fallback states.
- Run `./gradlew testDebugUnitTest` after demo metadata or primer-selection changes.
- Run `./gradlew assembleDebug` before sharing a build with new media assets.

## Shipping Order

1. Record demos for the default Foundation trio first.
2. Add session-specific strength demos only after the primer experience is stable.
3. Expand to conditional Foundation categories only if they remain surfaced in the product.
