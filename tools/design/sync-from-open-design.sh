#!/usr/bin/env bash
# Copy the latest Open Design prototype into docs/design/ so it is versioned
# with the code and published to GitHub Pages.
#
# Overrides:
#   OD_DATA_DIR     Open Design data directory
#                   (default: ~/Library/Application Support/Open Design/namespaces/release-stable-intel/data)
#   OD_PROJECT_ID   Open Design project id (default: the Muse prototype project)
#   OD_PROJECT_DIR  copy from this project directory directly (wins over the two above)
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
DEFAULT_OD_DATA_DIR="$HOME/Library/Application Support/Open Design/namespaces/release-stable-intel/data"
DEFAULT_OD_PROJECT_ID="070874c2-546f-4c25-b71d-423cbc68da95"

if [ -n "${OD_PROJECT_DIR:-}" ]; then
  SRC="$OD_PROJECT_DIR"
else
  SRC="${OD_DATA_DIR:-$DEFAULT_OD_DATA_DIR}/projects/${OD_PROJECT_ID:-$DEFAULT_OD_PROJECT_ID}"
fi
DEST="$ROOT/docs/design"

if [ ! -f "$SRC/index.html" ]; then
  echo "Open Design prototype not found: $SRC/index.html" >&2
  echo "Set OD_PROJECT_DIR (or OD_DATA_DIR + OD_PROJECT_ID) to the project directory." >&2
  exit 1
fi

mkdir -p "$DEST/assets"
cp "$SRC/index.html" "$DEST/index.html"
if [ -f "$SRC/DESIGN.md" ]; then
  cp "$SRC/DESIGN.md" "$DEST/DESIGN.md"
else
  echo "note: $SRC/DESIGN.md not found, keeping existing docs/design/DESIGN.md"
fi
if [ -d "$SRC/assets" ]; then
  cp -R "$SRC/assets/." "$DEST/assets/"
fi

# Refresh the version link outside the phone frame (docs/design/version.json
# holds the app version + git tag this design corresponds to).
if command -v node >/dev/null 2>&1; then
  node "$ROOT/tools/design/stamp-prototype.mjs" --html "$DEST/index.html" --meta "$DEST/version.json"
else
  echo "note: node not found, skipped the version link in docs/design/index.html" >&2
fi

echo "Synced from: $SRC"
git -C "$ROOT" status --short -- docs/design
git -C "$ROOT" diff --stat -- docs/design
