# Native player integration audit

Source reviewed: `Gofur12/Lyrics-nebula`, `main`, file
`src/main/java/Dev/lyricszymu/media/NativeAudioPlayer.java`.

This is an integration audit only. The completed Lyrics Zymu player and its eight
locked features are not modified by Nebula-side work.

## Findings

- Playback is started on a daemon thread named `LyricsZymu-NativeAudio`.
  `startTrackInternal` interrupts the previous thread and immediately starts a
  replacement; it does not join the previous thread before replacement.
- `runPlayback` performs decoding and OpenAL queue work, and its `finally`
  block calls `cleanupOpenAlQueue`. That cleanup stops and unqueues the source,
  but it does not delete the source or the allocated buffers.
- The source creates OpenAL sources and buffers through `AL10`, but this file
  contains no explicit `ALC10` device/context creation or context-current
  handoff. The context owner therefore cannot be established from this class.
- `setVolume` and `toggleMute` call `applyGain` from their caller thread.
  `playPause` also calls `AL10` directly from its caller thread, while the
  playback thread performs other `AL10` operations. The source does not provide
  a single-thread OpenAL command boundary.
- `stop` invalidates the generation and interrupts the worker, but returns
  without joining it. It also deletes the active temporary file while the worker
  may still be unwinding.
- OpenAL operations are broadly guarded by catch-all handlers. That prevents
  some failures from escaping but does not establish safe context ownership or
  deterministic resource release.

## Nebula integration gate

Do not wire this player into Nebula's lifecycle yet. Before doing so, the host
must provide a verified OpenAL context ownership contract and a deterministic
stop-and-join/resource-release contract. The adapter must not call player
controls from arbitrary threads unless the player contract explicitly supports
that.

The safe integration sequence is:

1. Confirm which Minecraft/Zalith thread owns the OpenAL context and whether
   that context is current on the playback worker.
2. Establish serialized OpenAL command execution for gain, pause/resume, queue,
   seek, and cleanup operations without changing the locked player internals.
3. Establish a bounded stop completion signal so Nebula shutdown can wait for
   worker termination before releasing host audio resources.
4. Only then implement the Nebula-side adapter and lifecycle hookup.
5. Verify on desktop CI and on Zalith Launcher with Mobile GLUES; desktop
   contract tests alone cannot prove Android OpenAL behavior.

## Scope guard

This audit does not authorize changes to Lyrics, Style Lyrics, YouTube, Spotify,
Music Player, local music, Queue, or Playlist implementations. Integration must
remain in Nebula-owned adapter/lifecycle code. No duplicate UI or module is
introduced by this document.


## Adjacent service and persistence audit

Additional source reviewed: `NativeMusicHub.java` and `PlaylistManager.java`
from the same source repository and branch.

- `NativeMusicHub` declares six static executor services: two single-thread
  executors, two fixed pools, and a cached callback pool. No shutdown call or
  executor shutdown method was found in that class during this audit.
- `PlaylistManager` declares a static single-thread I/O executor and persists
  `playlists.json` beneath its resolved data directory. It writes a temporary
  sibling file before attempting the final write, but the class exposes no
  executor shutdown method in the reviewed source.
- These pools are source-owned resources. Nebula must not attempt to shut them
  down through reflection or duplicate their persistence. A future adapter
  needs an explicit owner-provided close contract, or the source project must
  expose one in a separately authorized change.
- The existing playlist JSON location and serialization must be preserved if
  data migration is later approved; do not silently create a second playlist
  store in Nebula.

This reinforces the integration gate: lifecycle ownership must be explicit
before wiring the player, hub, or playlist services into Nebula shutdown.
