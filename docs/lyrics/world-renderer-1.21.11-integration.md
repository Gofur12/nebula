# Lyrics world renderer integration — Minecraft 1.21.11

## Scope of this batch

This is a renderer API compatibility audit for the two remaining spatial styles:
- `World3DLyrics`: persistent two-line spatial billboard with character entrance/exit animation.
- `AirLyrics`: timestamped word chunks distributed into camera-relative sky slots.

It does not change the existing HUD renderer, lyric timeline, playback clock, style settings, or any excluded LyricsZymu features.

## Verified target versions

Nebula currently declares:
- Minecraft `1.21.11`
- Fabric Loader `0.18.1`
- Fabric API `0.141.5+1.21.11`
- Java `21`

## Supported Fabric rendering seam

The 1.21.11 Fabric API moved the world-render callbacks to:

`net.fabricmc.fabric.api.client.rendering.v1.world`

The supported callback is `WorldRenderEvents`, not the older 1.21.x package in
`net.fabricmc.fabric.api.client.rendering.v1`.

The 1.21.11 API documents the world-render event family as the supported extension
point for `LevelRenderer.renderLevel(...)`, specifically to avoid conflict-prone
mixin injections into that method. The drawing events expose the current world
render context and are designed for render work during the corresponding vanilla
render phase.

For the lyrics adapter, use `WorldRenderEvents.END_MAIN` as the initial drawing
phase: the main world pass (terrain, entities, and translucent terrain) has been
drawn, while the hand/GUI pass has not started. This keeps the world-space lyric
plane in the world render rather than faking it as HUD text.

The 1.21.11 `WorldRenderContext` exposes:
- `matrices()`: Mojang `PoseStack`.
- `consumers()`: Mojang `MultiBufferSource`.
- `commandQueue()`: `SubmitNodeCollector`.
- inherited `gameRenderer()`, `worldRenderer()`, and `worldState()`.

The context deliberately exposes render-state-oriented data. Unlike older API
versions, it does not directly expose the old `Camera` accessor in this interface.
The implementation must obtain camera position/orientation through an API verified
against the exact 1.21.11 Mojang mappings, or derive it from the supported render
state. Do not copy older Fabric 1.21.4 examples that call `context.camera()`.

## Existing Nebula components to reuse

- `MusicHubController.get()`: single music backend and style configuration.
- `MusicHubController.playbackClock()`: shared media clock.
- `MusicHubController.lyricsTimeline()`: timestamp-resolved active line and word timing.
- `LyricsStyleSettings`: selected style, colors, opacity, glow, scale, position, and effects.
- `World3DLyricsLayout`: two-line character animation model; no Minecraft dependency.
- `World3DLyricsPlacement`: stable player-relative anchor and billboard calculation.
- `AirLyricsLayout`: source-inspired sky-slot and timed word-chunk model.
- Existing `NebulaClient` client initializer: one place to register the Fabric event.

## Adapter responsibilities

### World3DLyrics

1. Only run when the selected style is `WORLD_3D` and a track plus timestamped lyrics exist.
2. Sample `World3DLyricsLayout` once per world-render callback using the shared timeline.
3. Compute the stable anchor with `World3DLyricsPlacement`; raycast on the client thread
   to shorten the anchor when a block obstructs the line.
4. Convert the placement to camera-relative coordinates before emitting vertices.
5. Apply camera-facing billboard rotation, text scale, per-character opacity, and exit
   offsets from the layout frame.
6. Use Minecraft's world text rendering path and the event's provided render context;
   do not create an OpenAL/GL context or retain render buffers across frames.

### AirLyrics

1. Only run when the selected style is `AIR`.
2. Sample `AirLyricsLayout` with current camera yaw/pitch, lyric timeline, and sky visibility.
3. Convert each chunk's yaw/pitch/distance into a world-space anchor around the camera.
4. Render the word chunks as camera-facing text with each frame's scale and opacity.
5. Respect the model's underground suppression result; do not render sky chunks through
   solid terrain when underground display is disabled.

## Registration and lifecycle constraints

- Register one `WorldRenderEvents.END_MAIN` callback from `NebulaClient.onInitializeClient()`.
- Do not add a second `LevelRendererMixin` or a second render registration.
- Do not do network, disk, lyric fetching, or texture decoding from the render callback.
- Do not retain `PoseStack`, `MultiBufferSource`, or callback context references.
- Return immediately when there is no player, level, track, lyric document, or selected
  world-space style.
- Keep the callback safe when the Music Hub is closed or lyrics are unavailable.

## Compatibility decisions / remaining blockers

- The old Fabric 1.21.4 `WorldRenderContext.camera()` examples are not valid evidence
  for the 1.21.11 package; do not paste them into Nebula.
- The 1.21.11 callback and render-context package are verified from the exact target
  Fabric API Javadocs. The final camera accessor and text draw signature still need to
  be checked against the resolved 1.21.11 Mojang-mapped Minecraft artifacts before
  writing the renderer adapter.
- The source's `World3DLyrics` and `AirLyrics` depend on LyricsZymu global helpers and
  cannot be copied wholesale. Nebula's existing layout models are the portable behavior
  layer; the adapter should only bridge those frames to Minecraft rendering.
- This audit does not claim either spatial style is rendered yet.

## Verification

No Gradle build, Mixin audit, GitHub Actions run, or Zalith/Mobile GLUES runtime test
was performed in this documentation-only batch.
