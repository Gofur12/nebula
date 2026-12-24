package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/** Nebula-native Stream landing page; detailed legacy controls remain one click away. */
public final class StreamPage {
    private StreamPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:nebula-stream";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4;
        int pw = w - 14;
        int cy = top + 2;

        ui.card(px, cy, pw, 58, 10, true);
        ui.text("NEBULA STREAM", px + 10, cy + 8, Ui.TEXT);
        ui.text("Live chat, alerts, song requests and creator tools.", px + 10, cy + 23, Ui.DIM);
        ui.text("Unified Nebula appearance and shared layout", px + 10, cy + 39, Ui.dim(0.72f));
        cy += 66;

        cy = ui.section("Stream workspace", px, cy, pw);
        ui.card(px, cy, pw, 58, 9, false);
        ui.text("Live integrations", px + 9, cy + 8, Ui.TEXT);
        ui.text("YouTube Live · TikTok Live · Saweria · SociaBuzz", px + 9, cy + 23, Ui.DIM);
        ui.text("Connection and platform settings are preserved.", px + 9, cy + 38, Ui.dim(0.72f));
        cy += 64;

        ui.card(px, cy, pw, 58, 9, false);
        ui.text("HUD and chat overlay", px + 9, cy + 8, Ui.TEXT);
        ui.text("2D / 3D chat, donation alerts, join notices and top bar.", px + 9, cy + 23, Ui.DIM);
        ui.text("Existing overlay configuration remains available.", px + 9, cy + 38, Ui.dim(0.72f));
        cy += 64;

        if (ui.button("stream:advanced", px, cy, pw, 23, "Open Stream Controls", true)) {
            st.openStreamAdvanced = true;
        }
        cy += 30;
        ui.text("The Stream workspace now uses Nebula Client's shared page, font, theme and glass renderer.", px + 2, cy, Ui.dim(0.68f));
        cy += 14;
        ui.endScroll(id, x, y, w, h, cy);
    }
}
