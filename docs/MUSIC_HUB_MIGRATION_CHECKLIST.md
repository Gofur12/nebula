# Music Hub / Lyrics Migration Checklist

Target: Minecraft 1.21.11, Fabric, Java 21, Nebula Client.
Source: Gofur12/Fix (main).
Target branch: music-hub-migration (based on combat-migration-next).

## Scope
- [ ] Lyrics and lyric synchronization
- [ ] Lyrics styles: Kinetic, World, World 3D, Air and other source-supported styles
- [ ] YouTube / YouTube Music source and account flow
- [ ] Spotify source, OAuth, account switching and repeatable logout/login
- [ ] Playlist browsing and management
- [ ] Music Player controls and metadata
- [ ] Local music library
- [ ] Queue management
- [ ] Cover art, title, artist, duration and playback-position HUD

Exclude unrelated streaming/chat/donation/cosmetic modules and Fix-only sky or unrelated client modules.

## Porting constraints
- [ ] Convert intermediary Minecraft names in Fix sources to Nebula's Mojang mappings.
- [ ] Keep Nebula's existing Fabric Loom build; do not transplant Fix's standalone Java build.
- [ ] Keep Nebula's mod id, entrypoints and mixin config as the sole registration.
- [ ] Merge required mixins selectively; do not overwrite Nebula's mixin JSON.
- [ ] Resolve overlaps with Nebula's renderer, HUD, screen, font and input mixins.
- [ ] Namespace resources consistently and repair font/resource identifiers.
- [ ] Add only required dependencies; avoid duplicate bundled libraries.
- [ ] Keep media/network work off the render thread and shut it down safely.

## Android / audio acceptance
- [ ] Android-compatible decoder/output path; Java Sound is not assumed available on Android.
- [ ] Native audio library loading works on supported Android ABIs and desktop.
- [ ] Selected track identity matches the decoded/played audio.
- [ ] Buffering, start, pause, resume, seek, previous/next, repeat and stop work.
- [ ] Lifecycle cleanup and repeated client start/stop work.
- [ ] Local-file access and clear failure states work.

## UI integration acceptance
- [ ] Add Music Hub to Nebula's existing navigation and both layouts.
- [ ] Reuse Nebula's theme, typography, scaling, input, animation and scrolling.
- [ ] Preserve portrait vertical scrolling and landscape horizontal module navigation.
- [ ] No duplicate sidebar/module entries.
- [ ] No regressions to Custom Sky, Cyberspace, combat, performance, premium or settings.

## Authentication and source acceptance
- [ ] OAuth callback/redirect flow works in-game where supported.
- [ ] Login -> logout -> login works without stale tokens/listeners.
- [ ] Tokens are stored privately and never logged.
- [ ] Spotify and YouTube playlist access behaves correctly.
- [ ] Search and playback resolve the same track; no unrelated-audio fallback.
- [ ] Expired/revoked tokens, network loss, rate limits and cancellation are handled.

## Verification
- [ ] Compile with Java 21 and Minecraft 1.21.11.
- [ ] Static scan for intermediary names and stale legacy package references.
- [ ] Inspect mixin application logs and resource loading.
- [ ] Build jar with GitHub Actions and inspect artifact.
- [ ] Test desktop and Android/Zalith when runtime is available.
- [ ] Record compile and runtime results separately.

## Current audit findings
- Fix media/UI source is largely decompiled Java with intermediary Minecraft symbols. Examples include class_156, class_310, class_332 and class_437.
- Fix's build.gradle is a standalone Java build, not Nebula's Fabric Loom build.
- Fix has a separate mod id, entrypoint and mixin config; these must not be imported as a second mod.
- Fix PlayerScreen is a large 126 KB screen coupled to source backends and legacy rendering helpers; it needs UI adaptation, not direct copy.
- NativeAudioPlayer imports javax.sound.sampled plus JAAD, JLayer and LWJGL/OpenAL/STB classes. Android output compatibility and dependency/ABI coverage are unverified.
- NativeMusicHub and SpotifyWeb still reference net.minecraft.class_156 and require mapping conversion.
- Nebula already owns its navigation, renderer, lifecycle and mixin architecture.

## Batch progress
- [x] Create isolated migration branch from combat-migration-next.
- [x] Record full-scope migration checklist.
- [x] Audit source tree and identify major porting blockers.
- [x] Copy the original 72/90 Java source files from Fix into the same package paths in Nebula.
- [x] Copy all 189/189 files under assets/lyricszymu (fonts, icon, localization, textures, shaders, and UI audio).
- [x] Add the Music Hub navigation entry in Nebula.
- [ ] Integrate LyricsZymu lifecycle initialization into NebulaClient without registering a second mod entrypoint.
- [ ] Convert the 72 copied Java files from intermediary Minecraft symbols to Nebula's official Mojang mappings.
- [ ] Selectively adapt required source mixins into Nebula's existing mixin classes; do not import Fix's mixin config wholesale.
- [ ] Integrate resource identifiers and verify font/sound/resource loading.
- [ ] Resolve dependency and Android audio backend compatibility.
- [ ] Verify queue, playlist, Spotify, YouTube, local music, and exact-track playback.
- [ ] Build and runtime verification.

## Verified branch state (2026-12-18)
- Latest migration commit: 77f02920587e9416658e122494c5d3f7075616b3.
- Source audit: 280 relevant Fix files = 90 Java files + 189 asset files + 1 separate mixin config.
- Target currently contains 72/90 Java files and 189/189 asset files.
- Deliberately not copied: Fix's separate ClientModInitializer entrypoint, optional Mod Menu entry, standalone mixin config, and source mixin classes. These require selective integration because Nebula already owns lifecycle and overlapping mixins.
- The first Actions run observed during migration failed during Java compilation. Its diagnostics include intermediary names such as class_2960, class_332 and class_310 and were produced before the later media/render source batches and full asset import. A fresh build is still required after mapping conversion.
- No functional playback, OAuth, Android audio, or runtime acceptance is claimed yet.

Status: source and asset import substantially complete; mapping, lifecycle, mixin, dependency, build and runtime work remain.
