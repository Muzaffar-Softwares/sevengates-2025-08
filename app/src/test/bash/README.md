# Bash Testing Infrastructure

This directory contains bash tests for the pre-commit hook secret scanner using the bats-core testing framework.

## Installation

### Installing bats-core

bats-core is required to run these tests. Install it using one of the following methods:

#### Option 1: Using npm (Recommended for CI)
```bash
npm install -g bats
```

#### Option 2: Using apt (Ubuntu/Debian)
```bash
sudo apt-get update
sudo apt-get install bats
```

#### Option 3: Using git submodule (Project-local)
```bash
git submodule add https://github.com/bats-core/bats-core.git test/bats
git submodule update --init --recursive
```

#### Option 4: Manual installation
```bash
git clone https://github.com/bats-core/bats-core.git
cd bats-core
sudo ./install.sh /usr/local
```

### Verify Installation
```bash
bats --version
# Should output: Bats 1.x.x
```

## Running Tests

### Run all bash tests
```bash
bats app/src/test/bash/
```

### Run a specific test file
```bash
bats app/src/test/bash/secret_scanner_test.bats
```

### Run with verbose output
```bash
bats -t app/src/test/bash/
```

### Run with TAP output (for CI)
```bash
bats --formatter tap app/src/test/bash/
```

## Test Structure

- `test_helper.bash` - Common test utilities and git mocking functions
- `*_test.bats` - Test files (to be created for each component)

## Writing Tests

Tests follow the bats-core syntax:

```bash
#!/usr/bin/env bats

load test_helper

@test "description of test" {
  # Setup
  mock_git_staged_files "file1.txt" "file2.kt"
  
  # Execute
  run some_function
  
  # Assert
  [ "$status" -eq 0 ]
  [[ "$output" =~ "expected string" ]]
}
```

## Test Helpers

The `test_helper.bash` file provides:

- `setup()` / `teardown()` - Automatic test isolation
- `mock_git_diff_cached()` - Mock git diff output
- `mock_git_staged_files()` - Mock staged file list
- `mock_git_numstat()` - Mock binary file detection
- `create_test_file()` - Create test files in temp directory
- `assert_contains()` - Assert string contains substring
- `assert_not_contains()` - Assert string does not contain substring
- `assert_exit_code()` - Assert exit code matches expected
- `generate_github_pat()` - Generate test GitHub tokens
- `generate_aws_key()` - Generate test AWS keys
- `generate_api_key()` - Generate test API keys
- `generate_bearer_token()` - Generate test Bearer tokens
- `generate_private_key_header()` - Generate test private key headers

## CI Integration

Add to your CI workflow:

```yaml
- name: Install bats
  run: npm install -g bats

- name: Run bash tests
  run: bats app/src/test/bash/
```

## References

- [bats-core documentation](https://bats-core.readthedocs.io/)
- [bats-core GitHub](https://github.com/bats-core/bats-core)
