#!/usr/bin/env bats
# Test file to verify bash testing infrastructure is working correctly

load test_helper

@test "test_helper loads successfully" {
  # This test verifies that the test helper can be loaded
  [ -n "${TEST_TEMP_DIR}" ]
}

@test "setup creates temporary directory" {
  # Verify that setup() creates a temp directory
  [ -d "${TEST_TEMP_DIR}" ]
}

@test "create_test_file creates files in temp directory" {
  # Test the create_test_file helper
  create_test_file "test.txt" "hello world"
  
  [ -f "${TEST_TEMP_DIR}/test.txt" ]
  content="$(cat "${TEST_TEMP_DIR}/test.txt")"
  [ "${content}" = "hello world" ]
}

@test "assert_contains works correctly" {
  run assert_contains "hello world" "world"
  [ "$status" -eq 0 ]
  
  run assert_contains "hello world" "missing"
  [ "$status" -eq 1 ]
}

@test "assert_not_contains works correctly" {
  run assert_not_contains "hello world" "missing"
  [ "$status" -eq 0 ]
  
  run assert_not_contains "hello world" "world"
  [ "$status" -eq 1 ]
}

@test "assert_exit_code works correctly" {
  run assert_exit_code 0 0
  [ "$status" -eq 0 ]
  
  run assert_exit_code 0 1
  [ "$status" -eq 1 ]
}

@test "generate_github_pat creates valid format" {
  token="$(generate_github_pat)"
  
  # Should start with ghp_
  [[ "${token}" =~ ^ghp_ ]]
  
  # Should be at least 40 characters
  [ "${#token}" -ge 40 ]
}

@test "generate_aws_key creates valid format" {
  key="$(generate_aws_key)"
  
  # Should start with AKIA
  [[ "${key}" =~ ^AKIA ]]
  
  # Should be exactly 20 characters
  [ "${#key}" -eq 20 ]
}

@test "generate_api_key creates valid format" {
  key="$(generate_api_key)"
  
  # Should start with api_key=
  [[ "${key}" =~ ^api_key= ]]
  
  # Should be at least 40 characters
  [ "${#key}" -ge 40 ]
}

@test "generate_bearer_token creates valid format" {
  token="$(generate_bearer_token)"
  
  # Should start with Bearer
  [[ "${token}" =~ ^Bearer ]]
  
  # Should be at least 47 characters (Bearer + space + 40 chars)
  [ "${#token}" -ge 47 ]
}

@test "generate_private_key_header creates valid format" {
  header="$(generate_private_key_header)"
  
  # Should match private key header pattern
  [[ "${header}" =~ "BEGIN RSA PRIVATE KEY" ]]
}

@test "mock_git_staged_files mocks git command" {
  mock_git_staged_files "file1.txt" "file2.kt"
  
  run git diff --cached --name-only
  [ "$status" -eq 0 ]
  [[ "$output" =~ "file1.txt" ]]
  [[ "$output" =~ "file2.kt" ]]
}

@test "mock_git_diff_cached mocks git diff output" {
  mock_git_diff_cached "test content" 0
  
  run git diff --cached
  [ "$status" -eq 0 ]
  [ "$output" = "test content" ]
}

@test "mock_git_diff_cached respects exit code" {
  mock_git_diff_cached "error" 1
  
  run git diff --cached
  [ "$status" -eq 1 ]
  [ "$output" = "error" ]
}

@test "mock_git_numstat detects binary files" {
  mock_git_numstat "image.png" true
  
  run git diff --cached --numstat
  [ "$status" -eq 0 ]
  [[ "$output" =~ ^-[[:space:]]+-[[:space:]]+image.png ]]
}

@test "mock_git_numstat detects text files" {
  mock_git_numstat "file.txt" false
  
  run git diff --cached --numstat
  [ "$status" -eq 0 ]
  [[ "$output" =~ ^[0-9]+[[:space:]]+[0-9]+[[:space:]]+file.txt ]]
}
