# Nebula Music UI reference snapshot

Copied from `combat-migration-next` into a separate reference folder. This is a snapshot for future music-module integration, not a live source directory.

## Included UI code
- `src/main/java/dev/nebulamusic/gui/`: current Music Hub screens, pages, player screen, Spotify UI, UI renderer, theme renderer, cover art, icons, audio UI sounds, diorama and supporting widgets.
- `src/main/java/dev/nebula/gui/`: legacy/parallel Nebula music GUI implementation retained separately for comparison.
- `src/main/java/dev/nebulamusic/lyrics/`: lyric model, synchronization and fetching used by the music UI.
- Selected `dev/nebulamusic/render/` classes: Air, Collage Pop, Kinetic, Sparkle Drift, Sticker Pulse, World and World 3D lyrics visuals, plus their shared font/theme/render helpers.

## Included visual resources
- `src/main/resources/assets/nebulamusic/`: Music UI textures, icons, fonts, language files, sounds, GUI assets and related resource data.
- `src/main/resources/assets/nebula/font/`: Nebula lyric font definitions used by the UI.

## Safety
All files are copied under this folder with their relative source paths preserved. Nothing in the live `src/` tree is changed, removed, or replaced. This reference folder is outside the normal Gradle source/resource roots and is not compiled or packaged automatically.
