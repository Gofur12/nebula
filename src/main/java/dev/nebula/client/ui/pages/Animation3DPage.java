package dev.nebula.client.ui.pages;

import dev.nebula.client.integration.PunchySettings;
import dev.nebula.client.integration.FaPlayerPack;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/** Shared animation controls for the bundled Punchy integration. */
public final class Animation3DPage {
    private Animation3DPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String scroll = "scroll:animation3d";
        int cy = ui.beginScroll(scroll, x, y, w, h) + 2;
        int px = x + 4, pw = w - 14;
        ui.card(px, cy, pw, 54, 10, true);
        ui.text("3D ANIMATION", px + 10, cy + 9, Ui.TEXT);
        ui.text("Player animation controls", px + 10, cy + 26, Ui.DIM);
        cy += 62;
        cy = ui.section("Punchy", px, cy, pw);
        boolean enabled = PunchySettings.enabled();
        ui.card(px, cy, pw, 28, 7, enabled);
        ui.text("Punchy", px + 8, cy + 8, Ui.TEXT);
        boolean next = ui.toggle("animation3d:punchy", px + pw - 29, cy + 6, enabled);
        if (next != enabled) PunchySettings.setEnabled(next);
        cy += 36;
        int speed = PunchySettings.speed();
        ui.text("Animation speed: " + (speed / 10f) + "x", px + 4, cy + 2, Ui.TEXT);
        int nextSpeed = ui.slider("animation3d:speed", px + 4, cy + 18, pw - 8, speed, 5, 70);
        if (nextSpeed != speed) PunchySettings.setSpeed(nextSpeed);
        cy += 42;
        cy = ui.section("FA+ Player", px, cy, pw);
        boolean fa = FaPlayerPack.enabled();
        ui.card(px, cy, pw, 28, 7, fa);
        ui.text("FA+ Player", px + 8, cy + 8, Ui.TEXT);
        boolean nextFa = ui.toggle("animation3d:fa_player", px + pw - 29, cy + 6, fa);
        if (nextFa != fa) FaPlayerPack.setEnabled(nextFa);
        cy += 36;
        cy = ui.paragraph("Fresh Animations by FreshLX | Requires EMF & ETF", px + 4, cy, pw - 8, Ui.DIM);
        ui.endScroll(scroll, x, y, w, h, cy);
    }
}
