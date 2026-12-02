#!/usr/bin/env bash
# Local/dev build entrypoint. Keeps the Gradle cache inside the project.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
# shellcheck disable=SC1091
source "$ROOT/.toolchain/env.sh"
cd "$ROOT"
exec "$NOVA_ROOT/.toolchain/gradle/bin/gradle" \
  --no-daemon \
  -Pandroid.aapt2FromMavenOverride="$AAPT2_BIN" \
  "$@"
