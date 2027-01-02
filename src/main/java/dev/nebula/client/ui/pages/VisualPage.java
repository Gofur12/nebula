package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.visual.VisualEffects;

/** Visual modules: kill effect and swing effect. */
public final class VisualPage {
    private VisualPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:visual";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14;
        int cy = ui.section("Kill effects", px, top + 2, pw);
        for (VisualEffects.Kill kill : VisualEffects.Kill.values()) {
            cy = module(ui, st, px, cy, pw, kill.label, kill.id);
        }
        cy = ui.section("Crit combo effects", px, cy + 4, pw);
        cy = module(ui, st, px, cy, pw, "Efek di semua pukulan", VisualEffects.EVERY_HIT);
        for (VisualEffects.Crit crit : VisualEffects.Crit.values()) {
            cy = module(ui, st, px, cy, pw, crit.label, crit.id);
        }
        cy = ui.section("Swing effects", px, cy + 4, pw);
        for (VisualEffects.Swing swing : VisualEffects.Swing.values()) {
            cy = module(ui, st, px, cy, pw, swing.label, swing.id);
        }
        ui.endScroll(id, x, y, w, h, cy);
    }

    private static int module(Ui ui, UiState st, int x, int y, int w, String label, String moduleId) {
        NebulaConfig c = ui.cfg;
        boolean enabled = c.moduleStates.getOrDefault(moduleId, false);
        ui.card(x, y, w, 24, 7, enabled);
        ui.text(label, x + 8, y + 7, enabled ? Ui.TEXT : Ui.DIM);
        boolean next = ui.toggle("visual:" + moduleId, x + w - 29, y + 5, enabled);
        if (next != enabled) {
            c.moduleStates.put(moduleId, next);
            if (c.moduleNotifications) st.toast(label + (next ? " enabled" : " disabled"), false);
            if (c.autoSave) NebulaConfig.save();
        }
        return y + 28;
    }
}
