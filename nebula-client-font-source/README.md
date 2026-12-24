# Nebula Client font source snapshot

Copied from branch `combat-migration-next` at commit `96bf8d4e72f021e67f0ce99584edf0d8f5542128`.

This folder is an isolated copy for font debugging/review. It does not modify, move, or delete the live project files.

Included:
- Nebula Client font manager and font selection enum/classes.
- Global font rendering and font smoothing mixins.
- Nebula Client font JSON definitions and TTF assets.
- Font license notes and the local font validation/generation script.
- Mixin configuration and LanguageManager context needed to trace global text rendering.

Scope deliberately excludes the separate Nebula Music / Lyrics font system. This is a source snapshot, not a standalone buildable module; the code depends on the main Nebula project and Minecraft/Fabric classes.
