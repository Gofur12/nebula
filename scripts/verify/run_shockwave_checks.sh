#!/bin/sh
# Offline shockwave sizing checks (no Minecraft needed). JAVAC defaults to `javac`.
set -e
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
OUT="$(mktemp -d)"
${JAVAC:-javac} -proc:none -d "$OUT" "$ROOT/src/main/java/dev/nebula/server/ShockwaveMath.java" \
  "$ROOT/scripts/verify/dev/nebula/server/ShockwaveMathCheck.java"
java -cp "$OUT" dev.nebula.server.ShockwaveMathCheck
