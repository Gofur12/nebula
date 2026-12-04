#!/bin/sh
# Offline geometry checks. Requires a JDK 21 (or `java -m jdk.compiler`) and a gson jar:
#   GSON_JAR=~/.gradle/caches/.../gson-2.x.jar scripts/verify/run_cosmetic_checks.sh
set -e
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
SRC="$ROOT/src/main/java/dev/nebula/client/visual/cosmetic"
OUT="$(mktemp -d)"
: "${GSON_JAR:?set GSON_JAR to a gson jar}"
STUB="$OUT/stub/net/fabricmc/loader/api"
mkdir -p "$STUB"
cat > "$STUB/FabricLoader.java" <<'JAVA'
package net.fabricmc.loader.api;
public interface FabricLoader {
    static FabricLoader getInstance() { return () -> java.nio.file.Paths.get(System.getProperty("java.io.tmpdir")); }
    java.nio.file.Path getConfigDir();
}
JAVA
JAVAC="${JAVAC:-javac}"
$JAVAC -proc:none -cp "$GSON_JAR" -d "$OUT/classes" -sourcepath "$OUT/stub" \
  "$SRC/CosmeticMesh.java" "$SRC/CosmeticGeometryCompiler.java" "$SRC/CosmeticTransform.java" \
  "$SRC/CosmeticAttachment.java" "$SRC/CosmeticLoadoutManager.java" "$SRC/CosmeticAssetManager.java" \
  "$ROOT/scripts/verify/dev/nebula/client/visual/cosmetic/CosmeticMeshCheck.java"
java -cp "$GSON_JAR:$OUT/classes" dev.nebula.client.visual.cosmetic.CosmeticMeshCheck
