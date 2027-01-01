package dev.nebula.client.ui.layout;

import dev.nebula.client.input.NebulaKeybinds;
import dev.nebula.client.ui.Page;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.pages.Pages;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.Icons;
import dev.nebula.client.ui.render.Logo;

/**
 * In-Game mode: tall, mobile-app style panel. Draggable by its header only, so dragging the
 * panel never collides with scrolling the content (which happens in the body).
 */
public final class PortraitLayout extends Layout {
    public static final int W = 240;
    public static final int H = 440;
    private static final int HEADER_H = 46;
    private static final int SPACING = 64;

    private final Page[] pages = Page.visibleValues();

    // carousel drag state
    private boolean carDrag, carMoved;
    private double carStartX, carStartY;
    private float carStartPos;
    private int lastTabPage = -1;

    @Override public int width() { return W; }

    @Override public int height() { return H; }

    @Override public boolean draggable() { return true; }

    @Override
    public boolean inDragZone(double lx, double ly) {
        return lx >= 0 && lx < W && ly >= 0 && ly < HEADER_H;
    }

    @Override
    public float fitScale(int sw, int sh) {
        return Math.min(2.4f, Math.min(sh * 0.9f / H, sw * 0.9f / W));
    }

    @Override
    public void render(Ui ui, UiState st) {
        ui.panel(0, 0, W, H, 18);

        // Horizontal wheel gestures navigate between module pages; vertical wheel stays
        // reserved for the content currently being viewed.
        double horizontal = ui.takeHorizontalWheel(0, 0, W, H);
        if (horizontal != 0) {
            int direction = horizontal > 0 ? 1 : -1;
            if (st.page == Page.MAIN_MENU) {
                st.carouselIndex += direction;
            } else {
                st.page = adjacentPage(st.page, direction);
            }
        }

        // cosmic background

        if (st.page == Page.MAIN_MENU) {
            launcher(ui, st);
        } else {
            pageView(ui, st);
        }
        drawToast(ui, st);
    }

    // ------------------------------------------------------------------ launcher (Main Menu)

    private void launcher(Ui ui, UiState st) {
        int n = pages.length;

        // header
        Logo.draw(ui.g, 24, 23, 24, true);
        ui.text("N E B U L A", 42, 18, Ui.TEXT);
        if (ui.button("close", W - 34, 11, 22, 22, "", false)) closeRequested = true;
        ui.icon(Icons.CLOSE, W - 23, 22, 5, Ui.TEXT);

        // search (typing jumps the carousel to the first match)
        StringBuilder q = ui.textField("search", 14, 50, W - 28, 20, "Search...  (type a page name)");
        String qs = q.toString().trim().toLowerCase();
        if (!qs.isEmpty() && !qs.equals(lastQuery)) {
            for (int i = 0; i < n; i++) {
                if (ui.tr(pages[i].title).toLowerCase().contains(qs)) {
                    st.carouselIndex = nearest(st.carouselIndex, i, n);
                    break;
                }
            }
        }
        lastQuery = qs;

        orb(ui, W / 2, 128, 28);

        // carousel
        int cy = 218;
        if (carDrag) {
            if (ui.mouseDown) {
                double dx = ui.mx - carStartX;
                if (Math.abs(dx) > 4) carMoved = true;
                if (carMoved) {
                    st.carouselPos = carStartPos - (float) (dx / SPACING);
                    ui.springSet("carousel", st.carouselPos);
                }
            } else {
                carDrag = false;
                if (carMoved) {
                    st.carouselIndex = Math.round(st.carouselPos);
                } else {
                    nodeClick(st, carStartX, carStartY, cy, n);
                }
            }
        } else {
            if (ui.hasUnconsumedClick() && ui.clickY() >= cy - 34 && ui.clickY() <= cy + 44
                    && ui.clickX() >= 0 && ui.clickX() < W) {
                carDrag = true;
                carMoved = false;
                carStartX = ui.clickX();
                carStartY = ui.clickY();
                carStartPos = st.carouselPos;
                ui.consumeClick();
            }
            double wheel = ui.takeWheel(0, cy - 40, W, 90);
            if (wheel != 0) st.carouselIndex += wheel > 0 ? -1 : 1;
            // bouncy spring: overshoots a little and settles
            st.carouselPos = ui.spring("carousel", st.carouselIndex, 120f, 11f, st.carouselPos);
        }

        int selNow = Math.floorMod(Math.round(st.carouselPos), n);
        if (selNow != lastSelPop) {
            lastSelPop = selNow;
            ui.springSet("nodepop", 0.72f);
        }
        float nodePop = ui.spring("nodepop", 1f, 280f, 12f, 1f);
        ui.pushClip(6, cy - 40, W - 12, 90);
        for (int i = 0; i < n; i++) {
            float d = circ(i - st.carouselPos, n);
            float ad = Math.abs(d);
            if (ad > 2.4f) continue;
            float scale = 1f - 0.30f * Math.min(ad, 1.5f);
            int r = Math.round(22 * scale * (ad < 0.5f ? nodePop : 1f));
            int nx = W / 2 + Math.round(d * SPACING);
            int ny = cy + Math.round(ad * ad * 5);
            float fade = Math.max(0f, 1f - 0.38f * ad);
            boolean center = ad < 0.5f;
            if (center) {
                Draw.radial(ui.g, nx, ny, r * 2, ui.theme.accent(), 0.45f * (ui.cfg.glowEnabled ? ui.cfg.glow / 100f : 0.3f));
                if (ui.cfg.liquidGlass) {
                    Draw.glassRound(ui.g, nx - r, ny - r, r * 2, r * 2, r,
                            Draw.argb(Draw.lerp(ui.accent(), 0xFFFFFFFF, 0.15f), 0.92f));
                    Draw.glassOutline(ui.g, nx - r, ny - r, r * 2, r * 2, r,
                            Draw.argb(0xFFFFFF, 0.50f));
                } else {
                    Draw.roundGradient(ui.g, nx - r, ny - r, r * 2, r * 2, r,
                            Draw.lerp(ui.accent(), 0xFFFFFFFF, 0.15f), 0xFF000000 | ui.theme.accent2());
                    Draw.outline(ui.g, nx - r, ny - r, r * 2, r * 2, r, Draw.argb(0xFFFFFF, 0.5f));
                }
            } else {
                Draw.circle(ui.g, nx, ny, r, Draw.argb(0x12081F, 0.80f * fade));
                Draw.ring(ui.g, nx, ny, r, Draw.argb(ui.theme.accent(), 0.35f * fade));
            }
            ui.icon(pages[i].icon, nx, ny, Math.max(4, Math.round(9 * scale)),
                    Draw.argb(0xFFFFFF, center ? 1f : 0.75f * fade));
            if (ad < 1.6f) {
                ui.textCentered(pages[i].title, nx, ny + r + 6, Draw.argb(Ui.LIGHT_MODE ? Ui.TEXT & 0xFFFFFF : 0xD8C8F5, center ? 0.95f : 0.45f * fade));
            }
        }
        ui.popClip();

        // title / subtitle / chips
        int sel = Math.floorMod(Math.round(st.carouselPos), n);
        Page p = pages[sel];
        ui.textScaled(p.title, W / 2, 262, 1.7f, Ui.TEXT);
        int sy = 286;
        for (String line : ui.wrap(p.subtitle, W - 50)) {
            ui.textCentered(line, W / 2, sy, Ui.DIM);
            sy += ui.th() + 2;
        }
        String tag = p.implemented ? "Ready" : "Placeholder";
        int cw = ui.tw(tag) + 12;
        ui.chip(tag, (W - cw) / 2, 318, p.implemented);

        // open button + key chip (button only reacts when the carousel is settled)
        if (ui.button("open", W / 2 - 50, 346, 100, 22, "Open", true)) openSelected(st, n);
        String key = NebulaKeybinds.displayName();
        int kw = ui.tw(key) + 30;
        int kx = (W - kw) / 2;
        Draw.round(ui.g, kx, 376, kw, 18, ui.shapeRadius(9), Draw.argb(0xFFFFFF, 0.06f));
        Draw.outline(ui.g, kx, 376, kw, 18, ui.shapeRadius(9), Draw.argb(0xFFFFFF, 0.14f));
        ui.icon(Icons.KEY, kx + 11, 385, 4, Ui.DIM);
        ui.text(key, kx + 20, 381, Ui.TEXT);

        ui.textCentered("Scroll or drag to turn  -  Enter to open", W / 2, H - 22, Ui.dim(0.65f));
    }

    private String lastQuery = "";
    private int lastSelPop = -1;

    private Page adjacentPage(Page current, int direction) {
        int count = pages.length - 1; // keep the launcher out of the module cycle
        int index = Math.max(0, java.util.Arrays.asList(pages).indexOf(current) - 1);
        return pages[1 + Math.floorMod(index + direction, count)];
    }

    private static int nearest(int unwrappedTarget, int index, int n) {
        int base = Math.floorDiv(unwrappedTarget, n) * n + index;
        int best = base;
        for (int k = -1; k <= 1; k++) {
            int cand = base + k * n;
            if (Math.abs(cand - unwrappedTarget) < Math.abs(best - unwrappedTarget)) best = cand;
        }
        return best;
    }

    private static float circ(float d, int n) {
        float h = n / 2f;
        d = ((d % n) + n) % n;
        return d > h ? d - n : d;
    }

    private void nodeClick(UiState st, double x, double y, int cy, int n) {
        for (int i = 0; i < n; i++) {
            float d = circ(i - st.carouselPos, n);
            float ad = Math.abs(d);
            if (ad > 2.4f) continue;
            int r = Math.round(22 * (1f - 0.30f * Math.min(ad, 1.5f)));
            int nx = W / 2 + Math.round(d * SPACING);
            int ny = cy + Math.round(ad * ad * 5);
            double dx = x - nx, dy = y - ny;
            if (dx * dx + dy * dy <= (r + 4) * (r + 4)) {
                if (ad < 0.5f) {
                    openSelected(st, n);
                } else {
                    st.carouselIndex = Math.round(st.carouselPos + d);
                }
                return;
            }
        }
    }

    public void openSelected(UiState st, int n) {
        Page p = pages[Math.floorMod(st.carouselIndex, n)];
        st.page = p == Page.MAIN_MENU ? Page.HOME : p;
    }

    public void turn(UiState st, int delta) {
        st.carouselIndex += delta;
    }

    public void openCurrent(UiState st) {
        openSelected(st, pages.length);
    }

    // ------------------------------------------------------------------ page view

    private void pageView(Ui ui, UiState st) {
        Page p = st.page;

        // header
        if (ui.cfg.liquidGlass) {
            Draw.glassRound(ui.g, 12, 10, 28, 28, ui.shapeRadius(9), Draw.argb(ui.accent(), 0.86f));
            Draw.glassOutline(ui.g, 12, 10, 28, 28, ui.shapeRadius(9), Draw.argb(0xFFFFFF, 0.40f));
        } else {
            Draw.roundGradient(ui.g, 12, 10, 28, 28, ui.shapeRadius(9), ui.accent(), 0xFF000000 | ui.theme.accent2());
        }
        ui.icon(p.icon, 26, 24, 7, 0xFFFFFFFF);
        ui.text(p.title, 48, 12, Ui.TEXT);
        ui.text(ui.fit(p.subtitle, W - 48 - 44), 48, 26, Ui.DIM);
        if (ui.button("back", W - 34, 13, 22, 22, "", false)) st.page = Page.MAIN_MENU;
        ui.icon(Icons.CLOSE, W - 23, 24, 5, Ui.TEXT);

        // tab strip
        tabs(ui, st);

        // body: bounces/fades in whenever the page changes
        float in = ui.spring("pagein", 1f, 200f, 15f, 1f);
        float prev = Draw.alpha;
        Draw.alpha = prev * Math.max(0f, Math.min(1f, in * 1.5f));
        ui.g.pose().pushMatrix();
        ui.g.pose().translate(0f, (1f - in) * 14f);
        Pages.render(ui, st, p, 8, 80, W - 16, H - 80 - 12);
        ui.g.pose().popMatrix();
        Draw.alpha = prev;
    }

    private void tabs(Ui ui, UiState st) {
        int y = 50, h = 22;
        Draw.rect(ui.g, 8, y + h, W - 16, 1, Draw.argb(0xFFFFFF, 0.08f));
        Page[] all = pages;
        int[] xs = new int[all.length];
        int total = 0;
        for (int i = 0; i < all.length; i++) {
            xs[i] = total;
            total += ui.tw(all[i].title) + 18;
        }
        int viewW = W - 16;
        float maxOff = Math.max(0, total - viewW);
        int cur = Math.max(0, java.util.Arrays.asList(pages).indexOf(st.page));
        float centerTarget = xs[cur] + (ui.tw(all[cur].title) + 18) / 2f - viewW / 2f;
        float target = Math.max(0, Math.min(maxOff, centerTarget));
        double wheel = ui.takeWheel(8, y, viewW, h);
        double horizontalWheel = ui.takeHorizontalWheel(8, y, viewW, h);
        if (wheel != 0 || horizontalWheel != 0) {
            // Trackpads and touchpads may report horizontal movement on either axis.
            double delta = horizontalWheel != 0 ? horizontalWheel : wheel;
            st.tabOffset = Math.max(0, Math.min(maxOff, st.tabOffset - (float) delta * 40f));
            ui.springSet("tabs", st.tabOffset);
            lastTabPage = cur;
        } else if (lastTabPage != cur) {
            // Auto-center only when the selected page changes; never fight manual scrolling.
            st.tabOffset = ui.spring("tabs", target, 150f, 15f, st.tabOffset);
            lastTabPage = cur;
        } else {
            st.tabOffset = ui.spring("tabs", st.tabOffset, 150f, 15f, st.tabOffset);
        }

        ui.pushClip(8, y, viewW, h + 1);
        for (int i = 0; i < all.length; i++) {
            int tx = 8 + xs[i] - Math.round(st.tabOffset);
            int tw = ui.tw(all[i].title) + 18;
            if (tx + tw < 8 || tx > W - 8) continue;
            boolean sel = i == cur;
            int te = ui.squish("tab:" + i);
            if (sel) {
                if (ui.cfg.liquidGlass) {
                    Draw.glassRound(ui.g, tx + 2, y + 2, tw - 4, h - 4, ui.shapeRadius(7),
                            Draw.argb(ui.accent(), 0.18f));
                    Draw.glassOutline(ui.g, tx + 2, y + 2, tw - 4, h - 4, ui.shapeRadius(7),
                            Draw.argb(0xFFFFFF, 0.22f));
                } else {
                    Draw.roundGradient(ui.g, tx + 2, y + 2, tw - 4, h - 4, ui.shapeRadius(7),
                            Draw.argb(ui.accent(), 0.20f), Draw.argb(ui.theme.accent2(), 0.08f));
                }
                Draw.roundGradient(ui.g, tx + 7, y + h - 3, tw - 14, 1, 1,
                        Draw.argb(ui.accent(), 0.95f), Draw.argb(ui.theme.accent2(), 0.75f));
            }
            ui.textCentered(all[i].title, tx + tw / 2, y + 6 + te, sel ? Ui.TEXT : Ui.DIM);
            if (ui.tap("tab:" + i, tx, y, tw, h)) {
                st.page = all[i] == Page.MAIN_MENU ? Page.MAIN_MENU : all[i];
            }
        }
        ui.popClip();
    }
}
