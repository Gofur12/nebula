# Nebula Lyrics & Music source snapshot

Copied from branch `combat-migration-next` at commit `2c1d2a5941c8ebd1c3ed19432009a761f018567f`.

This is an isolated source snapshot for review and handoff. It does not move, delete, or modify live project files.

## Included
- `lyrics-hub/`: standalone LyricsZymu source module and resources/build files.
- `src/main/java/dev/nebulamusic/`: Nebula Music module, player, lyrics, renderers, UI, and bundled decoders.
- `src/main/resources/assets/nebulamusic/` and `nebulamusic.*`: fonts, sounds, shaders, assets, metadata, and mixin configuration.
- Integrated Nebula-side lyrics/media classes under `src/main/java/dev/nebula/`.
- Lyrics font definitions and Music/Lyrics/streaming icons.

This is a source snapshot, not a standalone ready-to-build mod archive. Some classes depend on the main Nebula project, its Gradle dependencies, entrypoints, mixins, and shared packages.
