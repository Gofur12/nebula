package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/**
 * Lyrics Hub rebuild entry point.
 * The previous improvised three-tab hub has been removed; the source-based
 * player hub is being ported into this existing Nebula page slot.
 */
public final class LyricsPage {
    private LyricsPage() {}

    public static void render(Ui ui, UiState state, int x, int y, int w, int h) {
        ui.card(x + 4, y + 4, w - 8, 58, 10, false);
        ui.text("LYRICS HUB", x + 15, y + 14, Ui.TEXT);
        ui.text("Player hub rebuild", x + 15, y + 34, Ui.DIM);
    }
}
