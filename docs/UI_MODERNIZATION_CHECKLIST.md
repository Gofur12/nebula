# Nebula UI Modernization — Master Checklist

Design baseline from the three supplied references:
- Liquid Glass with Dark / Light appearance.
- Floating translucent panels with rounded corners and visible game / wallpaper behind them.
- Capsule navigation with icons and a smoothly moving active indicator.
- Modern, crisp typography and vector-style icons.
- One coherent design across the launcher, settings, modules, dialogs, HUD, and overlays.
- Android-first performance: adaptive effects and no expensive per-frame framebuffer work in the baseline renderer.

## Phase 1 — Rendering foundation
- [x] Reuse Nebula's existing panel, card, theme, and Liquid Glass systems rather than rebuilding the UI.
- [x] Remove the obsolete LyricsZymu font namespace fallback.
- [x] Set bundled Montserrat as the default font.
- [x] Remove the obsolete LyricsZymu Script font option.
- [x] Remove LyricsZymu texture dependencies from the glass surface renderer.
- [x] Provide texture-free rounded glass surfaces using native UI primitives.
- [ ] Verify glass surfaces visually in Minecraft 1.21.11.
- [ ] Verify font loading on Android and desktop after resource reload.

## Phase 2 — Theme system
- [x] Add a persisted Dark / Light appearance mode with independent accent themes.
- [x] Preserve the selected Nebula accent theme when switching appearance.
- [x] Define light and dark text and muted text; surface colors adapt through the selected theme.
- [ ] Audit border and focus contrast across every page.
- [x] Persist the appearance selection.
- [ ] Add and verify a smooth appearance transition.
- [ ] Verify contrast in all settings and module pages.

## Phase 3 — Floating Glass Panel
- [x] Refine main panel translucency, frost, reflections, and edge highlights for both appearance modes.
- [x] Improve shared card, toggle, slider, and input surface contrast for light and dark appearances.
- [ ] Finish consistent pressed, disabled, and selected states across all widget types.\n- [x] Give the existing toast surface a consistent glass treatment and severity indicator.
- [ ] Standardize radius, padding, spacing, hover, pressed, selected, and disabled states.
- [ ] Ensure the game / wallpaper remains visible behind the panel.
- [x] Keep panel/card base surfaces readable at Low quality without depending on glass overlays.

## Phase 4 — Navigation V2
- [x] Implement the portrait horizontal glass capsule navigation surface.
- [ ] Add consistent vector icons and labels to every navigation item.
- [x] Add a spring-driven moving active indicator with smooth easing.
- [x] Preserve portrait and landscape navigation behavior and existing hitboxes.
- [ ] Verify touch, mouse, keyboard, and horizontal scrolling in-game.

## Phase 5 — Main dashboard and module hub
- [x] Refresh dashboard and About branding to Nebula Client without legacy creator labels.
- [x] Add a compact page-aware catalogue header for module hubs.
- [ ] Modernize dashboard status cards, quick actions, and responsive hierarchy.
- [x] Add live module search plus All / Enabled / Favorites / Recent filters.
- [x] Refine module cards with a compact enabled-state rail and status dot.
- [ ] Add explicit category grouping to module catalogues.
- [ ] Preserve existing module registrations, settings, and actions.
- [ ] Prevent duplicate pages and duplicate module entries.

## Phase 6 — Settings and dialogs
- [x] Add active-state markers to theme and quality selectors.
- [x] Add a lightweight Liquid Glass preview using existing native UI primitives.
- [ ] Apply the shared visual system to every settings section.
- [ ] Finish consistent slider, toggle, color-control, and keybind styling.
- [x] Persist the Effects Quality selection immediately when Auto Save is enabled.
- [x] Polish existing two-step destructive confirmations through their armed/primary button state (confirmation logic and timeout preserved).\n- [x] Restyle existing toast notifications as compact adaptive Dark / Light glass capsules with a severity rail and eased entrance/exit.\n- [ ] Add contextual tooltips and a dedicated modal dialog surface where interaction flows need them.\n- [ ] Verify toast placement and clipping in portrait and landscape.
- [ ] Keep long settings pages scrollable and clipped correctly.

## Phase 7 — HUD and in-game overlays
- [x] Apply an adaptive Dark / Light glass-like surface, accent rail, and restrained edge treatment to the live status HUD.
- [x] Use appearance-aware HUD panel and text contrast for the live status panel, target telemetry, and compact item/block cards.
- [x] Preserve existing drag, scale, position, transparency, snap-center, edit-mode, and saved-layout controls.
- [x] Keep the in-world HUD on lightweight GuiGraphics fills; no menu blur, framebuffer, or glass renderer dependency.

## Phase 8 — Crisp visual quality and motion
- [x] Set a bundled modern sans-serif default font.
- [ ] Review all font sizes and weights at multiple UI scales.
- [ ] Review icon stroke thickness and alignment at multiple UI scales.
- [ ] Replace visibly pixelated decorative edges where native primitives allow.
- [ ] Standardize animation easing, timing, and reduced-animation behavior.
- [ ] Verify stable frame pacing at 60 / 90 / 120 FPS targets.

## Phase 9 — Android performance and compatibility
- [ ] Verify Low / Medium / High quality behavior.
- [ ] Verify adaptive quality under frame-time pressure.
- [ ] Avoid unnecessary framebuffers, per-frame allocations, and expensive blur passes.
- [ ] Test portrait and landscape layouts on Android.
- [ ] Test desktop mouse and keyboard interaction.

## Phase 10 — Final validation
- [ ] Run the Minecraft 1.21.11 / Fabric / Java 21 CI build.
- [ ] Fix all compile and resource-loading errors.
- [ ] Test the title screen, Mod Menu, in-game panel, settings, module pages, HUD, and dialogs.
- [ ] Confirm no Nebula gameplay feature or configuration was removed.
- [ ] Record the final verified commit and build result.

Status note: checked items mean code changes are committed; unchecked items still require implementation or verification. A commit alone does not count as a successful build or in-game visual test.
