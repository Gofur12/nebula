# Nebula Client (Fabric 1.21.11)

Client-side Minecraft Java mod with a premium nebula / liquid-glass interface, two layouts, and one shared configuration. Credit: **Premium by ImzyyXEnjokXBreze**.

| Mode | Open | Layout |
|---|---|---|
| In-game | F12 by default (customizable) | Portrait app-style panel; draggable from its header |
| Mod Menu | Configure button | Landscape sidebar and content panel |

## UI and navigation

The 15 pages are Main Menu, Home, Renderer, Combat HUD, Movement, Player, Performance, HUD Editor, Cosmetic, Cyberspace, Custom Sky, Config Manager, Settings, About, and Keybind. The visual direction uses a dark navy / black nebula palette with aurora violet and cyan accents, glossy glass highlights, animated stars, soft glow, spring transitions, and optional grid / parallax effects.

The UI animation target defaults to **90 FPS**. Adaptive UI reduces decorative effect quality when the measured frame time is over budget; it does not cap or force Minecraft to render at 90 FPS. The device, renderer, world, mods, and server still determine actual game FPS.

## Implemented in this source

- Liquid-glass controls: blur-style frosted layers, transparency, glass strength, glow, glossy sheen, font, scale, animation speed, sound, and theme selection.
- Nebula Aurora default theme plus Nebula Purple, Midnight Violet, Dark Magenta, Deep Space, AMOLED Black, and Custom Gradient.
- Searchable Renderer, Combat HUD, Movement, Player, Performance, and HUD catalogs with All / Enabled / Favorites / Recent filters, per-item flags, favorites, recent list, notifications, module reset, enable / disable, and Panic All.
- Renderer: custom crosshair is drawn by the in-game HUD hook; size, thickness, RGB color, and movement-reactive gap are configurable. Fullbright uses the lightmap hook. Damage tint, no-vignette, no-spyglass, no-pumpkin, and no-fire overlays are connected to client rendering hooks. Target entity/item glow, vanilla block outline coloring, separate container outline color, configurable nametag visibility/range, and local armor/enchantment glint removal are wired to rendering hooks. Particle, weather, cloud, and entity-distance settings alter local client options.
- Movement: toggle sprint, native auto-jump, a two-extra-jump option, Run Fast, Survival Flight, and No Fall Damage. The latter three gameplay changes are limited to integrated single-player. Sprint, sneak, speed, velocity, and fall-distance HUD rows use live player values.
- Player HUD: health, absorption, armor, hunger, saturation, XP, level, coordinates, biome, dimension, facing, speed, ping, FPS, session time, inventory, totem, golden-apple, potion, and selected-item values are read from the current player/world.
- Combat telemetry: left and right clicks-per-second are counted from mouse input. A passive crosshair target card can show target name, health, armor, distance, health bar, vanilla attack charge, and an airborne-state indicator. God Mode cancels player damage only in integrated single-player. The Combat HUD page itself never automates anything; automatic combat lives on the gated Auto, Macro and PvP pages.
- Performance: presets, render/simulation distance, adaptive distance and particle adjustment, FPS cap, and live current/average/minimum/maximum FPS, heap usage, allocated/max RAM, CPU architecture/thread count, loaded entity count, and loaded chunk count. FPS Booster combines client-side particle/entity/weather/cloud reductions. It cannot force a device to maintain 90 FPS.
- HUD Editor: live player-data preview, drag-to-position preview, center snapping, X/Y position, scale, transparency, text/accent colors, background, per-element visibility, reset, and a dedicated save/load layout JSON file.
- Cosmetic: walk/run/jump/fall trails spawn colored dust particles with selectable scale style and color.
- Cyberspace menu ambience: starfield, grid, parallax, intensity and animated gradients.
- Custom Sky profile: custom top/horizon sky colors and fog tint use client rendering hooks. Visual time changes the integrated single-player world's time and restores the previous time when disabled.
- Starter Kit: creates one starter chest per player on first Survival entry in an integrated single-player world. Basic fills 3 slots; Premium-local fills 5 slots. The tier selector is a local profile choice, not verified payment or account entitlement. Remote multiplayer worlds are not changed.
- Config Manager: save, load, duplicate, rename, delete, export, import, reset current settings, and profile persistence for themes, module flags, favorites, HUD settings, performance preferences, and keybind.
- Keybind conflict check and restoration when loading a saved profile.
- Local Home dashboard for FPS, RAM use, active module flags, client state, theme, font, render distance, and quick settings.

## Implementation boundaries

This is a client-side Fabric mod. Server-authoritative features in this build (God Mode, No Fall Damage, Run Fast, Survival Flight, and starter chest grants) are only registered against the integrated single-player server. They do not grant permissions or change behavior on remote multiplayer servers. The Premium-local selector is not a payment entitlement. The Auto / Macro modules documented below are present in this source and are controlled by `NebulaPolicyGate`; an allowlist entry is only a local user assertion, not proof that a remote server has approved the tools. The crosshair target card is passive telemetry; it does not aim or rotate the camera. The airborne indicator reports movement state, not a guarantee that Minecraft will register a critical hit.

The 90 FPS value is an animation / UI target, not a frame-rate guarantee. The runtime reduces local rendering options when relevant optimization modules are enabled and restores the original settings when those modules are disabled or the player leaves the world.

## Config paths

- Main config: `config/nebulaclient.json`
- Saved profiles: `config/nebulaclient/profiles/*.json`
- Exported profiles: `config/nebulaclient/exports/*.json`
- HUD layout: `config/nebulaclient/hud-layout.json`

To import, put a compatible exported JSON file in the `exports` folder and enter its filename (without `.json`) in Config Manager. Export and import are local file operations; no system file picker is included.

## Build

Requirements: Java 21 and network access to the Gradle / Fabric Maven repositories. The build is configured for Fabric Loom **1.14.10**, Gradle **9.2.1**, Minecraft **1.21.11**, Fabric Loader **0.18.1**, and Fabric API **0.141.5+1.21.11**.

```bash
gradle wrapper --gradle-version 9.2.1 --distribution-type bin
python3 scripts/fetch_fonts.py  # optional; CI also attempts this
./gradlew --no-daemon clean build
```

GitHub Actions sets up Java 21 and Gradle 9.2.1, generates the wrapper when its binary JAR is absent, runs a clean build, and uploads the remapped mod JAR. It has read-only repository permissions, a 30-minute job timeout, and cancels duplicate runs for the same ref.

## Validation status

Source structure, JSON resources, workflow YAML, and whitespace checks were reviewed locally. A full Gradle/Loom build could not be executed in this environment because the Gradle distribution download failed and no local Gradle installation or cached Loom distribution is available. The first GitHub Actions run is still the authoritative build check; no claim is made that a JAR build has already passed or that the mod has been tested in a live Minecraft instance.

## Auto, Macro and the Server Policy Gate (added)

New pages **Auto** and **Macro** (Page.AUTOMATION / Page.MACRO), built on the existing `ModulePage`.
All modules are OFF by default, stored in `moduleStates`, so they are saved in config and in Config Manager profiles.

| Module | What it does |
| --- | --- |
| Trigger Bot | Attacks when the vanilla crosshair is already on a valid target and the attack cooldown is full. Default target: hostile mobs. Players only if enabled, and only where the gate allows. Options: fixed delay (ticks), max distance (up to vanilla reach 3), weapon-only, friends list. No camera movement, no aim assist, no random delay. |
| Auto Farm | Fully automatic bot. Finds mature wheat, carrots, potatoes or beetroot within a search radius (1-12) around you, walks to them, harvests and replants from the hotbar. Skips crops that need wading through water or that it cannot reach. Stops if another player is within 8 blocks, the inventory is full, or it meets lava or a ledge. |
| Auto Mining | Search-list bot. You pick which ores to look for (coal, iron, copper, gold, redstone, lapis, diamond, emerald). It only targets ores it could actually see (line of sight, loaded chunks, search radius 8-24, no x-ray), tunnels to the nearest one with stairs and mines it. If none is visible it can explore in a chosen direction (optional). Stops on low health, a nearly broken tool, fluid, unbreakable blocks or no safe floor. |
| Crystal Assist | Hold right click with an end crystal selected and aim at a block that is not obsidian or bedrock: it swaps to the obsidian in your hotbar, places it, swaps back, places the crystal on it, and repeats while you hold the button. Fixed tick delay (the macro delay slider), no aim assist, never attacks the crystal. Keep crystal and obsidian in the hotbar. |
| Macro End Crystal | Obsidian, crystal, attack. You aim at the base block yourself. |
| Macro Mace | Switch to the mace, attack (waits for full cooldown). |
| Macro Respawn Anchor | Place anchor, charge with glowstone, detonate. |

Macros pick items from the hotbar by type, use a fixed delay between steps (min 1 tick) and abort with a message if an item or target is missing.

### Server Policy Gate

`runtime/NebulaPolicyGate` (started from `NebulaServerFeatures.initialize()`):

1. Safe mode is the default: Auto, Trigger Bot and Macro are inactive on multiplayer servers.
2. They run freely in singleplayer and on a LAN world hosted by you.
3. On a multiplayer server they run only if its address is in the allowlist (Auto or Macro page). Add a server only if its rules allow such tools.
4. The page shows "Active here" or "Disabled here" with the reason.
5. Changing world or server stops every bot and macro.
6. The Panic keybind (Controls > Nebula Client) stops all macros and switches Trigger Bot off.

There is no code that hides, disguises or randomises behaviour to avoid server anti-cheat, and none will be added. Many servers ban Trigger Bot, Auto and Macro on sight: only use them where the rules allow it.

Keybinds: each module has an unbound key (toggle for the Auto modules and Trigger Bot, run for macros, plus Panic). Set them on the Nebula **Keybind** page (with conflict detection and "Bind anyway") or in Minecraft's Controls under "Nebula Client". Keys are mirrored into the config, so profiles carry them.

### Not done in this round (explicitly postponed)

Cosmetic render layers (wings, cape, ears, hats, tattoo, glasses, eyes glow, AfterSwing), Custom Sky variants, Cyberspace, fall shockwave, Soundfy, Lyrich, kill effect and the HUD Editor "Now Playing" / "Lyrics" elements. The "kalcer" cap assumption (culture/streetwear cap) applies when the hats are built.

### Test status

Not compiled or run yet. The code was written without access to the Minecraft/Loom toolchain, so run the GitHub Actions build first and fix any mapping mismatches it reports.


## Compatibility, protection and private testing roadmap

The following engineering tracks are intended for controlled testing and servers whose rules explicitly permit the relevant client modifications. They do not include hiding automation, spoofing client identity, manipulating anti-cheat telemetry, or evading enforcement on public servers.

1. **Anti-cheat compatibility:** keep Nebula compatible with vanilla/Fabric networking and rendering; identify Mixin conflicts, unsupported mappings, and false-positive crash reports. Compatibility work must not change or disguise gameplay packets.
2. **Client protection:** validate local configuration inputs, fail closed when the world/server context changes, stop automation on disconnect or world transition, and preserve a panic stop. Local diagnostics must avoid collecting account credentials or publishing server addresses.
3. **Private anti-cheat testing:** use a locally hosted test server with explicit operator control. Record test cases, expected server-side outcomes, and client logs. Do not run tests against servers without permission.
4. **Evasion research (simulation only):** model detection scenarios using synthetic events and local test fixtures. Do not implement stealth, packet spoofing, randomized bot timing intended to avoid detection, anti-cheat bypass, or concealment of prohibited modules.

### Current implementation notes

- `NebulaPolicyGate` allows automation in integrated singleplayer, and on remote servers only when their address is manually allowlisted. The allowlist is not an authorization handshake and cannot verify server rules.
- A world/server transition invokes `NebulaAutomation.stopAllAndDisable`. The gate is a client-side safety guard, not a security boundary against a hostile server.
- Build validation still requires Gradle 9.2.1, Java 21, and the configured Fabric dependencies. This source archive intentionally does not include the Gradle wrapper JAR; use the documented CI workflow or generate the wrapper before building.


## PvP page

The PvP page (`Page.PVP`) is currently empty. The 26 built-in PvP modules (Anchor Aura, Anti Anvil, Anti Bed, Arrow Dodge, Auto Anvil, Auto Armor, Auto City, Auto Exp, Auto Log, Auto Trap, Auto Weapon, Auto Web, Bed Aura, Bow Aimbot, Bow Spam, Criticals, Crystal Aura, Hitboxes, Hole Filler, Kill Aura, Offhand, Quiver, Self Anvil, Self Trap, Self Web, Surround) and the Auto Totem module were removed so other combat modules can be moved in.

What is kept for the new modules: the catalogue and option store (`PvpModules`), the tick driver (`NebulaPvp.tick`), the shared helpers (`PvpUtil`), the PvP page UI, and the Server Policy Gate rules (modules only run in singleplayer, own LAN, or an approved server; Panic stops and switches off everything).
