#!/usr/bin/env bash
# Rebuilds the web bundle and refreshes amvera/site with the fresh output.
# After running this: commit amvera/site/ on the release branch/PR.
# On push to master, Publish sites workflow deploys automatically
# (manual run: workflow_dispatch on master); see docs/sites-cd.md.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

cd "$ROOT_DIR"
./gradlew :webApp:jsBrowserDistribution

rm -rf "$SCRIPT_DIR/site"
mkdir -p "$SCRIPT_DIR/site"
cp -R "$ROOT_DIR/webApp/build/dist/js/productionExecutable/." "$SCRIPT_DIR/site/"

if [[ ! -f "$SCRIPT_DIR/site/sql-wasm.wasm" ]]; then
  echo "sql-wasm.wasm missing; SQLDelight worker will crash on prod" >&2
  exit 1
fi

# netlify.toml is only for Netlify; on Amvera nginx handles the proxying.
rm -f "$SCRIPT_DIR/site/netlify.toml"

# Source maps are only for debugging; drop them to keep the deploy small.
find "$SCRIPT_DIR/site" -name "*.map" -delete

echo "site/ updated. Next:"
echo "  git add amvera/site && git commit on the release branch/PR"
echo "  On push to master, Publish sites workflow deploys automatically (or workflow_dispatch on master)."
echo "  See docs/sites-cd.md"
