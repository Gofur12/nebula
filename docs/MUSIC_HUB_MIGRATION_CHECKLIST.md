# Music Hub / Lyrics Migration Checklist

Target: Minecraft 1.21.11, Fabric, Java 21, Nebula Client.
Source: Gofur12/Fix (main).
Target branch: music-hub-migration (based on combat-migration-next).

This migration is an in-client integration. Do not add a second Fabric mod id, entrypoint, Mod Menu entry, or independent application.

## Scope
- [ ] Lyrics and lyric synchronization
- [ ] Lyrics styles: Kinetic, World, World 3D, Air and other source-supported styles
- [ ] YouTube / YouTube Music source and account flow
- [ ] Spotify source, OAuth, account switching and logout/login repetition
- [ ] Playlist browsing and management
- [ ] Music Player controls and metadata
- [ ] Local music library
- [ ] Queue management
- [ ] Cover art, title, artist, duration and playback position HUD

Exclude unrelated streaming/chat/donation/cosmetic modules and any Fix-only sky or unrelated client modules.

## Porting constraints
- [ ] Convert intermediary Minecraft names in Fix sources to the official Mojang mappings used by Fabric Loom in Nebula.
- [ ] Keep Nebula's existing Gradle/Loom setup; do not transplant Fix's standalone Java build.
- [ ] Keep Nebula's fabric.mod.json id, entrypoints and mixin config as the sole mod registration.
- [ ] Merge only required mixins; never replace Nebula's mixin JSON wholesale.
- [ ] Resolve overlaps with Nebula's existing LevelRenderer, HUD, screen, font and input mixins.
- [ ] Namespace migrated resources consistently and repair font/resource identifiers.
- [ ] Add only required dependencies; avoid duplicate or unnecessary bundled libraries.
- [ ] Ensure all media/network work is off the render thread and safely shut down.

## Android / audio acceptance
- [ ] Verify Android-compatible decoder/output path; do not assume Java Sound is available on Android.
- [ ] Verify native audio library loading on supported Android ABIs and desktop.
- [ ] Confirm selected track identity matches the audio actually decoded and played.
- [ ] Verify buffering, start, pause, resume, seek, previous/next, repeat and stop.
- [ ] Verify lifecycle cleanup, thread interruption and repeated client start/stop behavior.
- [ ] Verify local-file permissions and user-visible failure states.

## UI integration acceptance
- [ ] Add Music Hub to Nebula's existing Page navigation and both layouts.
- [ ] Reuse Nebula's theme, typography, scaling, input, animation and scrolling systems.
- [ ] Keep portrait vertical scrolling and landscape horizontal module navigation behavior intact.
- [ ] No duplicate sidebar/module entries.
- [ ] No changes to Custom Sky, Cyberspace, combat, performance, premium or existing settings pages.

## Authentication and source acceptance
- [ ] OAuth callback/redirect handling works in the in-game flow where supported.
- [ ] Login -> logout -> login can be repeated without stale tokens or listeners.
- [ ] Token storage is private and does not log secrets.
- [ ] Spotify and YouTube playlist ownership/public playlist access is correct.
- [ ] Search and playback resolve the same track; no unrelated audio fallback.
- [ ] Handle expired/revoked tokens, network loss, rate limits and cancellation.

## Verification
- [ ] Compile with Java 21 and Minecraft 1.21.11.
- [ ] Run static checks for stale intermediary names and unresolved legacy package references.
- [ ] Inspect mixin application logs and resource loading.
- [ ] Build the jar with GitHub Actions and inspect the artifact.
- [ ] Test on desktop and Android/Zalith where runtime access is available.
- [ ] Record each verified test separately; a successful compile is not proof of runtime audio/authentication.

## Current audit findings
- Fix's source uses intermediary names such as class_310/class_437 and cannot be copied directly into Nebula's Mojang-mapped Loom project.
- Fix's build.gradle is a standalone Java build and must not replace Nebula's Loom build.
- Fix has its own mod id/entrypoint/mixin config; these must not be imported as a second mod.
- Nebula already has a LevelRendererMixin and its own UI/page architecture. Mixin and UI integration must be selective.
- Fix MediaManager depends on multiple backends and NativeAudioPlayer; Android compatibility and dependency completeness require a full source/dependency audit before activation.

Status: audit baseline recorded. No functional migration is claimed by this checklist.
