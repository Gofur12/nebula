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
        // Liquid glass lens behind the logo (falls back to the glow alone at low quality).
        int lens = r * 12 / 5; // logo + lens at 80% so they sit inside the layout
        dev.nebula.client.ui.render.LiquidBackdrop.draw(ui.g, cx - lens / 2, cy + bob - lens / 2, lens, lens, lens / 2);
        Logo.draw(ui.g, cx, cy + bob, lens, false);
    }

    protected void drawToast(Ui ui, UiState st) {
        if (ui.now > st.toastUntil || st.toast.isEmpty()) return;
        // st.toastUntil uses wall-clock millis, ui.now too (both System.currentTimeMillis based)
        int w = Math.min(width() - 24, ui.tw(st.toast) + 24);
        int x = (width() - w) / 2;
        int y = height() - 30;
        Draw.round(ui.g, x, y, w, 20, ui.shapeRadius(10), 0xE0150E26);
        Draw.outline(ui.g, x, y, w, 20, ui.shapeRadius(10), st.toastError ? 0xFFFF6B8B : ui.accent());
        ui.textCentered(ui.fit(st.toast, w - 16), x + w / 2, y + 6, st.toastError ? Ui.ERROR : Ui.TEXT);
    }
}
