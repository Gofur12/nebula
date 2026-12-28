package dev.nebula.client.ui;

import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.DioramaEnvironment;
import dev.nebula.client.ui.render.Draw;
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

    /**
     * Permukaan untuk Music Hub, digambar persis oleh Ui milik client.
     * kind: 0 jendela utama (liquid glass), 1 panel di atas jendela, 2 kartu, 3 tombol/pill.
     */
    public static void surface(GuiGraphics g, int kind, int x, int y, int w, int h, int r,
                               boolean active, boolean hovered, float alpha) {
        frame(g);
        float old = Draw.alpha;
        Draw.alpha = old * Math.max(0f, Math.min(1f, alpha));
        try {
            switch (kind) {
                case 0 -> UI.panel(x, y, w, h, r);
                case 1 -> {
                    // Panel bertumpuk diberi dasar pekat supaya isi di bawahnya tidak tembus.
                    Draw.round(g, x, y, w, h, UI.shapeRadius(Math.max(r, 10)),
                            Draw.argb(ThemeManager.current().bgBottom(), 0.82f));
                    UI.card(x, y, w, h, r, false);
                }
                case 2 -> flat(g, x, y, w, h, UI.shapeRadius(Math.max(r, Math.min(16, Math.min(w, h) / 4))), active, hovered);
                default -> flat(g, x, y, w, h, UI.shapeRadius(Math.min(14, h / 2)), active, hovered);
            }
        } finally {
            Draw.alpha = old;
        }
    }

    /**
     * Baris daftar dan tombol: satu isian dan satu garis tepi. Kaca berlapis milik Ui (glow, kabut,
     * pantulan) menghasilkan ratusan elemen per tombol, terlalu berat untuk puluhan tombol sekaligus.
     */
    private static void flat(GuiGraphics g, int x, int y, int w, int h, int r, boolean active, boolean hovered) {
        boolean light = ThemeManager.LIGHT_ID.equals(ThemeManager.current().id());
        int rgb = active ? ThemeManager.current().accent() : 0xFFFFFF;
        float fill = active ? (light ? 0.55f : 0.48f) : (light ? 0.34f : 0.11f);
        if (hovered) fill += 0.08f;
        Draw.round(g, x, y, w, h, r, Draw.argb(rgb, fill));
        Draw.outline(g, x, y, w, h, r, Draw.argb(0xFFFFFF, light ? 0.50f : active ? 0.40f : 0.22f));
    }

    /** Latar yang sama dengan menu client: diorama piksel di tepi layar, tengah tetap bening. */
    public static void backdrop(GuiGraphics g, int width, int height) {
        frame(g);
        DioramaEnvironment.render(g, width, height, System.currentTimeMillis(), Draw.quality);
    }

    public static int text() { return Ui.TEXT; }
    public static int dim() { return Ui.DIM; }
    public static int accent() { return 0xFF000000 | ThemeManager.current().accent(); }
    public static int accent2() { return 0xFF000000 | ThemeManager.current().accent2(); }
}
