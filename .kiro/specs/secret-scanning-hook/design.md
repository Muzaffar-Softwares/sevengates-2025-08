# Design Document

## Overview

This design extends the existing pre-commit hook (`.githooks/pre-commit`) to include automated secret scanning before Gradle checks run. The scanner will detect common credential patterns in staged files and reject commits containing secrets, preventing accidental exposure of sensitive data.

The implementation will be a bash function integrated into the existing hook script, maintaining compatibility with the current WSL delegation logic and docs-only skip behavior.

## Architecture

The secret scanner will be implemented as a bash function (`scan_for_secrets`) that executes after the docs-only check but before Gradle tasks. The architecture follows this flow:

```
Commit Attempt
    ↓
WSL Delegation Check (existing)
    ↓
/mnt Path Check (existing)
    ↓
Staged Files Detection (existing)
    ↓
Docs-Only Check (existing)
    ↓
[NEW] Secret Scanner
    ↓ (if no secrets)
Gradle Checks (existing)
    ↓
Commit Proceeds
```

The scanner will:
1. Read the list of staged files (already collected by existing hook)
2. Filter out excluded paths (fixtures, docs, binary files)
3. Use `git diff --cached` to get staged content
4. Apply regex patterns to detect secrets
5. Report findings and exit with code 1 if secrets are found

## Components and Interfaces

### Secret Scanner Function

```bash
scan_for_secrets() {
  local staged_files=("$@")
  local secrets_found=false
  
  # Returns: 0 if no secrets, 1 if secrets detected
}
```

**Inputs:**
- Array of staged file paths (from existing `git diff --cached --name-only`)

**Outputs:**
- Exit code: 0 (clean) or 1 (secrets detected)
- stderr: Formatted error messages with file paths, line numbers, secret types

### Pattern Definitions

Patterns will be defined as associative arrays for maintainability:

```bash
declare -A SECRET_PATTERNS=(
  ["GitHub PAT"]='(ghp_[a-zA-Z0-9]{36}|github_pat_[a-zA-Z0-9]{22}_[a-zA-Z0-9]{59})'
  ["AWS Access Key"]='AKIA[0-9A-Z]{16}'
  ["Generic API Key"]='[aA][pP][iI][_-]?[kK][eE][yY][_-]?[=:]\s*['\''"]?[a-zA-Z0-9]{20,}['\''"]?'
  ["Private Key"]='-----BEGIN[A-Z ]*PRIVATE KEY-----'
  ["Bearer Token"]='[bB]earer\s+[a-zA-Z0-9\-._~+/]+=*'
)
```

### Exclusion List

```bash
EXCLUDED_PATTERNS=(
  '^app/tests/fixtures/'
  '\.md$'
  '^SECURITY_INCIDENT_'
  '\.png$'
  '\.jpg$'
  '\.jar$'
  '\.so$'
)
```

### Integration Point

The scanner will be invoked in the existing pre-commit hook after the docs-only check:

```bash
if [[ "${should_run_gradle_checks}" != true ]]; then
  exit 0
fi

# NEW: Secret scanning before Gradle checks
scan_for_secrets "${staged_files[@]}"

run_with_gradle
```

## Data Models

### Detection Result

Each detected secret will be represented as:

```
{
  file_path: string,        # Relative to repo root
  line_number: integer,     # Line where secret was found
  secret_type: string,      # Key from SECRET_PATTERNS
  redacted_match: string    # First 4 + "..." + last 4 chars
}
```

### Exclusion Rule

```
{
  pattern: string,          # Regex or glob pattern
  reason: string            # Why this path is excluded (for documentation)
}
```

## Co
rrectness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

Property 1: Scanner processes all staged files
*For any* set of staged files, when a commit is attempted, the Secret Scanner should scan all non-excluded staged file content before the commit proceeds
**Validates: Requirements 1.1**

Property 2: Secret detection rejects commit with location info
*For any* file containing a secret pattern, when the Secret Scanner detects it, the hook should reject the commit and display the file path and line number
**Validates: Requirements 1.2, 4.1, 4.2**

Property 3: Multiple secrets all reported
*For any* set of files containing multiple secrets, when the Secret Scanner runs, all detected secrets should be reported before exiting
**Validates: Requirements 1.3**

Property 4: Clean content proceeds to Gradle
*For any* staged content without secret patterns, when the Secret Scanner completes, the hook should proceed to the existing Gradle checks
**Validates: Requirements 1.4**

Property 5: GitHub PAT detection
*For any* valid GitHub personal access token format (ghp_ or github_pat_), when staged in content, the Secret Scanner should detect and report it
**Validates: Requirements 2.1**

Property 6: AWS key detection
*For any* valid AWS access key format (AKIA[0-9A-Z]{16}), when staged in content, the Secret Scanner should detect and report it
**Validates: Requirements 2.2**

Property 7: Generic API key detection
*For any* string matching the generic API key pattern, when staged in content, the Secret Scanner should detect and report it
**Validates: Requirements 2.3**

Property 8: Private key detection
*For any* content containing a private key header, when staged, the Secret Scanner should detect and report it
**Validates: Requirements 2.4**

Property 9: Bearer token detection
*For any* valid Bearer token format, when staged in content, the Secret Scanner should detect and report it
**Validates: Requirements 2.5**

Property 10: Exclusion list respected
*For any* file path matching a configured exclusion pattern, when the Secret Scanner processes staged files, that file should be skipped
**Validates: Requirements 3.1**

Property 11: Excluded files with secrets not reported
*For any* excluded file containing secret patterns, when the Secret Scanner runs, those patterns should not be reported
**Validates: Requirements 3.5**

Property 12: Secret type displayed
*For any* detected secret, when the Secret Scanner reports it, the output should include the type of secret detected
**Validates: Requirements 4.3**

Property 13: Redacted preview format
*For any* detected secret, when the Secret Scanner reports it, the output should include a redacted preview showing the first and last 4 characters
**Validates: Requirements 4.4**

Property 14: Remediation instructions shown
*For any* detection scenario with secrets found, when the Secret Scanner completes, remediation instructions should be displayed
**Validates: Requirements 4.5**

Property 15: Only staged content scanned
*For any* commit attempt, when the Secret Scanner runs, it should only scan staged changes and not the entire file history
**Validates: Requirements 5.1**

Property 16: Binary files skipped
*For any* binary file in staged changes, when the Secret Scanner processes files, that binary file should be skipped
**Validates: Requirements 5.2**

Property 17: Scanner runs before Gradle
*For any* commit with code changes, when the pre-commit hook executes, the Secret Scanner should run before Gradle checks
**Validates: Requirements 5.4**

Property 18: Docs-only commits skip scanner
*For any* commit containing only documentation changes, when the pre-commit hook evaluates it, the Secret Scanner should not be invoked
**Validates: Requirements 5.5**

## Error Handling

### Secret Detection Errors

When secrets are detected, the scanner will:
1. Collect all findings before reporting (don't fail on first match)
2. Format output with clear headers and separators
3. Exit with code 1 to block the commit
4. Preserve existing hook behavior for `--no-verify` bypass

### Pattern Matching Errors

If a regex pattern is malformed:
1. Log a warning to stderr
2. Continue with remaining patterns
3. Do not block the commit due to scanner errors

### File Access Errors

If `git diff --cached` fails or a file cannot be read:
1. Log the error to stderr
2. Treat as a potential security risk and block the commit
3. Instruct the developer to investigate or use `--no-verify` if appropriate

### Performance Degradation

If scanning takes longer than expected:
1. The hook will complete (no timeout mechanism)
2. Developers can use `--no-verify` for urgent commits
3. Future optimization: parallel processing for large changesets

## Testing Strategy

### Unit Testing

Since this is a bash script, unit testing will use:
- **bats-core** (Bash Automated Testing System) for bash function testing
- Test files located in `app/src/test/bash/` (new directory)
- Mock `git` commands using bash function overrides

Unit tests will cover:
- Pattern matching accuracy for each secret type
- Exclusion logic for different path patterns
- Output formatting and redaction
- Integration with existing hook flow

### Property-Based Testing

Property-based tests will use **bats-core** with generated test data:
- **Library**: bats-core with custom generators in bash
- **Configuration**: Minimum 100 iterations per property test
- **Tagging**: Each test will reference the design property with format: `# Feature: secret-scanning-hook, Property N: <property_text>`

Property tests will verify:
- Secret detection across randomly generated token formats
- Exclusion behavior with randomly generated file paths
- Output consistency across various secret positions and file structures
- Scanner behavior with edge cases (empty files, very long lines, mixed content)

### Integration Testing

Integration tests will:
- Create temporary git repositories with staged files
- Execute the actual pre-commit hook
- Verify exit codes and output messages
- Test interaction with existing Gradle checks
- Validate WSL delegation behavior (if running on Windows)

### Test Execution

Tests will run as part of the existing CI pipeline:
```bash
# Add to .github/workflows or local check script
bats app/src/test/bash/secret-scanner.bats
```

The pre-commit hook itself will not run bats tests (to avoid recursion), but CI will validate the scanner before merging changes.

## Implementation Notes

### Bash Compatibility

- Target bash 4.0+ (available in WSL Ubuntu 24.04)
- Use `set -euo pipefail` for strict error handling
- Avoid bashisms that break in sh/dash

### Performance Considerations

- Use `git diff --cached` to get only staged content (efficient)
- Process files sequentially initially; optimize later if needed
- Skip binary files early using `git diff --cached --numstat`
- Limit regex backtracking with atomic groups where possible

### Maintenance

- Keep patterns in a clearly documented section
- Add comments explaining each pattern's purpose
- Version the exclusion list with rationale for each entry
- Document how to add new patterns in comments

### Future Enhancements

1. **Configurable patterns**: Allow `.git-secrets.yml` for custom patterns
2. **Allowlist mechanism**: Support inline comments like `# pragma: allowlist secret`
3. **Entropy detection**: Add high-entropy string detection for unknown secret formats
4. **Performance metrics**: Log scan duration for optimization tracking
5. **GitHub integration**: Report findings as commit status checks
