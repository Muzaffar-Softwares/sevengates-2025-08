#!/usr/bin/env bash
# Test helper functions for bash tests
# Provides git mocking and common test utilities

# Setup function called before each test
setup() {
  # Create a temporary directory for test isolation
  TEST_TEMP_DIR="$(mktemp -d)"
  export TEST_TEMP_DIR
  
  # Save original PATH and functions
  export ORIGINAL_PATH="${PATH}"
  
  # Initialize mock tracking
  export GIT_MOCK_CALLS=()
  export GIT_DIFF_OUTPUT=""
  export GIT_DIFF_EXIT_CODE=0
}

# Teardown function called after each test
teardown() {
  # Clean up temporary directory
  if [[ -n "${TEST_TEMP_DIR}" && -d "${TEST_TEMP_DIR}" ]]; then
    rm -rf "${TEST_TEMP_DIR}"
  fi
  
  # Restore PATH
  export PATH="${ORIGINAL_PATH}"
  
  # Clear mock tracking
  unset GIT_MOCK_CALLS
  unset GIT_DIFF_OUTPUT
  unset GIT_DIFF_EXIT_CODE
}

# Mock git command for testing
# Usage: mock_git_diff_cached <output> [exit_code]
mock_git_diff_cached() {
  local output="${1}"
  local exit_code="${2:-0}"
  
  export GIT_DIFF_OUTPUT="${output}"
  export GIT_DIFF_EXIT_CODE="${exit_code}"
  
  # Create a mock git function
  git() {
    GIT_MOCK_CALLS+=("$*")
    
    if [[ "$1" == "diff" && "$2" == "--cached" ]]; then
      echo "${GIT_DIFF_OUTPUT}"
      return "${GIT_DIFF_EXIT_CODE}"
    elif [[ "$1" == "rev-parse" && "$2" == "--show-toplevel" ]]; then
      echo "${TEST_TEMP_DIR}"
      return 0
    fi
    
    # Default: call real git for other commands
    command git "$@"
  }
  export -f git
}

# Mock git diff --cached --name-only
# Usage: mock_git_staged_files <file1> <file2> ...
mock_git_staged_files() {
  local files=("$@")
  
  git() {
    GIT_MOCK_CALLS+=("$*")
    
    if [[ "$1" == "diff" && "$2" == "--cached" && "$3" == "--name-only" ]]; then
      printf '%s\n' "${files[@]}"
      return 0
    elif [[ "$1" == "diff" && "$2" == "--cached" ]]; then
      # Return staged content for specific files
      echo "${GIT_DIFF_OUTPUT}"
      return "${GIT_DIFF_EXIT_CODE}"
    elif [[ "$1" == "rev-parse" && "$2" == "--show-toplevel" ]]; then
      echo "${TEST_TEMP_DIR}"
      return 0
    fi
    
    command git "$@"
  }
  export -f git
}

# Mock git diff --cached --numstat for binary detection
# Usage: mock_git_numstat <file> <is_binary>
mock_git_numstat() {
  local file="${1}"
  local is_binary="${2:-false}"
  
  git() {
    GIT_MOCK_CALLS+=("$*")
    
    if [[ "$1" == "diff" && "$2" == "--cached" && "$3" == "--numstat" ]]; then
      if [[ "${is_binary}" == "true" ]]; then
        echo "-	-	${file}"
      else
        echo "10	5	${file}"
      fi
      return 0
    fi
    
    command git "$@"
  }
  export -f git
}

# Create a test file with content
# Usage: create_test_file <path> <content>
create_test_file() {
  local path="${1}"
  local content="${2}"
  
  local dir="$(dirname "${TEST_TEMP_DIR}/${path}")"
  mkdir -p "${dir}"
  echo "${content}" > "${TEST_TEMP_DIR}/${path}"
}

# Assert that a string contains a substring
# Usage: assert_contains <haystack> <needle>
assert_contains() {
  local haystack="${1}"
  local needle="${2}"
  
  if [[ "${haystack}" != *"${needle}"* ]]; then
    echo "Expected to find '${needle}' in output" >&2
    echo "Actual output: ${haystack}" >&2
    return 1
  fi
}

# Assert that a string does not contain a substring
# Usage: assert_not_contains <haystack> <needle>
assert_not_contains() {
  local haystack="${1}"
  local needle="${2}"
  
  if [[ "${haystack}" == *"${needle}"* ]]; then
    echo "Expected NOT to find '${needle}' in output" >&2
    echo "Actual output: ${haystack}" >&2
    return 1
  fi
}

# Assert exit code equals expected value
# Usage: assert_exit_code <expected> <actual>
assert_exit_code() {
  local expected="${1}"
  local actual="${2}"
  
  if [[ "${actual}" -ne "${expected}" ]]; then
    echo "Expected exit code ${expected}, got ${actual}" >&2
    return 1
  fi
}

# Generate a random GitHub PAT token
# Usage: generate_github_pat
generate_github_pat() {
  local prefix="${1:-ghp_}"
  local length="${2:-36}"
  # Generate 3x the needed length to ensure enough characters remain after filtering
  echo "${prefix}$(head -c $((length * 3)) /dev/urandom | base64 | tr -dc 'a-zA-Z0-9' | head -c ${length})"
}

# Generate a random AWS access key
# Usage: generate_aws_key
generate_aws_key() {
  # Generate 3x the needed length to ensure enough characters remain after filtering
  echo "AKIA$(head -c 48 /dev/urandom | base64 | tr -dc 'A-Z0-9' | head -c 16)"
}

# Generate a random API key
# Usage: generate_api_key
generate_api_key() {
  local length="${1:-32}"
  # Generate 3x the needed length to ensure enough characters remain after filtering
  echo "api_key=$(head -c $((length * 3)) /dev/urandom | base64 | tr -dc 'a-zA-Z0-9' | head -c ${length})"
}

# Generate a Bearer token
# Usage: generate_bearer_token
generate_bearer_token() {
  local length="${1:-40}"
  # Generate 2x the needed length to ensure enough characters remain after filtering
  # (Bearer tokens allow more characters, so 2x should be sufficient)
  echo "Bearer $(head -c $((length * 2)) /dev/urandom | base64 | tr -dc 'a-zA-Z0-9._~+/-' | head -c ${length})"
}

# Generate a private key header
# Usage: generate_private_key_header
generate_private_key_header() {
  echo "-----BEGIN RSA PRIVATE KEY-----"
}
