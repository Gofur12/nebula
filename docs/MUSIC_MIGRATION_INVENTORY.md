# Music Feature Migration Inventory

Target: `Gofur12/nebula` / `combat-migration-next`
Reference: `Gofur12/Lyrics-nebula` / `main`

This inventory is based on the current source tree and the inspected source
entrypoint, media, lyrics, configuration, audio, HTTP, and mixin files. It is a
migration map, not a claim that these files have already been ported.

## 1. Feature ownership map

| Feature area | Source packages/files | Migration treatment |
| --- | --- | --- |
| Lyrics + Style Lyrics | `lyrics/Lyrics.java`, `lyrics/LyricsFetcher.java`, `render/*Lyrics*.java`, `render/KineticLyrics.java`, `render/Chroma.java`, `render/Hud.java` | Preserve both lyric data/timing and every supported style. Rendering must be adapted to Nebula's existing HUD/render ownership. |
| Spotify integration | `app/lyrics/SpotifyClient.java`, `media/SpotifyWeb.java`, `media/SmtcBackend.java`, `media/WinSmtcBackend.java` | Keep separate provider/backend responsibilities. Audit platform-specific behavior before wiring. |
| YouTube Music | `media/NativeMusicHub.java`, `media/NativeAudioPlayer.java`, `media/Track.java` | Keep search, stream resolution, metadata, playback and queue integration together; do not replace with a placeholder player. |
| Music Player | `media/MediaManager.java`, `media/MediaBackend.java`, `media/NativeAudioPlayer.java` | Core playback orchestration. Move only after lifecycle, thread ownership and audio-device ownership are explicit. |
| Musik Lokal | `media/NativeMusicHub.java`, `media/NativeAudioPlayer.java`, local-file paths and decoder routines | Preserve local scanning/playback and path safety. Confirm Android storage behavior separately. |
| Queue / Playlist | `media/NativeAudioPlayer.java`, `media/PlaylistManager.java` | Preserve queue order, repeat/shuffle/current index and persisted playlist state. |
| Shared UI | `gui/*`, `gui/theme/*`, `render/Fonts.java`, `render/CustomFonts.java`, `render/Gfx.java`, `util/Anim.java`, `util/Col.java` | UI integration is a later stage. Reuse feature logic, but rebuild presentation in Nebula's existing navigation instead of adding a second client menu. |
| Config and input | `config/LZConfig.java`, `config/ConfigManager.java`, `Keys.java`, `app/config/*` | Requires explicit config migration and keybind conflict handling. Do not load both source and destination config systems blindly. |

## 2. Shared runtime dependencies

- `MediaManager` coordinates the selected backend, track state, lyric fetches,
  queued commands/events, and background work. It is the central playback
  service dependency for multiple feature areas.
- `MediaBackend` is the provider contract; `Track` is shared playback
  metadata/state. Keep these contracts coherent during package relocation.
- `NativeAudioPlayer` directly imports JLayer, JAAD, LWJGL OpenAL, STB Vorbis,
  and MemoryUtil. Destination `build.gradle` currently declares JLayer, but
  the source audio implementation also requires JAAD classes. Verify exact
  runtime availability and Android compatibility before copying this class.
- `NativeMusicHub` owns asynchronous search/provider work and uses Gson,
  Java HTTP client APIs, FabricLoader config paths, and Minecraft classes.
- `PlaylistManager` persists `config/lyricszymu/playlists.json`; migration
  must preserve existing user playlists and selected/active playlist state.
- `Http` is a shared HTTP helper for lyric and provider requests. Avoid
  introducing multiple independent clients with inconsistent timeout or
  redirect policy during migration.

## 3. Hard migration blockers found

### Decompiled intermediary names

The source build file explicitly notes that parts of the source are decompiled
with intermediary names rather than Mojang mappings. Inspected examples:

- `LyricsZymu.id()` returns `net.minecraft.class_2960`.
- `Lyrics.show()/upper()` references `net.minecraft.class_310`.
- `NativeMusicHub` imports `net.minecraft.class_156`.

The destination uses official Mojang mappings. These references must be
translated to the correct 1.21.11 mapped symbols and checked against the
destination API before source compilation can be expected to work. Do not
blindly copy the source package tree.

### Dependency completeness

The source build notes JLayer and JAAD as libraries bundled by the original
mod but omitted from its Gradle dependency declarations. Destination currently
declares JLayer only. A source compile/runtime dependency audit must identify
the exact JAAD artifact/version and confirm LWJGL/STB APIs are supplied by the
target Minecraft/Fabric runtime. Do not assume that source build metadata is
complete.

### Mixin collision review

Source mixins include `LevelRendererMixin` and
`ClientPacketListenerAccessor`; destination already has a
`LevelRendererMixin` and `ClientPacketListenerMixin`. Source also contains
font, game renderer, hotbar, keyboard, pack repository, chat, widget, title
screen, and game menu mixins. Each must be reviewed individually for target,
injection point, descriptor and mapping. No source mixin has been merged by
this inventory.

### Lifecycle ownership

The source `LyricsZymuClient` registers config, keys, Core, HUD, tick,
world-render and media lifecycle callbacks. The destination must continue to
use its single `NebulaClient` entrypoint. The new
`MusicSubsystem` facade is only a lifecycle boundary at this stage; it has
no concrete backend and is not wired into `NebulaClient`.

## 4. Recommended migration slices

1. **Portable model/util layer:** Track, lyric model/timing, title cleaning,
   HTTP helpers; first translate all Minecraft intermediary references.
2. **Provider and playback services:** MediaBackend, MediaManager, Spotify
   providers, NativeMusicHub, NativeAudioPlayer, decoders and queue.
3. **Persistence/config:** LZConfig, ConfigManager, playlist persistence with
   explicit one-time migration and rollback-safe writes.
4. **Feature presentation:** Lyrics and Style Lyrics rendering, then player,
   YouTube Music, Spotify, local music, queue and playlist views in Nebula UI.
5. **Fabric hooks:** individually reconcile keys, HUD, render and lifecycle
   hooks; merge only reviewed mixins.
6. **Validation:** Java 21 source compilation, target mappings, desktop runtime,
   Android/Zalith, Mobile GLUES, and regression tests for all retained features.

## 5. Migration progress

- [x] Portable `Track` model copied into
  `dev.nebula.client.music.model.Track`. It retains the source
  constructor overloads, normalized metadata, playback clock sampling,
  `keepClock`, `at`, stable key generation and empty-track check.
  It has no Minecraft/Fabric/UI/audio imports, so no intermediary mapping
  conversion was needed. This is an isolated model migration only; existing
  feature code is not wired to it yet and remains unchanged.
- [x] Migrate portable lyric snapshot model to
  `dev.nebula.client.music.model.NowPlaying`, including line records,
  lyric-state enum, progress interpolation, binary-search line lookup,
  line-end calculation, word position and beat pulse entry points.
- [x] Add isolated Java 21 Spotify model contract harness and run it in CI/check.
- [x] Migrate portable Spotify response models to
  `dev.nebula.client.music.spotify.SpotifyModels`. The `Device` and
  `Item` models preserve the source fields, null normalization, non-negative
  duration clamp, and playlist/album `isContext()` discriminator. No provider
  calls, authentication, playback, UI, or Fabric registrations were changed.
- [x] Migrate word/beat timing calculation to
  `dev.nebula.client.music.model.LyricTiming`. The source algorithm,
  syllable weighting, beat-grid detection, confidence and word-time
  interpolation are retained; the model has no Minecraft/Fabric/UI imports.
- [x] Add isolated Android-compatible HTTP transport at
  `dev.nebula.client.music.net.HttpTransport`. It uses
  `HttpURLConnection` rather than `java.net.http`, retains URL encoding,
  query construction, GET/bytes/form request entry points, user-agent and
  per-thread deadline handling, and adds bounded response reads plus
  HTTP(S)-only redirect validation.
- [x] Audit shared HTTP callers in LyricsFetcher and SpotifyWeb, plus the
  separate Spotify JSON and NativeMusicHub streaming/provider paths. Findings
  are recorded in `docs/MUSIC_HTTP_TRANSPORT_AUDIT.md`; no callers were rewired.
- [x] Strip sensitive headers on cross-origin redirects and reject HTTPS-to-HTTP
  downgrade redirects; preserve source timeout semantics (deadline for GET,
  fixed 10 s for binary GET/send). Details: `docs/MUSIC_HTTP_TRANSPORT_AUDIT.md`.
- [x] Expand HTTP contract harness to cover 301/302/303/307/308, JSON/form content types and bodies, non-2xx error bodies, defensive response bytes and 2 MiB text cap.
- [x] Wire HTTP contract suite into Gradle `check` / normal CI build lifecycle.
- [x] Isolate HTTP contract test compilation from Minecraft main-source compilation.
- [x] Add a dedicated CI step to run HTTP contract tests before the full build.
- [ ] Confirm isolated HTTP contract tests pass in Java 21 CI.
- [ ] Add HTTPS downgrade TLS fixture and compare redirect/timeout semantics with source callers before wiring.

## 6. Current CI compile blockers

The first workflow run after attaching the HTTP test to `check` reached
`:compileJava` and failed before test verification because existing Nebula UI
and mixin sources reference music types absent from the current source tree:

- `dev.nebula.client.music.art.MusicArtworkRef` (`Ui.java`).
- `dev.nebula.client.music.spotify.SpotifyApiClient.Device`, `Playlist`, and
  `Track` (`UiState.java`).
- `dev.nebula.client.music.lyrics.LyricsStyleHudRenderer` (`GuiMixin.java`).

These are integration blockers, not HTTP transport errors. The transport
contract task is independently compiled and scheduled before the full build.
A source-side comparison confirms the missing types are not all direct source
class names, so they must not be fabricated:

- `SpotifyApiClient` does not exist in the Lyrics-nebula source tree. The
  source Spotify provider is `media/SpotifyWeb.java`, whose public data types
  are `SpotifyWeb.Device` and `SpotifyWeb.Item`; its item model represents
  tracks and playlists through a `type` discriminator. The destination's
  `UiState` fields for `SpotifyApiClient.Device/Playlist/Track` currently have
  no references in either existing Nebula layout or page implementations.
  Reconcile those state fields only alongside the real Spotify UI/provider
  migration; do not invent an API facade just to satisfy compilation.
- `MusicArtworkRef` does not exist in the source tree. The destination's
  artwork helper was also unused by every existing layout/page, so that dead
  helper and its import were removed rather than introducing a fake texture
  object. Artwork loading and texture ownership remain part of the real player
  UI integration and must be added with its actual call sites.
- The unused Spotify device/playlist/track fields were removed from `UiState`;
  repository-wide reference search found no consumers. The real provider model
  remains `SpotifyWeb.Device` and `SpotifyWeb.Item`, to be connected when the
  Spotify UI is migrated. No provider behavior or user-facing screen changed.
- `LyricsStyleHudRenderer` does not exist in the source tree. Style rendering
  is implemented across `render/Hud.java`, `WorldLyrics.java`,
  `KineticLyrics.java`, and their supporting render classes. `Hud` owns frame
  updates, event delivery, style switching, world effects and HUD rendering.
  The source renderer uses intermediary Minecraft names and several mixins /
  render helpers. The destination `GuiMixin` call cannot be replaced by an
  empty renderer without silently disabling Style Lyrics. Port the actual
  renderer and its render-stage ownership as a dedicated protected feature
  slice.

Do not silence these errors with empty placeholder classes. Reconcile the
actual implementations in their respective feature slices while keeping
Lyrics and Style Lyrics behavior protected.

## 7. Guardrails

- Do not alter completed Lyrics or Style Lyrics behavior during backend
  migration.
- Preserve YouTube Music, Spotify, Music Player, Musik Lokal, Queue and Playlist.
- No duplicate Fabric entrypoint, keybind, tick, HUD, render or lifecycle
  registration.
- No second music menu/page tree; future UI belongs inside Nebula navigation.
- Do not claim a build or Android runtime test passed until actually run.

## 8. Spotify authentication migration audit

- Source `SpotifyWeb` keeps the access token in memory and stores the refresh token plus client ID in `config/lyricszymu/spotify.json`.
- Source token responses apply a 60-second early-expiry margin and retain the previous refresh token when a successful response omits the `refresh_token` field.
- Source disconnect clears token state and persists the cleared refresh token.
- Destination `NebulaConfig` is stored in `config/nebulaclient.json` and is used for profile/config operations. Refresh tokens must not be added to this general config or profile snapshots.
- The destination has no dedicated Spotify credential store yet. Do not migrate the source plaintext token file automatically until storage ownership, file permissions, logout deletion, and migration/rollback behavior are defined.
- `SpotifyAuthState` is an in-memory, non-serializing model preserving the source expiry margin and refresh-token rotation semantics. It is not yet connected to OAuth or provider calls.
