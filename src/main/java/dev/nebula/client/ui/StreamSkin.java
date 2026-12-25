package dev.nebula.client.ui;

import dev.nebula.client.theme.ThemeManager;
import net.minecraft.client.gui.GuiGraphics;

/** Permukaan UI Nebula untuk layar Stream Bridge (dipanggil lewat reflection dari musicHub). */
public final class StreamSkin {
    private static final Ui UI = new Ui();
    private StreamSkin() {}

    public static void frame(GuiGraphics g) {
        UI.begin(g, -10000, -10000, System.currentTimeMillis(), 0.016f);
    }

    public static void panel(int x, int y, int w, int h, int r) {
        UI.panel(x, y, w, h, r);
    }

    public static void card(int x, int y, int w, int h, int r, boolean highlight) {
        UI.card(x, y, w, h, r, highlight);
    }

    public static int text() { return Ui.TEXT; }
    public static int dim() { return Ui.DIM; }
    public static int accent() { return 0xFF000000 | ThemeManager.current().accent(); }
    public static int accent2() { return 0xFF000000 | ThemeManager.current().accent2(); }
}
