# Minecraft 1.21.11 PCM output adapter feasibility

## Scope

This follow-up narrows the previous audio lifecycle audit to the exact public sound interfaces.
It does not add a speculative player or claim audible YouTube playback.

## Confirmed API surface

The 1.21.11 client sound package exposes an `AudioStream` contract with only:
- `getFormat()` returning Java Sound's `AudioFormat`;
- `read(int)` returning a `ByteBuffer`;
- `close()`.

The contract is suitable as a PCM stream boundary in principle. It does not itself allocate
or control an OpenAL source.

The ordinary sound entry point is `SoundManager.play(SoundInstance)`. A `SoundInstance`
describes a registered sound (identifier, category, volume, pitch, position, repeat behavior,
and optional `Sound`/sound set); it has no method for supplying an arbitrary `AudioStream`.
The engine's `SoundSystem` owns the `Channel`, source-manager map, and the audio stream
callbacks used internally during sound startup.

The internal `Channel.SourceManager` exposes serialized `run(Consumer<Source>)` and
`close()`; the channel owns source scheduling. This is preferable to issuing OpenAL calls
from Nebula's decoder thread, but it is not a public arbitrary-PCM enqueue API.

## Consequence for Nebula

A standalone implementation of `AudioStream` cannot be played by simply passing it to
`SoundManager.play`: the public `SoundInstance` contract does not carry that stream.
Calling `SoundEngine.createSource` directly would still leave source scheduling, PCM buffer
queueing, unqueueing, and playback lifecycle to be solved.

Therefore the safe integration needs a narrow, version-pinned bridge at Minecraft's existing
stream startup seam (or a verified public equivalent). The bridge must:
1. recognize only Nebula's unique music sound instance/session;
2. supply an `AudioStream` backed by the existing bounded PCM queue;
3. let Minecraft's channel/source executor own source operations and cleanup;
4. stop and close the stream on skip, stop, device reload, and client shutdown;
5. expose consumed-frame timing to `MusicPlaybackClock` without using wall-clock decode time.

Do not add a second OpenAL context, raw decoder-thread OpenAL calls, or a fake registered
sound file that is not backed by the live PCM stream.

## Existing pipeline boundary

The current YouTube path already provides:
- cancellable progressive HTTPS input;
- incremental MP3 decoding to signed 16-bit little-endian PCM;
- a bounded 32-chunk queue with backpressure and generation invalidation.

It still has no Minecraft audio consumer. The next code change should be the version-pinned
Minecraft stream bridge, not another decoder or another unbounded buffer.

## Android caveat

The Java API shape does not establish that the bundled OpenAL implementation behaves
identically on Android/Zalith/Mobile GLUES. Runtime testing on the target launcher remains
required after the bridge exists.

## Verification

This is an API/source audit only. No Gradle build, CI run, in-game playback test, or Android
runtime test was performed.
