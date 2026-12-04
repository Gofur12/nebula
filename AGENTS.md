# Nebula Client — workspace notes

## Build environment (verified 2026-12-03)
- No JDK/Gradle wrapper committed. JDK 21 (Temurin) and Gradle 9.2.1 are unpacked in `/tmp` (`/tmp/jdk21`, `/tmp/gradle-9.2.1`); these are not backed up.
- `gradle compileJava` currently fails before compilation: the sandbox resolves `maven.fabricmc.net` to IPv6 only and the egress path is IPv4-only, so Loom and Minecraft mappings cannot resolve. This is an environment/network fault, not a source fault.
- CI (`.github/workflows`) runs `./gradlew clean build` on a normal GitHub runner with IPv4, so compile verification belongs there until egress is fixed.
- `src/main/java/javac.*.args` are leftover absolute-path javac argfiles from an out-of-tree `/tmp/out` compile; do not treat them as build config.

## Visual system fixes landed
- Removed all `java.awt.Color` use (desktop-only, absent/unsafe under Android GLUES) from `CosmeticTrail` and `VisualPage`; replaced with `net.minecraft.util.Mth.hsvToRgb`.
- Known remaining visual defects and the intended fix are written up in `docs/VISUAL_REPAIR_AUDIT.md`.
