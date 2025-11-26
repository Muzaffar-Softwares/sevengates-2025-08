#!/usr/bin/env bash
# Verification script to check bash testing infrastructure setup
set -euo pipefail

echo "Verifying bash testing infrastructure..."
echo ""

# Check if bats is installed
if command -v bats >/dev/null 2>&1; then
  echo "✓ bats-core is installed: $(bats --version)"
else
  echo "✗ bats-core is NOT installed"
  echo "  Run: bash app/src/test/bash/install-bats.sh"
  exit 1
fi

# Check if test files exist
echo ""
echo "Checking test infrastructure files..."

files=(
  "app/src/test/bash/test_helper.bash"
  "app/src/test/bash/test_infrastructure.bats"
  "app/src/test/bash/README.md"
  "app/src/test/bash/install-bats.sh"
)

all_exist=true
for file in "${files[@]}"; do
  if [ -f "${file}" ]; then
    echo "✓ ${file}"
  else
    echo "✗ ${file} NOT FOUND"
    all_exist=false
  fi
done

if [ "${all_exist}" = false ]; then
  echo ""
  echo "Some files are missing. Please check the setup."
  exit 1
fi

# Try to run the infrastructure tests
echo ""
echo "Running infrastructure tests..."
echo ""

if bats app/src/test/bash/test_infrastructure.bats; then
  echo ""
  echo "✓ All infrastructure tests passed!"
  echo ""
  echo "Bash testing infrastructure is ready to use."
  echo "Run tests with: bats app/src/test/bash/"
else
  echo ""
  echo "✗ Some infrastructure tests failed."
  echo "Please review the output above."
  exit 1
fi
