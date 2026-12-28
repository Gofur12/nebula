package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Page;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/** Central Nebula destination hub. Actions are routed by NebulaScreen after the page render. */
public final class HubPage {
    private HubPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:nebula-hub";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4;
        int pw = w - 14;
        int cy = top + 2;

        ui.card(px, cy, pw, 54, 11, true);
        ui.text("NEBULA HUB", px + 10, cy + 9, Ui.TEXT);
        ui.text("One place for your music, lyrics and live stream controls.", px + 10, cy + 24, Ui.DIM);
        ui.text("Shared Nebula theme  ·  Liquid Glass  ·  Adaptive layout", px + 10, cy + 39, Ui.dim(0.72f));
        cy += 62;

        cy = ui.section("Entertainment", px, cy, pw);
        ui.card(px, cy, pw, 72, 10, true);
        ui.text("Nebula Music", px + 10, cy + 9, Ui.TEXT);
        ui.text("Player, playlists, lyrics, Spotify and YouTube Music.", px + 10, cy + 24, Ui.DIM);
        ui.text("Open the music workspace", px + 10, cy + 39, Ui.dim(0.72f));
        if (ui.button("hub:music", px + 10, cy + 49, pw - 20, 17, "Open Music Hub", true)) {
            st.page = Page.MUSIC;
        }
        cy += 80;

        ui.card(px, cy, pw, 72, 10, true);
        ui.text("Nebula Stream", px + 10, cy + 9, Ui.TEXT);
        ui.text("Live chat, song requests, donation alerts and stream HUD.", px + 10, cy + 24, Ui.DIM);
        ui.text("Configure your streaming workspace", px + 10, cy + 39, Ui.dim(0.72f));
        if (ui.button("hub:stream", px + 10, cy + 49, pw - 20, 17, "Open Stream Hub", true)) {
            st.page = Page.STREAM;
        }
        cy += 80;

        cy = ui.section("Audio", px, cy, pw);
        ui.card(px, cy, pw, 72, 10, true);
        ui.text("Soundify", px + 10, cy + 9, Ui.TEXT);
        ui.text("Sound effects integration workspace", px + 10, cy + 24, Ui.DIM);
        if (ui.button("hub:soundify", px + 10, cy + 49, pw - 20, 17, "Open Soundify Hub", true)) {
            st.page = Page.SOUNDIFY;
        }
        cy += 80;

        cy = ui.section("Nebula controls", px, cy, pw);
        ui.card(px, cy, pw, 42, 9, false);
        ui.text("Appearance and interaction", px + 9, cy + 8, Ui.TEXT);
        ui.text("Both workspaces are being moved onto the shared Nebula design system.", px + 9, cy + 23, Ui.DIM);
        cy += 48;
        if (ui.button("hub:settings", px, cy, pw, 20, "Open Nebula UI Settings", false)) {
            st.page = Page.SETTINGS;
        }
        cy += 26;
        ui.endScroll(id, x, y, w, h, cy);
    }
}
