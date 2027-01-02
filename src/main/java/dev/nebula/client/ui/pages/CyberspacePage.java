package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/** Dedicated controls for the independent Cyberspace world visual. */
public final class CyberspacePage {
    private CyberspacePage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:cyberspace";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4;
        int pw = w - 14;
        int cy = top + 2;
        NebulaConfig cfg = ui.cfg;

        ui.card(px, cy, pw, 48, 9, cfg.cyberspaceEnabled);
        ui.text("CYBERSPACE WORLD FIELD", px + 9, cy + 7, Ui.TEXT);
        ui.text("Animated world-space circuit grid", px + 9, cy + 22, Ui.DIM);
        boolean enabled = ui.toggle("cyberspace:master", px + pw - 29, cy + 13, cfg.cyberspaceEnabled);
        if (enabled != cfg.cyberspaceEnabled) {
            cfg.cyberspaceEnabled = enabled;
            save(cfg);
            st.toast(enabled ? "Cyberspace enabled" : "Cyberspace disabled", false);
        }
        cy += 56;

        cy = ui.section("Digital sky", px, cy, pw);
        cy = toggle(ui, cfg, "Sky Grid", "Animated purple holographic dome", "cyberspace:sky",
                cfg.cyberspaceSkyEnabled, v -> cfg.cyberspaceSkyEnabled = v, px, cy, pw);
        cy = toggle(ui, cfg, "Purple Atmosphere", "Fading world-space horizon lattice", "cyberspace:atmosphere",
                cfg.cyberspaceAtmosphereEnabled, v -> cfg.cyberspaceAtmosphereEnabled = v, px, cy, pw);
        cy = toggle(ui, cfg, "Player Hologram", "Animated purple scan bands around your character", "cyberspace:hologram",
                cfg.cyberspaceHologramEnabled, v -> cfg.cyberspaceHologramEnabled = v, px, cy, pw);
        ui.text("Hologram Opacity", px + 2, cy + 2, Ui.TEXT);
        int hologramOpacity = ui.slider("cyberspace:hologram-opacity", px + 2, cy + 15, pw - 50,
                cfg.cyberspaceHologramOpacity, 0, 100);
        ui.textRight(hologramOpacity + "%", px + pw - 2, cy + 16, Ui.DIM);
        if (hologramOpacity != cfg.cyberspaceHologramOpacity) {
            cfg.cyberspaceHologramOpacity = hologramOpacity;
            save(cfg);
        }
        cy += 38;

        ui.text("Player Skin Opacity", px + 2, cy + 2, Ui.TEXT);
        int skinOpacity = ui.slider("cyberspace:skin-opacity", px + 2, cy + 15, pw - 50,
                cfg.cyberspacePlayerSkinOpacity, 0, 100);
        ui.textRight(skinOpacity + "%", px + pw - 2, cy + 16, Ui.DIM);
        if (skinOpacity != cfg.cyberspacePlayerSkinOpacity) {
            cfg.cyberspacePlayerSkinOpacity = skinOpacity;
            save(cfg);
        }
        cy += 38;

        cy = ui.section("Ground field", px, cy, pw);
        cy = toggle(ui, cfg, "Ground Field", "Render the world-anchored neon grid", "cyberspace:ground",
                cfg.cyberspaceGroundEnabled, v -> cfg.cyberspaceGroundEnabled = v, px, cy, pw);
        cy = toggle(ui, cfg, "Animated Circuit", "Branching paths and pulsing circuit nodes", "cyberspace:circuit",
                cfg.cyberspaceCircuitEnabled, v -> cfg.cyberspaceCircuitEnabled = v, px, cy, pw);
        cy = toggle(ui, cfg, "Energy Pulse", "Traveling light pulses along grid lanes", "cyberspace:energy",
                cfg.cyberspaceEnergyEnabled, v -> cfg.cyberspaceEnergyEnabled = v, px, cy, pw);
        cy = toggle(ui, cfg, "Ground Scan", "Moving scan beam across the field", "cyberspace:scan",
                cfg.cyberspaceScanEnabled, v -> cfg.cyberspaceScanEnabled = v, px, cy, pw);

        cy += 4;
        cy = ui.section("Quality preset", px, cy, pw);
        String[] qualityNames = {"Minimal", "Low", "Medium", "High", "Ultra"};
        int[] qualityDensity = {25, 38, 55, 78, 100};
        int[] qualityGlow = {38, 48, 62, 80, 100};
        int[] qualitySpeed = {65, 80, 100, 115, 130};
        int[] qualityFog = {28, 42, 58, 76, 92};
        int presetGap = 4, presetW = (pw - presetGap * 2) / 3;
        for (int i = 0; i < qualityNames.length; i++) {
            int col = i % 3, row = i / 3;
            int bx = px + col * (presetW + presetGap);
            int by = cy + row * 23;
            final int tier = i;
            if (ui.button("cyberspace:quality:" + i, bx, by, presetW, 20,
                    qualityNames[i], cfg.cyberspaceEffectDensity == qualityDensity[i]
                            && cfg.cyberspaceGlowIntensity == qualityGlow[i]
                            && cfg.cyberspaceAnimationSpeed == qualitySpeed[i]
                            && cfg.cyberspaceFogIntensity == qualityFog[i])) {
                cfg.cyberspaceEffectDensity = qualityDensity[tier];
                cfg.cyberspaceGlowIntensity = qualityGlow[tier];
                cfg.cyberspaceAnimationSpeed = qualitySpeed[tier];
                cfg.cyberspaceFogIntensity = qualityFog[tier];
                save(cfg);
                st.toast("Cyberspace " + qualityNames[tier] + " preset applied", false);
            }
        }
        cy += 2 * 23 + 5;

        cy = ui.section("Animation", px, cy, pw);
        ui.text("Animation Speed", px + 2, cy + 2, Ui.TEXT);
        int speed = ui.slider("cyberspace:speed", px + 2, cy + 15, pw - 50,
                cfg.cyberspaceAnimationSpeed, 25, 200);
        ui.textRight(speed + "%", px + pw - 2, cy + 16, Ui.DIM);
        if (speed != cfg.cyberspaceAnimationSpeed) {
            cfg.cyberspaceAnimationSpeed = speed;
            save(cfg);
        }
        cy += 38;

        ui.text("Glow Intensity", px + 2, cy + 2, Ui.TEXT);
        int glow = ui.slider("cyberspace:glow", px + 2, cy + 15, pw - 50,
                cfg.cyberspaceGlowIntensity, 0, 100);
        ui.textRight(glow + "%", px + pw - 2, cy + 16, Ui.DIM);
        if (glow != cfg.cyberspaceGlowIntensity) {
            cfg.cyberspaceGlowIntensity = glow;
            save(cfg);
        }
        cy += 38;

        ui.text("Effect Density", px + 2, cy + 2, Ui.TEXT);
        int density = ui.slider("cyberspace:density", px + 2, cy + 15, pw - 50,
                cfg.cyberspaceEffectDensity, 25, 100);
        ui.textRight(density + "%", px + pw - 2, cy + 16, Ui.DIM);
        if (density != cfg.cyberspaceEffectDensity) {
            cfg.cyberspaceEffectDensity = density;
            save(cfg);
        }
        cy += 38;

        ui.text("Horizon Lattice Intensity", px + 2, cy + 2, Ui.TEXT);
        int fog = ui.slider("cyberspace:fog", px + 2, cy + 15, pw - 50,
                cfg.cyberspaceFogIntensity, 0, 100);
        ui.textRight(fog + "%", px + pw - 2, cy + 16, Ui.DIM);
        if (fog != cfg.cyberspaceFogIntensity) {
            cfg.cyberspaceFogIntensity = fog;
            save(cfg);
        }
        cy += 38;

        cy = ui.paragraph("The ground field is rendered in world coordinates. Its grid stays anchored to the world while the camera moves. The horizon control changes only the Cyberspace lattice; vanilla world fog remains unchanged. Visuals are client-side and do not change blocks, collision, or gameplay.", px + 2, cy + 4, pw - 4, Ui.DIM);
        ui.endScroll(id, x, y, w, h, cy);
    }

    private interface BooleanSetter { void set(boolean value); }

    private static int toggle(Ui ui, NebulaConfig cfg, String name, String detail, String key,
                              boolean value, BooleanSetter setter, int x, int y, int w) {
        ui.card(x, y, w, 32, 7, value);
        ui.text(name, x + 8, y + 4, Ui.TEXT);
        ui.text(detail, x + 8, y + 17, Ui.DIM);
        boolean next = ui.toggle(key, x + w - 27, y + 8, value);
        if (next != value) {
            setter.set(next);
            save(cfg);
        }
        return y + 36;
    }

    private static void save(NebulaConfig cfg) {
        if (cfg.autoSave) NebulaConfig.save();
    }
}
