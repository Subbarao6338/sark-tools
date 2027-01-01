#!/usr/bin/env bash
set -euo pipefail
echo "Building unified static Sark Tools + System Tools web bundle..."
rm -rf build
mkdir -p build
cp -r src/* build/
echo "Build complete: build/ contains $(ls -1 build | wc -l) files."
