#!/usr/bin/env bash
# Builds the debug APK and copies it next to this script as Jellyfin_by_SMAP.apk.
#
# Requirements: JDK 21 and an Android SDK with platform 37.1 + build-tools 37.
# Point JAVA_HOME and ANDROID_HOME at them before running, for example:
#   export JAVA_HOME=~/.jdks/jdk-21.0.13.1+2 ANDROID_HOME=~/Android/Sdk
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
OUT="${1:-$SCRIPT_DIR/Jellyfin_by_SMAP.apk}"

cd "$REPO_DIR"

if [[ -n "${ANDROID_HOME:-}" && ! -f local.properties ]]; then
	echo "sdk.dir=$ANDROID_HOME" > local.properties
fi

./gradlew assembleDebug

APK="$(ls -t app/build/outputs/apk/debug/*.apk | head -n 1)"
cp "$APK" "$OUT"
echo "APK written to $OUT"
echo "Install with: \$ANDROID_HOME/platform-tools/adb install -r \"$OUT\""
