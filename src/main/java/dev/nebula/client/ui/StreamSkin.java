package dev.nebula.client.ui;

import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.DioramaEnvironment;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.gui.GuiGraphics;

/** Permukaan UI Nebula untuk layar Stream Bridge (dipanggil lewat reflection dari musicHub). */
public final class StreamSkin {
    private static final Ui UI = new Ui();
    private StreamSkin() {}

    private static long lastFrame;
    private static float open;
    private static boolean wasClosing, opened;
    public static float begin(GuiGraphics g, int mx, int my, int width, int height, boolean closing) {
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 0.016f : Math.max(0f, (now - lastFrame) / 1_000_000_000f);
        lastFrame = now;
        UI.begin(g, mx, my, System.currentTimeMillis(), dt);
        if (!opened) {
            opened = true;
            open = 0f;
            wasClosing = false;
            UI.springSet("bridge-open", 0f);
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.OPEN, UI.theme.id());
        }
        if (closing && !wasClosing) {
            wasClosing = true;
            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.CLOSE, UI.theme.id());
        }
        if (!UI.cfg.animations) open = closing ? 0f : 1f;
        else open = closing ? UI.spring("bridge-open", 0f, 320f, 36f, 1f)
                            : UI.spring("bridge-open", 1f, 170f, 13f, 0f);
        Draw.alpha = Math.max(0f, Math.min(1f, open * 1.6f));
        DioramaEnvironment.render(g, width, height, System.currentTimeMillis(), Draw.quality);
        return open;
    }
    public static void end() { UI.end(); Draw.alpha = 1f; }
    public static void reset() { opened = false; lastFrame = 0; Draw.alpha = 1f; }
    public static void frame(GuiGraphics g) {
        // HUD/editor surfaces may render before the first bridge begin().
        // Initialize the shared UI context before accessing panel/card settings.
        if (UI.cfg == null || UI.theme == null) {
            UI.begin(g, 0, 0, System.currentTimeMillis(), 0f);
        } else {
            UI.g = g;
        }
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

    /** Shared UI feedback, respecting the client's sound settings. */
    public static void sound(String kind) {
        try {
            dev.nebula.client.sound.NebulaSounds.play(
                dev.nebula.client.sound.NebulaSounds.Kind.valueOf(kind), UI.theme.id());
        } catch (IllegalArgumentException ignored) {}
    }

    /** Id font UI yang dipilih di client. */
    public static String fontId() { return dev.nebula.client.font.FontManager.current().id; }

    /** Panel HUD stream; mengikuti setelan liquid glass, transparansi, dan kebulatan UI client. */
    public static void hudPanel(GuiGraphics g, int x, int y, int w, int h, float alpha, int highlight) {
        var cfg = dev.nebula.client.config.NebulaConfig.get();
        var theme = ThemeManager.current();
        int accent = highlight != 0 ? highlight & 0xFFFFFF : theme.accent();
        int r = Math.round(Math.min(16, Math.min(w, h) / 2) * Math.max(0, Math.min(100, cfg.uiRoundness)) / 100f);
        float back = 1f - cfg.transparency / 100f;
        float old = Draw.alpha;
        Draw.alpha = old * Math.max(0f, Math.min(1f, alpha));
        try {
            if (cfg.liquidGlass) {
                float strength = cfg.glassStrength / 100f;
                Draw.glassRound(g, x, y, w, h, r, Draw.argb(theme.bgTop(), 0.30f + 0.55f * back));
                Draw.glassOutline(g, x, y, w, h, r, Draw.argb(0xFFFFFF, 0.18f + 0.30f * strength));
                Draw.outline(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), Draw.argb(accent, 0.30f + 0.50f * strength));
            } else {
                Draw.roundGradient(g, x, y, w, h, r, Draw.argb(theme.bgTop(), 0.45f + 0.45f * back),
                        Draw.argb(theme.bgBottom(), 0.45f + 0.45f * back));
                Draw.outline(g, x, y, w, h, r, Draw.argb(accent, 0.60f));
            }
        } finally {
            Draw.alpha = old;
        }
    }

    public static int text() { return Ui.TEXT; }
    public static int dim() { return Ui.DIM; }
    public static int accent() { return 0xFF000000 | ThemeManager.current().accent(); }
    public static int accent2() { return 0xFF000000 | ThemeManager.current().accent2(); }
}
