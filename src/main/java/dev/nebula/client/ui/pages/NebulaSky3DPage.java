package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/** Dedicated controls for the five independently switchable Nebula Sky 3D layers. */
public final class NebulaSky3DPage {
    private static final String[] IDS = {"sky3d_cloud", "sky3d_gas", "sky3d_core", "sky3d_stars_a", "sky3d_stars_b"};
    private static final String[] NAMES = {"Cloud layer", "Gas / nebula layer", "Core layer", "Star field A", "Star field B"};

    private NebulaSky3DPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String scroll = "scroll:nebula-sky-3d";
        int top = ui.beginScroll(scroll, x, y, w, h);
        int px = x + 4, pw = w - 14, cy = top + 3;
        NebulaConfig c = ui.cfg;

        if (!dev.nebula.client.runtime.PremiumLicense.isActive()) {
            ui.card(px, cy, pw, 54, 9, false);
            ui.text("NEBULA SKY 3D", px + 9, cy + 8, Ui.TEXT);
            ui.text("Premium license required", px + 9, cy + 24, Ui.DIM);
            ui.endScroll(scroll, x, y, w, h, cy + 62);
            return;
        }
        ui.card(px, cy, pw, 54, 9, c.customSky3dLayersEnabled);
        ui.text("NEBULA SKY 3D", px + 9, cy + 8, Ui.TEXT);
        ui.text("Five animated spherical texture layers", px + 9, cy + 24, Ui.DIM);
        boolean enabled = ui.toggle("sky3d:enabled", px + pw - 29, cy + 17, c.customSky3dLayersEnabled);
        if (enabled != c.customSky3dLayersEnabled) {
            c.customSky3dLayersEnabled = enabled;
            if (c.autoSave) NebulaConfig.save();
            st.toast(enabled ? "Nebula Sky 3D enabled" : "Nebula Sky 3D disabled", false);
        }
        cy += 62;

        cy = ui.section("Global controls", px, cy, pw);
        cy = slider(ui, "sky3d:brightness", "Brightness", px, cy, pw,
                c.customSky3dBrightness, 0, 150, "%", v -> c.customSky3dBrightness = v);
        cy = slider(ui, "sky3d:speed", "Animation speed", px, cy, pw,
                c.customSky3dSpeed, 0, 300, "%", v -> c.customSky3dSpeed = v);

        cy = toggle(ui, "sky3d:vanilla", "Hide vanilla sun / moon / stars", px, cy, pw,
                c.customSky3dHideVanilla, v -> c.customSky3dHideVanilla = v);

        cy = ui.section("Layer visibility", px, cy + 5, pw);
        for (int i = 0; i < IDS.length; i++) {
            final String id = IDS[i];
            cy = toggle(ui, "sky3d:layer:" + id, NAMES[i], px, cy, pw,
                    c.moduleStates.getOrDefault(id, true), v -> c.moduleStates.put(id, v));
        }

        cy += 5;
        if (ui.button("sky3d:all-on", px, cy, (pw - 6) / 2, 20, "Enable all layers", true)) {
            for (String id : IDS) c.moduleStates.put(id, true);
            c.customSky3dLayersEnabled = true;
            NebulaConfig.save();
            st.toast("All 3D sky layers enabled", false);
        }
        if (ui.button("sky3d:all-off", px + (pw - 6) / 2 + 6, cy, (pw - 6) / 2, 20, "Disable all layers", false)) {
            for (String id : IDS) c.moduleStates.put(id, false);
            NebulaConfig.save();
            st.toast("All 3D sky layers disabled", false);
        }
        cy += 27;
        cy = ui.paragraph("Nebula Sky 3D is independent from Custom Sky. Turn this module on to render the five animated sphere layers; use Custom Sky for the legacy presets, PNG library, gradients, aurora and other sky effects.",
                px + 2, cy, pw - 4, Ui.DIM);
        ui.endScroll(scroll, x, y, w, h, cy);
    }

    private interface BoolSink { void accept(boolean value); }
    private interface IntSink { void accept(int value); }

    private static int toggle(Ui ui, String id, String label, int x, int y, int w,
                              boolean value, BoolSink sink) {
        ui.card(x, y, w, 24, 7, value);
        ui.text(label, x + 8, y + 7, Ui.TEXT);
        boolean next = ui.toggle(id, x + w - 29, y + 6, value);
        if (next != value) {
            sink.accept(next);
            if (ui.cfg.autoSave) NebulaConfig.save();
        }
        return y + 28;
    }

    private static int slider(Ui ui, String id, String label, int x, int y, int w,
                              int value, int min, int max, String suffix, IntSink sink) {
        ui.text(label, x + 3, y + 1, Ui.TEXT);
        int next = ui.slider(id, x + 4, y + 15, w - 58, value, min, max);
        ui.textRight(next + suffix, x + w - 3, y + 16, Ui.DIM);
        if (next != value) sink.accept(next);
        return y + 32;
    }
}
