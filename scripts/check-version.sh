#!/usr/bin/env bash
set -euo pipefail

GRADLE_FILE="app/build.gradle.kts"
README_FILE="README.md"

VERSION_NAME="$(sed -nE 's/^[[:space:]]*versionName = "([^"]+)".*/\1/p' "$GRADLE_FILE" | head -n 1)"
VERSION_CODE="$(sed -nE 's/^[[:space:]]*versionCode = ([0-9]+).*/\1/p' "$GRADLE_FILE" | head -n 1)"

if [[ -z "$VERSION_NAME" || -z "$VERSION_CODE" ]]; then
  echo "::error::Could not read versionName/versionCode from $GRADLE_FILE"
  exit 1
fi

grep -Fq -- "- Version name: `$VERSION_NAME`" "$README_FILE" || {
  echo "::error::README Version name does not match Gradle ($VERSION_NAME)"
  exit 1
}
grep -Fq -- "- Version code: `$VERSION_CODE`" "$README_FILE" || {
  echo "::error::README Version code does not match Gradle ($VERSION_CODE)"
  exit 1
}

echo "Version metadata is consistent: $VERSION_NAME ($VERSION_CODE)"
