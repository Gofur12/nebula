# MP3 decoder extraction audit

## Scope

This audit isolates the MP3 decoding path used by the reference LyricsZymu source. It does not add another player, audio device, OpenAL context, Stream Bridge integration, or Java Sound output.

## Reference implementation

`lyricszymu-src/src/main/java/Dev/lyricszymu/media/NativeAudioPlayer.java` contains two JLayer call sites relevant to MP3:

- Duration scan: `Bitstream.readFrame()`, `Header.ms_per_frame()`, and `Bitstream.closeFrame()`.
- Playback decode: `Bitstream.readFrame()` -> `Decoder.decodeFrame(header, bitstream)` -> `SampleBuffer.getBuffer()/getBufferLength()`. The player reads decoder output frequency/channels and serializes each signed 16-bit sample as little-endian bytes before handing PCM to its OpenAL queue.
- The separate `decodeMp3ToPcm(Path, int)` helper uses the same decoder chain but accumulates the entire selected decode window in a `ByteArrayOutputStream`. That whole-buffer helper is not suitable as the streaming playback design for Nebula.

The decoder itself is CPU-side Java. The OpenAL queueing, source lifecycle, clock, seeking, and track state are responsibilities of `NativeAudioPlayer`, not JLayer, and must not be copied into the decoder adapter.

## Bundled JLayer material found

The reference tree contains Java sources under `lyricszymu-src/src/main/java/javazoom/jl/decoder/` and serialized decoder tables under `lyricszymu-src/src/main/resources/javazoom/jl/decoder/`:

- Decoder core: `Bitstream`, `Header`, `Decoder`, `SampleBuffer`, `Obuffer`.
- Layer implementations: `FrameDecoder`, `LayerIDecoder`, `LayerIIDecoder`, `LayerIIIDecoder`, `SynthesisFilter`, `huffcodetab`.
- Supporting types: `BitReserve`, `BitstreamErrors`, `BitstreamException`, `Control`, `Crc16`, `DecoderErrors`, `DecoderException`, `Equalizer`, `InputStreamSource`, `JavaLayerError`, `JavaLayerErrors`, `JavaLayerException`, `JavaLayerHook`, `JavaLayerUtils`, `Manager`, `OutputChannels`, `Source`.
- Decoder table resources: `au2lin.ser`, `l3reorder.ser`, `lin2au.ser`, and `sfd.ser`.

The reference README identifies these files as bundled third-party JLayer sources, but no JLayer license/NOTICE file was found in the inspected reference tree. The source build also has no explicit JLayer dependency declaration. Therefore this commit does not copy or redistribute the library into Nebula until its exact upstream version and license obligations are verified.

## Nebula compatibility findings

- Nebula root `build.gradle` declares Minecraft, Fabric Loader, and Fabric API only; it does not declare JLayer.
- The reference source's JLayer classes do not require LWJGL/OpenAL in their decoder API. This makes a pure PCM decoder adapter technically separable from the excluded native player.
- The current YouTube stream transport provides a cancellable progressive `InputStream`; a future decoder should consume that stream incrementally and send bounded PCM chunks to a sink, rather than buffering a complete track.
- A future adapter must close `Bitstream` and its input on cancellation, close each decoded frame, report the actual sample rate/channel count, and never call Minecraft rendering or OpenAL from its decoder worker.
- This audit does not establish that the Minecraft-owned OpenAL device is usable on Android/Zalith. PCM decoding and audible playback remain separate integration steps.

## Next safe implementation gate

1. Establish the exact JLayer upstream release and license from the bundled jar metadata or original distribution.
2. If redistribution is permitted, vendor only the decoder package and required serialized tables (not `javazoom.jl.player`, Java Sound device classes, converter tools, or unrelated packages), preserving required notices.
3. Implement an incremental PCM-frame adapter over the existing cancellable stream handle, with bounded chunk sizes and cancellation.
4. Test MP3 decoding independently before wiring PCM to a verified Minecraft/Android audio output backend.

## Status

This is a source/dependency audit only. No decoder was falsely represented as implemented, no new dependency was added, and no audio playback claim is made.
