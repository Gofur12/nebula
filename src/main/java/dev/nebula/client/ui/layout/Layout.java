package dev.nebula.client.ui.layout;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.Logo;

/**
 * A layout arranges the shared design system and the shared pages into one of the two shapes.
 * Layouts draw in logical units with the panel's top-left corner at (0, 0).
 */
public abstract class Layout {
    /** Called by the layout when a page asked to close the whole UI. */
    public boolean closeRequested;

    public abstract int width();

    public abstract int height();

    /** Only the portrait In-Game layout can be moved. */
    public abstract boolean draggable();

    public abstract boolean inDragZone(double lx, double ly);

    /** Max scale relative to the screen, so the panel never covers the whole game view. */
    public abstract float fitScale(int screenW, int screenH);

    public abstract void render(Ui ui, UiState st);

    // ------------------------------------------------------------------ shared helpers

    /** Hero logo with a soft glow behind it and a gentle floating motion. */
    public static void orb(Ui ui, int cx, int cy, int r) {
        float glow = ui.cfg.glowEnabled ? ui.cfg.glow / 100f : 0.25f;
        int bob = Math.round((float) Math.sin(ui.now / 900.0) * 2f);
        Draw.radial(ui.g, cx, cy, r * 3, ui.theme.accent(), 0.45f * glow + 0.06f);
        Logo.draw(ui.g, cx, cy + bob, r * 3, false);
    }

    protected void drawToast(Ui ui, UiState st) {
        boolean visible = ui.now <= st.toastUntil && !st.toast.isEmpty();
        float reveal = ui.anim("toast:reveal", visible ? 1f : 0f, 16f);
        if (reveal <= 0.015f) return;

        // Keep the toast inside narrow portrait layouts and animate it without allocating objects.
        int maxW = Math.max(1, width() - 24);
        int w = Math.min(maxW, ui.tw(st.toast) + 34);
        int x = (width() - w) / 2;
        int y = height() - 28 + Math.round((1f - reveal) * 9f);
        boolean light = "light".equals(ui.cfg.appearance);
        int accent = st.toastError ? Ui.ERROR : ui.accent();
        int radius = 11;

        if (ui.glass && Draw.quality > 0) {
            Draw.glassRound(ui.g, x, y, w, 22, radius,
                    Draw.argb(light ? 0xF7F3FC : 0x171222, 0.94f * reveal));
            Draw.glassOutline(ui.g, x, y, w, 22, radius,
                    Draw.argb(0xFFFFFF, (light ? 0.72f : 0.32f) * reveal));
        } else {
            Draw.roundGradient(ui.g, x, y, w, 22, radius,
                    Draw.argb(light ? 0xF7F3FC : 0x21172F, 0.96f * reveal),
                    Draw.argb(light ? 0xE8E1F1 : 0x100B1B, 0.98f * reveal));
            Draw.outline(ui.g, x, y, w, 22, radius, Draw.argb(accent, reveal));
        }
        Draw.round(ui.g, x + 5, y + 5, 3, 12, 2, Draw.argb(accent, reveal));
        ui.textCentered(ui.fit(st.toast, w - 22), x + w / 2 + 3, y + 7,
                Draw.argb(light ? 0xFF282033 : 0xFFF4EEFF, reveal));
    }
}
