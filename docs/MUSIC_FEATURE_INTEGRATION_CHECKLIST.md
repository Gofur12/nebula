# Music feature integration checklist

Branch: `combat-migration-next`

This checklist tracks the eight locked Lyrics Zymu features as **integration work**, not as feature reimplementation. The existing Lyrics-nebula feature code remains the source of truth. Nebula owns only the host adapter, lifecycle, and presentation boundary.

## Feature status

| Feature | Current Nebula-side work | Live source connection | Remaining gate |
| --- | --- | --- | --- |
| Lyrics | Immutable `NowPlaying` snapshots; generic source-line/word timing mapper; explicit adjusted-vs-raw monotonic lyric clock accessors | Adapter contracts only; no live source call | Bind source `Lyrics.Line`/`Word` and `MediaManager.position()/positionRaw()` after client-thread handoff, then connect the existing lyrics state/event lifecycle |
| Style Lyrics | Source dispatch audited: SKY, FLOATING, SCREEN, WALL, WORLD_3D, KINETIC; no renderer copied | Not connected | Resolve source binary/remapping and lifecycle ownership, then delegate through one Nebula render entry without duplicate HUD/world callbacks |
| YouTube Music | Pure catalog field mapper and shared subtitle formatting | Not connected | Source-owned search callback/list adapter; source model mapping without importing the native audio dependency graph |
| Spotify | OAuth, encrypted credential storage, token/API clients, response decoder, catalog mapper/snapshot, current-player-to-Track clock mapper, Android runtime factory and lifecycle backend | Partial infrastructure only; no feature UI/playback connection | Supply host Android context and registered client ID; connect source-owned Spotify catalog/playback behavior without duplicating it |
| Music Player | No source player screen imported | Not connected | Reuse source player behavior through Nebula presentation; do not create a second player or audio owner |
| Musik lokal | Pure local catalog mapper | Not connected | Trigger the existing source scan off-thread and adapt immutable metadata; keep local paths inside the source playback boundary |
| Queue | Immutable `QueueSnapshot` captures ordered track list, current index, raw repeat mode, and shuffle state | Snapshot contract only; no live source call | Bind `NativeAudioPlayer.queue()/queueIndex()/repeatMode()/shuffle()` through the client-thread owner; forward commands only to the source player |
| Playlist | Immutable `PlaylistSnapshot` captures playlist identity, display name, creation time, and ordered track metadata | Snapshot contract only; no live source call | Bind `PlaylistManager.playlists()` and selection state; preserve its sole store and resolve async-save durability before shutdown claims |

**Current count: 0/8 features are verified as live-connected inside Nebula.** Existing models, mappers, Spotify infrastructure, and lifecycle contracts are adapter foundations, not completed feature integrations.

## Integration invariants

- Do not copy or rewrite the eight source feature implementations.
- Do not add Live Chat or Stream Bridge.
- Do not create duplicate screens, keybinds, HUD elements, queues, playlist stores, playback threads, or provider result caches.
- Keep the source configuration under `config/lyricszymu/` separate from Nebula configuration.
- Do not register the source Fabric initializer, source tick callbacks, source HUD elements, or source mixin configuration wholesale.
- Route worker callbacks that touch Minecraft/client state through `ClientThreadDispatcher`.
- Keep local filesystem paths and resolved stream URLs out of catalog/UI snapshots.
- Keep the source audio owner authoritative. Do not create a second OpenAL context or issue duplicate playback commands.
- Do not connect the source native media package until the intermediary Minecraft references, JAAD dependency, Windows-only JNA boundary, and Android OpenAL context ownership have verified solutions.
- Treat source `MediaManager` as terminal/one-shot after stop unless its executor lifecycle is deliberately adapted and tested.
- Preserve the source `PlaylistManager` as the single source of truth; its asynchronous save queue currently has no public awaitable flush/close completion contract.

## Completion criteria

A feature moves to **live-connected** only when all of the following are true:

1. Nebula calls the existing source feature through a narrow adapter; no duplicate implementation is introduced.
2. Worker/client-thread ownership and lifecycle start/stop are explicit and tested.
3. Provider identity, queue/playlist ownership, and persistence semantics remain source-owned.
4. A contract test covers the adapter boundary and failure/close behavior.
5. GitHub Actions completes the relevant contract suite and the full Gradle build.
6. Runtime behavior is verified in the intended Minecraft 1.21.11 Fabric environment, including Android/Zalith where the feature uses platform-specific APIs.

A successful compile or adapter unit test alone does not satisfy runtime verification.


## Latest clock-boundary batch

- `Track.lyricPositionNow()` names the already lyric-adjusted clock explicitly. It advances from the sampled adjusted position and must not receive the source global/per-song lyric offsets again.
- `Track.rawPositionNow()` advances the provider/raw clock separately and returns `-1` when the raw clock was not supplied.
- Both clocks share the same monotonic sample timestamp and track-duration cap. Paused snapshots do not advance.
- The Spotify now-playing contract harness now checks adjusted/raw separation, no double-offset behavior, paused clocks, unavailable raw clocks, and duration caps.
- This is still a destination-side clock contract. It does not call the source `MediaManager` and does not change the 0/8 live-connected count.


## Queue and Playlist snapshot batch

- Added `QueueSnapshot`: immutable ordered track metadata, current index, source repeat-mode integer (kept uninterpreted), and shuffle flag. It rejects invalid indexes, repeat values outside the source's 0..2 range, and non-track catalog entries.
- Added `PlaylistSnapshot`: immutable playlist ID/name/creation timestamp and ordered track metadata. It excludes stream URLs and local filesystem paths because those remain source playback/persistence internals.
- Added independent Java 21 contract harnesses for both snapshots and wired them into Gradle `check`.
- Source audit confirms `NativeAudioPlayer.queue()` already returns a defensive unmodifiable list and separately exposes current index/repeat/shuffle state. Nebula must read those values as one client-thread snapshot; this batch does not call the source player or create queue commands.
- Source `PlaylistManager.playlists()` returns immutable playlist copies, but its mutations enqueue asynchronous disk writes on a singleton executor with no public awaitable flush/close contract. Do not claim durable shutdown or create a second playlist store.
- Queue and Playlist remain not-live-connected. No source implementation, UI, keybind, playback thread, or persistence file was changed.


## Queue and Playlist client-thread bridge batch

- Added `QueueSnapshotBridge`: the source queue supplier, metadata mapper, current index, repeat mode, and shuffle flag are sampled inside one client-thread task before a single immutable `QueueSnapshot` is published.
- Added `PlaylistSnapshotBridge`: source playlist enumeration, per-playlist conversion, and immutable list publication happen inside one client-thread task.
- Added Java 21 contract harnesses for worker-thread deferral, client-thread-only source reads, order/state preservation, and immutable publication; both are wired into Gradle `check`.
- These bridges are now reusable host-side seams, but they do not invoke `NativeAudioPlayer` or `PlaylistManager`; source model adaptation and actual lifecycle registration remain outstanding.
- Playlist durability remains blocked by the source manager's lack of an awaitable persistence flush/close API. No second queue, audio thread, playlist store, or source feature implementation was introduced. Live-connected count remains 0/8.


## Lyrics Zymu source metadata adapter batch

- Added generic `LyricsZymuTrackMapper` for mapping source track identity, platform, title, artist, duration, artwork, external/provider URI, and preview state into `CatalogItem`.
- Its accessor contract intentionally has no stream URL or local filesystem path accessors, so catalog/queue/playlist snapshots cannot accidentally copy those playback internals.
- Added `LyricsZymuPlaylistMapper` to preserve playlist identity, display name, creation time, and ordered track metadata in `PlaylistSnapshot`.
- Added isolated Java 21 contract harnesses for both mappers and wired them into Gradle `check`.
- These adapters are source-neutral and do not import Lyrics Zymu classes. Actual typed binding and lifecycle invocation remain blocked on the source binary/remapping and runtime dependency boundary; this does not change the 0/8 live-connected count.


## Lyrics Zymu now-playing clock adapter batch

- Added `LyricsZymuNowPlayingMapper` to copy source track title, artist, album, duration, and source update timestamp into Nebula's `Track` snapshot.
- The adjusted and raw playback clocks are sampled by the host and passed separately with one monotonic sample timestamp. The mapper does not calculate or add lyric offsets; the source-adjusted clock is copied exactly.
- Added contract coverage for metadata normalization, independent adjusted/raw clocks, paused playback, unavailable raw clock, duration cap, and null-source rejection. The test is wired into Gradle `check` and has its own CI step.
- This is still a source-neutral mapper. It does not call `MediaManager.position()` or `positionRaw()`, fetch source metadata, or register a client lifecycle callback. Lyrics remains not-live-connected; total remains 0/8.


## Nebula UI and runtime-status batch (2026-12-12)

- Added the single Nebula navigation entry `Page.MUSIC` and routed it through the existing shared `Pages.render` dispatcher. Both portrait and landscape layouts therefore use the same page; no parallel screen tree or extra keybind was introduced.
- Added the Nebula-native Music page with Lyrics, Style Lyrics, YouTube Music, Spotify, and Music Player tabs. The Player tab reserves the Local Music, Queue, and Playlist sections for their source-owned adapters.
- The page deliberately does not fabricate search results, lyrics, account state, or playback controls. Until a concrete backend is installed, the UI reports that the music runtime is not connected.
- Exposed read-only `NebulaClient.isMusicRuntimeConfigured()` and `isMusicRuntimeActive()` accessors. The Music page now displays the actual `MusicRuntimeBootstrap` state rather than a hard-coded connected indicator.
- The one Nebula client entrypoint already owns bootstrap initialize/shutdown. This batch does not register source callbacks, source keybinds, source HUD elements, or a second audio runtime.
- UI source and runtime-status commits: `a20ae7b`, `e721fd4`, `cbe65e1`.
- Build for the initial UI commit was cancelled by the workflow's cancel-in-progress policy after subsequent commits. A fresh workflow for latest commit `cbe65e1` is running; do not mark the latest UI batch build-verified until it completes.
- Live-connected feature count remains **0/8**. The new UI is a host presentation boundary, not a completed source feature connection.

## Runtime bridge and CI audit (2026-12-13)

- The Nebula branch now contains a reflective `LyricsZymuRuntimeBackend` and a single-owner lifecycle hookup in `NebulaClient`. The bridge delegates playback and shutdown to the source `MediaManager`; it does not create a second audio player or register the source Fabric initializer.
- The bridge is currently dormant in the checked-in Nebula tree: recursive source-tree inspection confirms that `Dev.lyricszymu.media.MediaManager`, `NativeAudioPlayer`, and `NativeMusicHub` are not present in this repository. `createIfPresent()` therefore returns `null` until those source classes are integrated.
- The source repository's decompiled code still uses intermediary Minecraft symbols (for example `net.minecraft.class_310`). It cannot be copied directly into this official-Mojang-mapped project. A deterministic remapping/translation step and compile check are still required.
- The source playback dependency graph also includes JAAD and LWJGL/OpenAL/STB APIs. The destination currently nests JLayer only; this is not enough evidence to claim the complete source audio runtime is integrated or Android-compatible.
- Source `MediaManager.stop()` shuts down its singleton lyrics executor permanently. The current integration must be treated as one-shot for the client process; do not attempt hot restart after shutdown without adapting and testing the executor lifecycle.
- CI run [49048161952](https://github.com/Gofur12/nebula/actions/runs/49048161952) completed successfully for commit `e1f547737d88264b5811d787c6a0a924bce56f50`: all configured contract harnesses passed, `:compileJava`/Gradle build passed, and the remapped mod JAR artifact uploaded. This verifies the current Nebula branch build, not source-package presence or in-game/Android runtime behavior.
- Live-connected count remains **0/8** until the source manager and its playback/provider dependency graph are actually present and runtime-tested.
