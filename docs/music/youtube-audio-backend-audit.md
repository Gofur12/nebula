# YouTube Music audio backend compatibility audit

Date: 2026-12-09
Target: Minecraft 1.21.11 / Fabric / Java 21 / Android Zalith Launcher / Mobile GLUES

## Result

No audio playback backend was added in this batch. The current Nebula YouTube path resolves a directly exposed HTTPS audio URL, while `YouTubeMusicQueue` only owns catalog navigation. Neither component decodes audio or sends samples to an output device. A selected queue item must not be reported as playing.

## Source ZIP findings

The reference implementation is `lyricszymu-src/src/main/java/Dev/lyricszymu/media/NativeAudioPlayer.java`. It is not a self-contained, portable Java player:

- Output is driven directly through LWJGL OpenAL (`AL10`, `ALC10`).
- Decoding imports JLayer (`javazoom.jl.decoder`), JAAD AAC/MP4 (`net.sourceforge.jaad`), and LWJGL STB Vorbis (`org.lwjgl.stb`).
- The implementation manages OpenAL sources/buffers, streaming queues, hardware position, seek, gain, and decoder worker threads.
- It also imports `StreamBridgeManager`, which belongs to a feature explicitly excluded from this port. That coupling must be removed before any adaptation.
- The source has a separate `MobileBridgeBackend`, but it reads external now-playing state / bridge endpoints and does not provide YouTube audio playback. It is not an acceptable substitute for a player and is excluded from this port.

## Nebula dependency and platform findings

- The root `build.gradle` currently declares Minecraft, Fabric Loader, and Fabric API only. It does not declare JLayer or JAAD.
- LWJGL classes are part of the Minecraft runtime dependency graph, but their native OpenAL/STB availability and behavior on a given Android launcher build cannot be inferred from Java compilation.
- Java Sound output (`SourceDataLine`) is not a viable Android assumption and is not introduced.
- No standalone Android audio API is exposed by the current Nebula Fabric code in the inspected tree.
- Adding decoder jars alone would not solve output-device compatibility, native library loading, or lifecycle ownership.

## Current Nebula YouTube path

1. `YouTubeMusicSearch` returns catalog metadata.
2. `YouTubeMusicQueue` stores tracks and navigates the list.
3. `YouTubeAudioResolver` calls the YouTube player endpoint and accepts only directly exposed HTTPS audio URLs.
4. The resolver explicitly rejects formats that only expose `signatureCipher`; it is not a complete YouTube signature decipherer.
5. There is currently no consumer that decodes the resolved stream and outputs audio. Consequently play/pause/seek/progress cannot truthfully be exposed as working YouTube playback yet.

## Port decision / next implementation boundary

Do not copy `NativeAudioPlayer` wholesale and do not revive Mobile Bridge or Stream Bridge. The next implementation step must first establish a supported output contract for the target runtime:

- Verify whether the actual Zalith/Mobile GLUES runtime exposes a usable OpenAL context owned by Minecraft, and identify a safe client-thread/render lifecycle boundary for OpenAL operations.
- If OpenAL is supported, adapt a narrow Nebula-owned streaming backend that reuses Minecraft's existing context rather than creating or destroying a second device/context. Isolate decoders behind a small interface and add only the codecs/dependencies actually required by formats returned from the resolver.
- If OpenAL is not supported on the target runtime, use a documented Android host audio bridge only if it is already part of the supported launcher integration and does not reintroduce the excluded LyricsZymu bridge feature.
- Keep audio I/O and decoding off the render thread; publish immutable playback snapshots to the Music Hub and the shared lyrics clock.
- Add generation-based cancellation so stale network/decoder callbacks cannot restart a track after stop, skip, or client shutdown.

## Scope exclusions

No Stream Bridge, Mobile Bridge, Live Chat, Cosmetics, Custom Sky, or unrelated HUD integration is included. This audit changes no existing Nebula UI or registrations.

## Verification

This is a source/dependency audit commit only. It does not claim audio playback, Android output, or in-game behavior is working. Gradle build and Zalith runtime testing remain outstanding.
