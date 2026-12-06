#!/usr/bin/env bash
# Bumps the Android version and builds a signed release app bundle (.aab),
# then opens the output folder.
#
# Usage:
#   ./scripts/release.sh            # versionCode +1, versionName patch +1 (1.0.1 -> 1.0.2)
#   ./scripts/release.sh 1.2.0      # versionCode +1, versionName set to 1.2.0
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
GRADLE_FILE="$ROOT/composeApp/build.gradle.kts"
OUTPUT_DIR="$ROOT/composeApp/build/outputs/bundle/release"

if [[ ! -f "$ROOT/keystore.properties" ]]; then
  echo "keystore.properties not found at the project root; the bundle would be unsigned." >&2
  exit 1
fi

old_code=$(grep -E '^\s*versionCode = [0-9]+' "$GRADLE_FILE" | grep -oE '[0-9]+')
old_name=$(grep -E '^\s*versionName = "' "$GRADLE_FILE" | sed -E 's/.*"(.*)".*/\1/')

new_code=$((old_code + 1))
if [[ $# -ge 1 ]]; then
  new_name="$1"
else
  IFS='.' read -r major minor patch <<< "$old_name"
  new_name="$major.$minor.$((patch + 1))"
fi

sed -i '' -E "s/(versionCode = )$old_code/\1$new_code/" "$GRADLE_FILE"
sed -i '' -E "s/(versionName = \")$old_name\"/\1$new_name\"/" "$GRADLE_FILE"
echo "Version: $old_name ($old_code) -> $new_name ($new_code)"

cd "$ROOT"
if ! ./gradlew :composeApp:bundleRelease; then
  echo "Build failed; restoring version $old_name ($old_code)." >&2
  sed -i '' -E "s/(versionCode = )$new_code/\1$old_code/" "$GRADLE_FILE"
  sed -i '' -E "s/(versionName = \")$new_name\"/\1$old_name\"/" "$GRADLE_FILE"
  exit 1
fi

echo "Built: $OUTPUT_DIR/composeApp-release.aab ($new_name, code $new_code)"
open "$OUTPUT_DIR"
