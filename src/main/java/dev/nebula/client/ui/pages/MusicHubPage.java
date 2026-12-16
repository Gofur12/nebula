package dev.nebula.client.ui.pages;

import dev.nebula.client.music.LyricsZymuBridge;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/**
 * Entry/fallback page for the imported LyricsZymu Music Hub.
 * The original Fix interface owns the actual player UI and media controls.
 */
public final class MusicHubPage {
    private MusicHubPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:music-hub";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14, cy = top + 2;

        ui.card(px, cy, pw, 58, 10, true);
        ui.text("NEBULA MUSIC HUB", px + 10, cy + 9, Ui.TEXT);
        ui.text("Original LyricsZymu player and synchronized lyrics", px + 10, cy + 27, Ui.DIM);
        cy += 68;

        cy = ui.section("Music Hub", px, cy, pw);
        ui.card(px, cy, pw, 66, 8, false);
        ui.text("Open the integrated Music Hub", px + 10, cy + 10, Ui.TEXT);
        ui.text("Player, library, themes, lyrics and Android media bridge", px + 10, cy + 29, Ui.DIM);
        if (ui.button("music:open-original", px + 8, cy + 43, pw - 16, 24,
                "Open Music Hub", true)) {
            LyricsZymuBridge.openScreen();
        }
        cy += 76;

        ui.paragraph("If the original interface did not open automatically, use the button above. "
                + "Your music settings are stored by LyricsZymu.", px + 2, cy, pw - 4, Ui.DIM);
        cy += 42;
        ui.endScroll(id, x, y, w, h, cy);
    }
}
