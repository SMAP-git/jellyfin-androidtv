#!/usr/bin/env bash
# Applies the "Jellyfin by SMAP" patches to a clean checkout of the official
# jellyfin/jellyfin-androidtv repository (tested against commit 5e0245423).
#
# Usage:  ./patches/apply-patches.sh [path-to-jellyfin-androidtv]
# The patches must be applied in the numbered order because 03 and 04 edit
# code introduced by 01 and 03.
set -euo pipefail

PATCH_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="${1:-$(cd "$PATCH_DIR/.." && pwd)}"

cd "$REPO_DIR"

for patch in "$PATCH_DIR"/[0-9][0-9]-*.patch; do
	echo "Applying $(basename "$patch")"
	git apply --check "$patch"
	git apply "$patch"
done

# Give the debug build its own launcher name so it is easy to tell apart
sed -i 's|>Jellyfin Debug</string>|>Jellyfin by SMAP</string>|' app/src/main/res/values/strings.xml

echo "All patches applied. Build with: ./patches/build-apk.sh"
