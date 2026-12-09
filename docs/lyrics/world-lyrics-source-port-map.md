# WorldLyrics source port map

## Scope

This audit covers the original `lyricszymu-src/src/main/java/Dev/lyricszymu/render/WorldLyrics.java` implementation and the Nebula 1.21.11 renderer seam. It does not copy the decompiled source class into Nebula. The source is tightly coupled to LyricsZymu's media/config/render globals and intermediary Minecraft names.

## Original behavior found

- `tick()` owns a persistent visible-placement set, clears it on song sequence changes and backward seeks, and chooses the active timed lyric line from media position.
- Lines are split into word chunks for floating/sky modes; each chunk is emitted close to its word timestamps and tracked to avoid duplicate placements.
- Placements are retained across lines and receive exit timestamps; line count, word timing, pause fade, view visibility, and per-placement occlusion all influence lifetime.
- `place()` scores multiple candidate yaw/pitch/distance positions against block raycasts, existing lyric placements, player/entity view boxes, cloud height, and available clearance.
- `wallPlace()` raycasts for a suitable wall surface, computes a surface quaternion, then `fitToSurface()` samples block collision/empty space to fit text to the surface.
- `wordAnim()` implements source-specific enter modes (NEON/FADE/RISE/overshoot), staggered exit modes (FLOAT_UP/DRIFT), word reveal, and a final-word pulse.
- `renderWorld()` uses source font/theme helpers, two-color/shadow/glow layers, see-through text, fog swapping for SKY, and a special ghost pass for floating/sky occlusion.
- `WorldLyrics` delegates World3D and Air to their own renderers. Those are already handled by Nebula's separate adapters and must not be rendered a second time here.

## Dependency map

| Source dependency | Role in WorldLyrics | Nebula adaptation |
|---|---|---|
| `MediaManager`, `Lyrics` | Playback position, song sequence, line/word timestamps, playback readiness | `MusicHubController`, `LyricsDocument`, `LyricsTimeline`, `MusicPlaybackClock` |
| `ConfigManager`, `LZConfig` | Style, placement, animation, font, opacity and effect settings | `LyricsStyleSettings` plus Nebula-owned persisted settings |
| `Proj` | Camera/player origin, yaw/pitch, direction vectors | 1.21.11 `Camera`, player interpolation and JOML vectors |
| `Anim` | Easing, deterministic hash, time-based animation | Small pure helpers in Nebula lyrics package |
| `Fonts`, `Gfx` | Font metrics, custom fonts, glyph widths | Minecraft `Font` metrics initially; custom font backend needs separate audit |
| `Themes`, `Col` | Theme palette and ARGB compositing | Active/inactive/accent colors in `LyricsStyleSettings` |
| `Hud` | Focus/beat/screenshot flags | Omit unrelated HUD coupling; use renderer visibility/settings only |
| `AutoPerf` | Performance instrumentation | Omit until Nebula has a shared renderer profiler |
| `IrisCompat`, `GameRendererAccessor`, `RenderSystem` | Shader compatibility and fog state swap | Do not port fog mutation or accessor; use supported Fabric world render event |
| `AirLyrics`, `World3DLyrics` | Alternate renderer delegation | Keep existing dedicated adapters; no duplicate rendering |

## Compatibility findings

1. The source imports intermediary `class_*` symbols and uses source-project mixins/accessors. These are not stable named Yarn APIs and cannot be copied as-is.
2. The source's render lifecycle is split across tick, world render, screen render, and ghost/shader passes. Nebula currently registers one `WorldRenderEvents.END_MAIN` adapter; porting only a draw loop would lose placement lifecycle and can cause flicker or stale text.
3. The source mutates shader fog and uses a custom shader layer. That path is unsafe to transplant without a 1.21.11-specific pipeline audit, especially on Android/Mobile GLUES.
4. World placement performs repeated raycasts and collision sampling. It must be bounded/cached and tick-driven, not recomputed for every word in the render callback.
5. Source features WALL, SKY, FLOATING, and SCREEN are modes inside the same renderer, not separate named style entries in Nebula's seven-style selector. Nebula's current `WORLD` style needs an explicit product decision for which source mode(s) it represents; blindly mapping all four would be misleading.
6. The original source handles per-word timing and multi-line persistence. Nebula's current `LyricsTimeline` exposes active/previous/next line and word timing, but does not preserve the source renderer's visible placement history. A dedicated bounded placement model is required.

## Port sequence

- Phase 1: implement a pure `WorldLyricsPlacementState` driven from client tick, with song/seek invalidation, word-chunk scheduling, bounded visible placements, enter/exit clocks, and deterministic seeds.
- Phase 2: port the source's FLOATING placement strategy using camera-relative candidate scoring and a strict raycast budget. Keep WALL/SKY as separate follow-up modes unless Nebula exposes them explicitly.
- Phase 3: implement word reveal/enter/exit animation and line-level active highlighting using Nebula colors/settings.
- Phase 4: render through the existing `WorldLyricsWorldRenderer` registration and Minecraft 1.21.11 text pipeline. Do not add another event registration, fog mutation, or source mixin.
- Phase 5: audit frame-time and Android behavior; validate with a real game build and Zalith/Mobile GLUES runtime.

## Current status

This commit is an implementation audit and dependency map, not a completed WorldLyrics renderer. Existing World3D/Air adapters remain separate. No build, CI run, Minecraft runtime test, or Android test is claimed by this document.
