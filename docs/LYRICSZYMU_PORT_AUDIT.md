# LyricsZymu → Nebula port audit

Audit target: `combat-migration-next`, source snapshot in `lyricszymu-src/`.
Target runtime: Minecraft 1.21.11, Fabric, Java 21; Android/Zalith/Mobile GLUES is a first-class compatibility constraint.

## Source inventory and dependency map

| Area | Source entry points | Dependencies / coupling | Port decision |
|---|---|---|---|
| Media orchestration | `media/MediaManager.java`, `MediaBackend.java`, `Track.java` | ConfigManager, LyricsFetcher, backend selection and client lifecycle | Adapt model/orchestration contracts; do not bring the LyricsZymu app lifecycle across. |
| YouTube Music | `media/NativeMusicHub.java` | Gson, HttpURLConnection plus Java 11 `java.net.http`, FabricLoader config, Minecraft browser opener, LyricsFetcher, NativeAudioPlayer | Reuse search/metadata parsing concepts. Replace Java HttpClient paths with Android-safe HTTP; separate catalog resolution from audio output. |
| Audio decode/output | `media/NativeAudioPlayer.java` | JLayer, JAAD, LWJGL OpenAL/ALC, STBVorbis, MemoryUtil, filesystem temp files; direct StreamBridgeManager calls | Do not copy wholesale. Extract queue/clock/control semantics only after removing stream-bridge coupling. Validate OpenAL on Android/Mobile GLUES before selecting this output path. |
| Spotify | `media/SpotifyWeb.java`, `app/lyrics/SpotifyClient.java` | OAuth PKCE, local ServerSocket callback, `java.net.http.HttpClient`, Minecraft external-browser API, token/config persistence | Preserve real OAuth/token semantics. Replace HttpClient for Android; keep callback/state validation and explicit account/device capability states. |
| Lyrics fetch | `lyrics/LyricsFetcher.java`, `lyrics/Lyrics.java`, `media/TitleCleaner.java` | Gson and shared HTTP helper; LRCLIB plus alternate providers and rich timestamp formats | Port provider ordering, matching/scoring, rich timestamp parsing and no-lyrics behavior into Nebula service; retain bounded async/cache behavior. |
| Lyrics visual styles | Seven requested classes under `render/` | Lyrics, MediaManager, LZConfig, Anim/Col, Minecraft render types, JOML, mixin accessors and shader/render state | Adapt each renderer separately to MC 1.21.11/Nebula render lifecycle; do not transplant old UI/config/event registrations. |
| Artwork | `gui/HubThumbCache.java`, `gui/CoverArt.java` | HTTP clients, AWT BufferedImage/ImageIO, Minecraft NativeImage/texture manager | Keep asynchronous request/cache policy, replace AWT decoding with Minecraft-native image decode/texture upload on render thread. |
| Playlist / queue | `media/PlaylistManager.java`, NativeAudioPlayer queue | Gson, FabricLoader config paths, audio-player-specific track type | Adapt persistence and queue data independently of the audio engine. |
| UI | `gui/Pages.java`, `PlayerScreen.java`, `SpotifyUi.java`, `LyricsZymuScreen.java` | Full LyricsZymu UI framework, config and page registry | Do not port as a second UI. Bind functionality to the existing single Nebula Music Hub. |

## Compatibility findings

1. Source README identifies Minecraft 1.21.11 / Java 21, but says decompiled Minecraft symbols are intermediary names (`class_...`, `method_...`). Run the `remap-to-mojang` workflow before renderer/API porting.
2. `SpotifyWeb`, `NativeMusicHub`, and `HubThumbCache` import Java's `java.net.http` client. This is not a safe Android runtime assumption; port network calls to `HttpURLConnection` or Nebula's Android-compatible adapter instead of adding another HTTP dependency.
3. `NativeAudioPlayer` depends on LWJGL OpenAL/ALC/STB and MemoryUtil, and imports/calls `StreamBridgeManager`. This is both a native-runtime risk for Android and a strict-exclusion violation if copied as-is. No Android playback compatibility claim is made until OpenAL is tested on Zalith/Mobile GLUES.
4. `HubThumbCache` uses `java.awt.image.BufferedImage` and `javax.imageio.ImageIO`; replace these with Minecraft image/texture facilities. Network fetch/cache can remain asynchronous; texture registration belongs on the render thread.
5. Renderer sources reference intermediary Minecraft classes and render internals. They cannot safely be pasted into Nebula without remapping, checking 1.21.11 signatures, and validating render-pass ownership.
6. `MobileBridgeBackend` is a distinct bridge integration and is excluded; it must not be presented as native YouTube/Spotify playback.

## Explicit exclusions

Do not port Stream Bridge, Live Chat, TikTok/YouTube Live Chat, Saweria, stream requests, cosmetics, Custom Sky, unrelated HUD, or the standalone LyricsZymu application shell. Remove/avoid `StreamBridgeManager` dependency from adapted media/player code.

## Parallel work lanes

- **Lyrics:** compare `LyricsFetcher` providers and rich-sync behavior against Nebula's LyricsService; port missing provider/parser behavior without duplicating the timeline model.
- **Music catalog:** adapt YouTube search/metadata and continuation parsing separately from audio output.
- **Spotify:** port OAuth/token/API state using Android-compatible HTTP; no fake connected state or assumed playback capability.
- **Artwork:** port cache policy, replace AWT decoding with NativeImage/render-thread texture upload.
- **Renderer:** remap source first, then adapt the seven renderers individually against Nebula's render lifecycle.
- **UI:** integrate after service contracts stabilize, using one Music Hub page and tabs.

## Current Nebula boundary

Nebula already contains an LRCLIB lyrics parser/service, playback timeline snapshot, style settings model, YouTube Music search/pagination and asynchronous remote image-byte cache. Those pieces do not mean audio playback, Spotify authentication, Minecraft texture display, or active visual renderers are complete.

This document is an audit artifact, not a claim that the source has been ported or Android playback validated.
