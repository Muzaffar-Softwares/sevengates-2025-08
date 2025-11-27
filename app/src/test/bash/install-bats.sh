#!/usr/bin/env bash
# Installation script for bats-core testing framework
set -euo pipefail

echo "Installing bats-core testing framework..."

# Check if bats is already installed
if command -v bats >/dev/null 2>&1; then
  echo "✓ bats is already installed: $(bats --version)"
  exit 0
fi

# Detect installation method based on available package managers
if command -v npm >/dev/null 2>&1; then
  echo "Installing bats via npm..."
  npm install -g bats
  echo "✓ bats installed successfully via npm"
elif command -v apt-get >/dev/null 2>&1; then
  echo "Installing bats via apt..."
  sudo apt-get update
  sudo apt-get install -y bats
  echo "✓ bats installed successfully via apt"
else
  echo "Installing bats from source..."
  
  # Create temporary directory
  TEMP_DIR="$(mktemp -d)"
  cd "${TEMP_DIR}"
  
  # Clone bats-core repository
  git clone https://github.com/bats-core/bats-core.git
  cd bats-core
  
  # Install to /usr/local
  sudo ./install.sh /usr/local
  
  # Clean up
  cd /
  rm -rf "${TEMP_DIR}"
  
  echo "✓ bats installed successfully from source"
fi

# Verify installation
if command -v bats >/dev/null 2>&1; then
  echo ""
  echo "Installation successful!"
  echo "Version: $(bats --version)"
  echo ""
  echo "Run tests with: bats app/src/test/bash/"
else
  echo "✗ Installation failed. Please install bats manually."
  echo "See: https://github.com/bats-core/bats-core#installation"
  exit 1
fi
