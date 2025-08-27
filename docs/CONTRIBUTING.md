# Contributing

## Pre-commit hook

Enable local git hooks so commits are blocked on lint and tests:

```bash
git config core.hooksPath .githooks
```

This enables `.githooks/pre-commit`, which runs:
- ktlintCheck
- testDebugUnitTest + jacoco coverage verification (70% domain)

## Development workflow
- TDD: write failing tests first
- Conventional Commits: `<type>(<scope>): <summary> -- <TASK-ID>`
- Keep PRs small (<300 LOC)

## CI
- GitHub Actions runs ktlint, detekt, tests, coverage
