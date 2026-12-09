# Minecraft 1.21.11 audio output lifecycle audit

## Scope

This is the next distinct YouTube playback task after the progressive HTTPS stream and
incremental JLayer MP3 decoder. It examines where decoded PCM can safely enter Minecraft's
existing audio engine. It does not claim audible playback or add a second audio device.

## Nebula state at this revision

- `YouTubeAudioStreamClient` opens a cancellable progressive HTTPS stream and owns its
  HTTP connection lifecycle.
- `YouTubeMp3PcmDecoder` decodes MP3 frames to bounded signed 16-bit little-endian PCM
  chunks through `PcmSink`.
- `MusicHubController` still explicitly separates queue selection from playback and has
  no audio output backend.
- `NebulaClient` currently ticks the Music Hub controller and closes the artwork cache
  during client shutdown; there is no registered PCM audio lifecycle.

## Minecraft 1.21.11 engine findings

The 1.21.11 Fabric API documentation exposes these engine-level concepts:

- `SoundSystem` owns a `SoundEngine` instance and a `Channel`/channel-access layer.
- `SoundEngine` owns the OpenAL device and context pointers and its static/streaming
  source pools.
- `SoundEngine.createSource(RunMode)` and `SoundEngine.release(Source)` are public
  engine methods in the 1.21.11 mappings.
- Minecraft's normal sound path schedules source work through its channel/executor
  lifecycle; it does not treat arbitrary worker-thread OpenAL calls as safe.

References:
- https://maven.fabricmc.net/docs/yarn-1.21.11+build.6/net/minecraft/client/sound/SoundEngine.html
- https://maven.fabricmc.net/docs/yarn-1.21.11+build.6/net/minecraft/client/sound/SoundSystem.html
- https://minecraftdocs.dev/systems/client/sound-engine

The public source-allocation methods are promising, but they do not by themselves establish
a supported way to inject arbitrary live PCM from a worker thread. The relevant sound
source/channel scheduling and release semantics must be verified against the exact
1.21.11 Mojang-mapped bytecode before writing an adapter. A guessed direct call would
risk audio-thread violations, source leaks, or device-reload races.

## LyricsZymu source audit

`lyricszymu-src/src/main/java/Dev/lyricszymu/media/NativeAudioPlayer.java` calls LWJGL
OpenAL directly. It allocates sources and buffers, queues PCM buffers, polls source state,
and reads playback offsets. It also contains a fallback path that calls
`alcOpenDevice`, `alcCreateContext`, and `alcMakeContextCurrent` when no current
context is detected on its SFX thread.

That fallback is specifically not copied. Nebula must not create or bind a second
OpenAL device/context alongside Minecraft's sound engine. The source player is also
coupled to `StreamBridgeManager`, which is explicitly excluded from this port.

## Required safe integration shape

1. Keep HTTP reads and MP3 decoding on cancellable worker threads.
2. Feed bounded PCM chunks into a bounded producer/consumer queue; never accumulate a
   complete song in memory.
3. Perform source allocation, buffer queueing, unqueueing, and release only through
   Minecraft's owned audio lifecycle and the correct serialized audio executor.
4. Tie every playback session to a generation token so skip/stop/device reload invalidates
   stale decoder output.
5. On client stop or sound-device reload, cancel the decoder, close the HTTP stream, drain
   queued PCM, and release the Minecraft-owned source exactly once.
6. Derive playback position from consumed audio buffers plus the current source offset,
   then publish it to `MusicPlaybackClock` for lyric synchronization.
7. If the exact engine API does not permit this safely, use Minecraft's supported sound
   streaming path or leave the output backend unimplemented; do not silently fall back to
   a second OpenAL context.

## Compatibility risks

- Android/Zalith native OpenAL availability and device-reload behavior are not established
  by the Java API documentation.
- Minecraft's public source factory is not proof that its underlying source can accept
  arbitrary PCM chunks from Nebula.
- YouTube resolver currently supports MP3/AAC/Vorbis candidates, but the extracted Nebula
  decoder implemented so far is MP3 only. AAC/Vorbis need their own verified decoders
  before those formats can be selected for playback.
- No Gradle build, in-game audio test, or Zalith test was run for this audit.

## Decision

Do not add a raw LWJGL player or temporary OpenAL context. The next implementation step is
to inspect the exact 1.21.11 Mojang-mapped `SoundSystem`, `SoundEngine`, channel, and
source methods and identify a supported streaming PCM injection point. Only then should a
small Minecraft-owned output adapter be added and wired to the existing decoder.
