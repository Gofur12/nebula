package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Page;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/** Soundify integration landing page. Runtime hooks are not installed yet. */
public final class SoundifyPage {
    private SoundifyPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:soundify";
        int cy = ui.beginScroll(id, x, y, w, h) + 2;
        int px = x + 4, pw = w - 14;
        ui.card(px, cy, pw, 52, 10, true);
        ui.text("SOUNDIFY HUB", px + 10, cy + 9, Ui.TEXT);
        ui.text("Nebula audio integration", px + 10, cy + 25, Ui.DIM);
        ui.text("Runtime integration pending", px + 10, cy + 39, Ui.DIM);
        cy += 60;
        cy = ui.section("Integration map", px, cy, pw);
        String[] groups = {
            "Audio replacement", "Volume and pitch", "Combat sounds",
            "Movement sounds", "Item sounds", "Inventory sounds",
            "GUI sounds", "World sounds", "Network sounds",
            "Effects", "Bedwars and chat", "Profiles"
        };
        for (int i = 0; i < groups.length; i++) {
            ui.card(px, cy, pw, 25, 7, false);
            ui.text(ui.fit(groups[i], pw - 85), px + 8, cy + 8, Ui.TEXT);
            ui.textRight("Pending", px + pw - 8, cy + 8, Ui.DIM);
            cy += 29;
        }
        if (ui.button("soundify:hub", px, cy, pw, 22, "Back to Nebula Hub", false)) {
            st.page = Page.HUB;
        }
        cy += 28;
        ui.endScroll(id, x, y, w, h, cy);
    }
}
