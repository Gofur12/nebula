# LyricsZymu audio backend audit

Branch target: `combat-migration-next`  
Target runtime: Minecraft 1.21.11 / Fabric / Java 21, including Android through Zalith Launcher and Mobile GLUES.

## Findings from the reference source

### 1. NativeAudioPlayer is not a safe drop-in

Reference: `lyricszymu-src/src/main/java/Dev/lyricszymu/media/NativeAudioPlayer.java`

The source player combines several unrelated responsibilities in one singleton:

- Queue navigation, repeat/shuffle, seek, playback state and duration estimation.
- OpenAL source/buffer management through LWJGL `AL10` / `ALC10`.
- STB Vorbis decoding and JavaLayer MP3 decoding.
- JAAD AAC/MP4 demux/decode.
- Temporary stream/file handling and cover fetching.
- A direct reference to `StreamBridgeManager` from its skip/queue completion path.

Copying this class would also copy an unwanted Stream Bridge coupling. It would additionally assume that the Minecraft process exposes the expected OpenAL/STB native bindings and that their native binaries are available for the user's Android ABI. That is not established by the source ZIP or by a Java 21 compile.

**Decision:** do not copy or instantiate this class in Nebula. Reuse its platform-neutral behavioral ideas (track generation, queue snapshots, playback clock separation) only after separating them from codecs, OpenAL, and Stream Bridge.

### 2. The reference media manager is primarily a metadata bridge

Reference: `MediaManager.java`, `MediaBackend.java`, `SmtcBackend.java`, `MobileBridgeBackend.java`.

- `MediaManager` polls a backend, maintains track metadata and interpolates position for lyrics.
- `SmtcBackend` chooses Windows SMTC or the mobile bridge.
- `MobileBridgeBackend` receives now-playing state and control commands over localhost/files; it is not an in-process YouTube audio decoder/player.
- `WinSmtcBackend` is Windows-specific and is not a portable Android playback implementation.

The mobile bridge may be useful for external-player metadata/control, but it does not satisfy the requirement that a selected YouTube Music result itself starts audio inside Nebula.

### 3. NativeMusicHub is a catalog/network subsystem, not proof of playback

Reference: `NativeMusicHub.java`.

It combines search, provider resolution, playlist metadata, HTTP clients and playback hand-off to `NativeAudioPlayer`. It also imports `java.net.http.HttpClient`, which must not be assumed available on Android simply because the mod targets Java 21 bytecode. Porting the entire hub would also bring unrelated source behavior and tightly coupled static state.

**Decision:** continue using Nebula's existing provider-specific search, resolver, playlist and OAuth adapters; do not transplant the complete LyricsZymu application hub.

## Current Nebula implementation boundary

- `YouTubeMusicSearch` and `YouTubeMusicQueue`: catalog results and queue navigation.
- `YouTubeAudioResolver`: resolves only directly exposed HTTPS audio URLs. It deliberately rejects `signatureCipher`-only formats.
- `MusicHubController`: orchestrates provider state and Spotify playback API.
- `LyricsService`: asynchronous LRCLIB, NetEase and Musixmatch lyric lookup.
- `RemoteImageCache` / `MusicTextureCache`: background download/cache and render-thread texture registration.

A resolved URL is not a player. No claim is made here that YouTube audio currently plays inside Nebula.

## Dependency and compatibility decision

| Source component | Observed dependency/coupling | Port decision |
|---|---|---|
| NativeAudioPlayer | LWJGL OpenAL, STB, JavaLayer, JAAD, StreamBridgeManager | Do not copy; split and validate per-platform backend first |
| MediaManager | LyricsZymu config/logging, NativeAudioPlayer, SpotifyWeb, NativeMusicHub | Port concepts only; Nebula owns lifecycle/state |
| MobileBridgeBackend | localhost sockets, filesystem bridge protocol | Optional external metadata bridge only; not internal audio playback |
| SmtcBackend / WinSmtcBackend | Windows SMTC APIs | Exclude from Android playback path |
| NativeMusicHub | Java HttpClient, provider-specific network code, static global state | Keep Nebula's async adapters; port only individually audited algorithms |
| PlaylistManager | FabricLoader config path, source-specific track model | Nebula's provider-aware persistent store remains authoritative |

No new native or codec dependency is introduced by this audit.

## Next implementation gate

Before adding an in-process player, establish a backend that:
1. Can consume a resolved HTTPS stream without downloading the whole track.
2. Exposes play, pause, seek, stop, duration and monotonic position.
3. Runs decoding/network work off the render thread.
4. Has a verified Android ABI/runtime path on Zalith, or explicitly reports unsupported.
5. Has no Stream Bridge, Windows-only SMTC, or duplicate client lifecycle dependency.

Until that gate is met, keep YouTube resolution distinct from playback and report the limitation accurately.
