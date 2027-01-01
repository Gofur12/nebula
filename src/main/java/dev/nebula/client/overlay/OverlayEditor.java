package dev.nebula.client.overlay;

import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import dev.nebulamusicmusic.render.ExternalHudEditor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Seret, ubah ukuran, dan toolbar overlay di dalam HUD Editor Stream Bridge. */
final class OverlayEditor implements ExternalHudEditor {
    private static final String[] TOOLS = {"Kunci", "Depan", "Blkg", "Reset", "Rasio", "Op-", "Op+", "Off"};
    private static final int HANDLE = 14, BUTTON_W = 30, BUTTON_H = 16;

    private String selected;
    private int mode;          // 0 diam, 1 geser, 2..5 sudut (kiri-atas, kanan-atas, kiri-bawah, kanan-bawah)
    private double grabX, grabY;

    static volatile long lastRender;

    @Override
    public void openManager(Object parentScreen) {
        Minecraft.getInstance().setScreen(new OverlayScreen((net.minecraft.client.gui.screens.Screen) parentScreen));
    }

    static void register() {
        ExternalHudEditor.Holder.current = new OverlayEditor();
    }

    void select(String id) {
        selected = id;
    }

    private OverlayItem selected() {
        OverlayItem item = selected == null ? null : OverlayManager.store().find(selected);
        return item != null && item.enabled ? item : null;
    }

    private static float[] toolbar(float[] r, int sw, int sh) {
        float w = TOOLS.length * (BUTTON_W + 1) + 3;
        float x = Math.max(2, Math.min(sw - w - 2, r[0]));
        float y = r[1] - BUTTON_H - 8;
        if (y < 40) y = Math.max(40, Math.min(sh - 90, r[1] + 4));
        return new float[] {x, y, w, BUTTON_H + 4};
    }

    @Override
    public void render(Object graphics, int mx, int my, int sw, int sh) {
        GuiGraphics g = (GuiGraphics) graphics;
        Theme theme = ThemeManager.current();
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        lastRender = System.currentTimeMillis();
        int accent = 0xFF000000 | theme.accent();
        for (OverlayItem item : OverlayManager.store().items()) {
            if (!item.enabled) continue;
            float[] r = OverlayManager.rect(item, sw, sh);
            OverlayManager.draw(g, item, Math.round(r[0]), Math.round(r[1]), Math.round(r[2]), Math.round(r[3]));
        }
        OverlayItem item = selected();
        if (item == null) return;
        float[] r = OverlayManager.rect(item, sw, sh);
        int x = Math.round(r[0]), y = Math.round(r[1]), w = Math.round(r[2]), h = Math.round(r[3]);
        Draw.outline(g, x, y, w, h, 0, item.locked ? 0xFFFFB454 : accent);
        if (!item.locked) {
            for (int i = 0; i < 4; i++) {
                int cx = x + (i % 2) * w, cy = y + (i / 2) * h;
                Draw.round(g, cx - 4, cy - 4, 8, 8, 3, 0xFFFFFFFF);
                Draw.round(g, cx - 2, cy - 2, 4, 4, 2, accent);
            }
        }
        float[] bar = toolbar(r, sw, sh);
        Draw.glassRound(g, (int) bar[0], (int) bar[1], (int) bar[2], (int) bar[3], 7, light ? 0xE6F4F1FC : 0xE6181228);
        Draw.glassOutline(g, (int) bar[0], (int) bar[1], (int) bar[2], (int) bar[3], 7, 0x50FFFFFF);
        for (int i = 0; i < TOOLS.length; i++) {
            int bx = (int) bar[0] + 2 + i * (BUTTON_W + 1), by = (int) bar[1] + 2;
            boolean on = i == 0 && item.locked || i == 4 && item.keepAspect;
            boolean hov = mx >= bx && mx < bx + BUTTON_W && my >= by && my < by + BUTTON_H;
            if (on || hov) Draw.round(g, bx, by, BUTTON_W, BUTTON_H, 5, (accent & 0xFFFFFF) | (on ? 0xC0000000 : 0x60000000));
            var font = Minecraft.getInstance().font;
            g.drawString(font, TOOLS[i], bx + (BUTTON_W - font.width(TOOLS[i])) / 2, by + 4,
                    light && !on ? 0xFF171426 : 0xFFF4EEFF, false);
        }
        String info = item.name + "  " + Math.round(item.width * 100) + "%  op " + Math.round(item.opacity * 100) + "%";
        g.drawString(Minecraft.getInstance().font, info, (int) bar[0] + 2, (int) bar[1] - 10, 0xFFFFFFFF, true);
    }

    @Override
    public boolean press(double mx, double my, int sw, int sh) {
        OverlayItem item = selected();
        if (item != null) {
            float[] r = OverlayManager.rect(item, sw, sh);
            float[] bar = toolbar(r, sw, sh);
            if (mx >= bar[0] && mx < bar[0] + bar[2] && my >= bar[1] && my < bar[1] + bar[3]) {
                int i = (int) ((mx - bar[0] - 2) / (BUTTON_W + 1));
                tool(item, Math.max(0, Math.min(TOOLS.length - 1, i)), sw, sh);
                return true;
            }
            if (!item.locked) {
                for (int i = 0; i < 4; i++) {
                    double cx = r[0] + (i % 2) * r[2], cy = r[1] + (i / 2) * r[3];
                    if (Math.abs(mx - cx) <= HANDLE / 2.0 && Math.abs(my - cy) <= HANDLE / 2.0) {
                        mode = 2 + i;
                        // jangkar = sudut seberang
                        grabX = r[0] + (1 - i % 2) * r[2];
                        grabY = r[1] + (1 - i / 2) * r[3];
                        return true;
                    }
                }
            }
        }
        var items = OverlayManager.store().items();
        for (int i = items.size() - 1; i >= 0; i--) {
            OverlayItem it = items.get(i);
            if (!it.enabled) continue;
            float[] r = OverlayManager.rect(it, sw, sh);
            if (mx < r[0] || my < r[1] || mx >= r[0] + r[2] || my >= r[1] + r[3]) continue;
            // bagian transparan diteruskan ke elemen HUD di bawahnya
            boolean smallSelected = it == item && r[2] * r[3] < 0.35f * sw * sh;
            if (!smallSelected && !OverlayManager.opaqueAt(it, (mx - r[0]) / r[2], (my - r[1]) / r[3])) continue;
            selected = it.id;
            mode = it.locked ? 0 : 1;
            grabX = mx - r[0];
            grabY = my - r[1];
            return true;
        }
        selected = null;
        mode = 0;
        return false;
    }

    private void tool(OverlayItem item, int index, int sw, int sh) {
        switch (index) {
            case 0 -> item.locked = !item.locked;
            case 1 -> OverlayManager.store().toFront(item);
            case 2 -> OverlayManager.store().toBack(item);
            case 3 -> {
                if (!item.locked) OverlayManager.reset(item);
            }
            case 4 -> {
                float[] r = OverlayManager.rect(item, sw, sh);
                item.height = r[3] / sh;
                item.keepAspect = !item.keepAspect;
            }
            case 5 -> item.opacity = Math.max(0.05f, item.opacity - 0.1f);
            case 6 -> item.opacity = Math.min(1f, item.opacity + 0.1f);
            default -> {
                item.enabled = false;
                selected = null;
            }
        }
        OverlayManager.changed();
    }

    @Override
    public boolean drag(double mx, double my, int sw, int sh) {
        OverlayItem item = selected();
        if (item == null || mode == 0) return false;
        if (mode == 1) {
            float[] r = OverlayManager.rect(item, sw, sh);
            item.x = (float) Math.max(-r[2] / 2, Math.min(sw - r[2] / 2, mx - grabX)) / sw;
            item.y = (float) Math.max(-r[3] / 2, Math.min(sh - r[3] / 2, my - grabY)) / sh;
        } else {
            boolean right = (mode - 2) % 2 == 1, bottom = (mode - 2) / 2 == 1;
            double w = Math.max(24, right ? mx - grabX : grabX - mx);
            double h = Math.max(12, bottom ? my - grabY : grabY - my);
            if (item.keepAspect) {
                double aspect = item.mediaWidth / (double) item.mediaHeight;
                w = Math.max(w, h * aspect);
                h = w / aspect;
            }
            w = Math.min(w, sw * 2.0);
            item.width = (float) (w / sw);
            item.height = (float) (h / sh);
            item.x = (float) ((right ? grabX : grabX - w) / sw);
            item.y = (float) ((bottom ? grabY : grabY - h) / sh);
        }
        OverlayManager.changed();
        return true;
    }

    @Override
    public boolean release() {
        if (mode == 0) return false;
        mode = 0;
        OverlayManager.changed();
        return true;
    }

    @Override
    public boolean scroll(double mx, double my, double amount, int sw, int sh) {
        OverlayItem item = selected();
        if (item == null || item.locked) return false;
        float[] r = OverlayManager.rect(item, sw, sh);
        if (mx < r[0] || my < r[1] || mx >= r[0] + r[2] || my >= r[1] + r[3]) return false;
        float factor = amount > 0 ? 1.05f : 1f / 1.05f;
        item.width = Math.max(0.03f, Math.min(2f, item.width * factor));
        item.height = Math.max(0.03f, Math.min(2f, item.height * factor));
        OverlayManager.changed();
        return true;
    }
}
