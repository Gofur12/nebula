package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.PremiumLicense;
import dev.nebula.client.ui.Page;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Searchable catalogue for features wired to the live client runtime. */
public final class ModulePage {
    private record Entry(String id, String name, String detail) {}

    private static Entry e(String name, String detail) {
        String id = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
        return new Entry(id, name, detail);
    }

    private static final Map<Page, List<Entry>> CATALOG = Map.of(
        Page.RENDERER, List.of(
            e("Fullbright", "Client lightmap brightness"),
            e("Custom Crosshair", "Draw a configurable crosshair"),
            e("Dynamic Crosshair", "Expand crosshair gap while moving"),
            e("Damage Tint", "Brief screen tint when health decreases"),
            e("No Pumpkin Overlay", "Hide the pumpkin screen overlay"),
            e("No Fire Overlay", "Hide the first-person fire overlay"),
            e("No Vignette", "Remove the screen-edge vignette"),
            e("No Spyglass Overlay", "Hide the spyglass frame"),
            e("Entity Highlight", "Outline loaded non-player entities within the current render-distance boundary"),
            e("Item Highlight", "Outline loaded dropped items within the current render-distance boundary"),
            e("Block Highlight", "Color the vanilla block target outline"),
            e("Container Highlight", "Use a distinct outline for a targeted container"),
            e("ESP Player", "Outline other loaded players up to the current render-distance boundary; does not request or load chunks"),
            e("ESP Chest", "Detect loaded chests, trapped chests, ender chests, barrels and all 16 shulker colors within render distance and a 17-block vertical scan band; refreshes a bounded 256-candidate cache every 15 ticks; block-entity containers use distinct silhouette markers"),
            e("ESP Base", "Keep cyan outline-only candidate markers by clustering nearby containers, workstations and automation blocks; retains up to 320 nearby utility candidates; candidates are not guaranteed base detections"),
            e("Xray", "Show loaded ore blocks through terrain with atlas textures where supported and distinct ore-color outlines; scan follows render distance within a 17-block vertical band, retains up to 256 nearest ore candidates, refreshes every 15 ticks and re-anchors after movement"),
            e("Block Outline Customization", "Set the target block outline color"),
            e("Custom Nametags", "Show entity nametags within the configured distance"),
            e("Player Nametags", "Show player nametags within the configured distance"),
            e("Enchantment Glint Control", "Disable enchantment glint on all item stacks locally"),
            e("Armor Glint Control", "Disable enchantment glint on armor locally"),
            e("Particle Control", "Reduce vanilla particle density"),
            e("Weather Optimization", "Reduce local weather effects"),
            e("FPS Display", "Live frame rate"),
            e("Ping Display", "Network latency"),
            e("Coordinates HUD", "World position"),
            e("Direction HUD", "Cardinal direction"),
            e("Dynamic Music HUD", "Animated music island with cover art, title, artist and playback time"),
            e("Animated Panorama", "60-frame Nebula title background with smooth cross-fade and slow camera pan")
        ),
        Page.CUSTOM_SKY, List.of(e("Custom Sky", "Original sky presets, PNG library and time-based color controls")),
        Page.NEBULA_SKY_3D, List.of(e("Nebula Sky 3D", "Five animated spherical nebula texture layers")),
        Page.COMBAT, List.of(
            e("Damage Tint", "Brief screen tint when health decreases"),
            e("Hit Color Indicator", "Change crosshair color while targeting an entity"),
            e("CPS Counter", "Live left and right mouse clicks per second"),
            e("Left CPS", "Left mouse clicks per second"),
            e("Right CPS", "Right mouse clicks per second"),
            e("Target HUD", "Passive information for the entity under the crosshair"),
            e("Target Name", "Show the crosshair target name"),
            e("Target Health", "Show current and maximum target health"),
            e("Target Distance", "Show distance to the crosshair target"),
            e("Target Armor", "Show target armor value"),
            e("Target Health Bar", "Show a health bar for the crosshair target"),
            e("Attack Cooldown Indicator", "Show the vanilla attack cooldown charge"),
            e("Critical Hit Indicator", "Show whether the player is airborne for a possible critical hit")
        ),
        Page.MOVEMENT, List.of(
            e("Toggle Sprint", "Toggle sprint while food allows it"),
            e("Sprint Status HUD", "Show current sprint state"),
            e("Sneak Status HUD", "Show current sneak state"),
            e("Speedometer", "Horizontal movement speed"),
            e("Movement Speed", "Movement speed in blocks per second"),
            e("Motion Information", "Live velocity vector"),
            e("Direction Indicator", "Current facing direction"),
            e("Fall Distance", "Current fall distance"),
            e("Velocity Display", "Horizontal and vertical velocity"),
            e("Coordinates Display", "Current XYZ position"),
            e("Movement Statistics", "Speed, direction and fall status"),
            e("Auto Jump", "Use Minecraft's native auto-jump option"),
            e("Triple Jump", "Two extra client-side jumps; multiplayer servers may correct movement"),
            e("Run Fast", "Client sprint assist; integrated single-player can grant a speed modifier; remote server movement rules apply"),
            e("Survival Flight", "Client-side movement assist; integrated single-player can grant flight; remote servers may correct movement"),
            e("God Mode", "Integrated single-player damage immunity; remote multiplayer servers control damage"),
            e("Anti Fall", "Integrated single-player fall-damage protection; remote multiplayer servers control fall damage"),
            e("Entity Control", "Control supported rideable entities with speed and flight")
        ),
        Page.PLAYER, List.of(
            e("Health HUD", "Current and maximum health"),
            e("Absorption HUD", "Absorption hearts"),
            e("Armor HUD", "Current armor points"),
            e("Hunger HUD", "Food level"),
            e("Saturation Display", "Food saturation"),
            e("Experience HUD", "Experience progress"),
            e("Level Display", "Current experience level"),
            e("Coordinates", "XYZ world position"),
            e("Biome Display", "Current biome identifier"),
            e("Dimension Display", "Current dimension identifier"),
            e("Facing Direction", "Cardinal direction"),
            e("Player Speed", "Horizontal movement speed"),
            e("Ping Display", "Network latency"),
            e("FPS Display", "Current frame rate"),
            e("Playtime Display", "Time in this play session"),
            e("Player Information HUD", "Combined player status card"),
            e("Inventory Status", "Occupied inventory slots"),
            e("Totem Counter", "Totems in inventory"),
            e("Golden Apple Counter", "Golden apples in inventory"),
            e("Potion Counter", "Potions in inventory"),
            e("Selected Item Display", "Selected main-hand item")
        ),
        Page.PERFORMANCE, List.of(
            e("FPS Booster", "Reduce local particle, entity, weather and cloud effects"),
            e("Entity Optimization", "Lower entity render-distance scaling"),
            e("Particle Optimization", "Switch particles to minimal"),
            e("Weather Optimization", "Reduce weather render radius"),
            e("Cloud Optimization", "Disable clouds locally"),
            e("Smooth FPS", "Use the configured frame-rate cap"),
            e("Automatic Render Distance", "Lower distance when FPS falls"),
            e("Automatic Simulation Distance", "Lower simulation distance when FPS falls"),
            e("Automatic Particle Adjustment", "Adapt particle level to current FPS"),
            e("Automatic Entity Distance", "Reduce entity distance scaling")
        ),
        Page.HUD_EDITOR, List.of(
            e("Health HUD", "Show or hide health"),
            e("Armor HUD", "Show or hide armor"),
            e("Hunger HUD", "Show or hide hunger"),
            e("Experience HUD", "Show or hide experience"),
            e("Coordinates", "Show or hide coordinates"),
            e("Direction HUD", "Show or hide direction"),
            e("FPS Display", "Show or hide FPS"),
            e("Ping Display", "Show or hide ping"),
            e("Biome Display", "Show or hide biome"),
            e("Dimension Display", "Show or hide dimension")
        ),
        Page.AUTOMATION, List.of(
            e("Auto Farm", "Harvest and replant mature crops within reach (stops if a player is near or inventory is full)"),
            e("Auto Mining", "Tunnel in a chosen direction and mine visible ores within reach"),
            e("Trigger Bot", "Attack when the crosshair is on a valid target and the cooldown is full")
        ),
        Page.PVP, dev.nebula.client.runtime.PvpModules.MODULES.stream()
            .map(m -> new Entry(m.id(), m.name(), m.detail())).toList()
    );

    /** Pages whose modules only run where the Server Policy Gate allows them and are never enabled in bulk. */
    private static boolean gated(Page p) {
        return p == Page.AUTOMATION || p == Page.MACRO || p == Page.PVP;
    }

    private ModulePage() {}

    private interface IntSink { void accept(int value); }

    private static int crosshairSlider(Ui ui, String id, String label, int x, int y, int w,
                                       int value, int min, int max, String suffix, IntSink sink) {
        ui.text(label, x + 3, y + 1, Ui.TEXT);
        int next = ui.slider(id, x + 4, y + 15, w - 58, value, min, max);
        ui.textRight(next + suffix, x + w - 3, y + 16, Ui.DIM);
        if (next != value) sink.accept(next);
        return y + 32;
    }

    private static int crosshairColor(Ui ui, String id, String label, int x, int y, int w, int color, IntSink sink) {
        ui.text(label, x + 3, y + 1, Ui.TEXT);
        int[] rgb = {color >> 16 & 255, color >> 8 & 255, color & 255};
        int[] next = rgb.clone();
        String[] names = {"R", "G", "B"};
        int cy = y + 15;
        for (int i = 0; i < 3; i++) {
            ui.text(names[i], x + 4, cy + 1, Ui.DIM);
            next[i] = ui.slider(id + ":" + i, x + 18, cy, w - 58, rgb[i], 0, 255);
            ui.textRight(String.valueOf(next[i]), x + w - 3, cy + 1, Ui.TEXT);
            cy += 18;
        }
        int combined = (next[0] << 16) | (next[1] << 8) | next[2];
        if (combined != color) sink.accept(combined);
        return cy + 3;
    }

    public static List<String> names(Page page) {
        return CATALOG.getOrDefault(page, List.of()).stream().map(Entry::name).toList();
    }

    private static int countEnabled(NebulaConfig c, List<Entry> entries) {
        int count = 0;
        for (Entry entry : entries) {
            if (c.moduleStates.getOrDefault(entry.id(), false)) count++;
        }
        return count;
    }

    public static int enabledCount(NebulaConfig c) {
        int count = 0;
        for (Boolean enabled : c.moduleStates.values()) if (Boolean.TRUE.equals(enabled)) count++;
        return count;
    }

    private static void setModuleEnabled(NebulaConfig cfg, String id, boolean enabled) {
        if (enabled && PremiumLicense.requiresPremium(id) && !PremiumLicense.isActive()) return;
        cfg.moduleStates.put(id, enabled);
        if ("custom_sky".equals(id)) cfg.customSkyEnabled = enabled;
    }

    public static void disableAll(NebulaConfig c) {
        c.moduleStates.replaceAll((key, value) -> false);
        c.customSkyEnabled = false;
    }

    private static int renderEspLegend(Ui ui, int x, int y, int w) {
        y = ui.section("ESP color legend", x, y, w);
        y = ui.paragraph("ESP Player, Chest and Xray only inspect loaded client chunks. Chest/Xray scanning currently covers 17 vertical blocks around the player, refreshes every 15 ticks and retains up to 256 nearest ESP candidates; block-entity containers use colored silhouette markers, not full 3D block-entity textures. ESP Base retains up to 320 utility candidates. ESP Base remains a cyan candidate outline, not guaranteed base detection.", x + 3, y, w - 6, Ui.DIM);
        y += 4;

        String[][] groups = {
                {"Containers", "Chest (normal)", "Trapped Chest", "Ender Chest", "Barrel"},
                {"Shulker Boxes", "White Shulker", "Orange Shulker", "Magenta Shulker", "Light Blue Shulker",
                        "Yellow Shulker", "Lime Shulker", "Pink Shulker", "Gray Shulker", "Light Gray Shulker",
                        "Cyan Shulker", "Purple Shulker", "Blue Shulker", "Brown Shulker", "Green Shulker",
                        "Red Shulker", "Black Shulker"}
        };
        int[] colors = {
                0xFFFFC56E, 0xFFFF3B30, 0xFFB56BFF, 0xFF45D9FF,
                0xFFF2F2F2, 0xFFFF9B45, 0xFFE85BCE, 0xFF65CFFF,
                0xFFFFE05A, 0xFF9BEB55, 0xFFFF91C8, 0xFF858B98,
                0xFFC7CDD6, 0xFF35D5C5, 0xFF9B6BFF, 0xFF477BFF,
                0xFFAA754E, 0xFF45B96B, 0xFFEF476F, 0xFF55515F
        };
        int colorIndex = 0;
        for (String[] group : groups) {
            y = ui.section(group[0], x, y, w);
            for (int i = 1; i < group.length; i++) {
                int color = colors[colorIndex++];
                int rowY = y + 2;
                ui.g.fill(x + 5, rowY + 2, x + 14, rowY + 11, color);
                ui.g.fill(x + 5, rowY + 2, x + 14, rowY + 3, 0xFFFFFFFF);
                ui.text(group[i], x + 21, rowY + 2, Ui.TEXT);
                y += 14;
            }
            y += 3;
        }
        y = ui.section("Xray ore accents", x, y, w);
        int[] oreColors = {0xFF9299A8, 0xFFE5D5C2, 0xFFE58A55, 0xFFFFD34E, 0xFFFF555D,
                0xFF568DFF, 0xFF55E8E8, 0xFF55E58B, 0xFFF1E2D1, 0xFFB97855, 0xFFD96B3B};
        String[] oreNames = {"Coal", "Iron", "Copper", "Gold", "Nether Gold", "Redstone",
                "Lapis", "Diamond", "Emerald", "Quartz", "Ancient Debris"};
        for (int i = 0; i < oreNames.length; i++) {
            ui.g.fill(x + 5, y + 4, x + 14, y + 13, oreColors[i]);
            ui.text(oreNames[i], x + 21, y + 4, Ui.TEXT);
            y += 15;
        }
        y = ui.section("Other ESP markers", x, y, w);
        ui.g.fill(x + 5, y + 4, x + 14, y + 13, 0xFF65DFFF);
        ui.text("ESP Base candidate — cyan outline only", x + 21, y + 4, Ui.TEXT);
        return y + 18;
    }

    public static void render(Ui ui, UiState st, Page page, int x, int y, int w, int h) {

        if (page == Page.COMBAT) {
            String combatScroll = "scroll:combat-info";
            int combatTop = ui.beginScroll(combatScroll, x, y, w, h);
            int combatX = x + 4, combatW = w - 14, combatY = combatTop + 3;
            combatY = AutomationPage.header(ui, st, page, combatX, combatY, combatW);
            combatY = ui.paragraph("Combat catalogue: 30 client modules. Features use ordinary client interactions where applicable; server permissions, reach checks, anti-cheat and server validation determine whether block placement, attacks or movement changes are accepted. BedAura is detection-only, Burrow is preparation-only, and Quiver is an ammunition warning.",
                    combatX + 3, combatY, combatW - 6, Ui.DIM);
            combatY += 6;
            int bulkGap = 6, bulkW = (combatW - bulkGap) / 2;
            if (ui.button("combat:enable-all", combatX, combatY, bulkW, 19, "Enable All", true)) {
                for (dev.nebula.client.runtime.PvpModules.Mod module : dev.nebula.client.runtime.PvpModules.MODULES) {
                    if (!PremiumLicense.requiresPremium(module.id()) || PremiumLicense.isActive())
                        ui.cfg.moduleStates.put(module.id(), true);
                }
                save(ui.cfg);
                st.toast("All Combat modules enabled", false);
            }
            if (ui.button("combat:disable-all", combatX + bulkW + bulkGap, combatY, bulkW, 19, "Disable All", false)) {
                for (dev.nebula.client.runtime.PvpModules.Mod module : dev.nebula.client.runtime.PvpModules.MODULES) {
                    ui.cfg.moduleStates.put(module.id(), false);
                }
                save(ui.cfg);
                st.toast("All Combat modules disabled", false);
            }
            combatY += 24;
            for (dev.nebula.client.runtime.PvpModules.Mod module : dev.nebula.client.runtime.PvpModules.MODULES) {
                boolean on = ui.cfg.moduleStates.getOrDefault(module.id(), false);
                int cardHeight = 38 + module.opts().size() * 31;
                ui.card(combatX, combatY, combatW, cardHeight, 8, on);
                ui.text(ui.fit(module.name(), combatW - 48), combatX + 8, combatY + 5, on ? Ui.TEXT : 0xFFD8D7E6);
                boolean next = ui.toggle("pvp:toggle:" + module.id(), combatX + combatW - 27, combatY + 5, on);
                if (next != on) {
                    if (next && PremiumLicense.requiresPremium(module.id()) && !PremiumLicense.isActive()) {
                        st.toast("Premium license required", true); st.page = Page.PREMIUM_LICENSE;
                    } else { ui.cfg.moduleStates.put(module.id(), next); save(ui.cfg); }
                }
                ui.text(ui.fit(module.detail(), combatW - 16), combatX + 8, combatY + 19, Draw.argb(0xAAB6D8, 0.72f));
                int optionY = combatY + 36;
                for (dev.nebula.client.runtime.PvpModules.Opt option : module.opts()) {
                    if (option.choices() != null && option.choices().length > 0) {
                        ui.text(option.label(), combatX + 8, optionY + 3, Ui.TEXT);
                        int value = dev.nebula.client.runtime.PvpModules.get(option.key());
                        String[] choices = option.choices();
                        int selected = Math.max(0, Math.min(choices.length - 1, value));
                        String choiceLabel = choices[selected];
                        if (ui.button("pvp:choice:" + option.key(), combatX + combatW - 116,
                                optionY, 108, 22, choiceLabel, false)) {
                            dev.nebula.client.runtime.PvpModules.set(option.key(), (selected + 1) % choices.length);
                            save(ui.cfg);
                        }
                    } else if (option.toggle()) {
                        ui.text(option.label(), combatX + 8, optionY + 3, Ui.TEXT);
                        boolean value = dev.nebula.client.runtime.PvpModules.get(option.key()) != 0;
                        boolean changed = ui.toggle("pvp:option:" + option.key(), combatX + combatW - 27, optionY + 1, value);
                        if (changed != value) {
                            dev.nebula.client.runtime.PvpModules.set(option.key(), changed ? 1 : 0);
                            save(ui.cfg);
                        }
                    } else {
                        ui.text(option.label(), combatX + 8, optionY + 2, Ui.TEXT);
                        int value = dev.nebula.client.runtime.PvpModules.get(option.key());
                        int updated = ui.slider("pvp:option:" + option.key(), combatX + 8, optionY + 14,
                                combatW - 56, value, option.min(), option.max());
                        ui.textRight(updated + option.suffix(), combatX + combatW - 8, optionY + 15, Ui.DIM);
                        if (updated != value) {
                            dev.nebula.client.runtime.PvpModules.set(option.key(), updated);
                            save(ui.cfg);
                        }
                    }
                    optionY += 30;
                }
                String status = dev.nebula.client.runtime.NebulaPvp.status(module.id());
                ui.text(ui.fit("Status: " + status, combatW - 16), combatX + 8, combatY + cardHeight - 13, Ui.DIM);
                combatY += cardHeight + 5;
            }
            ui.endScroll(combatScroll, x, y, w, h, combatY + 4);
            return;
        }

        List<Entry> entries = CATALOG.getOrDefault(page, List.of());
        String scrollId = "scroll:modules:" + page.name();
        int top = ui.beginScroll(scrollId, x, y, w, h);
        int px = x + 4, pw = w - 14;
        int cy = top + 2;
        NebulaConfig cfg = ui.cfg;
        // Compact catalogue header establishes hierarchy without changing module wiring.
        ui.card(px, cy, pw, 34, 9, true);
        ui.text(page.title, px + 9, cy + 6, Ui.TEXT);
        ui.text(entries.size() + " available entries  ·  live settings", px + 9, cy + 19, Ui.DIM);
        cy += 41;

        if (page == Page.NEBULA_SKY_3D) {
            cy = ui.section("Nebula Sky 3D", px, cy, pw);
            ui.paragraph("Independent five-layer spherical sky renderer. This hub does not replace the original Custom Sky presets or PNG library.", px + 3, cy, pw - 6, Ui.DIM);
            cy += 30;
                cy = ui.section("3D Layered Nebula", px, cy, pw);
                dev.nebula.client.visual.sky.CustomSkyPreview.render(
                        ui.g, px + 2, cy + 2, pw - 4, 58, "milky_way.png");
                cy += 64;
                boolean layersEnabled = ui.toggle("custom-sky:3d-layers", px + pw - 30, cy + 1,
                        cfg.customSky3dLayersEnabled);
                ui.text("Enable 5-layer 3D sky", px + 3, cy + 4, Ui.TEXT);
                if (layersEnabled != cfg.customSky3dLayersEnabled) {
                    cfg.customSky3dLayersEnabled = layersEnabled;
                    save(cfg);
                }
                cy += 23;
                cy = crosshairSlider(ui, "custom-sky:3d-brightness", "3D Brightness", px, cy, pw,
                        cfg.customSky3dBrightness, 0, 150, "%", v -> {
                            cfg.customSky3dBrightness = v; save(cfg);
                        });
                cy = crosshairSlider(ui, "custom-sky:3d-speed", "3D Animation Speed", px, cy, pw,
                        cfg.customSky3dSpeed, 0, 300, "%", v -> {
                            cfg.customSky3dSpeed = v; save(cfg);
                        });
                boolean hideVanilla = ui.toggle("custom-sky:3d-hide-vanilla", px + pw - 30, cy + 1,
                        cfg.customSky3dHideVanilla);
                ui.text("Hide vanilla sky objects", px + 3, cy + 4, Ui.TEXT);
                if (hideVanilla != cfg.customSky3dHideVanilla) {
                    cfg.customSky3dHideVanilla = hideVanilla;
                    save(cfg);
                }
                cy += 24;
                ui.paragraph("Five animated equirectangular layers: clouds, magenta gas, core, and two star fields. The existing Custom Sky presets and PNG library remain available below.", px + 3, cy, pw - 6, Ui.DIM);
                cy += 30;
    
    
            ui.endScroll(scrollId, x, y, w, h, cy + 4);
            return;
        }

        if (page == Page.CUSTOM_SKY) {
            cy = ui.section("Custom Sky", px, cy, pw);
            boolean skyEnabled = ui.toggle("custom-sky:enabled", px + pw - 30, cy + 1, cfg.customSkyEnabled);
            ui.text("Enable Custom Sky", px + 3, cy + 4, Ui.TEXT);
            if (skyEnabled != cfg.customSkyEnabled) {
                cfg.customSkyEnabled = skyEnabled;
                cfg.moduleStates.put("custom_sky", skyEnabled);
                save(cfg);
                st.toast(skyEnabled ? "Custom Sky enabled" : "Custom Sky disabled", false);
            }
            cy += 25;

            cy = ui.section("Sky presets", px, cy, pw);
            String[] presets = {"cosmic_sunset", "milky_way", "blue_nebula", "anime_cumulus", "custom"};
            String[] labels = {"Cosmic Sunset", "Milky Way", "Blue Nebula", "Anime Cumulus", "Custom"};
            int gap = 4, bw = (pw - gap) / 2;
            for (int i = 0; i < presets.length; i++) {
                int bx = px + (i % 2) * (bw + gap);
                int by = cy + (i / 2) * 22;
                if (ui.button("custom-sky:preset:" + presets[i], bx, by, bw, 20,
                        labels[i] + ("custom".equals(presets[i]) && !PremiumLicense.isActive() ? " [Premium]" : ""),
                        presets[i].equals(cfg.customSkyPreset))) {
                    if ("custom".equals(presets[i]) && !PremiumLicense.isActive()) {
                        st.toast("Custom Sky preset requires Premium", true); st.page = Page.PREMIUM_LICENSE;
                    } else { cfg.customSkyPreset = presets[i]; save(cfg); }
                }
            }
            cy += 3 * 22 + 3;
            cy = ui.section("Hidden preset", px, cy, pw);
            int secretY = cy + 2;
            int secretH = 42;
            int secretW = Math.min(pw, 188);
            int secretX = px + (pw - secretW) / 2;
            boolean secretSelected = "nebula_secret".equals(cfg.customSkyPreset);
            ui.g.fill(secretX, secretY, secretX + secretW, secretY + secretH,
                    secretSelected ? 0xFF39215F : 0xFF171126);
            ui.g.fill(secretX, secretY, secretX + secretW, secretY + 1, 0xFF9E79E8);
            ui.g.fill(secretX, secretY + secretH - 1, secretX + secretW, secretY + secretH, 0xFF9E79E8);
            ui.g.fill(secretX, secretY, secretX + 1, secretY + secretH, 0xFF9E79E8);
            ui.g.fill(secretX + secretW - 1, secretY, secretX + secretW, secretY + secretH, 0xFF9E79E8);
            ui.text("?", secretX + secretW / 2 - 3, secretY + 5, 0xFFE8DFFF);
            ui.text("???", secretX + secretW / 2 - 10, secretY + 25, 0xFFE8DFFF);
            if (ui.click(secretX, secretY, secretW, secretH)
                    || ui.button("custom-sky:preset:nebula-secret", secretX, secretY + secretH + 2,
                    secretW, 19, "???", secretSelected)) {
                if (!PremiumLicense.isActive()) {
                    st.toast("Premium license required", true);
                    st.page = Page.PREMIUM_LICENSE;
                } else {
                    cfg.customSkyPreset = "nebula_secret";
                    cfg.customSkyPngEnabled = true;
                    save(cfg);
                }
            }
            cy += secretH + 25;
            cy = ui.section("Quality preset", px, cy, pw);
            String[] qualityNames = {"Potato", "Low", "Medium", "High", "Ultra"};
            int[] brightness = {78, 88, 100, 112, 125};
            int[] opacity = {72, 82, 92, 100, 100};
            int[] scale = {85, 92, 100, 108, 118};
            int[] speed = {35, 55, 80, 105, 125};
            int presetGap = 4, presetW = (pw - presetGap * 2) / 3;
            for (int i = 0; i < qualityNames.length; i++) {
                int col = i % 3, row = i / 3;
                int bx = px + col * (presetW + presetGap);
                int by = cy + row * 23;
                final int tier = i;
                if (ui.button("custom-sky:quality:" + i, bx, by, presetW, 20, qualityNames[i],
                        cfg.customSkyBrightness == brightness[i]
                                && cfg.customSkyOpacity == opacity[i]
                                && cfg.customSkyScale == scale[i]
                                && cfg.customSkySpeed == speed[i])) {
                    cfg.customSkyBrightness = brightness[tier];
                    cfg.customSkyOpacity = opacity[tier];
                    cfg.customSkyScale = scale[tier];
                    cfg.customSkySpeed = speed[tier];
                    cfg.customSkyMilkyWay = tier >= 1;
                    cfg.customSkyStars = tier >= 2;
                    cfg.customSkyClouds = tier >= 3;
                    cfg.customSkyAurora = tier >= 4;
                    save(cfg);
                }
            }
            cy += 2 * 23 + 5;
            cy = crosshairSlider(ui, "custom-sky:rotation", "Rotation", px, cy, pw, cfg.customSkyRotation, 0, 360, "°", v -> cfg.customSkyRotation = v);
            cy = crosshairSlider(ui, "custom-sky:brightness", "Brightness", px, cy, pw, cfg.customSkyBrightness, 0, 200, "%", v -> cfg.customSkyBrightness = v);
            cy = crosshairSlider(ui, "custom-sky:opacity", "Opacity", px, cy, pw, cfg.customSkyOpacity, 0, 100, "%", v -> cfg.customSkyOpacity = v);
            cy = crosshairSlider(ui, "custom-sky:scale", "Scale", px, cy, pw, cfg.customSkyScale, 25, 300, "%", v -> cfg.customSkyScale = v);
            cy = crosshairSlider(ui, "custom-sky:speed", "Animation Speed", px, cy, pw, cfg.customSkySpeed, 0, 300, "%", v -> cfg.customSkySpeed = v);
            if ("custom".equals(cfg.customSkyPreset)) {
                cy = ui.section("Time gradient", px, cy + 2, pw);
                boolean gradient = ui.toggle("custom-sky:gradient-enabled", px + pw - 30, cy + 1, cfg.customSkyGradientEnabled);
                ui.text("Enable sky gradient", px + 3, cy + 4, Ui.TEXT);
                if (gradient != cfg.customSkyGradientEnabled) cfg.customSkyGradientEnabled = gradient;
                cy += 22;
                cy = crosshairSlider(ui, "custom-sky:time", "World time", px, cy, pw, cfg.customSkyTime, 0, 24000, " ticks", v -> cfg.customSkyTime = v);
                cy = crosshairSlider(ui, "custom-sky:gradient-strength", "Gradient strength", px, cy, pw, cfg.customSkyGradientStrength, 0, 100, "%", v -> cfg.customSkyGradientStrength = v);
                cy = crosshairColor(ui, "custom-sky:dawn-color", "Dawn Color (RGB)", px, cy, pw,
                        cfg.customSkyDawnColor, v -> cfg.customSkyDawnColor = v);
                cy = crosshairColor(ui, "custom-sky:day-color", "Day Color (RGB)", px, cy, pw,
                        cfg.customSkyDayColor, v -> cfg.customSkyDayColor = v);
                cy = crosshairColor(ui, "custom-sky:dusk-color", "Dusk Color (RGB)", px, cy, pw,
                        cfg.customSkyDuskColor, v -> cfg.customSkyDuskColor = v);
                cy = crosshairColor(ui, "custom-sky:night-color", "Night Color (RGB)", px, cy, pw,
                        cfg.customSkyNightColor, v -> cfg.customSkyNightColor = v);
                cy = ui.section("Mix components", px, cy + 2, pw);
                boolean[] components = {cfg.customSkyMilkyWay, cfg.customSkyClouds, cfg.customSkyStars, cfg.customSkyAurora, cfg.customSkyComets};
                String[] componentNames = {"Milky Way", "Cosmic clouds", "Stars", "Aurora curtains", "Comets / falling stars"};
                for (int i = 0; i < components.length; i++) {
                    boolean next = ui.toggle("custom-sky:component:" + i, px + pw - 30, cy + 1, components[i]);
                    ui.text(componentNames[i], px + 3, cy + 4, Ui.TEXT);
                    if (next != components[i]) {
                        if (i == 0) cfg.customSkyMilkyWay = next;
                        else if (i == 1) cfg.customSkyClouds = next;
                        else if (i == 2) cfg.customSkyStars = next;
                        else if (i == 3) cfg.customSkyAurora = next;
                        else cfg.customSkyComets = next;
                    }
                    cy += 22;
                }
                save(cfg);
            }
            cy = ui.section("PNG sky layer", px, cy + 2, pw);
            ui.text("Render selected PNG artwork", px + 3, cy + 3, Ui.TEXT);
            boolean pngEnabled = ui.toggle("custom-sky:png-enabled", px + pw - 30, cy,
                    cfg.customSkyPngEnabled && PremiumLicense.isActive());
            if (pngEnabled && !PremiumLicense.isActive()) {
                st.toast("Premium PNG layer requires Premium", true); st.page = Page.PREMIUM_LICENSE;
            } else if (pngEnabled != cfg.customSkyPngEnabled) {
                cfg.customSkyPngEnabled = pngEnabled; save(cfg);
            }
            cy += 23;
            ui.paragraph("OFF keeps the procedural sky, clouds, stars and celestial objects running without drawing the selected PNG.", px + 3, cy, pw - 6, Ui.DIM);
            cy += 28;
            cy = ui.section("PNG Sky Library", px, cy, pw);
            ui.paragraph("12 bundled high-quality PNG skies are copied automatically on first launch. Select a sky, then adjust its transparency above. Custom PNG files remain supported.", px + 3, cy, pw - 6, Ui.DIM);
            cy += 28;
            java.util.List<String> pngFiles = dev.nebula.client.visual.sky.CustomSkyAssets.presets();
            int pngGap = 4, pngW = (pw - pngGap) / 2;
            int pngCardHeight = 78;
            for (int i = 0; i < pngFiles.size(); i++) {
                String file = pngFiles.get(i);
                String label = file.replace(".png", "").replace('_', ' ');
                label = java.util.Arrays.stream(label.split(" ")).map(s -> s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1)).collect(java.util.stream.Collectors.joining(" "));
                int bx = px + (i % 2) * (pngW + pngGap);
                int by = cy + (i / 2) * pngCardHeight;
                String cardId = "custom-sky:png:" + file;
                boolean selected = file.equals(cfg.customSkyTexture);
                boolean hovered = ui.hover(bx, by, pngW, 52);
                float hoverFx = ui.anim(cardId + ":preview-hover", hovered ? 1f : 0f, 13f);
                dev.nebula.client.visual.sky.CustomSkyPreview.render(
                        ui.g, bx, by, pngW, 52, file);
                if (hoverFx > 0.01f) {
                    int overlayAlpha = Math.min(72, Math.round(72f * hoverFx));
                    ui.g.fill(bx, by, bx + pngW, by + 52, (overlayAlpha << 24) | 0x008C5CFF);
                }
                int frameColor = selected ? 0xFFE5C7FF
                        : (0x55000000 | (ui.theme.accent() & 0x00FFFFFF));
                ui.g.fill(bx, by, bx + pngW, by + 1, frameColor);
                ui.g.fill(bx, by + 51, bx + pngW, by + 52, frameColor);
                ui.g.fill(bx, by, bx + 1, by + 52, frameColor);
                ui.g.fill(bx + pngW - 1, by, bx + pngW, by + 52, frameColor);
                if (selected) {
                    ui.g.fill(bx + 4, by + 4, bx + 52, by + 17, 0xCC24113F);
                    ui.text("SELECTED", bx + 7, by + 6, 0xFFFFFFFF);
                }
                boolean imageClicked = ui.click(bx, by, pngW, 52);
                boolean buttonClicked = ui.button(cardId, bx, by + 54, pngW, 20, label, selected);
                if (imageClicked || buttonClicked) {
                    if (!PremiumLicense.isActive()) {
                        st.toast("Premium PNG library requires Premium", true); st.page = Page.PREMIUM_LICENSE;
                    } else {
                        cfg.customSkyTexture = file;
                        StringBuilder selectedFile = ui.textBuffer("custom-sky:file");
                        selectedFile.setLength(0); selectedFile.append(file); save(cfg);
                    }
                }
            }
            cy += ((pngFiles.size() + 1) / 2) * pngCardHeight + 5;
            String selectedLabel = cfg.customSkyTexture.replace(".png", "").replace('_', ' ');
            ui.text("Selected: " + selectedLabel, px + 3, cy, Ui.TEXT);
            cy += 14;
            dev.nebula.client.visual.sky.CustomSkyPreview.render(
                    ui.g, px + 2, cy, pw - 4, 64, cfg.customSkyTexture);
            cy += 70;
            StringBuilder skyFile = ui.textBuffer("custom-sky:file");
            if (skyFile.isEmpty()) skyFile.append(cfg.customSkyTexture);
            ui.textField("custom-sky:file", px + 2, cy, pw - 4, 21, "custom.png");
            String nextSkyFile = skyFile.toString().trim();
            if (!nextSkyFile.isEmpty() && !nextSkyFile.equals(cfg.customSkyTexture)) {
                if (!PremiumLicense.isActive()) {
                    st.toast("Custom PNG selection requires Premium", true); st.page = Page.PREMIUM_LICENSE;
                } else { cfg.customSkyTexture = nextSkyFile; save(cfg); }
            }
            cy += 26;
            ui.endScroll(scrollId, x, y, w, h, cy);
            return;
        }

        if (page == Page.RENDERER) {
            cy = renderEspLegend(ui, px, cy, pw);
            cy += 5;
            cy = ui.section("Animated Panorama", px, cy, pw);
            cy = crosshairSlider(ui, "panorama:fps", "Animation FPS", px, cy, pw,
                    cfg.animatedPanoramaFps, 1, 12, " fps", v -> { cfg.animatedPanoramaFps = v; save(cfg); });
            cy = crosshairSlider(ui, "panorama:pan", "Pan Speed", px, cy, pw,
                    cfg.animatedPanoramaPanSpeed, 0, 20, "°/s", v -> { cfg.animatedPanoramaPanSpeed = v; save(cfg); });
            cy = crosshairSlider(ui, "panorama:zoom", "Zoom", px, cy, pw,
                    cfg.animatedPanoramaZoom, 80, 160, "%", v -> { cfg.animatedPanoramaZoom = v; save(cfg); });
            cy = ui.paragraph("Uses 60 bundled 800×400 frames. The title screen falls back to the Nebula backdrop if a frame cannot be loaded.", px + 2, cy, pw - 4, Ui.DIM);
            cy += 5;
            cy = ui.section("Crosshair settings", px, cy, pw);
            cy = crosshairSlider(ui, "render:crosshair-size", "Crosshair Size", px, cy, pw,
                    cfg.crosshairSize, 25, 300, "%", v -> cfg.crosshairSize = v);
            cy = crosshairSlider(ui, "render:crosshair-thickness", "Crosshair Thickness", px, cy, pw,
                    cfg.crosshairThickness, 1, 8, " px", v -> cfg.crosshairThickness = v);
            cy = crosshairColor(ui, "render:crosshair-color", "Crosshair Color", px, cy, pw,
                    cfg.crosshairColor, v -> cfg.crosshairColor = v);
            cy = crosshairColor(ui, "render:block-outline-color", "Block Outline Color", px, cy, pw,
                    cfg.blockOutlineColor, v -> cfg.blockOutlineColor = v);
            cy = crosshairColor(ui, "render:container-outline-color", "Container Highlight Color", px, cy, pw,
                    cfg.containerHighlightColor, v -> cfg.containerHighlightColor = v);
            cy = crosshairColor(ui, "render:hit-color", "Hit Indicator Color", px, cy, pw,
                    cfg.hitColor, v -> cfg.hitColor = v);
            cy = crosshairSlider(ui, "render:nametag-distance", "Nametag Distance", px, cy, pw,
                    cfg.nametagDistance, 8, 256, " blocks", v -> cfg.nametagDistance = v);
            cy += 5;

        }

        if (gated(page)) {
            cy = AutomationPage.header(ui, st, page, px, cy, pw);
        }

        StringBuilder query = ui.textField("module:search:" + page.name(), px, cy, pw, 21, "Search modules...");
        String q = query.toString().trim().toLowerCase(Locale.ROOT);
        cy += 27;

        int filterW = (pw - 9) / 4;
        String[] filters = {"All", "Enabled", "Favorites", "Recent"};
        for (int i = 0; i < filters.length; i++) {
            String filter = filters[i];
            int bx = px + i * (filterW + 3);
            if (ui.button("module:filter:" + page + ":" + filter, bx, cy, filterW, 18, filter,
                    filter.equals(st.moduleFilter))) st.moduleFilter = filter;
        }
        cy += 23;

        int half = (pw - 6) / 2;
        if (ui.button("module:enable:" + page, px, cy, half, 19, "Enable All", true)) {
            for (Entry entry : entries) setModuleEnabled(cfg, entry.id(), true);
            save(cfg);
            st.toast("All " + page.title + " modules enabled", false);
        }
        if (ui.button("module:disable:" + page, px + half + 6, cy, half, 19, "Disable All", false)) {
            for (Entry entry : entries) setModuleEnabled(cfg, entry.id(), false);
            save(cfg);
            st.toast("All " + page.title + " modules disabled", false);
        }
        cy += 23;

        if (ui.button("module:panic", px, cy, half, 18, "Panic All", false)) {
            disableAll(cfg);
            save(cfg);
            st.toast("All module flags disabled", false);
        }
        boolean anyEnabled = cfg.moduleStates.values().stream().anyMatch(Boolean.TRUE::equals);
        if (ui.button("module:global", px + half + 6, cy, half, 18,
                anyEnabled ? "Global: OFF" : "Global: ON", !anyEnabled)) {
            boolean turnOn = !anyEnabled;
            for (var pageEntry : CATALOG.entrySet()) {
                for (Entry entry : pageEntry.getValue()) setModuleEnabled(cfg, entry.id(), turnOn);
            }
            save(cfg);
            st.toast(turnOn ? "Available modules enabled" : "Available modules disabled", false);
        }
        cy += 22;

        String activeCount = "Enabled " + countEnabled(cfg, entries) + " / " + entries.size();
        ui.text(activeCount, px + 3, cy + 2, Ui.DIM);
        ui.textRight("LIVE CLIENT", px + pw - 3, cy + 2, Draw.argb(0x70D9FF, 0.86f));
        cy += 17;
        cy = ui.paragraph("Client modules run through local client hooks in multiplayer without a Nebula server add-on or operator command. Visual and HUD features render locally. Actions that change server-owned state—damage, flight, fall damage, block placement, mining, inventory and movement—remain subject to the server rules and validation; a client toggle cannot grant server authority.",
                px + 2, cy, pw - 4, Draw.argb(0xAAB6D8, 0.78f));
        cy += 4;

        List<Entry> visible = new ArrayList<>();
        for (Entry entry : entries) {
            boolean enabled = cfg.moduleStates.getOrDefault(entry.id(), false);
            if (!q.isEmpty() && !entry.name().toLowerCase(Locale.ROOT).contains(q)
                    && !entry.detail().toLowerCase(Locale.ROOT).contains(q)) continue;
            if ("Enabled".equals(st.moduleFilter) && !enabled) continue;
            if ("Favorites".equals(st.moduleFilter) && !cfg.favoriteModules.contains(entry.id())) continue;
            if ("Recent".equals(st.moduleFilter) && !cfg.recentModules.contains(entry.id())) continue;
            visible.add(entry);
        }
        if (visible.isEmpty()) cy = ui.paragraph("No modules match this filter.", px + 2, cy + 5, pw - 4, Ui.DIM);
        for (Entry entry : visible) {
            boolean enabled = entry.id().equals("custom_sky")
                    ? cfg.customSkyEnabled
                    : cfg.moduleStates.getOrDefault(entry.id(), false);
            boolean fav = cfg.favoriteModules.contains(entry.id());
            ui.card(px, cy, pw, 31, 8, enabled);
            // A slim state rail keeps module status legible without adding another
            // expensive surface or changing the existing touch targets.
            int stateColor = enabled ? ui.theme.accent() : Draw.argb(0xAAB6D8, 0.34f);
            ui.g.fill(px + 2, cy + 7, px + 4, cy + 24, stateColor);
            ui.g.fill(px + 7, cy + 9, px + 10, cy + 12,
                    enabled ? ui.theme.accent() : Draw.argb(0xAAB6D8, 0.42f));
            ui.text(ui.fit(entry.name(), pw - 98), px + 14, cy + 5, enabled ? Ui.TEXT : 0xFFD8D7E6);
            ui.text(ui.fit(entry.detail(), pw - 98), px + 14, cy + 17, Draw.argb(0xAAB6D8, 0.65f));
            int favX = px + pw - 62;
            if (ui.button("module:fav:" + entry.id(), favX, cy + 7, 28, 17, fav ? "★" : "☆", fav)) {
                if (fav) cfg.favoriteModules.remove(entry.id());
                else cfg.favoriteModules.add(entry.id());
                save(cfg);
            }
            boolean next = ui.toggle("module:toggle:" + entry.id(), px + pw - 27, cy + 9, enabled);
            if (next != enabled) {
                if (next && PremiumLicense.requiresPremium(entry.id()) && !PremiumLicense.isActive()) {
                    st.toast("Premium license required for " + entry.name(), true); st.page = Page.PREMIUM_LICENSE;
                } else {
                    setModuleEnabled(cfg, entry.id(), next); touchRecent(cfg, entry.id());
                    if (cfg.moduleNotifications) st.toast(entry.name() + (next ? " enabled" : " disabled"), false);
                    save(cfg);
                }
            }
            cy += 35;
        }
        ui.endScroll(scrollId, x, y, w, h, cy);
    }

    /** Compact embedded list for pages, such as Performance, that already own a scroll region. */
    public static int renderEmbedded(Ui ui, UiState st, Page page, int x, int y, int w, int availableHeight) {
        List<Entry> entries = CATALOG.getOrDefault(page, List.of());
        NebulaConfig cfg = ui.cfg;
        int cy = y;
        for (Entry entry : entries) {
            boolean enabled = cfg.moduleStates.getOrDefault(entry.id(), false);
            ui.card(x, cy, w, 27, 7, enabled);
            ui.text(ui.fit(entry.name(), w - 44), x + 7, cy + 7, enabled ? Ui.TEXT : 0xFFD8D7E6);
            boolean next = ui.toggle("module:toggle:" + entry.id(), x + w - 27, cy + 7, enabled);
            if (next != enabled) {
                setModuleEnabled(cfg, entry.id(), next);
                touchRecent(cfg, entry.id());
                if (cfg.moduleNotifications) st.toast(entry.name() + (next ? " enabled" : " disabled"), false);
                save(cfg);
            }
            cy += 30;
        }
        return cy;
    }

    public static void touchRecent(NebulaConfig cfg, String id) {
        cfg.recentModules.remove(id);
        cfg.recentModules.add(0, id);
        if (cfg.recentModules.size() > 40) cfg.recentModules.remove(cfg.recentModules.size() - 1);
    }

    public static void save(NebulaConfig cfg) {
        if (cfg.autoSave) NebulaConfig.save();
    }
}
