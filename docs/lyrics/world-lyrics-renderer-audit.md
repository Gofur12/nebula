# WorldLyrics renderer port audit

Status: source audit only; no renderer is registered by this change.

## Source behavior traced

Reference: `lyricszymu-src/src/main/java/Dev/lyricszymu/render/WorldLyrics.java`.

The source renderer is not a HUD text widget. Its pipeline is split across:

1. `onEvent`: clears placed-line history on song/stop and delegates lifecycle changes to AirLyrics/World3DLyrics.
2. `tick`: reads the media position and song sequence, detects backward seeks, chooses the last-started lyric line, creates deterministic placed-word groups, retires old groups, and updates visibility/occlusion.
3. `place` / `anchor` / `facing`: calculates world-space anchors, view-lock offsets, billboard orientation, and optional block-raycast clearance.
4. `renderWorld`: receives a pose stack and vertex-consumer provider, translates relative to the active camera, billboards each word group, and draws through the source font/theme helpers.
5. `wordAnim` / `neon3d`: applies the source enter/exit animation, active-word glow, beat pulse, two-colour treatment, shadow, and see-through pass.

The source has multiple world placement modes (including floating, sky, and wall behavior) plus special delegation to AirLyrics and World3DLyrics. These modes are not interchangeable with the single Nebula `WORLD` style identifier.

## Existing Nebula integration points

- `MusicHubController.lyricsTimeline()` is the shared-clock, render-ready timeline source.
- `LyricsStyleSettings` already carries the shared text, colour, opacity, glow, animation, transition, position, and scale settings.
- `GuiMixin` currently invokes only `KineticLyricsHudRenderer` at the HUD render tail.
- `World3DLyricsLayout` and `World3DLyricsPlacement` are render-independent models; neither is a WorldLyrics renderer.
- `NebulaClient` owns the single client initializer. No WorldLyrics world-render callback is currently registered.

## Compatibility boundary

The reference source uses intermediary/decompiled Minecraft symbols and source-owned helpers (`Proj`, `Fonts`, `Themes`, `Col`, `Anim`, `Hud`, `AutoPerf`, `MediaManager`, and `LZConfig`). Those helpers are coupled to the original app and cannot be copied as a working Nebula renderer.

Nebula targets Minecraft 1.21.11 with official Mojang mappings and Fabric API 0.141.5. A safe port must use the target's mapped world-render callback/context, camera pose, render buffers, font drawing API, and render layer semantics. It must not import source fog replacement, source app state, or unrelated HUD/stream systems.

## Implementation plan / acceptance checks

- Add exactly one world-render callback owned by the existing Nebula client initializer.
- Render only when a track exists, the selected style is `WORLD`, lyrics are available, and the player/world are present.
- Sample `MusicHubController.lyricsTimeline()` on the render thread; never perform network or disk I/O from the callback.
- Use camera-relative coordinates and a camera-facing billboard; keep per-frame allocations bounded and avoid a per-word unbounded particle/entity loop.
- Preserve active-word timing and source enter/exit behavior while applying Nebula's shared style settings.
- Clear renderer state on track change, stop, world unload, and backward seek.
- Verify compilation against the exact 1.21.11 mapped API before enabling the callback; test shader/see-through behavior separately.

## Explicitly not ported here

No world renderer, event registration, new mixin, font asset, source helper, fog change, or UI page is added by this audit. This avoids introducing a callback against guessed 1.21.11 signatures or claiming that the style renders when it does not.
