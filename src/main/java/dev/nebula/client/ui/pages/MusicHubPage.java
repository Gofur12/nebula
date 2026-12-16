package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import net.minecraft.Util;

import java.net.URI;

/**
 * Dedicated Music Hub landing page. The full Fix media engine is being migrated
 * separately; this page deliberately does not register a second Fabric mod/client.
 */
public final class MusicHubPage {
    private MusicHubPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:music-hub";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4;
        int pw = w - 14;
        int cy = top + 2;

        ui.card(px, cy, pw, 54, 10, true);
        ui.text("NEBULA MUSIC HUB", px + 10, cy + 9, Ui.TEXT);
        ui.text("One music space inside Nebula Client", px + 10, cy + 26, Ui.DIM);
        ui.chip("INTEGRATION", px + pw - 82, cy + 9, true);
        cy += 62;

        cy = ui.section("Streaming platforms", px, cy, pw);
        if (ui.button("music:spotify", px, cy, pw, 25, "Open Spotify", true)) {
            open("https://open.spotify.com/");
        }
        cy += 30;
        if (ui.button("music:youtube", px, cy, pw, 25, "Open YouTube Music", false)) {
            open("https://music.youtube.com/");
        }
        cy += 34;

        cy = ui.section("Music features", px, cy, pw);
        ui.card(px, cy, pw, 67, 8, false);
        ui.text("Player and playlists", px + 9, cy + 8, Ui.TEXT);
        ui.text("Spotify / YouTube Music playback bridge", px + 9, cy + 23, Ui.DIM);
        ui.text("Lyrics sync, now playing and cover art", px + 9, cy + 38, Ui.DIM);
        ui.text("HUD, themes, styles and custom fonts", px + 9, cy + 52, Ui.DIM);
        cy += 74;

        ui.card(px, cy, pw, 52, 8, false);
        ui.text("Migration status", px + 9, cy + 8, Ui.TEXT);
        ui.paragraph("The Fix repository's media engine and screens are not yet connected here. "
                + "This page is the Nebula navigation entry only; playback and lyrics controls "
                + "will be enabled after the Minecraft mapping and lifecycle migration is complete.",
                px + 9, cy + 22, pw - 18, Ui.DIM);
        cy += 60;

        ui.endScroll(id, x, y, w, h, cy);
    }

    private static void open(String url) {
        try {
            Util.getPlatform().openUri(URI.create(url));
        } catch (RuntimeException ignored) {
            // Keep the in-game screen usable if the platform cannot open external links.
        }
    }
}
