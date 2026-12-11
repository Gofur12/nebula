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
