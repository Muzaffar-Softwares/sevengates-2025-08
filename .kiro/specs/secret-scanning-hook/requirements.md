# Requirements Document

## Introduction

This feature adds automated secret scanning to the pre-commit hook to prevent accidental commits of sensitive credentials, tokens, and API keys. Following the security incident documented in `SECURITY_INCIDENT_TOKEN_EXPOSURE.md`, this enhancement will scan staged files for common secret patterns before allowing commits to proceed.

## Glossary

- **Pre-commit Hook**: A Git hook script that runs automatically before a commit is finalized, allowing validation and rejection of commits that fail checks.
- **Secret Pattern**: A regular expression or string pattern that matches common formats of sensitive credentials (e.g., GitHub tokens, API keys, private keys).
- **Staged Files**: Files that have been added to Git's staging area via `git add` and are ready to be committed.
- **Secret Scanner**: The component of the pre-commit hook responsible for detecting secret patterns in staged content.
- **False Positive**: A legitimate string that matches a secret pattern but is not actually a secret (e.g., example tokens in documentation).

## Requirements

### Requirement 1

**User Story:** As a developer, I want the pre-commit hook to scan for secrets in staged files, so that I cannot accidentally commit sensitive credentials to the repository.

#### Acceptance Criteria

1. WHEN a developer attempts to commit files THEN the Secret Scanner SHALL scan all staged file content for secret patterns before the commit proceeds
2. WHEN the Secret Scanner detects a secret pattern in staged content THEN the Pre-commit Hook SHALL reject the commit and display the file path and line number where the secret was detected
3. WHEN the Secret Scanner detects multiple secrets THEN the Pre-commit Hook SHALL report all detected secrets before exiting
4. WHEN no secrets are detected in staged content THEN the Pre-commit Hook SHALL allow the commit to proceed to the existing Gradle checks
5. WHEN a developer uses `git commit --no-verify` THEN the Secret Scanner SHALL be bypassed along with other pre-commit checks

### Requirement 2

**User Story:** As a developer, I want the secret scanner to detect common credential formats, so that various types of sensitive data are caught before commit.

#### Acceptance Criteria

1. WHEN staged content contains a GitHub personal access token pattern (ghp_, github_pat_) THEN the Secret Scanner SHALL detect and report it
2. WHEN staged content contains an AWS access key pattern (AKIA[0-9A-Z]{16}) THEN the Secret Scanner SHALL detect and report it
3. WHEN staged content contains a generic API key pattern (api[_-]?key[_-]?[=:]\s*['\"]?[a-zA-Z0-9]{20,}['\"]?) THEN the Secret Scanner SHALL detect and report it
4. WHEN staged content contains a private key header (BEGIN.*PRIVATE KEY) THEN the Secret Scanner SHALL detect and report it
5. WHEN staged content contains a Bearer token pattern (Bearer\s+[a-zA-Z0-9\-._~+/]+=*) THEN the Secret Scanner SHALL detect and report it

### Requirement 3

**User Story:** As a developer, I want to exclude certain files from secret scanning, so that test fixtures and documentation with example tokens do not trigger false positives.

#### Acceptance Criteria

1. WHEN the Secret Scanner processes staged files THEN the Secret Scanner SHALL skip files matching patterns in a configured exclusion list
2. WHEN the exclusion list includes `app/tests/fixtures/**` THEN the Secret Scanner SHALL not scan any files under that directory
3. WHEN the exclusion list includes `*.md` THEN the Secret Scanner SHALL not scan markdown documentation files
4. WHEN the exclusion list includes `SECURITY_INCIDENT_*.md` THEN the Secret Scanner SHALL not scan security incident documentation
5. WHERE a file is excluded from scanning, WHEN that file contains secret patterns THEN the Secret Scanner SHALL not report those patterns

### Requirement 4

**User Story:** As a developer, I want clear error messages when secrets are detected, so that I can quickly locate and remove the sensitive data.

#### Acceptance Criteria

1. WHEN the Secret Scanner detects a secret THEN the Pre-commit Hook SHALL display the file path relative to the repository root
2. WHEN the Secret Scanner detects a secret THEN the Pre-commit Hook SHALL display the line number where the secret was found
3. WHEN the Secret Scanner detects a secret THEN the Pre-commit Hook SHALL display the type of secret detected (e.g., "GitHub PAT", "AWS Key")
4. WHEN the Secret Scanner detects a secret THEN the Pre-commit Hook SHALL display a redacted preview showing the first and last 4 characters of the matched pattern
5. WHEN the Secret Scanner completes with detected secrets THEN the Pre-commit Hook SHALL display remediation instructions including how to remove the secret and update `.gitignore`

### Requirement 5

**User Story:** As a developer, I want the secret scanner to be fast and efficient, so that my commit workflow is not significantly slowed down.

#### Acceptance Criteria

1. WHEN the Secret Scanner processes staged files THEN the Secret Scanner SHALL only scan the content of staged changes, not the entire file history
2. WHEN the Secret Scanner processes binary files THEN the Secret Scanner SHALL skip binary file content to avoid false positives and performance issues
3. WHEN the Secret Scanner runs on a commit with fewer than 100 staged files THEN the Secret Scanner SHALL complete within 2 seconds on typical hardware
4. WHEN the Secret Scanner runs THEN the Secret Scanner SHALL execute before the Gradle checks to fail fast on secret detection
5. WHEN the Secret Scanner is skipped due to docs-only changes THEN the Pre-commit Hook SHALL not invoke the Secret Scanner at all
