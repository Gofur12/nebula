package dev.nebula.client.ui.layout;

import dev.nebula.client.ui.Page;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.pages.Pages;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.Icons;
import dev.nebula.client.ui.render.Logo;

/**
 * Mod Menu mode: wide layout with a sidebar and a content area. Fixed position, no dragging,
 * and nothing in it can turn it into the portrait layout.
 */
public final class LandscapeLayout extends Layout {
    public static final int W = 560;
    public static final int H = 330;
    private static final int SIDE_W = 146;

    private final Page[] pages = Page.values();

    @Override public int width() { return W; }

    @Override public int height() { return H; }

    @Override public boolean draggable() { return false; }

    @Override public boolean inDragZone(double lx, double ly) { return false; }

    @Override
    public float fitScale(int sw, int sh) {
        return Math.min(2.6f, Math.min(sw * 0.90f / W, sh * 0.90f / H));
    }

    @Override
    public void render(Ui ui, UiState st) {
        ui.panel(0, 0, W, H, 18);

        ui.pushClip(4, 4, W - 8, H - 8);
        int drift = ui.cfg.cyberspaceParallax ? (int) (Math.sin(ui.now / 1900.0) * 14) : 0;
        Draw.radial(ui.g, SIDE_W + (W - SIDE_W) / 2 + drift, 10, 170,
                ui.theme.accent(), 0.26f * ui.cfg.cyberspaceIntensity / 65f);
        if (ui.cfg.cyberspaceStars && ui.cfg.quality > 0) Draw.stars(ui.g, 4, 4, W - 8, H - 8, ui.now, 70, 0xFFFFFF);
        if (ui.cfg.cyberspaceGrid && ui.cfg.quality > 0) {
            for (int gx = 12; gx < W; gx += 28) Draw.line(ui.g, gx, 5, gx, H - 5, Draw.argb(ui.theme.accent2(), 0.06f));
            for (int gy = 12; gy < H; gy += 24) Draw.line(ui.g, 5, gy, W - 5, gy, Draw.argb(ui.theme.accent2(), 0.05f));
        }
        ui.popClip();

        sidebar(ui, st);
        content(ui, st);
        drawToast(ui, st);
    }

    private void sidebar(Ui ui, UiState st) {
        int x = 10, y = 10, w = SIDE_W - 10, h = H - 20;
        ui.card(x, y, w, h, 12, false);
        Logo.draw(ui.g, x + 18, y + 21, 24, true);
        ui.text("N E B U L A", x + 36, y + 16, Ui.TEXT);

        int iy = y + 38;
        // Shrink the row height so every page fits (17 pages would overflow the old fixed 17 px step).
        int step = Math.max(13, Math.min(17, (y + h - 4 - iy) / pages.length));
        for (Page p : pages) {
            boolean sel = st.page == p;
            int ih = step - 1;
            int e = ui.squish("side:" + p.name());
            float hv = ui.anim("side:" + p.name(), ui.hover(x + 6, iy, w - 12, ih) ? 1f : 0f, 14f);
            if (sel) {
                Draw.round(ui.g, x + 6 - e, iy - e, w - 12 + 2 * e, ih + 2 * e, 8, ui.accentA(0.22f));
                Draw.round(ui.g, x + 6, iy + 4, 2, ih - 8, 1, ui.accent());
            } else if (hv > 0.01f) {
                Draw.round(ui.g, x + 6, iy, w - 12, ih, 8, Draw.argb(0xFFFFFF, 0.06f * hv));
            }
            ui.icon(p.icon, x + 19, iy + ih / 2, 4, sel ? 0xFFFFFFFF : Ui.DIM);
            ui.text(ui.fit(p.title, w - 39), x + 29, iy + 4, sel ? Ui.TEXT : Ui.DIM);
            if (ui.tap("side:" + p.name(), x + 6, iy, w - 12, ih)) st.page = p;
            iy += step;
        }
    }

    private void content(Ui ui, UiState st) {
        int x = SIDE_W + 4, y = 10, w = W - x - 10, h = H - 20;
        Page p = st.page;

        // header
        Draw.roundGradient(ui.g, x + 4, y + 4, 30, 30, 10, ui.accent(), 0xFF000000 | ui.theme.accent2());
        ui.icon(p.icon, x + 19, y + 19, 8, 0xFFFFFFFF);
        ui.text(p.title, x + 44, y + 7, Ui.TEXT);
        ui.text(p.subtitle, x + 44, y + 21, Ui.DIM);
        String tag = p.implemented ? "Ready" : "Placeholder";
        int cw = ui.tw(tag) + 12;
        ui.chip(tag, x + w - 34 - cw - 6, y + 11, p.implemented);
        if (ui.button("close", x + w - 28, y + 6, 24, 24, "", false)) closeRequested = true;
        ui.icon(Icons.CLOSE, x + w - 16, y + 18, 5, Ui.TEXT);
        Draw.rect(ui.g, x + 4, y + 40, w - 8, 1, Draw.argb(0xFFFFFF, 0.08f));

        int by = y + 48;
        int bh = h - 48 - 28;
        if (p == Page.MAIN_MENU) {
            grid(ui, st, x + 4, by, w - 8, bh);
        } else {
            float in = ui.spring("pagein", 1f, 200f, 15f, 1f);
            float prev = Draw.alpha;
            Draw.alpha = prev * Math.max(0f, Math.min(1f, in * 1.5f));
            ui.g.pose().pushMatrix();
            ui.g.pose().translate(0f, (1f - in) * 14f);
            Pages.render(ui, st, p, x + 4, by, w - 8, bh);
            ui.g.pose().popMatrix();
            Draw.alpha = prev;
        }

        // footer status
        Draw.rect(ui.g, x + 4, y + h - 24, w - 8, 1, Draw.argb(0xFFFFFF, 0.08f));
        ui.text("Mod Menu mode  -  fixed layout", x + 8, y + h - 15, Draw.argb(0xA99BC7, 0.7f));
        ui.textRight("Esc / key to close", x + w - 8, y + h - 15, Draw.argb(0xA99BC7, 0.7f));
    }

    private void grid(Ui ui, UiState st, int x, int y, int w, int h) {
        int cols = 6, gap = 6;   // 6 columns x 3 rows holds up to 18 pages (was 5x3 = 15)
        int tw = (w - gap * (cols - 1)) / cols;
        int th = (h - gap * 2) / 3;
        Page[] list = pages;
        int idx = 0;
        for (Page p : list) {
            int cx = x + (idx % cols) * (tw + gap);
            int cy = y + (idx / cols) * (th + gap);
            boolean hov = ui.hover(cx, cy, tw, th);
            float hv = ui.anim("grid:" + p.name(), hov ? 1f : 0f, 14f);
            int e = ui.squish("grid:" + p.name());
            ui.card(cx - e, cy - e, tw + 2 * e, th + 2 * e, 12, hov);
            if (hv > 0.01f) Draw.glow(ui.g, cx, cy, tw, th, 12, ui.theme.accent(), 0.25f * hv * ui.cfg.glow / 100f);
            Draw.roundGradient(ui.g, cx + tw / 2 - 11, cy + 7, 22, 22, 8,
                    Draw.argb(ui.theme.accent(), 0.55f + 0.3f * hv), Draw.argb(ui.theme.accent2(), 0.55f));
            ui.icon(p.icon, cx + tw / 2, cy + 18, 6, 0xFFFFFFFF);
            ui.textCentered(ui.fit(p.title, tw - 6), cx + tw / 2, cy + 35, Ui.TEXT);
            ui.textCentered(p.implemented ? "Ready" : "Coming", cx + tw / 2, cy + 47,
                    p.implemented ? 0xFFC9B4F0 : Draw.argb(0xA99BC7, 0.7f));
            if (ui.tap("grid:" + p.name(), cx, cy, tw, th)) st.page = p == Page.MAIN_MENU ? Page.HOME : p;
            idx++;
        }
    }
}
