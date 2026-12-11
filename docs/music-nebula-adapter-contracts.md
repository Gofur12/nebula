# Nebula music adapter integration gates

Target branch: `combat-migration-next`

This document defines the safe adapter boundary for the Lyrics Zymu integration.
It does not authorize changes to the eight completed source features.

## Locked source scope

The following source features remain read-only:

1. Lyrics
2. Style Lyrics
3. YouTube
4. Spotify
5. Music Player
6. Local Music
7. Queue
8. Playlist

Nebula-side work may add adapters, lifecycle glue, tests, and documentation. It
must not rewrite, duplicate, or silently alter source behavior.

## Packaging blocker: source is not a Nebula dependency

The current Nebula `build.gradle` does not declare a Lyrics Zymu dependency,
project inclusion, or published artifact. The Lyrics Zymu repository has a
Gradle build file with group `Dev.lyricszymu`, but the reviewed build does not
declare a Maven publication or artifact coordinates that Nebula can consume.
Its build comments also identify decompiled INTERMEDIARY Minecraft symbols and
state that remapping is needed for a normal target build.

Consequences:

- Nebula cannot yet compile an adapter that imports `NativeMusicHub`,
  `NativeAudioPlayer`, or `PlaylistManager`.
- Do not invent Maven coordinates or add a guessed JitPack dependency.
- Do not copy/reimplement the eight locked features to bypass packaging.
- Before production adapters, choose and verify one packaging route: a
  reproducibly built/remapped Maven artifact, or an explicitly maintained
  included source project/submodule with compatible mappings and dependencies.
- Keep the source implementation byte-for-byte/behaviorally intact during that
  packaging work; any source edits require separate authorization.


## Packaging audit update (2026-12-11)

A deeper repository/workflow audit found a committed binary at
`Gofur12/Lyrics-nebula/LyricsZymu-Mobile-1.3_1.21.11.jar` and many successful
Actions artifacts. This corrects the earlier assumption that no JAR exists,
but it does **not** yet prove that the binary is safe to embed in Nebula.

Verified workflow facts:

- The current `.github/workflows/build.yml` is named
  `Validate Prebuilt LyricsZymu JAR`. It runs `unzip -t`, checks for
  `fabric.mod.json`, checks the mod id and Minecraft dependency, copies the
  supplied JAR, and uploads it. It does not compile `src/main/java`.
- The separate `.github/workflows/main.yml` is a manual
  `workflow_dispatch` build path. It compiles the decompiled source against
  an intermediary Minecraft jar, but the inspected recent manual runs failed
  at Java compilation because Sponge Mixin and MixinExtras packages were
  absent from that workflow's compile classpath. No successful source-compiled
  artifact was verified from those manual runs.
- The supplied JAR's `fabric.mod.json` declares its own client entrypoint
  `Dev.lyricszymu.LyricsZymuClient`, its own
  `lyricszymu.mixins.json`, and client mod id `lyricszymu`. Loading it as a
  normal `modImplementation` would register a second client-side mod lifecycle
  and its own mixins/UI, violating Nebula's one-client/no-duplicate-UI rule.
- The supplied JAR is version 1.3 and targets Minecraft `~1.21.11`, Java 21,
  Fabric Loader >=0.17.0 and Fabric API. That metadata alone does not establish
  API class mapping compatibility with Nebula's Mojang-mapped compile setup.
- GitHub Actions artifacts are temporary (the current examples expire after
  14 days), so they are not a stable dependency source.

Packaging decision:

1. Do not add the supplied JAR as a regular Fabric mod dependency.
2. Do not pull a short-lived Actions artifact into the production build.
3. A possible route is a **library-only embed** of the verified source classes
   and required assets into Nebula's single JAR, excluding the source
   `fabric.mod.json` and source mixin registration, with a compile-time
   intermediary compatibility classpath or a verified remap step. This must
   be tested for class/resource collisions and required dependencies before
   any source imports are added.
4. Before choosing that route, inspect the committed binary's manifest,
   package inventory, mapping namespace, bundled dependencies, and compare
   its class/API signatures with the source at the pinned commit. Do not infer
   those facts from the JAR filename or validator workflow.
5. The source feature implementations remain locked. Any change to their
   Java implementation or behavior is out of scope; packaging-only workflow
   changes require separate approval if they become necessary.

Additional acceptance gates:

- [ ] Binary contents and checksum are independently verified.
- [ ] The chosen embedded artifact is pinned to an immutable source commit.
- [ ] Source mod entrypoint and mixin registration are not activated inside Nebula.
- [ ] No duplicate Nebula/Lyrics Zymu UI or second client lifecycle is loaded.
- [ ] All referenced classes resolve under the selected mapping namespace.
- [ ] Required runtime libraries/resources are present exactly once.
- [ ] A clean Nebula JAR launches in desktop and Zalith/Mobile GLUES.

## Verified NativeMusicHub public entry points

The reviewed source exposes these static integration methods:

- `loading()`, `loadingMore(Channel)`, `hasMore(Channel)`
- `tracks(Channel)`, `lastQuery(Channel)`, `status()`
- `ensureInitial(Channel, Runnable)`
- `search(Channel, String, Runnable)`
- `loadMore(Channel, Runnable)`
- `play(NativeTrack, Channel)`
- `openInExternalApp(NativeTrack)`

The hub exposes channel identity for Spotify, YouTube Music, and local tracks.
Its search callbacks are `Runnable` callbacks; the reviewed signatures alone
do not establish which thread invokes them. The adapter must therefore verify
callback threading from implementation paths and marshal UI work to the
Minecraft client thread explicitly.

The hub owns its search/loading executors, HTTP callback executor, HTTP client,
search caches, channel result lists, and in-flight lyric bookkeeping.

Adapter requirements:

- Treat the hub as the owner of its asynchronous work; do not create a second
  search/cache layer that competes with its existing state.
- Do not shut down its static executors from Nebula. No public owner shutdown
  contract was found in the reviewed source.
- Keep search generation/session identity intact so stale results cannot
  overwrite a newer query.
- Preserve channel identity when mapping returned tracks into Nebula-owned
  presentation models.
- Do not claim cancellation or deterministic shutdown until the source exposes
  a verifiable contract for those operations.

## Playlist boundary

The reviewed `PlaylistManager` owns its singleton, in-memory store, immutable
snapshots, and single-thread I/O executor. It persists
`config/lyricszymu/playlists.json` (through Fabric's config directory when
available), using a temporary sibling file and replacement move.

Adapter requirements:

- Use the existing manager and serialization as the sole playlist source.
- Do not create a second Nebula playlist JSON file or migrate data implicitly.
- Do not close the manager's static I/O executor from Nebula.
- Read snapshots through the manager's public API; do not mutate its internal
  store or retain mutable playlist internals.
- Before wiring shutdown, require an explicit flush/close completion contract.
  A queued asynchronous save is not proof that data has reached disk.

## Player / OpenAL boundary

The player exposes a singleton through `NativeAudioPlayer.get()` and public
controls for play, pause, stop, seek, volume, repeat, shuffle, and queue
operations. The separate player audit remains a hard gate: OpenAL context
ownership, serialized control execution, bounded worker termination, and
deterministic resource release are not yet established. No player adapter should
invoke controls from arbitrary UI or lifecycle threads until those contracts
are verified.

## Integration order

1. Resolve and verify source packaging/remapping before writing imports.
2. Keep Spotify runtime composition isolated until Zalith supplies a verified
   Android Context and a real Spotify client ID.
3. Verify YouTube callback threading and stale-result behavior before adapter
   hookup.
4. Verify local scan/permission ownership before exposing local tracks.
5. Verify playlist flush semantics before registering shutdown hooks.
6. Verify OpenAL context and worker termination before connecting playback.
7. Register only one Nebula-owned music lifecycle and keep UI construction
   separate; do not create duplicate pages or modules.

## Acceptance checklist

- [ ] Source locked-feature files remain unchanged.
- [ ] A reproducible source packaging/remapping route is selected and tested.
- [ ] No guessed Maven/JitPack coordinates or dummy source classes are used.
- [ ] No second search cache or playlist persistence store is introduced.
- [ ] No source-owned static executor is shut down by reflection or guessed API.
- [ ] Client-thread delivery is explicit and tested.
- [ ] Stale asynchronous results cannot replace current query results.
- [ ] Player controls obey a verified OpenAL context/thread contract.
- [ ] Shutdown waits for owned work and flushes owned persistence.
- [ ] Desktop contract tests pass.
- [ ] Zalith Launcher / Mobile GLUES runtime test passes.


## Binary inspection results (verified from downloaded artifact)

Inspected the successful artifact from Lyrics-nebula workflow run
`48691970703` (source commit `68458f7024f25384e4367156c9a99e2450619627`).
The artifact ZIP contained one JAR. The extracted JAR SHA-256 was:

`b117b2cee61f55a203b5107489eda041d2ed893cfcc9896f9257a0004146a973`

The most recent artifact was byte-identical to the earlier inspected artifact
(the same SHA-256), so this is not just an old-artifact-only finding.

Verified binary contents:

- Java classfile major version 65 (Java 21).
- `fabric.mod.json` identifies mod id `lyricszymu`, version `1.3`,
  environment `client`, its own client entrypoint
  `Dev.lyricszymu.LyricsZymuClient`, a ModMenu entrypoint, and mixin config.
- The JAR includes 19 `Dev/lyricszymu/mixin` classes and its own
  `lyricszymu.mixins.json`.
- It includes the complete UI/render/config packages (including `app`,
  `gui`, `render`, `config`) alongside media classes, so adding the
  binary as-is would bring duplicate UI/features, not a media-only library.
- `javap` confirms direct intermediary Minecraft symbols such as
  `net.minecraft.class_2960`, `class_310`, `class_4587` and other
  `class_*` references. It is not compiled against Nebula's Mojang-named
  Minecraft compile classpath.
- The JAR shades JLayer (`javazoom.jl`) and JAAD
  (`net.sourceforge.jaad`) packages; no nested dependency JARs were found.
- The JAR's own entrypoint registers HUD elements, client tick events,
  world rendering, entity renderer layers, attack callbacks, and client
  lifecycle callbacks. This confirms it is an active standalone client mod,
  not a passive library.
- The validated artifact's embedded `fabric.mod.json` still displays
  `Lyrics Zymu [Early Access]`, whereas the current source tree's metadata
  names the project `Nebula Music`. The validator workflow only checks the
  supplied binary's structure/id/version/dependency; it does not rebuild it
  from the current source tree. Therefore workflow success is not proof that
  the binary reflects current source.

Conclusion after binary inspection:

- [x] Downloaded the newest successful Actions artifact.
- [x] Verified JAR SHA-256 and Java class version.
- [x] Inspected mod metadata, mixin registration, class packages and API.
- [x] Confirmed intermediary namespace in compiled bytecode.
- [x] Confirmed JAR contains full client UI/render and standalone lifecycle.
- [ ] A safe selective media-library artifact is not yet available.
- [ ] Do not embed this standalone JAR in Nebula.
- [ ] Do not strip its entrypoint/mixins or packages blindly: class dependencies
  and static initialization need a dependency graph and a controlled build.
- [ ] Next safe step requires a packaging-only source build that produces a
  dedicated library artifact (media/API plus required resources/dependencies),
  with no UI registration, client initializer, or source mixins. This would
  change build packaging only, not the eight locked feature implementations,
  and should be separately approved before editing the Lyrics-nebula repo.


### Selective media-package dependency closure

A `jdeps -verbose:class` pass against the downloaded JAR shows that even the
apparently reusable `Dev.lyricszymu.media` package is not a self-contained
library:

- `NativeMusicHub` depends on `ConfigManager`, `Lyrics`,
  `LyricsFetcher`, Gson, FabricLoader, and intermediary
  `net.minecraft.class_156` (Minecraft utility/platform API).
- `PlaylistManager` depends on Gson, FabricLoader, and the same source
  config boundary.
- `NativeAudioPlayer` depends on shaded JLayer/JAAD classes plus LWJGL
  OpenAL/STB/system APIs. OpenAL context ownership must be audited before
  player methods can be called from Nebula.
- Other classes in the media package include Windows/SMTC, mobile bridge,
  and cosmetic synchronization implementations; these must not be pulled in
  accidentally just because the package directory is copied.
- The selected media classes also refer to the source Lyrics classes, so the
  exact dependency closure must be derived at class level, not by copying the
  entire `media/` folder.

This rules out a safe "copy the media package" shortcut. The packaging task
must define an explicit allowlist and remap intermediary Minecraft references
to the mappings used by Nebula, while resolving or adapting source config,
lyrics, and platform boundaries without changing the locked feature behavior.


## Nebula bootstrap wiring audit (2026-12-11)

The Nebula-side Spotify pieces are present as isolated building blocks, but
they are not yet connected to the actual client lifecycle:

- `MusicSubsystem` is a generic, tested lifecycle owner, but the current
  `NebulaClient.onInitializeClient()` does not construct or initialize it.
- `SpotifyRuntimeBackend` adapts `SpotifyAndroidRuntimeFactory.RuntimeComponents`
  to that lifecycle, but no production call site constructs the runtime or
  backend. Repository-wide source search on the target branch found no
  `new MusicSubsystem` call site.
- `SpotifyAndroidRuntimeFactory.create(...)` deliberately requires the host
  to supply an Android Context, app-private data directory, and non-empty
  Spotify client ID. None of these may be guessed or replaced with a desktop
  fallback. This is the correct security boundary, but means production
  wiring must wait for a verified Zalith/Android host bridge and client ID.
- The Gradle `check` lifecycle includes `musicSubsystemContractTest` and
  `spotifyAndroidRuntimeFactoryContractTest`. The build workflow also runs
  isolated contracts and then `clean build`; however, the latest observed
  CI run was cancelled before its final OAuth/runtime/build stages, so there
  is no fresh green end-to-end build result to claim.

Safe next work is therefore limited to strengthening isolated contract coverage
and verifying the Android host bridge inputs. Do not register a dummy backend
in `NebulaClient`, create an empty/fake Android Context, or start OAuth with a
placeholder client ID merely to make the subsystem appear initialized.

Checklist update:
- [x] Spotify runtime factory and backend source boundaries inspected.
- [x] Confirmed the generic music lifecycle is not bootstrapped by
  `NebulaClient` yet.
- [x] Confirmed the runtime factory intentionally requires real Android host
  inputs and a real Spotify client ID.
- [ ] Verified Zalith host bridge can supply those production inputs.
- [ ] Connected one production music lifecycle to `NebulaClient`.
- [ ] End-to-end build and Zalith runtime smoke test passed.


## Source concurrency and persistence audit (2026-12-11)

Read-only inspection of the current `Lyrics-nebula/main` source at commit
`68458f7024f25384e4367156c9a99e2450619627` confirms three additional
adapter constraints.

### Search callbacks and client-thread delivery

- `NativeMusicHub.search(..., Runnable)` invokes its callback directly from
  the `LyricsZymu-MusicHub` single-thread executor in its `finally` block.
- `NativeMusicHub.loadMore(..., Runnable)` invokes its callback directly
  from the `LyricsZymu-MusicHubMore` executor in its `finally` block.
- These callbacks are therefore worker-thread callbacks, not implicit
  Minecraft client-thread callbacks. Any Nebula screen/model mutation must
  be scheduled onto the Minecraft client executor by the adapter.
- Spotify and YT Music searches use generation counters and guarded list
  replacement. Preserve those source semantics; do not introduce a second
  cache or overwrite source-owned lists.
- The local channel scans files on the hub worker. Do not call local scanning
  synchronously from a screen render/tick callback.

Acceptance gate:
- [ ] Adapter callback bridge always dispatches UI-facing completion to the
  Minecraft client thread.
- [ ] Contract test proves callback delivery thread and stale-result behavior.
- [ ] Local scan remains off the client thread.

### Player thread and OpenAL ownership

- `NativeAudioPlayer.startTrackInternal` creates a dedicated
  `LyricsZymu-NativeAudio` thread for playback.
- `runPlayback` resolves/downloads media and then invokes OpenAL setup,
  decode/playback, and cleanup along that playback path.
- Public player controls such as volume, pause/resume, stop, seek, queue
  navigation and track selection are callable from external callers; the
  source uses a lock for portions of state/queue mutation, but this alone
  does not prove OpenAL context ownership or serialize every AL operation
  onto one context-owning thread.
- The inspected player source does not establish a Nebula-owned OpenAL
  context handoff/creation contract that can safely be assumed by an adapter.
  Do not add a second OpenAL context or move controls to Minecraft's render
  thread as a workaround.

Acceptance gate:
- [ ] Trace all AL/ALC context creation, current-context changes, and teardown
  in the full source and its runtime host.
- [ ] Prove every OpenAL call runs with the correct current context.
- [ ] Prove stop/replacement waits for or safely invalidates old playback work.
- [ ] Add a player-thread contract test before wiring player controls.

### Playlist persistence and shutdown

- `PlaylistManager` is a singleton and owns a static single-thread
  `LyricsZymu-PlaylistIO` executor.
- Playlist mutations serialize a snapshot and enqueue a save task. The task
  writes a sibling temporary file and attempts an atomic replacement, with
  fallback replacement/write paths.
- The public API exposes snapshots and mutations but no public awaitable
  flush, close, or completion future for queued writes.
- Consequently, a Nebula shutdown hook cannot safely infer disk durability
  from a completed mutation call or from a save task having merely been
  submitted. Do not reflectively shut down the static executor.
- Preserve this manager as the only playlist store. A second Nebula JSON
  store or implicit migration would risk divergent playlist state.

Acceptance gate:
- [ ] Source packaging exposes a supported persistence completion boundary,
  or the host lifecycle is designed not to claim a flush it cannot await.
- [ ] Tests cover rapid consecutive mutations and final persisted snapshot.
- [ ] No second playlist persistence store is introduced.

### Updated adapter readiness

The source audit confirms that search and playlist data can be exposed through
read-only adapter snapshots only after the client-thread and persistence
boundaries above are respected. The audio player remains blocked pending
OpenAL context proof. No source files were edited in this audit.

- [x] Read current NativeMusicHub callback paths.
- [x] Read local file scan execution path.
- [x] Read NativeAudioPlayer playback-thread and OpenAL call path.
- [x] Read PlaylistManager save scheduling and file replacement path.
- [ ] Implement and test a client-thread callback bridge.
- [ ] Establish and test OpenAL context/thread ownership.
- [ ] Establish a safe playlist persistence completion contract.
