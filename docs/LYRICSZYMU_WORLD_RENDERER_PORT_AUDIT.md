# LyricsZymu world lyric renderer port audit

Scope: the source-backed world/3D lyric rendering family only. This is a focused follow-up to the shared playback-clock integration; it does not claim that any renderer is ported or enabled.

## Source files inspected

All seven style classes live under `lyricszymu-src/src/main/java/Dev/lyricszymu/render/`:

| Source class | Source behavior / entry points | Nebula adaptation boundary |
| --- | --- | --- |
| `WorldLyrics` | Stateful world placement, chunked word reveals, collision/clearance checks, camera-facing placement; `tick`, `render`, `renderWorld`, `renderGhost`. | Needs a client-tick state adapter plus separate HUD/world render adapters. Depends on source `MediaManager`, `LZConfig`, `Proj`, `Themes`, and source mixin accessor. |
| `World3DLyrics` | Up to two spatial lyric lines, ray-clearance placement, billboard matrices, per-character cascade exit, neon blink; `tick`, `renderWorld`. | Can consume Nebula's immutable lyric timeline, but requires a dedicated world render callback and a deliberate 1.21.11 buffer/pose port. |
| `AirLyrics` | Sky/floating word placement, slot selection, cave/sky checks, word chunking and particle-like motion; `render`, internal sky/floating paths. | Requires camera/world state and render-stage integration; cannot be treated as a HUD-only style. |
| `CollagePopLyrics` | Word-card collage packing, pop/punch animation, fixed/live 2D and 3D anchors; `tick`, `render`, `renderWorld`. | Preserve its cluster packing and word animation model separately from the MC draw calls. |
| `SparkleDriftLyrics` | Drift-line slots, intro cards, sparkle particles, 3D poses and cached font styling; `tick`, `renderWorld`. | Port state/particle simulation independently; intro-card metadata currently reads source `Track` and `MediaManager`. |
| `StickerPulseLyrics` | Sticker-like word layout, stretch/bounce animation, fixed HUD/world anchors; `tick`, `render`, `renderWorld`. | Port layout and animation independently; render adapters must handle both HUD and world dimensions. |
| `KineticLyrics` | Two-dimensional and world-space word rendering, glow, particles, fixed/live anchors; `tick`, `render`, `renderWorld`. | Nebula currently has a render-independent `KineticLyricsLayout`; source draw behavior is not yet wired to Minecraft rendering. |

## Compatibility findings

1. The source renderer classes are not drop-in Java sources. Their Minecraft references use intermediary names such as `class_4587`, `class_4597`, `class_4184`, and `class_327`, while Nebula uses named 1.21.11 imports. Copying them would leave mapping and signature mismatches.
2. The world renderers directly depend on source application singletons/configuration (`ConfigManager`, `LZConfig`, `MediaManager`, `Proj`, `Hud`, `Themes`, and in places `Track`). Those must be replaced by narrow Nebula adapters, not recreated as a second client/runtime.
3. The source world renderers issue Minecraft draw calls through pose stacks, vertex consumers, text renderers, matrices, and in some cases shader/render-system state. Their draw calls need to be checked against Nebula's exact 1.21.11 render stage and buffer ownership. Calling them from an arbitrary HUD callback risks invalid render-pass or buffer lifecycle errors.
4. `World3DLyrics` imports `NativeAudioPlayer` even though its lyric animation is driven by `MediaManager`; this is an unwanted coupling for Nebula. The port should use only the shared playback clock and lyric document.
5. The source classes are large stateful renderers (roughly 34–90 KB each). A safe port should separate immutable layout/animation frames from render-thread drawing, rather than copy entire classes and their unrelated source globals.
6. Existing Nebula integration point: `MusicHubController.lyricsTimeline()` and `lyricsPlaybackSnapshot(...)` provide clock-sampled data. Existing `src/main/java/dev/nebula/client/mixin/LevelRendererMixin.java` is not itself a suitable lyric render hook; it currently modifies vanilla sky clear color and block outline color only.

## Port plan

- First adapt the source algorithms into pure, bounded frame/layout models using `LyricsTimeline`, `LyricsLine`, and `LyricsStyleSettings`.
- Keep independent state per style, reset it on track change/stop/seek, and cap active lines/particles to source-like limits.
- Add one Nebula-owned world-render integration point at a verified 1.21.11 render stage; do not add a second renderer registration per style.
- Implement world-space styles only after confirming pose-stack, camera-relative coordinates, light, text buffer, and buffer flush ownership for that stage.
- Keep HUD styles on the existing Nebula HUD route; do not add duplicate Music Hub pages or keybinds.
- Validate each style independently before exposing it in style selection. A style is not complete merely because its source class compiles.

## Explicitly not ported in this audit

No source renderer code, mixin, dependency, event registration, UI, or runtime behavior was added. Stream Bridge, Live Chat, Cosmetics, Custom Sky, and unrelated source application systems remain excluded.
