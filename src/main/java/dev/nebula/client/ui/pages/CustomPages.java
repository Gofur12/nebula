package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;

/** Cosmetic, HUD, Cyberspace and Custom Sky configuration pages. */
public final class CustomPages {
    private static boolean draggingHudPreview;
    private record HudLayout(boolean enabled, boolean background, int scale, int transparency,
                             int textColor, int accentColor, int x, int y, Map<String, Boolean> elements) {}
    private CustomPages() {}

    public static void hud(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:hud-editor";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14, cy = top + 2;
        NebulaConfig c = ui.cfg;
        Minecraft mc = Minecraft.getInstance();
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        cy = ui.section("HUD canvas", px, cy, pw);
        cy = toggleRow(ui, "hud:enabled", "Enable HUD", px, cy, pw, c.hudEnabled, v -> c.hudEnabled = v);
        cy = toggleRow(ui, "hud:background", "Show HUD Background", px, cy, pw, c.hudBackground, v -> c.hudBackground = v);
        cy = toggleRow(ui, "hud:edit", "HUD Edit Mode", px, cy, pw,
                c.moduleStates.getOrDefault("hud_edit_mode", false), v -> c.moduleStates.put("hud_edit_mode", v));
        cy = toggleRow(ui, "hud:snap", "Snap to Center", px, cy, pw,
                c.moduleStates.getOrDefault("hud_snap_center", false), v -> c.moduleStates.put("hud_snap_center", v));
        cy = toggleRow(ui, "hud:preview", "HUD Preview", px, cy, pw,
                c.moduleStates.getOrDefault("hud_preview", true), v -> c.moduleStates.put("hud_preview", v));
        cy = sliderRow(ui, "hud:scale", "HUD Scale", px, cy, pw, c.hudScale, 50, 200, "%", v -> c.hudScale = v);
        cy = sliderRow(ui, "hud:transparency", "HUD Transparency", px, cy, pw, c.hudTransparency, 0, 100, "%", v -> c.hudTransparency = v);
        cy = colorEditor(ui, "hud:text", "HUD Text Color", px, cy, pw, c.hudTextColor, v -> c.hudTextColor = v);
        cy = colorEditor(ui, "hud:accent", "HUD Accent Color", px, cy, pw, c.hudAccentColor, v -> c.hudAccentColor = v);
        cy = sliderRow(ui, "hud:x", "HUD Position X", px, cy, pw, c.hudX, 0, Math.max(100, screenW - 100), " px", v -> c.hudX = v);
        cy = sliderRow(ui, "hud:y", "HUD Position Y", px, cy, pw, c.hudY, 0, Math.max(100, screenH - 60), " px", v -> c.hudY = v);

        cy = ui.section("HUD elements", px, cy + 5, pw);
        cy = hudVisibility(ui, c, px, cy, pw, "health_hud", "Health");
        cy = hudVisibility(ui, c, px, cy, pw, "absorption_hud", "Absorption");
        cy = hudVisibility(ui, c, px, cy, pw, "armor_hud", "Armor");
        cy = hudVisibility(ui, c, px, cy, pw, "hunger_hud", "Hunger");
        cy = hudVisibility(ui, c, px, cy, pw, "saturation_display", "Saturation");
        cy = hudVisibility(ui, c, px, cy, pw, "experience_hud", "Experience");
        cy = hudVisibility(ui, c, px, cy, pw, "level_display", "Level");
        cy = hudVisibility(ui, c, px, cy, pw, "coordinates", "Coordinates");
        cy = hudVisibility(ui, c, px, cy, pw, "direction_hud", "Direction");
        cy = hudVisibility(ui, c, px, cy, pw, "fps_display", "FPS");
        cy = hudVisibility(ui, c, px, cy, pw, "ping_display", "Ping");
        cy = hudVisibility(ui, c, px, cy, pw, "biome_display", "Biome");
        cy = hudVisibility(ui, c, px, cy, pw, "dimension_display", "Dimension");
        cy = hudVisibility(ui, c, px, cy, pw, "player_speed", "Player Speed");
        cy = hudVisibility(ui, c, px, cy, pw, "playtime_display", "Playtime");
        cy = hudVisibility(ui, c, px, cy, pw, "inventory_status", "Inventory Status");
        cy = hudVisibility(ui, c, px, cy, pw, "player_information_hud", "Player Information");
        cy = hudVisibility(ui, c, px, cy, pw, "totem_counter", "Totem Counter");
        cy = hudVisibility(ui, c, px, cy, pw, "golden_apple_counter", "Golden Apple Counter");
        cy = hudVisibility(ui, c, px, cy, pw, "potion_counter", "Potion Counter");
        cy = hudVisibility(ui, c, px, cy, pw, "selected_item_display", "Selected Item");
        cy = hudVisibility(ui, c, px, cy, pw, "sprint_status_hud", "Sprint Status");
        cy = hudVisibility(ui, c, px, cy, pw, "sneak_status_hud", "Sneak Status");
        cy = hudVisibility(ui, c, px, cy, pw, "fall_distance", "Fall Distance");
        cy = hudVisibility(ui, c, px, cy, pw, "velocity_display", "Velocity");
        cy = hudVisibility(ui, c, px, cy, pw, "cps_counter", "CPS Counter");
        cy = hudVisibility(ui, c, px, cy, pw, "left_cps", "Left CPS");
        cy = hudVisibility(ui, c, px, cy, pw, "right_cps", "Right CPS");
        cy = hudVisibility(ui, c, px, cy, pw, "target_hud", "Target HUD (all details)");
        cy = hudVisibility(ui, c, px, cy, pw, "target_name", "Target Name");
        cy = hudVisibility(ui, c, px, cy, pw, "target_health", "Target Health");
        cy = hudVisibility(ui, c, px, cy, pw, "target_distance", "Target Distance");
        cy = hudVisibility(ui, c, px, cy, pw, "target_armor", "Target Armor");
        cy = hudVisibility(ui, c, px, cy, pw, "target_health_bar", "Target Health Bar");
        cy = hudVisibility(ui, c, px, cy, pw, "attack_cooldown_indicator", "Attack Cooldown");
        cy = hudVisibility(ui, c, px, cy, pw, "critical_hit_indicator", "Airborne Indicator");

        cy = ui.section("Preview · drag to position", px, cy + 5, pw);
        boolean editMode = c.moduleStates.getOrDefault("hud_edit_mode", false);
        int canvasX = px + 10, canvasY = cy + 10, canvasW = pw - 20, canvasH = 50;
        ui.card(px, cy, pw, 72, 10, false);
        if (c.hudEnabled && c.moduleStates.getOrDefault("hud_preview", true)) {
            float alpha = c.hudTransparency / 100f;
            int bg = Draw.argb(0x10182E, c.hudBackground ? 0.45f + alpha * 0.45f : 0.04f);
            Draw.round(ui.g, canvasX, canvasY, canvasW, canvasH, 8, bg);
            Draw.outline(ui.g, canvasX, canvasY, canvasW, canvasH,
                    8, Draw.argb(ui.theme.accent(), draggingHudPreview ? 1f : 0.7f));
            if (mc.player != null) {
                var player = mc.player;
                ui.text("HP " + String.format(java.util.Locale.ROOT, "%.1f", player.getHealth())
                        + "   ARM " + player.getArmorValue() + "   LVL " + player.experienceLevel, canvasX + 8, canvasY + 8, Ui.TEXT);
                ui.text("XYZ " + player.blockPosition().getX() + " / " + player.blockPosition().getY() + " / "
                        + player.blockPosition().getZ() + "   FPS " + mc.getFps(), canvasX + 8, canvasY + 26, Ui.DIM);
            } else {
                ui.text("NEBULA LIVE HUD", canvasX + 8, canvasY + 8, Ui.TEXT);
                ui.text("Join a world to preview player values", canvasX + 8, canvasY + 26, Ui.DIM);
            }
            if (editMode && ui.hasUnconsumedClick() && ui.clickX() >= canvasX && ui.clickX() < canvasX + canvasW
                    && ui.clickY() >= canvasY && ui.clickY() < canvasY + canvasH) {
                ui.consumeClick();
                draggingHudPreview = true;
                c.moduleStates.put("hud_snap_center", false);
            }
            if (editMode && draggingHudPreview && ui.mouseDown) {
                double nx = Math.max(0.0, Math.min(1.0, (ui.mx - canvasX) / Math.max(1, canvasW)));
                double ny = Math.max(0.0, Math.min(1.0, (ui.my - canvasY) / Math.max(1, canvasH)));
                c.hudX = (int) Math.round(nx * Math.max(0, screenW - 180));
                c.hudY = (int) Math.round(ny * Math.max(0, screenH - 80));
            }
            if (!editMode) ui.text("Enable HUD Edit Mode to drag", canvasX + 8, canvasY + 39, Ui.DIM);
        } else {
            ui.textCentered("HUD preview disabled", px + pw / 2, cy + 30, Ui.DIM);
        }
        if (!ui.mouseDown || !editMode) draggingHudPreview = false;
        cy += 80;

        int half = (pw - 6) / 2;
        if (ui.button("hud:center", px, cy, half, 20, "Center HUD", false)) {
            c.hudX = Math.max(0, (screenW - 190) / 2);
            c.hudY = Math.max(0, (screenH - 100) / 2);
            c.moduleStates.put("hud_snap_center", true);
            if (c.autoSave) NebulaConfig.save();
        }
        if (ui.button("hud:reset-pos", px + half + 6, cy, half, 20, "Reset Position", false)) {
            c.hudTextColor = 0xF1F3FF; c.hudAccentColor = 0x9C8BFF;
            c.hudX = 12; c.hudY = 42;
            c.moduleStates.put("hud_snap_center", false);
            if (c.autoSave) NebulaConfig.save();
        }
        cy += 25;
        if (ui.button("hud:save", px, cy, half, 20, "Save HUD Layout", true)) {
            String error = saveHudLayout(c);
            if (error == null) st.toast("HUD layout saved", false);
            else st.toast(error, true);
        }
        if (ui.button("hud:load", px + half + 6, cy, half, 20, "Load HUD Layout", false)) {
            String error = loadHudLayout(c);
            if (error == null) st.toast("HUD layout loaded", false);
            else st.toast(error, true);
        }
        cy += 25;
        if (ui.button("hud:reset-all", px, cy, pw, 20, "Reset All HUD", false)) {
            c.hudEnabled = true; c.hudBackground = true; c.hudScale = 100; c.hudTransparency = 75;
            c.hudX = 12; c.hudY = 42;
            c.moduleStates.put("hud_snap_center", false);
            c.moduleStates.put("hud_preview", true);
            for (String key : new String[]{"health_hud", "absorption_hud", "armor_hud", "hunger_hud",
                    "saturation_display", "experience_hud", "level_display", "coordinates", "direction_hud",
                    "fps_display", "ping_display", "biome_display", "dimension_display", "player_speed",
                    "playtime_display", "inventory_status", "player_information_hud", "totem_counter",
                    "golden_apple_counter", "potion_counter", "selected_item_display", "sprint_status_hud",
                    "sneak_status_hud", "fall_distance", "velocity_display", "cps_counter", "left_cps", "right_cps",
                    "target_hud", "target_name", "target_health", "target_distance", "target_armor",
                    "target_health_bar", "attack_cooldown_indicator", "critical_hit_indicator"}) {
                c.moduleStates.put(key, false);
            }
            c.moduleStates.put("health_hud", true); c.moduleStates.put("coordinates", true);
            c.moduleStates.put("fps_display", true); c.moduleStates.put("direction_hud", true);
            NebulaConfig.save();
            st.toast("HUD settings reset", false);
        }
        cy += 25;
        cy = ui.paragraph("HUD values are read live from the client player. Snap to Center overrides X/Y. The HUD is visible in-world when no screen is open.",
                px + 2, cy, pw - 4, Draw.argb(0xAAB6D8, 0.76f));
        ui.endScroll(id, x, y, w, h, cy);
    }

    private static Path hudLayoutPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("nebulaclient").resolve("hud-layout.json");
    }

    private static String saveHudLayout(NebulaConfig c) {
        Path path = hudLayoutPath();
        try {
            Files.createDirectories(path.getParent());
            Map<String, Boolean> elements = new LinkedHashMap<>();
            // Persist every HUD Editor switch explicitly. A suffix-only filter silently missed
            // rows such as inventory_status, totem_counter, player_speed and fall_distance.
            java.util.Set<String> hudElementIds = java.util.Set.of(
                    "health_hud", "absorption_hud", "armor_hud", "hunger_hud", "saturation_display",
                    "experience_hud", "level_display", "coordinates", "direction_hud", "fps_display",
                    "ping_display", "biome_display", "dimension_display", "player_speed", "playtime_display",
                    "inventory_status", "player_information_hud", "totem_counter", "golden_apple_counter",
                    "potion_counter", "selected_item_display", "sprint_status_hud", "sneak_status_hud",
                    "fall_distance", "velocity_display", "cps_counter", "left_cps", "right_cps",
                    "target_hud", "target_name", "target_health", "target_distance", "target_armor",
                    "target_health_bar", "attack_cooldown_indicator", "critical_hit_indicator",
                    "hud_snap_center", "hud_preview", "hud_edit_mode");
            for (String key : hudElementIds) {
                if (c.moduleStates.containsKey(key)) elements.put(key, c.moduleStates.get(key));
            }
            HudLayout layout = new HudLayout(c.hudEnabled, c.hudBackground, c.hudScale,
                    c.hudTransparency, c.hudTextColor, c.hudAccentColor, c.hudX, c.hudY, elements);
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                NebulaConfig.gson().toJson(layout, writer);
            }
            return null;
        } catch (Exception e) {
            return "Could not save HUD layout: " + e.getMessage();
        }
    }

    private static String loadHudLayout(NebulaConfig c) {
        Path path = hudLayoutPath();
        if (!Files.isRegularFile(path)) return "No saved HUD layout found";
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            HudLayout layout = NebulaConfig.gson().fromJson(reader, HudLayout.class);
            if (layout == null) return "Saved HUD layout is empty";
            c.hudEnabled = layout.enabled();
            c.hudBackground = layout.background();
            c.hudScale = Math.max(50, Math.min(200, layout.scale()));
            c.hudTransparency = Math.max(0, Math.min(100, layout.transparency()));
            c.hudTextColor = layout.textColor() & 0xFFFFFF;
            c.hudAccentColor = layout.accentColor() & 0xFFFFFF;
            c.hudX = Math.max(0, Math.min(4096, layout.x()));
            c.hudY = Math.max(0, Math.min(4096, layout.y()));
            if (layout.elements() != null) c.moduleStates.putAll(layout.elements());
            NebulaConfig.save();
            return null;
        } catch (Exception e) {
            return "Could not load HUD layout: " + e.getMessage();
        }
    }

    private static int hudVisibility(Ui ui, NebulaConfig c, int x, int y, int w, String key, String label) {
        return toggleRow(ui, "hud:element:" + key, label, x, y, w,
                c.moduleStates.getOrDefault(key, false), v -> c.moduleStates.put(key, v));
    }

    public static void cosmetic(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:cosmetic";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14, cy = top + 2;
        NebulaConfig c = ui.cfg;
        cy = ui.section("Movement trails", px, cy, pw);
        cy = toggleRow(ui, "cos:walk", "Walk Trails", px, cy, pw, c.walkTrail, v -> c.walkTrail = v);
        cy = toggleRow(ui, "cos:run", "Run Trails", px, cy, pw, c.runTrail, v -> c.runTrail = v);
        cy = toggleRow(ui, "cos:jump", "Jump Trails", px, cy, pw, c.jumpTrail, v -> c.jumpTrail = v);
        cy = toggleRow(ui, "cos:fall", "Fall Trails", px, cy, pw, c.fallTrail, v -> c.fallTrail = v);
        cy = ui.section("Trail appearance", px, cy + 5, pw);
        String[] styles = {"Nebula", "Stardust", "Pulse", "Ribbon", "Prism"};
        if (ui.button("cos:style", px, cy, pw, 22, "Style: " + styles[c.trailStyle] + "  ·  Change", false)) {
            c.trailStyle = (c.trailStyle + 1) % styles.length;
            if (c.autoSave) NebulaConfig.save();
        }
        cy += 28;
        ui.text("Trail Color", px + 3, cy + 1, Ui.TEXT);
        int[] rgb = {c.trailColor >> 16 & 255, c.trailColor >> 8 & 255, c.trailColor & 255};
        int[] next = rgb.clone();
        String[] labels = {"R", "G", "B"};
        for (int i = 0; i < 3; i++) {
            ui.text(labels[i], px + 4, cy + 18, Ui.DIM);
            next[i] = ui.slider("cos:color:" + i, px + 18, cy + 15, pw - 58, rgb[i], 0, 255);
            ui.textRight(String.valueOf(next[i]), px + pw - 3, cy + 18, Ui.TEXT);
            cy += 21;
        }
        c.trailColor = (next[0] << 16) | (next[1] << 8) | next[2];
        Draw.round(ui.g, px, cy + 3, pw, 18, 8, 0xFF000000 | c.trailColor);
        Draw.outline(ui.g, px, cy + 3, pw, 18, 8, Draw.argb(0xFFFFFF, 0.30f));
        cy += 28;

        cy = ui.section("Starter kit chest", px, cy + 4, pw);
        cy = toggleRow(ui, "kit:enabled", "Create Starter Chest", px, cy, pw,
                c.starterKitEnabled, v -> c.starterKitEnabled = v);
        ui.card(px, cy, pw, 48, 9, true);
        ui.text("Premium By ImzyyXEnjokXBreze", px + 8, cy + 6, Ui.TEXT);
        ui.text(c.starterKitPremiumLocal ? "Local profile: Premium · 5 slots" : "Local profile: Basic · 3 slots",
                px + 8, cy + 21, Ui.DIM);
        if (ui.button("kit:tier", px + pw - 90, cy + 14, 82, 22,
                c.starterKitPremiumLocal ? "Set Basic" : "Set Premium", c.starterKitPremiumLocal)) {
            c.starterKitPremiumLocal = !c.starterKitPremiumLocal;
            if (c.autoSave) NebulaConfig.save();
        }
        cy += 56;
        cy = ui.paragraph("On first entry into a Survival world hosted by this client, Nebula creates one chest near the player with food, torches and building supplies. Basic fills up to 3 slots; Premium fills up to 5. The local profile selector is not a verified payment/account entitlement. Remote multiplayer servers are never modified.",
                px + 2, cy, pw - 4, Draw.argb(0xAAB6D8, 0.76f));
        cy += 4;
        cy = ui.paragraph("Movement trails are visual-only client particles. Run Fast and Survival Flight are separate single-player-only toggles in the Movement category.",
                px + 2, cy, pw - 4, Draw.argb(0xAAB6D8, 0.76f));
        ui.endScroll(id, x, y, w, h, cy);
    }

    public static void cyberspace(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:cyberspace";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14, cy = top + 2;
        NebulaConfig c = ui.cfg;
        cy = ui.section("Cyberspace atmosphere", px, cy, pw);
        cy = toggleRow(ui, "cyber:stars", "Nebula Starfield", px, cy, pw, c.cyberspaceStars, v -> c.cyberspaceStars = v);
        cy = toggleRow(ui, "cyber:grid", "Cyber Grid", px, cy, pw, c.cyberspaceGrid, v -> c.cyberspaceGrid = v);
        cy = toggleRow(ui, "cyber:parallax", "Parallax Drift", px, cy, pw, c.cyberspaceParallax, v -> c.cyberspaceParallax = v);
        cy = sliderRow(ui, "cyber:intensity", "Atmosphere Intensity", px, cy, pw,
                c.cyberspaceIntensity, 0, 100, "%", v -> c.cyberspaceIntensity = v);
        cy = ui.section("Live preview", px, cy + 5, pw);
        Draw.roundGradient(ui.g, px, cy, pw, 86, 12,
                Draw.argb(0x17213D, 0.96f), Draw.argb(0x070B19, 0.98f));
        float intensity = c.cyberspaceIntensity / 100f;
        Draw.radial(ui.g, px + pw / 3, cy + 42, 48, ui.theme.accent(), 0.45f * intensity);
        Draw.radial(ui.g, px + pw * 2 / 3, cy + 48, 42, ui.theme.accent2(), 0.35f * intensity);
        if (c.cyberspaceStars && c.quality > 0) Draw.stars(ui.g, px + 2, cy + 2, pw - 4, 82, ui.now, 40, 0xFFFFFF);
        if (c.cyberspaceGrid) {
            for (int gx = px + 12; gx < px + pw; gx += 18) Draw.line(ui.g, gx, cy + 6, gx, cy + 78, Draw.argb(ui.theme.accent2(), 0.13f));
            for (int gy = cy + 12; gy < cy + 86; gy += 14) Draw.line(ui.g, px + 4, gy, px + pw - 4, gy, Draw.argb(ui.theme.accent2(), 0.13f));
        }
        Draw.outline(ui.g, px, cy, pw, 86, 12, Draw.argb(ui.theme.accent(), 0.58f));
        cy += 94;
        cy = ui.paragraph("These options affect the Nebula menu backdrop. They do not modify Minecraft's world renderer.",
                px + 2, cy, pw - 4, Draw.argb(0xAAB6D8, 0.76f));
        ui.endScroll(id, x, y, w, h, cy);
    }

    public static void customSky(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:custom-sky";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14, cy = top + 2;
        NebulaConfig c = ui.cfg;
        cy = ui.section("Custom sky profile", px, cy, pw);
        cy = toggleRow(ui, "sky:enabled", "Enable Custom Sky", px, cy, pw, c.customSky, v -> c.customSky = v);
        cy = sliderRow(ui, "sky:time", "Visual Time", px, cy, pw, c.skyTime, 0, 24000, " ticks", v -> c.skyTime = v);
        cy = sliderRow(ui, "sky:fog", "Fog Intensity", px, cy, pw, c.skyFog, 0, 100, "%", v -> c.skyFog = v);
        cy = colorEditor(ui, "sky:top", "Sky Top Color", px, cy, pw, c.skyTopColor, rgb -> c.skyTopColor = rgb);
        cy = colorEditor(ui, "sky:bottom", "Sky Horizon Color", px, cy, pw, c.skyBottomColor, rgb -> c.skyBottomColor = rgb);
        cy = ui.section("Atmosphere preview", px, cy + 5, pw);
        Draw.roundGradient(ui.g, px, cy, pw, 76, 10,
                0xFF000000 | c.skyTopColor, 0xFF000000 | c.skyBottomColor);
        Draw.radial(ui.g, px + pw / 2, cy + 44, 34, ui.theme.accent2(), c.skyFog / 250f);
        Draw.outline(ui.g, px, cy, pw, 76, 10, Draw.argb(ui.theme.accent(), 0.55f));
        cy += 84;
        cy = ui.paragraph("Visual Time changes the integrated single-player world's time and is restored when disabled. Sky Top Color, Horizon Color and Fog Intensity tint the vanilla fog/sky color locally. Multiplayer world time is server-controlled.",
                px + 2, cy, pw - 4, Draw.argb(0xAAB6D8, 0.76f));
        ui.endScroll(id, x, y, w, h, cy);
    }

    private interface BoolSink { void accept(boolean value); }
    private interface IntSink { void accept(int value); }

    private static int toggleRow(Ui ui, String id, String label, int x, int y, int w, boolean value, BoolSink sink) {
        ui.card(x, y, w, 24, 7, value);
        ui.text(label, x + 8, y + 7, Ui.TEXT);
        boolean next = ui.toggle(id, x + w - 29, y + 6, value);
        if (next != value) {
            sink.accept(next);
            if (ui.cfg.autoSave) NebulaConfig.save();
        }
        return y + 29;
    }

    private static int sliderRow(Ui ui, String id, String label, int x, int y, int w,
                                 int value, int min, int max, String suffix, IntSink sink) {
        ui.text(label, x + 3, y + 1, Ui.TEXT);
        int next = ui.slider(id, x + 4, y + 15, w - 58, value, min, max);
        ui.textRight(next + suffix, x + w - 3, y + 16, Ui.DIM);
        if (next != value) sink.accept(next);
        return y + 32;
    }

    private static int colorEditor(Ui ui, String id, String label, int x, int y, int w, int color, IntSink sink) {
        ui.text(label, x + 3, y + 1, Ui.TEXT);
        int[] old = {color >> 16 & 255, color >> 8 & 255, color & 255};
        int[] now = old.clone();
        String[] channel = {"R", "G", "B"};
        int cy = y + 15;
        for (int i = 0; i < 3; i++) {
            ui.text(channel[i], x + 4, cy + 1, Ui.DIM);
            now[i] = ui.slider(id + ":" + i, x + 18, cy, w - 58, old[i], 0, 255);
            ui.textRight(String.valueOf(now[i]), x + w - 3, cy + 1, Ui.TEXT);
            cy += 18;
        }
        int next = (now[0] << 16) | (now[1] << 8) | now[2];
        if (next != color) sink.accept(next);
        return cy + 3;
    }
}
