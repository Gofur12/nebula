# LyricsZymu Feature Port — Source Audit

Date: 2026-12-09  
Target branch: `combat-migration-next`  
Nebula base: `bf72885342e8a8e91ecf3fbb578c58bb672089b2`  
Reference: user-provided `lyricszymu-source.zip` (862 ZIP entries)

## Scope

Port only:
- timestamped lyrics and synchronization;
- YouTube Music discovery and playback;
- Spotify authentication, catalog, and supported playback controls;
- the seven requested lyric visual styles;
- track, album, and playlist artwork / thumbnail caching;
- one native Nebula Music Hub UI.

Explicitly exclude Stream Bridge / live chat / TikTok Live / Saweria / stream requests, cosmetics, custom sky, unrelated HUD, and the original LyricsZymu standalone UI/client entrypoint.

## Source map

| Concern | Source files / entry points | Audit notes |
|---|---|---|
| Client lifecycle | `Dev/lyricszymu/LyricsZymuClient.java` | Registers its own client lifecycle, HUD, keybinds, layers, and unrelated systems. Do not port its initializer wholesale. |
| YouTube Music search/catalog | `media/NativeMusicHub.java` | Contains a YTMUSIC channel, YouTube Music Innertube search, web-search fallback, paging, result merge/deduplication, metadata and video IDs. |
| Audio playback | `media/NativeAudioPlayer.java` | Own audio pipeline; uses LWJGL OpenAL/STB Vorbis plus bundled JavaZoom MP3 and JAAD AAC/MP4 decoders. It also has direct-stream resolution and cache logic. This is a substantial subsystem, not a UI-only feature. |
| Spotify OAuth / Web API | `media/SpotifyWeb.java`, `app/lyrics/SpotifyClient.java` | Contains OAuth state/PKCE and local callback server logic, token persistence/refresh, catalog, devices, player state, queue and playback calls. Playback remains constrained by Spotify account/device/API requirements. |
| Lyrics model / fetch | `lyrics/Lyrics.java`, `lyrics/LyricsFetcher.java`, `media/MediaManager.java` | Timestamped LRC/YRC parsing, multiple provider paths, paired/cache entries and playback-position synchronization. |
| Artwork | `gui/HubThumbCache.java`, `gui/CoverArt.java` | Async HTTP and Minecraft texture registration. `HubThumbCache` imports `java.awt.image.BufferedImage` and `javax.imageio.ImageIO`; these must not be carried into the Android path. |
| Music UI | `gui/PlayerScreen.java`, `gui/SpotifyUi.java`, `gui/Pages.java` | Standalone LyricsZymu screen and tab implementation. Rebuild the feature surface using Nebula's existing UI primitives; do not transplant the whole screen. |
| Requested styles | `render/KineticLyrics.java`, `WorldLyrics.java`, `World3DLyrics.java`, `AirLyrics.java`, `CollagePopLyrics.java`, `SparkleDriftLyrics.java`, `StickerPulseLyrics.java` | Seven separate renderers. They depend on LyricsZymu config/media/render helpers and intermediary-named Minecraft classes; adapt renderer logic and use Nebula config/render lifecycle. |
| Configuration | `config/LZConfig.java`, `config/ConfigManager.java` | Independent config model; do not create a second config store. Move only settings required by the requested features into NebulaConfig. |

## Compatibility findings

1. The source targets Minecraft 1.21.11 and Java 21, but its Java code uses intermediary names such as `class_310`, not Nebula's official Mojang mappings. It cannot be copied into Nebula as-is.
2. `NativeMusicHub` and `SpotifyWeb` import `java.net.http`. Runtime support must be verified for the target Android/Zalith runtime; prefer a transport abstraction and an Android-safe implementation if required.
3. `HubThumbCache` uses AWT/ImageIO, which is unsuitable for the Android client path. Use Minecraft's supported image/NativeImage and texture upload APIs, with decoding off the render thread and texture registration on the client thread.
4. The audio player uses LWJGL OpenAL/STB plus bundled codecs. The actual Android/Mobile GLUES audio device behavior must be tested; do not assume the desktop audio path works on Android.
5. Spotify OAuth uses a local callback server in the source. Android external-browser return and callback binding need explicit testing; token storage must use Nebula's config/storage conventions without logging secrets.
6. The reference mod's initializer also wires Stream Bridge, cosmetics, extra HUD and other unrelated features. None of that initializer should be copied.
7. The source mod metadata declares license `ARR`; the ZIP also bundles JavaZoom and JAAD code. Keep the port scoped and audit redistribution/licensing before copying bundled third-party implementation files.

## Nebula integration points

- Existing single client initializer: `dev.nebula.client.NebulaClient`.
- Existing single UI screen: `dev.nebula.client.ui.NebulaScreen`.
- Navigation enum: `dev.nebula.client.ui.Page`.
- Page dispatch: `dev.nebula.client.ui.pages.Pages`.
- Shared controls/rendering: `Ui`, `UiState`, `Draw`, `Icons`.
- Shared config: `dev.nebula.client.config.NebulaConfig`.
- Lifecycle hooks should be registered once from NebulaClient; shutdown must stop workers/player and release textures/audio resources.

## Proposed implementation sequence

1. Create isolated `dev.nebula.client.music` domain model, transport, worker lifecycle and configuration; no UI yet.
2. Port lyrics model/parser/fetcher and synchronization behind the music domain API.
3. Port YouTube Music search/catalog and pagination, then playback after Android audio-path validation.
4. Port Spotify OAuth/catalog/device/player integration with secure token handling and explicit unsupported-state reporting.
5. Port artwork loading/cache using Android-safe image decoding and client-thread texture upload.
6. Adapt the seven requested visual styles one at a time onto Nebula's render lifecycle and config.
7. Add one Music Hub page with Lyrics, YouTube Music, Spotify and Lyrics Style subviews using existing Nebula UI primitives.
8. Build, inspect CI, and test on desktop plus Android/Zalith/Mobile GLUES. Do not mark runtime features complete based only on compilation.

## Initial checklist

- [x] Inspect ZIP inventory and identify requested source entry points.
- [x] Inspect Nebula branch, initializer, navigation, page dispatcher, config and build setup.
- [x] Identify platform-sensitive APIs and unrelated source subsystems.
- [ ] Implement music domain/lifecycle.
- [ ] Port lyrics data/fetch/sync.
- [ ] Port YouTube Music search/playback.
- [ ] Port Spotify auth/catalog/playback.
- [ ] Port artwork cache.
- [ ] Adapt seven lyric styles.
- [ ] Integrate one native Music Hub page.
- [ ] Build/CI and Android runtime verification.

## Build environment note

Nebula's `AGENTS.md` records that local Gradle compilation previously failed before Java compilation because the sandbox could not resolve Fabric Maven over the available network path. GitHub Actions is the reliable build gate unless that environment issue is resolved. Report this separately from source-code failures.
