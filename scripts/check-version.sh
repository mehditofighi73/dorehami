#!/usr/bin/env bash
set -euo pipefail

GRADLE_FILE="app/build.gradle.kts"
README_FILE="README.md"

VERSION_NAME="$(sed -nE 's/^[[:space:]]*versionName = "([^"]+)".*/\1/p' "$GRADLE_FILE" | head -n 1)"
VERSION_CODE="$(sed -nE 's/^[[:space:]]*versionCode = ([0-9]+).*/\1/p' "$GRADLE_FILE" | head -n 1)"
README_VERSION_NAME="$(awk '/^- Version name:/ { gsub(/[^0-9.]/, ""); print; exit }' "$README_FILE")"
README_VERSION_CODE="$(awk '/^- Version code:/ { gsub(/[^0-9]/, ""); print; exit }' "$README_FILE")"

if [[ -z "$VERSION_NAME" || -z "$VERSION_CODE" ]]; then
  echo "::error::Could not read versionName/versionCode from $GRADLE_FILE"
  exit 1
fi

if [[ "$README_VERSION_NAME" != "$VERSION_NAME" ]]; then
  echo "::error::README Version name ($README_VERSION_NAME) does not match Gradle ($VERSION_NAME)"
  exit 1
fi
if [[ "$README_VERSION_CODE" != "$VERSION_CODE" ]]; then
  echo "::error::README Version code ($README_VERSION_CODE) does not match Gradle ($VERSION_CODE)"
  exit 1
fi

echo "Version metadata is consistent: $VERSION_NAME ($VERSION_CODE)"
