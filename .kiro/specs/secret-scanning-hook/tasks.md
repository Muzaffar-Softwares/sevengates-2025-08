# Implementation Plan

- [x] 1. Set up bash testing infrastructure






  - Create `app/src/test/bash/` directory for bash tests
  - Install bats-core testing framework
  - Create test helper functions for git mocking
  - _Requirements: Testing Strategy_

- [ ] 2. Implement secret pattern definitions
  - [ ] 2.1 Define SECRET_PATTERNS associative array in pre-commit hook
    - Add GitHub PAT pattern (ghp_, github_pat_)
    - Add AWS access key pattern (AKIA[0-9A-Z]{16})
    - Add generic API key pattern
    - Add private key header pattern
    - Add Bearer token pattern
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5_

  - [ ] 2.2 Write property test for GitHub PAT detection
    - **Property 5: GitHub PAT detection**
    - **Validates: Requirements 2.1**

  - [ ] 2.3 Write property test for AWS key detection
    - **Property 6: AWS key detection**
    - **Validates: Requirements 2.2**

  - [ ] 2.4 Write property test for generic API key detection
    - **Property 7: Generic API key detection**
    - **Validates: Requirements 2.3**

  - [ ] 2.5 Write property test for private key detection
    - **Property 8: Private key detection**
    - **Validates: Requirements 2.4**

  - [ ] 2.6 Write property test for Bearer token detection
    - **Property 9: Bearer token detection**
    - **Validates: Requirements 2.5**

- [ ] 3. Implement file exclusion logic
  - [ ] 3.1 Define EXCLUDED_PATTERNS array in pre-commit hook
    - Add fixture directory exclusion (^app/tests/fixtures/)
    - Add markdown file exclusion (\.md$)
    - Add security incident doc exclusion (^SECURITY_INCIDENT_)
    - Add binary file exclusions (.png, .jpg, .jar, .so)
    - _Requirements: 3.1, 3.2, 3.3, 3.4_

  - [ ] 3.2 Implement should_exclude_file function
    - Check file path against all exclusion patterns
    - Return 0 for excluded, 1 for included
    - _Requirements: 3.1_

  - [ ] 3.3 Write property test for exclusion list behavior
    - **Property 10: Exclusion list respected**
    - **Validates: Requirements 3.1**

  - [ ] 3.4 Write property test for excluded files with secrets
    - **Property 11: Excluded files with secrets not reported**
    - **Validates: Requirements 3.5**

  - [ ] 3.5 Write example tests for specific exclusions
    - Test app/tests/fixtures/** exclusion
    - Test *.md exclusion
    - Test SECURITY_INCIDENT_*.md exclusion
    - _Requirements: 3.2, 3.3, 3.4_

- [ ] 4. Implement secret detection function
  - [ ] 4.1 Create scan_for_secrets bash function
    - Accept array of staged file paths as input
    - Initialize secrets_found flag
    - Return appropriate exit code
    - _Requirements: 1.1_

  - [ ] 4.2 Implement file content scanning loop
    - Use git diff --cached to get staged content
    - Skip excluded files using should_exclude_file
    - Skip binary files using git diff --numstat
    - Process each line for pattern matching
    - _Requirements: 1.1, 5.1, 5.2_

  - [ ] 4.3 Implement pattern matching logic
    - Loop through SECRET_PATTERNS
    - Apply each regex to file content
    - Collect matches with file path, line number, and type
    - _Requirements: 1.2, 2.1, 2.2, 2.3, 2.4, 2.5_

  - [ ] 4.4 Write property test for scanner processes all files
    - **Property 1: Scanner processes all staged files**
    - **Validates: Requirements 1.1**

  - [ ] 4.5 Write property test for secret detection and rejection
    - **Property 2: Secret detection rejects commit with location info**
    - **Validates: Requirements 1.2, 4.1, 4.2**

  - [ ] 4.6 Write property test for multiple secrets reporting
    - **Property 3: Multiple secrets all reported**
    - **Validates: Requirements 1.3**

  - [ ] 4.7 Write property test for clean content flow
    - **Property 4: Clean content proceeds to Gradle**
    - **Validates: Requirements 1.4**

  - [ ] 4.8 Write property test for staged content only
    - **Property 15: Only staged content scanned**
    - **Validates: Requirements 5.1**

  - [ ] 4.9 Write property test for binary file skipping
    - **Property 16: Binary files skipped**
    - **Validates: Requirements 5.2**

- [ ] 5. Implement output formatting
  - [ ] 5.1 Create format_secret_finding function
    - Display file path relative to repo root
    - Display line number
    - Display secret type
    - Implement redaction (first 4 + "..." + last 4 chars)
    - _Requirements: 4.1, 4.2, 4.3, 4.4_

  - [ ] 5.2 Create display_remediation_instructions function
    - Show how to remove the secret
    - Show how to update .gitignore
    - Show how to use --no-verify if appropriate
    - _Requirements: 4.5_

  - [ ] 5.3 Write property test for secret type display
    - **Property 12: Secret type displayed**
    - **Validates: Requirements 4.3**

  - [ ] 5.4 Write property test for redacted preview format
    - **Property 13: Redacted preview format**
    - **Validates: Requirements 4.4**

  - [ ] 5.5 Write property test for remediation instructions
    - **Property 14: Remediation instructions shown**
    - **Validates: Requirements 4.5**

- [ ] 6. Integrate scanner into pre-commit hook
  - [ ] 6.1 Add scan_for_secrets call after docs-only check
    - Place before run_with_gradle call
    - Pass staged_files array to scanner
    - Exit with scanner's exit code if secrets found
    - _Requirements: 1.1, 5.4_

  - [ ] 6.2 Ensure --no-verify bypass works
    - Verify scanner is skipped with --no-verify flag
    - Document bypass behavior in hook comments
    - _Requirements: 1.5_

  - [ ] 6.3 Write property test for scanner runs before Gradle
    - **Property 17: Scanner runs before Gradle**
    - **Validates: Requirements 5.4**

  - [ ] 6.4 Write property test for docs-only skip
    - **Property 18: Docs-only commits skip scanner**
    - **Validates: Requirements 5.5**

  - [ ] 6.5 Write example test for --no-verify bypass
    - Test that --no-verify skips scanner
    - _Requirements: 1.5_

- [ ] 7. Add error handling
  - [ ] 7.1 Implement pattern error handling
    - Catch regex errors and log warnings
    - Continue with remaining patterns on error
    - _Requirements: Error Handling_

  - [ ] 7.2 Implement file access error handling
    - Catch git diff failures
    - Block commit on file access errors
    - Display helpful error messages
    - _Requirements: Error Handling_

  - [ ] 7.3 Write unit tests for error scenarios
    - Test malformed regex patterns
    - Test git command failures
    - Test file read errors
    - _Requirements: Error Handling_

- [ ] 8. Documentation and maintenance
  - [ ] 8.1 Add inline comments to pre-commit hook
    - Document each pattern's purpose
    - Explain exclusion rationale
    - Add usage examples in comments
    - _Requirements: Implementation Notes_

  - [ ] 8.2 Update AGENTS.md with secret scanning info
    - Document the new pre-commit check
    - Explain how to add new patterns
    - Document exclusion mechanism
    - _Requirements: Implementation Notes_

  - [ ] 8.3 Update SECURITY_INCIDENT_TOKEN_EXPOSURE.md
    - Mark "pre-commit hook" prevention measure as complete
    - Reference the new scanner implementation
    - _Requirements: Introduction_

- [ ] 9. Checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.
