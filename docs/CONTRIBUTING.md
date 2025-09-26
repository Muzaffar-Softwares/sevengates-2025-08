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
- Conventional Commits: `<type>(<scope>): <summary>`; append ` -- <TASK-ID>` for code/test/config changes. For docs-only commits (`docs/**`, `**/*.md`), do not include a task token and do not mint a new token.
- Keep PRs small (<300 LOC)

## CI
- GitHub Actions runs ktlint, detekt, tests, coverage
