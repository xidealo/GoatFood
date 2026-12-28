#!/usr/bin/env bash
# Rebuilds the landing bundle and refreshes landingamvera/site with the fresh output.
# After running this: commit landingamvera/ on the release branch/PR.
# On push to master, Publish sites workflow deploys automatically
# (manual run: workflow_dispatch on master); see docs/sites-cd.md.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
LANDING_DIR="$ROOT_DIR/landing"

cd "$LANDING_DIR"
npm ci
npm run build

rm -rf "$SCRIPT_DIR/site"
mkdir -p "$SCRIPT_DIR/site"
cp -R "$LANDING_DIR/dist/." "$SCRIPT_DIR/site/"

# Source maps are only for debugging; drop them to keep the deploy small.
find "$SCRIPT_DIR/site" -name "*.map" -delete

echo "landingamvera/site/ updated. Next:"
echo "  git add landingamvera/ && git commit on the release branch/PR"
echo "  On push to master, Publish sites workflow deploys automatically (or workflow_dispatch on master)."
echo "  See docs/sites-cd.md"
